package net.dark.spiritum.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.dark.spiritum.magic.alchemy.LiquidPotion;
import net.dark.spiritum.magic.alchemy.VatLiquid;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FluidVariantAttributes.class)
public class FluidVariantAttributesMixin {
    @WrapMethod(method = "getName")
    private static Component spiritum$correctName(FluidVariant variant, Operation<Component> original) {
        if (variant.getFluid() instanceof LiquidPotion liquidPotion)
            return Component.translatable("item.minecraft.potion.effect."+liquidPotion.getPotion().name());
        if (variant.getFluid() instanceof VatLiquid)
            return Component.translatable(SpiritumRegistries.VAT_LIQUID.getKey(variant.getFluid()).toLanguageKey("vat_liquid"));
        return original.call(variant);
    }
}
