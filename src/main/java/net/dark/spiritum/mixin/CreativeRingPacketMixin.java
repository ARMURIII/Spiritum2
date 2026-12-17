package net.dark.spiritum.mixin;

import net.dark.spiritum.magic.ring.RingMagic;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class CreativeRingPacketMixin {
    @Shadow public ServerPlayer player;

    @Inject(method = "handleSetCreativeModeSlot", at = @At("HEAD"), cancellable = true)
    private void spiritum$ring(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
        if (packet.slotNum() != 46) return;
        PacketUtils.ensureRunningOnSameThread(
                packet, (ServerGamePacketListenerImpl) (Object) this, player.level());
        var stack = packet.itemStack();
        if (player.hasInfiniteMaterials()
                && (stack.isEmpty() || RingMagic.isRing(stack) && stack.getCount() == 1)) {
            player.inventoryMenu.getSlot(46).setByPlayer(stack);
            player.inventoryMenu.setRemoteSlot(46, stack);
            player.inventoryMenu.broadcastChanges();
        }
        ci.cancel();
    }
}
