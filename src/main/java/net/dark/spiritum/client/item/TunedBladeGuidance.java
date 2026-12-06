package net.dark.spiritum.client.item;

import net.dark.spiritum.item.TunedBladeItem;
import net.dark.spiritum.magic.resonance.Resonance;
import net.dark.spiritum.network.TunedBladeTargetPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public final class TunedBladeGuidance {
    public static float targetYaw, targetPitch;
    public static long receivedAt, lastFrame;

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(
                TunedBladeTargetPayload.ID,
                (payload, context) -> {
                    targetYaw = payload.yaw();
                    targetPitch = payload.pitch();
                    receivedAt = System.nanoTime();
                });
    }

    public static void update(MinecraftClient client) {
        long now = System.nanoTime();
        float seconds = lastFrame == 0 ? 0 : Math.min(.05f, (now - lastFrame) / 1_000_000_000f);
        lastFrame = now;
        var player = client.player;
        if (client.isPaused()
                || player == null
                || !player.isUsingItem()
                || !(player.getActiveItem().getItem()
                        instanceof TunedBladeItem)
                || Resonance.enabled(player.getActiveItem())
                || now - receivedAt > 250_000_000L) return;
        // Rotate the local camera each frame; ordinary movement packets report the resulting look.
        player.setYaw(MathHelper.stepUnwrappedAngleTowards(player.getYaw(), targetYaw,
            seconds*MathHelper.sqrt(MathHelper.angleBetween(player.getYaw(), targetYaw)/75)*50
        ));
        player.setPitch(MathHelper.stepTowards(player.getPitch(), targetPitch,
            seconds*MathHelper.sqrt(MathHelper.angleBetween(player.getPitch(), targetPitch)/75)*50
        ));
        player.setHeadYaw(player.getYaw());
    }

    private TunedBladeGuidance() {}
}
