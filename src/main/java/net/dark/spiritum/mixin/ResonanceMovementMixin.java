package net.dark.spiritum.mixin;

import net.dark.spiritum.magic.resonance.Resonance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class ResonanceMovementMixin {
    @Inject(
            method =
                    "collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;",
            at = @At("RETURN"),
            cancellable = true)
    private void spiritum$resonance(Vec3 movement, CallbackInfoReturnable<Vec3> cir) {
        cir.setReturnValue(Resonance.constrain((Entity) (Object) this, cir.getReturnValue()));
    }
}
