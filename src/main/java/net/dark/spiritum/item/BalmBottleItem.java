package net.dark.spiritum.item;

import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ClickType;

public class BalmBottleItem extends Item {
    public BalmBottleItem(Settings settings) {
        super(settings);
    }

    @Override
    public boolean onStackClicked(ItemStack holder, Slot slot, ClickType click, PlayerEntity player) {
        var clicked = slot.getStack();
        if (click == ClickType.LEFT && !clicked.getOrDefault(SpiritumContent.HEXED_ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT).isEmpty()) {
            player.playSound(SoundEvents.ITEM_BOTTLE_EMPTY, .8f, 2);
            clicked.remove(SpiritumContent.HEXED_ENCHANTMENTS);
            holder.decrement(1);
            player.getInventory().offerOrDrop(Items.GLASS_BOTTLE.getDefaultStack());
            slot.markDirty();
            return true;
        }
        return false;
    }
}
