package net.dark.spiritum.magic.ritual;

import net.dark.spiritum.advancement.SpiritumCriteria;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.Set;
import java.util.UUID;

public class RitualUtils {
    public static boolean triggerWithCriterion(Ritual rite, ServerWorld server, BlockPos pos, Set<UUID> boundPlayers, int elapsed) {
        return triggerWithCriterion(rite,server,pos,boundPlayers,elapsed,null);
    }

    public static boolean triggerWithCriterion(Ritual rite, ServerWorld server, BlockPos pos, Set<UUID> boundPlayers, int elapsed, ServerPlayerEntity user) {
        if (trigger(rite, server, pos, boundPlayers, elapsed)) {
            if (user != null)
                SpiritumCriteria.RITUAL.trigger(user, rite, true);
            else
                for (ServerPlayerEntity player : server.getPlayers(p -> p.squaredDistanceTo(pos.toCenterPos()) <= 400)) {
                    if (boundPlayers.isEmpty() || boundPlayers.stream().anyMatch(id -> id == player.getUuid()))
                        SpiritumCriteria.RITUAL.trigger(player, rite, false);
                }
            return true;
        }
        return false;
    }

    public static boolean trigger(Ritual rite, ServerWorld server, BlockPos pos, Set<UUID> boundPlayers, int elapsed) {
        return rite.tick(server, pos, boundPlayers, elapsed);
    }
}
