package net.dark.spiritum.client.item;

import net.dark.spiritum.item.TunedBladeItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.ModelSettings;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TunedBladeInHandAnimation {
    private TunedBladeInHandAnimation(ItemDisplayContext mode) {
        this.pointingRot = new Vector3f(handheld_rot);
        this.pointingPos = new Vector3f(handheld_pos);
        this.mode = mode;
    }

    public static final Vector3f handheld_rot = new Vector3f(45, -90, 0);
    public static final Vector3f pointing_rot = new Vector3f(-90, 0, -45);

    public static final Vector3f handheld_pos = new Vector3f(0, 11.75f, 0);
    public static final Vector3f pointing_pos = new Vector3f(-1, -1.25f, -13);

    public static final Map<UUID,Pair<TunedBladeInHandAnimation,TunedBladeInHandAnimation>> e = new HashMap<>();

    public static TunedBladeInHandAnimation get(ItemDisplayContext mode, UUID id) {
        if (!e.containsKey(id))
            e.put(id,new ImmutablePair<>(
                new TunedBladeInHandAnimation(ItemDisplayContext.THIRD_PERSON_LEFT_HAND),
                new TunedBladeInHandAnimation(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
            ));

        if (mode.isLeftHand())
            return e.get(id).getLeft();
        else
            return e.get(id).getRight();
    }

    public final ItemDisplayContext mode;

    public Vector3f pointingRot;

    public Vector3f pointingPos;

    public void addSettings(ModelSettings settings, ItemRenderState.LayerRenderState state, LivingEntity living) {
        state.setUseLight(settings.usesBlockLight());
        state.setParticle(settings.particleIcon());

        var pointing = living.isUsingItem() && living.getActiveItem().getItem() instanceof TunedBladeItem;

        var rotate = living instanceof PlayerEntity player && player.isMainPlayer() && TunedBladeGuidance.lastFrame - TunedBladeGuidance.receivedAt < 250_000_000L;
        var pitch = pointing && rotate ? MathHelper.wrapDegrees(MinecraftClient.getInstance().player.getPitch()-TunedBladeGuidance.targetPitch) : 0;
        var yaw = pointing && rotate ? MathHelper.wrapDegrees(MinecraftClient.getInstance().player.getYaw()-TunedBladeGuidance.targetYaw) : 0;

        pointingRot = lerpRotation(pointingRot,
            new Vector3f(!pointing ?
                handheld_rot:
                pointing_rot).add(MathHelper.clamp(pitch,-30,30),0,MathHelper.clamp(-yaw,-45,45)),
            0.3f
        );
        pointingPos = lerpTranslation(pointingPos,
            new Vector3f(!pointing ?
                handheld_pos :
                pointing_pos).add(
                (mode.isLeftHand()?1:-1)*MathHelper.sin(Math.toRadians(MathHelper.clamp(yaw,-45,45)))*16,
                MathHelper.clamp(pitch,-30,30)/4,
                (-MathHelper.cos(Math.toRadians(MathHelper.clamp(yaw,-45,45)))+1)*16
            ),
            0.3f
        );

        state.setTransform(place(
            settings.transforms().getTransformation(mode),
            new Vector3f(pointingRot).mul(modeFactor(mode)),
            new Vector3f(pointingPos).mul(0.0625F)
        ));
    }

    public static Vector3f modeFactor(ItemDisplayContext mode) {
        return mode.isLeftHand() ? new Vector3f(1,1,1) : new Vector3f(1,-1,-1);
    }

    public static Transformation place(Transformation t, Vector3f rot, Vector3f tr) {
        return new Transformation(rot, tr, t.scale());
    }

    public static Vector3f lerpRotation(Vector3f v1, Vector3f v2, float delta) {
        return new Vector3f(
            lerpAngleDegrees(delta,v1.x,v2.x),
            lerpAngleDegrees(delta,v1.y,v2.y),
            lerpAngleDegrees(delta,v1.z,v2.z)
        );
    }

    public static float lerpAngleDegrees(float delta, float start, float end){
        var b = end;
        if (end - start > 180)
            b -= 360;
        if (end - start < -180)
            b += 360;

        return MathHelper.lerp(delta, start, b);
    }

    public static Vector3f lerpTranslation(Vector3f v1, Vector3f v2, float delta) {
        return new Vector3f(MathHelper.lerp(delta,v1.x,v2.x),MathHelper.lerp(delta,v1.y,v2.y),MathHelper.lerp(delta,v1.z,v2.z));
    }
}
