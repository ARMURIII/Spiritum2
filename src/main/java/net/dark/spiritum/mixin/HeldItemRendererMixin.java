package net.dark.spiritum.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Shadow
    @Final
    private MinecraftClient client;

    @WrapMethod(method = "applyEquipOffset")
    private void spiritum$tuningBladeNoEquip(MatrixStack matrices, Arm arm, float equipProgress, Operation<Void> original) {
        if (
            this.client.player != null && this.client.player.getStackInArm(arm).isOf(SpiritumContent.TUNING_BLADE) &&
            this.client.player.isUsingItem() && this.client.player.getActiveItem().isOf(SpiritumContent.TUNING_BLADE)
        ) {
            original.call(matrices, arm, 0f);
            return;
        }
        original.call(matrices, arm, equipProgress);
    }
}
