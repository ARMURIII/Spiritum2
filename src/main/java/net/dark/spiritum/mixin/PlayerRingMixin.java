package net.dark.spiritum.mixin;

import net.dark.spiritum.magic.ring.RingBearer;
import net.dark.spiritum.magic.ring.RingMagic;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerRingMixin implements RingBearer {
    @Unique private ItemStack spiritum$ring = ItemStack.EMPTY;

    public ItemStack spiritum$getRing() {
        return spiritum$ring == null ? ItemStack.EMPTY : spiritum$ring;
    }

    public void spiritum$setRing(ItemStack stack) {
        spiritum$ring = stack;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void spiritum$save(ValueOutput view, CallbackInfo ci) {
        view.store("SpiritumRing", ItemStack.OPTIONAL_CODEC, spiritum$getRing());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void spiritum$load(ValueInput view, CallbackInfo ci) {
        ItemStack saved =
                view.read("SpiritumRing", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        spiritum$ring = RingMagic.isRing(saved) ? saved.copyWithCount(1) : ItemStack.EMPTY;
    }
}
