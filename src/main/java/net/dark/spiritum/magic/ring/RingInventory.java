package net.dark.spiritum.magic.ring;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class RingInventory implements Container {
    private final Player player;

    public RingInventory(Player player) {
        this.player = player;
    }

    public int getContainerSize() {
        return 1;
    }

    public boolean isEmpty() {
        return getItem(0).isEmpty();
    }

    public ItemStack getItem(int slot) {
        return ((RingBearer) player).spiritum$getRing();
    }

    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = getItem(slot).split(amount);
        setChanged();
        return result;
    }

    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack result = getItem(slot);
        setItem(slot, ItemStack.EMPTY);
        return result;
    }

    public void setItem(int slot, ItemStack stack) {
        ((RingBearer) player).spiritum$setRing(stack);
        setChanged();
    }

    public void setChanged() {
        player.getInventory().setChanged();
    }

    public boolean stillValid(Player user) {
        return user == player;
    }

    public boolean canPlaceItem(int slot, ItemStack stack) {
        return RingMagic.isRing(stack);
    }

    public int getMaxStackSize() {
        return 1;
    }

    public void clearContent() {
        setItem(0, ItemStack.EMPTY);
    }
}
