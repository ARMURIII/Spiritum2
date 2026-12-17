package net.dark.spiritum.mixin;

import net.dark.spiritum.client.item.TunedBladeGuidance;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class TunedBladeCameraMixin {
    @Inject(method = "update", at = @At("HEAD"))
    private void spiritum$guideBlade(DeltaTracker deltaTracker, CallbackInfo ci) {
        TunedBladeGuidance.update(Minecraft.getInstance());
    }
}
