package net.dark.spiritum.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.UUID;
import net.minecraft.world.entity.item.ItemEntity;

@Mixin(ItemEntity.class)
public interface ItemPickupOwnerAccessor {
    @Accessor("target")
    UUID spiritum$getPickupOwner();
}
