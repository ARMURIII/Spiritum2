package net.dark.spiritum.mixin.accessor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BucketItem.class)
public interface BucketItemAccessor {
    @Invoker("playEmptySound")
    void spiritum$playEmptyingSound(LivingEntity user, LevelAccessor world, BlockPos pos);
}
