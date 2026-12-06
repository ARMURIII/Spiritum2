package net.dark.spiritum.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.dark.spiritum.block.entity.HexingTableBlockEntity;
import net.dark.spiritum.network.SelectedHexingSlotPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.Scroller;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mouse.class)
public class MouseMixin {
    @Shadow
    @Final
    private MinecraftClient client;

    @WrapOperation(method = "onMouseScroll",at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerInventory;setSelectedSlot(I)V"))
    private void spiritum$onScroll(PlayerInventory instance, int slot, Operation<Void> original, @Local int i) {
        var player = this.client.player;
        var world = this.client.world;
        if (player != null && world != null && player.isSneaking()) {
            var pos = spiritum$raycast(player);
            if (pos != null && world.getBlockEntity(pos) instanceof HexingTableBlockEntity hexingTable)
                if (ClientPlayNetworking.canSend(SelectedHexingSlotPayload.ID)) {
                    ClientPlayNetworking.send(new SelectedHexingSlotPayload(pos, Scroller.scrollCycling(i, hexingTable.getSelectedSlot(), 4)));
                    return;
                }
        }
        original.call(instance,slot);
    }

    @Unique
    private BlockPos spiritum$raycast(ClientPlayerEntity player) {
        return player.raycast(player.getBlockInteractionRange(),0,false) instanceof BlockHitResult hit ? hit.getBlockPos() : null;
    }
}
