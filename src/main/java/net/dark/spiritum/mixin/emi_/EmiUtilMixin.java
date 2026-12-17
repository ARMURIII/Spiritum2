//package net.dark.spiritum.mixin.emi_;
//
//import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//import dev.emi.emi.EmiUtil;
//import net.dark.spiritum.registry.SpiritumRegistries;
//import net.minecraft.core.Registry;
//import net.minecraft.resources.Identifier;
//import net.minecraft.world.level.material.Fluid;
//import org.jspecify.annotations.Nullable;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;
//
//@Mixin(EmiUtil.class)
//public class EmiUtilMixin {
//    @WrapOperation(method = "subId(Lnet/minecraft/world/level/material/Fluid;)Ljava/lang/String;",at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;getKey(Ljava/lang/Object;)Lnet/minecraft/resources/Identifier;"))
//    private static @Nullable Identifier spiritum$allowVatLiquid(Registry<?> instance, Object t, Operation<Identifier> original) {
//        var id = original.call(instance,t);
//        if (id == null && t instanceof Fluid fluid)
//            return SpiritumRegistries.VAT_LIQUID.getKey(fluid);
//        return id;
//    }
//}
