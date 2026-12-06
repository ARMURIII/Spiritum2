package net.dark.spiritum.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.dark.spiritum.block.entity.PedestalBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.DropperBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DropperBlock.class)
public class DropperBlockMixin {

    @Inject(method = "dispense", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/entity/HopperBlockEntity;getInventoryAt(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/inventory/Inventory;",shift = At.Shift.AFTER), cancellable = true)
    private void spiritum$dispenseInPedestal(ServerWorld world, BlockState state, BlockPos pos, CallbackInfo ci, @Local Direction direction, @Local ItemStack itemStack, @Local DispenserBlockEntity dispenserBlockEntity, @Local int i, @Local BlockPointer pointer) {
        BlockEntity blockEntity = world.getBlockEntity(pos.offset(direction));
        if (blockEntity instanceof PedestalBlockEntity pedestal) {
            var stack = itemStack.copy();
            pedestal.insert(stack);
            dispenserBlockEntity.setStack(i,stack);
            world.playSound(null, (double)pos.getX() + (double)0.5F, (double)pos.getY() + (double)0.5F, (double)pos.getZ() + (double)0.5F,
                SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM, SoundCategory.BLOCKS, 1.0F, 1.0F);
            ci.cancel();
        }
    }
}
