package net.dark.spiritum.client.hud;

import net.dark.spiritum.Spiritum;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumParticles;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Hand;

public class SigilCrosshair {

    public static HudElement get(HudElement original) {
        if (MinecraftClient.getInstance().player == null)
            return original;
        var player = MinecraftClient.getInstance().player;
        if (!player.isHolding(SpiritumContent.RITUAL_SCROLL))
            return original;
        var rite = (player.getStackInHand(Hand.MAIN_HAND).isEmpty() ? player.getStackInHand(Hand.OFF_HAND) : player.getStackInHand(Hand.MAIN_HAND))
            .get(SpiritumContent.STORED_RITUAL);
        if (rite == null)
            return original;
        return SigilCrosshair::render;
    }


    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        if (MinecraftClient.getInstance().player == null)
            return;

        var player = MinecraftClient.getInstance().player;
        if (!player.isHolding(SpiritumContent.RITUAL_SCROLL))
            return;
        var rite = (player.getStackInHand(Hand.MAIN_HAND).isEmpty() ? player.getStackInHand(Hand.OFF_HAND) : player.getStackInHand(Hand.MAIN_HAND)).get(SpiritumContent.STORED_RITUAL);

        if (rite == null)
            return;

        context.getMatrices().rotateAbout(MinecraftClient.getInstance().inGameHud.getTicks()/40f,
            context.getScaledWindowWidth()/2,
            context.getScaledWindowHeight()/2);

        context.drawGuiTexture(
            RenderPipelines.GUI_TEXTURED,//SpiritParticleShaders.type(rite.getPath()+"_rite", true).pipeline(),
            Spiritum.id("sigil/"+SpiritumParticles.family(rite.getPath())+"_rite"),
            16,
            16,
            0,
            0,
            context.getScaledWindowWidth()/2-8,
            context.getScaledWindowHeight()/2-8,
            16,
            16,
            0xFFFFFFFF
        );
        context.getMatrices().clear();

        float value = player.getItemUseTime()/((float)player.getActiveItem().getMaxUseTime(player));

        if (Math.round(8*value) != 0)
            context.drawGuiTexture(
                RenderPipelines.GUI_TEXTURED,//SpiritParticleShaders.type(rite.getPath()+"_rite", true).pipeline(),
                Spiritum.id("bar/rite_full"),
                16,
                3,
                -Math.round(8*value)+8,
                0,
                context.getScaledWindowWidth()/2-Math.round(8*value),
                context.getScaledWindowHeight()/2+9,
                Math.round(8*value)*2,
                3,
                0xFFFFFFFF
            );
    }
}
