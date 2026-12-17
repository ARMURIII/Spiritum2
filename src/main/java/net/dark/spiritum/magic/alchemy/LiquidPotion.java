package net.dark.spiritum.magic.alchemy;

import net.dark.spiritum.registry.SpiritumRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import java.util.Optional;

public class LiquidPotion extends VatLiquid {

    private final Potion potion;

    private final Holder.Reference<Fluid> registryEntry = SpiritumRegistries.VAT_LIQUID.createIntrusiveHolder(this);

    public LiquidPotion(Potion potion) {
        super(ItemStack.EMPTY.getItem(), Fluid.Properties.of());
        this.potion = potion;
    }

    public LiquidPotion() {
        this(Potions.WATER.value());
    }

    @Override
    public Holder.Reference<Fluid> builtInRegistryHolder() {
        return registryEntry;
    }

    @Override
    public ResourceKey<Item> getBucket() {
        return Items.AIR.builtInRegistryHolder().key();
    }

    @Override
    public ItemStack getPotionStack() {
        return PotionContents.createItemStack(Items.POTION, Optional.ofNullable(LiquidPotion.ofFluid(this)).orElse(Potions.WATER));
    }

    public Potion getPotion() {
        return potion;
    }

    public static Fluid ofPotion(Holder<Potion> potion) {
        if (potion == Potions.WATER)
            return Fluids.WATER;
        return SpiritumRegistries.VAT_LIQUID.getValue(BuiltInRegistries.POTION.getKey(potion.value()));
    }

    public static Holder<Potion> ofFluid(Fluid fluid) {
        if (fluid == Fluids.WATER)
            return Potions.WATER;
        return fluid instanceof LiquidPotion potionLiquid ? BuiltInRegistries.POTION.wrapAsHolder(potionLiquid.potion) : null;
    }
}
