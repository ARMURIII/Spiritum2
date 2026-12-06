package net.dark.spiritum.mixin;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import net.dark.spiritum.magic.alchemy.VatLiquid;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.registry.DefaultedRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FluidVariantRendering.class)
public class FluidVariantRenderingMixin {
    @ModifyReceiver(method = "getTooltip(Lnet/fabricmc/fabric/api/transfer/v1/fluid/FluidVariant;Lnet/minecraft/item/tooltip/TooltipType;)Ljava/util/List;",at = @At(value = "INVOKE", target = "Lnet/minecraft/registry/DefaultedRegistry;getId(Ljava/lang/Object;)Lnet/minecraft/util/Identifier;"))
    private static <T> DefaultedRegistry<T> spiritum$useVatLiquidID(DefaultedRegistry<T> instance, T t, FluidVariant fluidVariant) {
        if (fluidVariant.getFluid() instanceof VatLiquid)
            return (DefaultedRegistry<T>) SpiritumRegistries.VAT_LIQUID;
        return instance;
    }
}
