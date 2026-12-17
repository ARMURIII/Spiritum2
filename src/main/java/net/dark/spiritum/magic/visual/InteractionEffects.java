package net.dark.spiritum.magic.visual;

import net.dark.spiritum.registry.SpiritumParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class InteractionEffects {
    public static void magic(Level world, Vec3 center, boolean strong) {
        if (world instanceof ServerLevel server)
            server.sendParticles(
                    strong ? SpiritumParticles.BIG_HEXFLAME : SpiritumParticles.HEXFLAME,
                    center.x,
                    center.y,
                    center.z,
                    strong ? 24 : 12,
                    .18,
                    .15,
                    .18,
                    .015);
    }

    public static void atHand(Entity entity, boolean strong) {
        magic(
                entity.level(),
                entity.position()
                        .add(0, entity.getBbHeight() * .65, 0)
                        .add(entity.getLookAngle().scale(.45)),
                strong
        );
    }

    public static void offering(Level world, BlockPos pos) {
        magic(world, Vec3.atCenterOf(pos).add(0, .7, 0), false);
    }

    public static void offering(Level world, Vec3 pos) {
        magic(world, pos.add(0, .7, 0), false);
    }

    public static void snuff(Level world, BlockPos pos) {
        if (world instanceof ServerLevel server)
            server.sendParticles(
                    ParticleTypes.SMOKE,
                    pos.getX() + .5,
                    pos.getY() + 1.05,
                    pos.getZ() + .5,
                    8,
                    .07,
                    .08,
                    .07,
                    .015);
    }

    public static void splash(Level world, BlockPos pos) {
        if (world instanceof ServerLevel server)
            server.sendParticles(
                    ParticleTypes.SPLASH,
                    pos.getX() + .5,
                    pos.getY() + .85,
                    pos.getZ() + .5,
                    16,
                    .2,
                    .05,
                    .2,
                    .08);
    }

    private InteractionEffects() {}
}
