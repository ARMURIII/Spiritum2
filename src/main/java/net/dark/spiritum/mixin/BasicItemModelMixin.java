package net.dark.spiritum.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.dark.spiritum.client.item.TunedBladeFirstPersonAnimation;
import net.dark.spiritum.client.item.TunedBladeInHandAnimation;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.item.model.BasicItemModel;
import net.minecraft.client.render.model.ModelSettings;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.HeldItemContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BasicItemModel.class)
public class BasicItemModelMixin {
    @WrapOperation(method = "update",at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/model/ModelSettings;addSettings(Lnet/minecraft/client/render/item/ItemRenderState$LayerRenderState;Lnet/minecraft/item/ItemDisplayContext;)V"))
    private void spiritum$smoothInterpolation(
        ModelSettings instance,
        ItemRenderState.LayerRenderState state,
        ItemDisplayContext mode,
        Operation<Void> original,
        @Local(argsOnly = true) ItemStack stack,
        @Local(argsOnly = true) HeldItemContext heldItemContext
        ) {
        if (stack.isOf(SpiritumContent.TUNING_BLADE)) {
            if (mode.isFirstPerson()) {
                TunedBladeFirstPersonAnimation.get(mode).addSettings(instance, state, stack);
                return;
            } else if (mode != ItemDisplayContext.GROUND && mode != ItemDisplayContext.GUI && mode != ItemDisplayContext.NONE && heldItemContext != null && heldItemContext.getEntity() != null) {
                TunedBladeInHandAnimation.get(mode, heldItemContext.getEntity().getUuid()).addSettings(instance, state, heldItemContext.getEntity());
                return;
            }
        }
        original.call(instance, state, mode);
    }
}
