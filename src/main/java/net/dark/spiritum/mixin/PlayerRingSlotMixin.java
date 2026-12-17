package net.dark.spiritum.mixin;

import net.dark.spiritum.magic.ring.RingInventory;
import net.dark.spiritum.magic.ring.RingMagic;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryMenu.class)
public abstract class PlayerRingSlotMixin extends AbstractContainerMenu {
    protected PlayerRingSlotMixin() {
        super(null, 0);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void spiritum$slot(
            Inventory inventory, boolean onServer, Player owner, CallbackInfo ci) {
        addSlot(
                new Slot(new RingInventory(owner), 0, 77, 44, Slot.Section.CONTAINER) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return RingMagic.isRing(stack);
                    }

                    @Override
                    public int getMaxStackSize() {
                        return 1;
                    }
                });
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void spiritum$shift(
            Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        Slot source = slots.get(index);
        if (!source.hasItem()) return;
        ItemStack stack = source.getItem();
        boolean remove = index == 46;
        boolean equip =
                index >= 9 && index <= 45 && RingMagic.isRing(stack) && !slots.get(46).hasItem();
        if (!remove && !equip) return;
        ItemStack original = stack.copy();
        if (!moveItemStackTo(stack, remove ? 9 : 46, remove ? 45 : 47, remove)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        if (stack.isEmpty()) source.setByPlayer(ItemStack.EMPTY);
        else source.setChanged();
        source.onTake(player, stack);
        cir.setReturnValue(original);
    }
}
