package net.dark.spiritum.client.particle;

import net.dark.spiritum.block.entity.PedestalBlockEntity;
import net.dark.spiritum.client.AnimationAngles;
import net.dark.spiritum.registry.SpiritumParticles;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import java.util.HashMap;
import java.util.Map;

public final class SpiritParticles {
    private record SigilKey(BlockPos pedestal, String texture) {}

    private static final Map<SigilKey, SpiritParticle> sigils = new HashMap<>();
    private static ClientLevel sigilWorld;

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(
                client -> {
                    if (sigilWorld != client.level) {
                        sigils.clear();
                        sigilWorld = client.level;
                    }
                });
        var factories = ParticleProviderRegistry.getInstance();
        factories.register(
                SpiritumParticles.RETROSONUS,
                sprites ->
                        (type, world, x, y, z, vx, vy, vz, random) ->
                                new SpiritParticle(
                                        world,
                                        x,
                                        y,
                                        z,
                                        sprites.get(random),
                                        "retrosonus_particle",
                                        false,
                                        true));
        factories.register(
                SpiritumParticles.DOMINION_RUNE,
                sprites ->
                        (type, world, x, y, z, nx, ny, nz, random) ->
                                new DominionRune(
                                        world, x, y, z, sprites.get(random), nx, ny, nz));
        factories.register(
                SpiritumParticles.HEXFLAME,
                sprites ->
                        (type, world, x, y, z, vx, vy, vz, random) ->
                                new SpiritParticle(
                                        world,
                                        x,
                                        y,
                                        z,
                                        sprites.get(random),
                                        "hexflame_particle",
                                        false,
                                        false));
        factories.register(
                SpiritumParticles.BIG_HEXFLAME,
                sprites ->
                        (type, world, x, y, z, vx, vy, vz, random) ->
                                new SpiritParticle(
                                        world,
                                        x,
                                        y,
                                        z,
                                        sprites.get(random),
                                        "big_hexflame_particle",
                                        false,
                                        true));
        for (var sigil : SpiritumParticles.SIGILS.entrySet())
            factories.register(
                    sigil.getValue(),
                    sprites ->
                            (type, world, x, y, z, vx, vy, vz, random) ->
                                    sigilParticle(
                                            world,
                                            x,
                                            y,
                                            z,
                                            sprites.get(random),
                                            sigil.getKey() + "_rite"));
    }

    private static SpiritParticle sigilParticle(
            ClientLevel world, double x, double y, double z, TextureAtlasSprite sprite, String texture) {
        if (sigilWorld != world) {
            sigils.clear();
            sigilWorld = world;
        }
        var key = new SigilKey(BlockPos.containing(x, y - 2, z), texture);
        var existing = sigils.get(key);
        if (existing != null && existing.isAlive()) {
            existing.refresh();
            return null;
        }
        var particle = new SpiritParticle(world, x, y, z, sprite, texture, true, false);
        particle.sigilKey = key;
        sigils.put(key, particle);
        return particle;
    }

    private static final class DominionRune extends SingleQuadParticle {
        private final org.joml.Quaternionf rotation;
        private final Layer renderType = SpiritParticleShaders.type("dominion_rune", false);

        DominionRune(
                ClientLevel world,
                double x,
                double y,
                double z,
                TextureAtlasSprite sprite,
                double nx,
                double ny,
                double nz) {
            super(world, x, y, z, sprite);
            org.joml.Vector3f normal = new org.joml.Vector3f((float) nx, (float) ny, (float) nz);
            if (normal.lengthSquared() < .01f) normal.set(0, 0, 1);
            rotation =
                    new org.joml.Quaternionf()
                            .rotationTo(new org.joml.Vector3f(0, 0, 1), normal.normalize());
            lifetime = 20;
            quadSize = .3f;
            hasPhysics = false;
            xd = yd = zd = 0;
            Minecraft.getInstance()
                    .getTextureManager()
                    .getTexture(renderType.textureAtlasLocation());
        }

        @Override
        public FacingCameraMode getFacingCameraMode() {
            return (orientation, camera, delta) -> orientation.set(rotation);
        }

        @Override
        protected Layer getLayer() {
            return renderType;
        }
    }

    private static final class SpiritParticle extends SingleQuadParticle {
        private final boolean sigil;
        private final Layer coreType, bloomType;
        private boolean bloomPass;
        private SigilKey sigilKey;
        private float lastAlpha = 1;

        void refresh() {
            age = 0;
        }

        SpiritParticle(
                ClientLevel world,
                double x,
                double y,
                double z,
                TextureAtlasSprite sprite,
                String texture,
                boolean sigil,
                boolean strong) {
            super(world, x, y, z, sprite);
            this.sigil = sigil;
            coreType = SpiritParticleShaders.type(texture, false);
            bloomType = SpiritParticleShaders.type(texture, true);
            // Upload before drawing: first-use texture uploads cannot run inside a render pass.
            Minecraft.getInstance()
                    .getTextureManager()
                    .getTexture(coreType.textureAtlasLocation());
            quadSize = sigil ? .7f : strong ? .12f : .075f;
            lifetime = sigil ? 20 : 12;
            yd = sigil ? 0 : .012;
            hasPhysics = false;
            alpha = 1;
            roll = sigil ? AnimationAngles.sigil(world.getGameTime()) : 0;
            oRoll = roll;
        }

        @Override
        public void tick() {
            lastAlpha = alpha;
            super.tick();
            if (sigil) {
                if (!(level.getBlockEntity(sigilKey.pedestal())
                                instanceof PedestalBlockEntity pedestal)
                        || pedestal.getActiveRitual().isEmpty()) {
                    remove();
                    return;
                }
                oRoll = roll;
                roll += .008f;
            } else alpha = 1 - (float) age / lifetime;
        }

        @Override
        public void remove() {
            super.remove();
            if (sigilKey != null) sigils.remove(sigilKey, this);
        }

        @Override
        public FacingCameraMode getFacingCameraMode() {
            return FacingCameraMode.LOOKAT_XYZ;
        }

        @Override
        public void extract(QuadParticleRenderState submit, Camera camera, float delta) {
            float originalScale = quadSize;
            float originalAlpha = alpha;
            alpha = Mth.lerp(delta, lastAlpha, alpha);
            // Pad the plane for a Gaussian blur outside the artwork's silhouette.
            bloomPass = true;
            quadSize = originalScale * 2;
            super.extract(submit, camera, delta);
            bloomPass = false;
            quadSize = originalScale;
            super.extract(submit, camera, delta);
            alpha = originalAlpha;
        }

        @Override
        protected Layer getLayer() {
            return bloomPass ? bloomType : coreType;
        }

        @Override
        protected float getU0() {
            return bloomPass ? -.5f : 0;
        }

        @Override
        protected float getU1() {
            return bloomPass ? 1.5f : 1;
        }

        @Override
        protected float getV0() {
            return bloomPass ? -.5f : 0;
        }

        @Override
        protected float getV1() {
            return bloomPass ? 1.5f : 1;
        }

        @Override
        protected int getLightCoords(float tickProgress) {
            return 0xF000F0;
        }
    }

    private SpiritParticles() {}
}
