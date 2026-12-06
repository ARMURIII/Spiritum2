package net.dark.spiritum.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.component.ComponentType;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {
    @WrapOperation(method = "forEachEnchantment(Lnet/minecraft/item/ItemStack;Lnet/minecraft/enchantment/EnchantmentHelper$Consumer;)V",at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;getOrDefault(Lnet/minecraft/component/ComponentType;Ljava/lang/Object;)Ljava/lang/Object;"))
    private static Object spiritum$hexedCursesCount(ItemStack instance, ComponentType<?> componentType, Object o, Operation<Object> original) {
        var builder = new ItemEnchantmentsComponent.Builder((ItemEnchantmentsComponent) original.call(instance,componentType,o));
        var hexed = instance.getOrDefault(SpiritumContent.HEXED_ENCHANTMENTS,ItemEnchantmentsComponent.DEFAULT);
        for (RegistryEntry<Enchantment> entry : hexed.getEnchantments())
            if (hexed.getLevel(entry) > 0)
                builder.set(entry,hexed.getLevel(entry));
        return builder.build();
    }
}
