package net.dark.spiritum.item;

import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class BalmBottleItem extends Item {
    public BalmBottleItem(Properties settings) {
        super(settings);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack holder, Slot slot, ClickAction click, Player player) {
        var clicked = slot.getItem();
        if (click == ClickAction.PRIMARY && !clicked.getOrDefault(SpiritumContent.HEXED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty()) {
            player.playSound(SoundEvents.BOTTLE_EMPTY, .8f, 2);
            clicked.remove(SpiritumContent.HEXED_ENCHANTMENTS);
            holder.shrink(1);
            player.getInventory().placeItemBackInInventory(Items.GLASS_BOTTLE.getDefaultInstance(), Prediction.PREDICTED);
            slot.setChanged();
            return true;
        }
        return false;
    }
}
