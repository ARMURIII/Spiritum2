package net.dark.spiritum.mixin;

import net.dark.spiritum.magic.ring.RingBearer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerRingMixin {
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void spiritum$copy(ServerPlayer oldPlayer, boolean alive, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        ((RingBearer) player).spiritum$setRing(((RingBearer) oldPlayer).spiritum$getRing().copy());
    }
}
