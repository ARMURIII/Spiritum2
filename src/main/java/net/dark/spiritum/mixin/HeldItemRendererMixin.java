package net.dark.spiritum.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class HeldItemRendererMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @WrapMethod(method = "applyItemArmTransform")
    private void spiritum$tuningBladeNoEquip(PoseStack matrices, HumanoidArm arm, float equipProgress, Operation<Void> original) {
        if (
            this.minecraft.player != null && this.minecraft.player.getItemHeldByArm(arm).is(SpiritumContent.TUNING_BLADE) &&
            this.minecraft.player.isUsingItem() && this.minecraft.player.getUseItem().is(SpiritumContent.TUNING_BLADE)
        ) {
            original.call(matrices, arm, 0f);
            return;
        }
        original.call(matrices, arm, equipProgress);
    }
}
