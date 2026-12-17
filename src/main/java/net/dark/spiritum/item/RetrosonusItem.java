package net.dark.spiritum.item;

import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

public class RetrosonusItem extends TunedBladeItem {
    public RetrosonusItem(Properties settings) {
        super(settings);
    }

    @Override
    protected SoundEvent placeSound() {
        return SoundEvents.AMETHYST_BLOCK.placeSound().get().value();
    }

    @Override
    protected SoundEvent removeSound() {
        return SoundEvents.AMETHYST_BLOCK.hitSound().get().value();
    }

    @Override
    protected boolean acceptsGem(ItemStack stack) {
        return stack.is(SpiritumContent.SPIRIT_GEM);
    }
}
