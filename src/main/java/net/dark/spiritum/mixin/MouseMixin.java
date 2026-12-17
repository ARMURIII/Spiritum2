package net.dark.spiritum.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.dark.spiritum.block.entity.HexingTableBlockEntity;
import net.dark.spiritum.network.SelectedHexingSlotPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MouseHandler.class)
public class MouseMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @WrapOperation(method = "onScroll",at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V"))
    private void spiritum$onScroll(Inventory instance, int slot, Operation<Void> original, @Local int i) {
        var player = this.minecraft.player;
        var world = this.minecraft.level;
        if (player != null && world != null && player.isShiftKeyDown()) {
            var pos = spiritum$raycast(player);
            if (pos != null && world.getBlockEntity(pos) instanceof HexingTableBlockEntity hexingTable)
                if (ClientPlayNetworking.canSend(SelectedHexingSlotPayload.ID)) {
                    ClientPlayNetworking.send(new SelectedHexingSlotPayload(pos, ScrollWheelHandler.getNextScrollWheelSelection(i, hexingTable.getSelectedSlot(), 4)));
                    return;
                }
        }
        original.call(instance,slot);
    }

    @Unique
    private BlockPos spiritum$raycast(LocalPlayer player) {
        return player.pick(player.blockInteractionRange(),0,false) instanceof BlockHitResult hit ? hit.getBlockPos() : null;
    }
}
