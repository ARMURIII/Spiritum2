package net.dark.spiritum.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {
    @WrapOperation(method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentVisitor;)V",at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"))
    private static Object spiritum$hexedCursesCount(ItemStack instance, DataComponentType<?> componentType, Object o, Operation<Object> original) {
        var builder = new ItemEnchantments.Mutable((ItemEnchantments) original.call(instance,componentType,o));
        var hexed = instance.getOrDefault(SpiritumContent.HEXED_ENCHANTMENTS,ItemEnchantments.EMPTY);
        for (Holder<Enchantment> entry : hexed.keySet())
            if (hexed.getLevel(entry) > 0)
                builder.set(entry,hexed.getLevel(entry));
        return builder.toImmutable();
    }
}
