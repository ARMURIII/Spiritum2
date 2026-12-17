//package net.dark.spiritum.mixin;
//
//import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//import com.llamalad7.mixinextras.sugar.Local;
//import net.dark.spiritum.client.item.TunedBladeFirstPersonAnimation;
//import net.dark.spiritum.client.item.TunedBladeInHandAnimation;
//import net.dark.spiritum.registry.SpiritumContent;
//import net.minecraft.client.renderer.item.BlockModelWrapper;
//import net.minecraft.client.renderer.item.ItemStackRenderState;
//import net.minecraft.client.renderer.item.ModelRenderProperties;
//import net.minecraft.world.entity.ItemOwner;
//import net.minecraft.world.item.ItemDisplayContext;
//import net.minecraft.world.item.ItemStack;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;
//
//@Mixin(BlockModelWrapper.class)
//public class BasicItemModelMixin {
//    @WrapOperation(method = "update",at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ModelRenderProperties;applyToLayer(Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;Lnet/minecraft/world/item/ItemDisplayContext;)V"))
//    private void spiritum$smoothInterpolation(
//        ModelRenderProperties instance,
//        ItemStackRenderState.LayerRenderState state,
//        ItemDisplayContext mode,
//        Operation<Void> original,
//        @Local(argsOnly = true) ItemStack stack,
//        @Local(argsOnly = true) ItemOwner heldItemContext
//        ) {
//        if (stack.is(SpiritumContent.TUNING_BLADE)) {
//            if (mode.firstPerson()) {
//                TunedBladeFirstPersonAnimation.get(mode).addSettings(instance, state, stack);
//                return;
//            } else if (mode != ItemDisplayContext.GROUND && mode != ItemDisplayContext.GUI && mode != ItemDisplayContext.NONE && heldItemContext != null && heldItemContext.asLivingEntity() != null) {
//                TunedBladeInHandAnimation.get(mode, heldItemContext.asLivingEntity().getUUID()).addSettings(instance, state, heldItemContext.asLivingEntity());
//                return;
//            }
//        }
//        original.call(instance, state, mode);
//    }
//}
