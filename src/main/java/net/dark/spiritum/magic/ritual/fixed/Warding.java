package net.dark.spiritum.magic.ritual.fixed;

import net.dark.spiritum.block.entity.PedestalBlockEntity;
import net.dark.spiritum.mixin.MobGoalsAccessor;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** A real priority-zero flee goal prevents ordinary attack/wander AI from overriding wards. */
public final class Warding {
    private static final Map<Level, Set<BlockPos>> WARDS = new WeakHashMap<>();

    public static void add(Level world, BlockPos pos, Set<UUID> ignored) {
        WARDS.computeIfAbsent(world, w -> new HashSet<>()).add(pos.immutable());
    }

    public static void remove(Level world, BlockPos pos) {
        Set<BlockPos> wards = WARDS.get(world);
        if (wards != null) wards.remove(pos);
    }

    private static Vec3 center(Level world, BlockPos pos) {
        if (world.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal
                && pedestal.getBoundPlayer() != null) {
            var player = world.getServer().getPlayerList().getPlayer(pedestal.getBoundPlayer());
            if (player != null && player.level() == world) return player.position();
        }
        return Vec3.atCenterOf(pos);
    }

    public static void initialize() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> WARDS.clear());
        ServerEntityEvents.ENTITY_LOAD.register(
                (entity, world) -> {
                    if (entity instanceof Mob mob
                            && entity.getType().getCategory() == MobCategory.MONSTER)
                        ((MobGoalsAccessor) mob).spiritum$getGoals().addGoal(0, new FleeGoal(mob));
                });
    }

    private static class FleeGoal extends Goal {
        private final Mob mob;
        private BlockPos ward;
        private int ticks;

        FleeGoal(Mob mob) {
            this.mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            Set<BlockPos> wards = WARDS.get(mob.level());
            if (wards == null) return false;
            ward =
                    wards.stream()
                            .filter(
                                    p ->
                                            mob.level().hasChunkAt(p)
                                                    && mob.level().getBlockEntity(p)
                                                            instanceof PedestalBlockEntity pedestal
                                                    && pedestal.getActiveRitual().equals("spiritum:warding")
                                                    && mob.distanceToSqr(
                                                                    center(mob.level(), p))
                                                            <= 2500)
                            .min(
                                    Comparator.comparingDouble(
                                            p ->
                                                    mob.distanceToSqr(
                                                            center(mob.level(), p))))
                            .orElse(null);
            return ward != null;
        }

        @Override
        public boolean canContinueToUse() {
            return ward != null
                    && WARDS.getOrDefault(mob.level(), Set.of()).contains(ward)
                    && mob.level().hasChunkAt(ward)
                    && mob.distanceToSqr(center(mob.level(), ward)) <= 2500;
        }

        @Override
        public void start() {
            ticks = 0;
            flee();
        }

        @Override
        public void tick() {
            mob.setTarget(null);
            if (++ticks % 10 == 0) flee();
        }

        @Override
        public void stop() {
            mob.getNavigation().stop();
            ward = null;
        }

        private void flee() {
            mob.setTarget(null);
            Vec3 center = center(mob.level(), ward),
                    away = mob.position().subtract(center);
            if (away.horizontalDistanceSqr() < .01) away = new Vec3(1, 0, 0);
            away = new Vec3(away.x, 0, away.z).normalize();
            if (!mob.getNavigation()
                    .moveTo(center.x + away.x * 54, mob.getY(), center.z + away.z * 54, 1.5))
                mob.getNavigation()
                        .moveTo(
                                mob.getX() + away.x * 12,
                                mob.getY(),
                                mob.getZ() + away.z * 12,
                                1.5);
        }
    }

    private Warding() {}
}
