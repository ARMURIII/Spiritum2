package net.dark.spiritum.mixin;

import net.dark.spiritum.magic.ritual.fixed.Dominion;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Also revokes menus that were opened before the protection started. */
@Mixin(Container.class)
public interface DominionInventoryMixin {
    @Inject(
            method =
                    "stillValidBlockEntity(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/player/Player;F)Z",
            at = @At("HEAD"),
            cancellable = true)
    private static void spiritum$storage(
            BlockEntity block,
            Player player,
            float range,
            CallbackInfoReturnable<Boolean> cir) {
        if (block.getLevel() != null
                && Dominion.restricted(block.getLevel(), block.getBlockPos(), player))
            cir.setReturnValue(false);
    }
}
