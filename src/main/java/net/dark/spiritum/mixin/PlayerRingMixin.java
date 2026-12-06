package net.dark.spiritum.mixin;

import net.dark.spiritum.magic.ring.RingBearer;
import net.dark.spiritum.magic.ring.RingMagic;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerRingMixin implements RingBearer {
    @Unique private ItemStack spiritum$ring = ItemStack.EMPTY;

    public ItemStack spiritum$getRing() {
        return spiritum$ring == null ? ItemStack.EMPTY : spiritum$ring;
    }

    public void spiritum$setRing(ItemStack stack) {
        spiritum$ring = stack;
    }

    @Inject(method = "writeCustomData", at = @At("TAIL"))
    private void spiritum$save(WriteView view, CallbackInfo ci) {
        view.put("SpiritumRing", ItemStack.OPTIONAL_CODEC, spiritum$getRing());
    }

    @Inject(method = "readCustomData", at = @At("TAIL"))
    private void spiritum$load(ReadView view, CallbackInfo ci) {
        ItemStack saved =
                view.read("SpiritumRing", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        spiritum$ring = RingMagic.isRing(saved) ? saved.copyWithCount(1) : ItemStack.EMPTY;
    }
}
