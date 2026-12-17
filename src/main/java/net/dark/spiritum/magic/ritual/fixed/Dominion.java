package net.dark.spiritum.magic.ritual.fixed;

import net.dark.spiritum.Spiritum;
import net.dark.spiritum.block.entity.PedestalBlockEntity;
import net.dark.spiritum.registry.SpiritumParticles;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Shared client/server lookup so mining progress agrees with server enforcement. */
public final class Dominion {
    private static final Map<Level, Set<BlockPos>> RITES = new WeakHashMap<>();

    public static void add(Level world, BlockPos pos, Set<UUID> ignored) {
        RITES.computeIfAbsent(world, w -> new HashSet<>()).add(pos.immutable());
    }

    public static void remove(Level world, BlockPos pos) {
        var rites = RITES.get(world);
        if (rites != null) rites.remove(pos);
    }

    public static boolean restricted(Level world, BlockPos block, Player player) {
        if (!SpiritumRegistries.RITUAL.containsKey(Spiritum.id("dominion"))) return false;
        boolean covered = false;
        for (BlockPos pos : RITES.getOrDefault(world, Set.of())) {
            if (!world.hasChunkAt(pos) || pos.distSqr(block) > 2500) continue;
            if (world.getBlockEntity(pos) instanceof PedestalBlockEntity rite
                    && rite.isSustained()
                    && rite.getActiveRitual().equals("spiritum:dominion")) {
                if (rite.getBoundPlayers().contains(player.getUUID())) return false;
                covered = true;
            }
        }
        return covered;
    }

    public static boolean storage(Level world, BlockPos pos) {
        return world.getBlockEntity(pos) instanceof Container
                || world.getBlockState(pos).getBlock() instanceof EnderChestBlock;
    }

    public static void feedback(Level world, Player player, BlockPos pos, Direction face) {
        if (!(world instanceof ServerLevel server)) return;
        Vec3 point = Vec3.atCenterOf(pos).add(Vec3.atLowerCornerOf(face.getUnitVec3i()).scale(.501));
        if (player.pick(player.blockInteractionRange(), 1, false)
                        instanceof BlockHitResult hit
                && hit.getBlockPos().equals(pos)) {
            face = hit.getDirection();
            point = hit.getLocation().add(Vec3.atLowerCornerOf(face.getUnitVec3i()).scale(.008));
        }
        Vec3 normal = Vec3.atLowerCornerOf(face.getUnitVec3i());
        server.sendParticles(
                SpiritumParticles.DOMINION_RUNE,
                point.x,
                point.y,
                point.z,
                0,
                normal.x,
                normal.y,
                normal.z,
                1);
    }

    public static void initialize() {
        UseBlockCallback.EVENT.register(
                (player, world, hand, hit) -> {
                    if (player.isSpectator()
                            || !storage(world, hit.getBlockPos())
                            || !restricted(world, hit.getBlockPos(), player))
                        return InteractionResult.PASS;
                    feedback(world, player, hit.getBlockPos(), hit.getDirection());
                    return InteractionResult.FAIL;
                });
        AttackBlockCallback.EVENT.register(
                (player, world, hand, pos, face) -> {
                    if (!player.isSpectator() && restricted(world, pos, player))
                        feedback(world, player, pos, face);
                    return InteractionResult.PASS;
                });
    }

    private Dominion() {}
}
