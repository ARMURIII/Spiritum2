package net.dark.spiritum.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.dark.spiritum.block.entity.CandleBlockEntity;
import net.dark.spiritum.block.entity.PedestalBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DispenserBlock.class)
public class DispenserBlockMixin {
    @WrapOperation(method = "dispenseFrom",at = @At(value = "INVOKE", target = "Lnet/minecraft/core/dispenser/DispenseBehavior;dispense(Ljava/lang/Iterable;Lnet/minecraft/core/dispenser/BlockSource;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack spiritum$igniteCandles(Iterable<DispenseBehavior> instance, BlockSource pointer, ItemStack stack, Operation<ItemStack> original) {
        Direction direction = pointer.state().getValue(DispenserBlock.FACING);
        BlockPos blockPos = pointer.pos().relative(direction);
        if (pointer.level().getBlockEntity(blockPos) instanceof CandleBlockEntity candle) {
            var copy = stack.copy();
            if (candle.light(copy).consumesAction())
                return copy;
        }
        return original.call(instance,pointer,stack);
    }
}
