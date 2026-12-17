package net.dark.spiritum.magic.ritual.fixed;

import net.dark.spiritum.block.entity.PedestalBlockEntity;
import net.dark.spiritum.entity.SentinelEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.*;

public final class Vigilance {
    private static final Map<Level, Set<BlockPos>> RITES = new WeakHashMap<>();

    public static void add(Level world, BlockPos pos, Set<UUID> ignored) {
        RITES.computeIfAbsent(world, w -> new HashSet<>()).add(pos.immutable());
    }

    public static void remove(Level world, BlockPos pos) {
        Set<BlockPos> rites = RITES.get(world);
        if (rites != null) rites.remove(pos);
    }

    public static PedestalBlockEntity active(Level world, BlockPos pos) {
        return world.hasChunkAt(pos)
                        && world.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal
                        && pedestal.getActiveRitual().equals("spiritum:vigilance")
                        && pedestal.isSustained()
                ? pedestal
                : null;
    }

    public static boolean permits(
            SentinelEntity sentinel, LivingEntity target, UUID defendedPlayer) {
        Level world = sentinel.level();
        boolean armed = false;
        for (BlockPos pos : RITES.getOrDefault(world, Set.of())) {
            var rite = active(world, pos);
            if (rite != null && sentinel.distanceToSqr(Vec3.atCenterOf(pos)) <= 2500) {
                if (rite.getBoundPlayers().contains(target.getUUID())) return false;
                if (defendedPlayer == null || rite.getBoundPlayers().contains(defendedPlayer))
                    armed = true;
            }
        }
        return armed;
    }

    public static void attacked(Player victim, LivingEntity attacker) {
        if (!(victim.level() instanceof ServerLevel world)
                || attacker == victim
                || !attacker.isAlive()
                || attacker instanceof Player player
                        && (player.isCreative() || player.isSpectator() || !world.isPvpAllowed()))
            return;
        for (BlockPos pos : RITES.getOrDefault(world, Set.of())) {
            var rite = active(world, pos);
            if (rite == null
                    || !rite.getBoundPlayers().contains(victim.getUUID())
                    || rite.getBoundPlayers().contains(attacker.getUUID())) continue;
            for (SentinelEntity sentinel :
                    world.getEntitiesOfClass(
                            SentinelEntity.class,
                            new AABB(pos).inflate(50),
                            s -> s.isAlive() && s.distanceToSqr(Vec3.atCenterOf(pos)) <= 2500))
                sentinel.defend(attacker, victim.getUUID());
        }
    }

    private Vigilance() {}
}
