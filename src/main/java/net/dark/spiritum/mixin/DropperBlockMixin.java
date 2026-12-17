//package net.dark.spiritum.mixin;
//
//import com.llamalad7.mixinextras.sugar.Local;
//import net.dark.spiritum.block.entity.PedestalBlockEntity;
//import net.minecraft.core.BlockPos;
//import net.minecraft.core.Direction;
//import net.minecraft.core.dispenser.BlockSource;
//import net.minecraft.server.level.ServerLevel;
//import net.minecraft.sounds.SoundEvents;
//import net.minecraft.sounds.SoundSource;
//import net.minecraft.world.item.ItemStack;
//import net.minecraft.world.level.block.DropperBlock;
//import net.minecraft.world.level.block.entity.BlockEntity;
//import net.minecraft.world.level.block.entity.DispenserBlockEntity;
//import net.minecraft.world.level.block.state.BlockState;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;
//import org.spongepowered.asm.mixin.injection.Inject;
//import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//
//@Mixin(DropperBlock.class)
//public class DropperBlockMixin {
//
//    @Inject(method = "dispenseFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;getContainerAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/Container;",shift = At.Shift.AFTER), cancellable = true)
//    private void spiritum$dispenseInPedestal(ServerLevel world, BlockState state, BlockPos pos, CallbackInfo ci, @Local Direction direction, @Local ItemStack itemStack, @Local DispenserBlockEntity dispenserBlockEntity, @Local int i, @Local BlockSource pointer) {
//        BlockEntity blockEntity = world.getBlockEntity(pos.relative(direction));
//        if (blockEntity instanceof PedestalBlockEntity pedestal) {
//            var stack = itemStack.copy();
//            pedestal.insert(stack);
//            dispenserBlockEntity.setItem(i,stack);
//            world.playSound(null, (double)pos.getX() + (double)0.5F, (double)pos.getY() + (double)0.5F, (double)pos.getZ() + (double)0.5F,
//                SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
//            ci.cancel();
//        }
//    }
//}
// fix later
