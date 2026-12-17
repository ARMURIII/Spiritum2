package net.dark.spiritum.mixin;

import net.dark.spiritum.item.TunedBladeItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class TunedBladeArmMixin {
    @Final @Shadow public ModelPart head;
    @Final @Shadow public ModelPart rightArm;
    @Final @Shadow public ModelPart leftArm;

    @Inject(
            method =
                    "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
            at = @At("TAIL"))
    private void spiritum$pointBlade(HumanoidRenderState state, CallbackInfo ci) {
        if (!state.isUsingItem) return;
        HumanoidArm arm = state.useItemHand == InteractionHand.MAIN_HAND ? state.mainArm : state.mainArm.getOpposite();
        if (!(state.getUseItemStackForArm(arm).getItem()
                instanceof TunedBladeItem)) return;
        ModelPart heldArm = arm == HumanoidArm.RIGHT ? rightArm : leftArm;
        ModelPart supportingArm = arm == HumanoidArm.RIGHT ? leftArm : rightArm;
        float side = arm == HumanoidArm.RIGHT ? 1 : -1;
        heldArm.xRot = -(float) Math.PI / 2 + head.xRot;
        heldArm.yRot = head.yRot - .3f * side;
        heldArm.zRot = 0;
        supportingArm.xRot = heldArm.xRot;
        supportingArm.yRot = head.yRot + .6f * side;
        supportingArm.zRot = 0;
    }
}
