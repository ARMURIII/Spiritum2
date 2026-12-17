package net.dark.spiritum.magic.ritual;

import net.dark.spiritum.advancement.SpiritumCriteria;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.Set;
import java.util.UUID;

public class RitualUtils {
    public static boolean triggerWithCriterion(Ritual rite, ServerLevel server, BlockPos pos, Set<UUID> boundPlayers, int elapsed) {
        return triggerWithCriterion(rite,server,pos,boundPlayers,elapsed,null);
    }

    public static boolean triggerWithCriterion(Ritual rite, ServerLevel server, BlockPos pos, Set<UUID> boundPlayers, int elapsed, ServerPlayer user) {
        if (trigger(rite, server, pos, boundPlayers, elapsed)) {
            if (user != null)
                SpiritumCriteria.RITUAL.trigger(user, rite, true);
            else
                for (ServerPlayer player : server.getPlayers(p -> p.distanceToSqr(Vec3.atLowerCornerOf(pos.above())) <= 400)) {
                    if (boundPlayers.isEmpty() || boundPlayers.stream().anyMatch(id -> id == player.getUUID()))
                        SpiritumCriteria.RITUAL.trigger(player, rite, false);
                }
            return true;
        }
        return false;
    }

    public static boolean trigger(Ritual rite, ServerLevel server, BlockPos pos, Set<UUID> boundPlayers, int elapsed) {
        return rite.tick(server, pos, boundPlayers, elapsed);
    }
}
