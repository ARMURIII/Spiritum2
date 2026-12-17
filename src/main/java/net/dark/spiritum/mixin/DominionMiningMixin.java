package net.dark.spiritum.mixin;

import net.dark.spiritum.magic.ritual.fixed.Dominion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public abstract class DominionMiningMixin {
    @Inject(method = "getDestroyProgress", at = @At("RETURN"), cancellable = true)
    private void spiritum$obsidian(
            BlockState state,
            Player player,
            BlockGetter view,
            BlockPos pos,
            CallbackInfoReturnable<Float> cir) {
        if (cir.getReturnValue() <= 0
                || !(view instanceof Level world)
                || !Dominion.restricted(world, pos, player)) return;
        BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        cir.setReturnValue(
                player.getDestroySpeed(obsidian)
                        / 50f
                        / (player.hasCorrectToolForDrops(obsidian) ? 30f : 100f));
    }
}
