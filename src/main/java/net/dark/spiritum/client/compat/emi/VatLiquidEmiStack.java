//package net.dark.spiritum.client.compat.emi;
//
//import dev.emi.emi.api.stack.FluidEmiStack;
//import net.dark.spiritum.magic.alchemy.VatLiquid;
//import net.dark.spiritum.registry.SpiritumRegistries;
//import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
//import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
//import net.minecraft.core.component.DataComponentPatch;
//import net.minecraft.network.chat.Component;
//import net.minecraft.resources.Identifier;
//import net.minecraft.world.level.material.Fluid;
//
//public class VatLiquidEmiStack extends FluidEmiStack {
//
//    public VatLiquidEmiStack(VatLiquid fluid) {
//        super(fluid, DataComponentPatch.EMPTY);
//    }
//
//    public VatLiquidEmiStack(VatLiquid fluid, DataComponentPatch componentChanges) {
//        super(fluid, componentChanges, 0);
//    }
//
//    public VatLiquidEmiStack(VatLiquid fluid, DataComponentPatch componentChanges, long amount) {
//        super(fluid,componentChanges,amount);
//    }
//
//    @Override
//    public Object getKey() {
//        return super.getKey();
//    }
//
//    @Override
//    public Component getName() {
//        return FluidVariantAttributes.getName(FluidVariant.of((Fluid) getKey()));
//    }
//
//    @Override
//    public Identifier getId() {
//        return SpiritumRegistries.VAT_LIQUID.getKey((VatLiquid) this.getKey());
//    }
//}
