package net.dark.spiritum.mixin;

import net.dark.spiritum.magic.ring.RingMagic;
import net.dark.spiritum.magic.ritual.fixed.Vigilance;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class RingDamageMixin {
    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void spiritum$vigilance(ServerLevel world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && amount > 0
                && (Object) this instanceof net.minecraft.world.entity.player.Player player
                && source.getEntity() instanceof LivingEntity attacker)
            Vigilance.attacked(player, attacker);
    }
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float spiritum$defense(
            float amount, ServerLevel world, DamageSource source, float original) {
        return RingMagic.adjust((LivingEntity) (Object) this, source, amount);
    }

    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"), cancellable = true)
    private void spiritum$share(
            DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(
                RingMagic.share((LivingEntity) (Object) this, source, cir.getReturnValue()));
    }
}
