package net.dark.spiritum.client.hud;

import net.dark.spiritum.Spiritum;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumParticles;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.world.InteractionHand;

public class SigilCrosshair {

    public static HudElement get(HudElement original) {
        if (Minecraft.getInstance().player == null)
            return original;
        var player = Minecraft.getInstance().player;
        if (!player.isHolding(SpiritumContent.RITUAL_SCROLL))
            return original;
        var rite = (player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty() ? player.getItemInHand(InteractionHand.OFF_HAND) : player.getItemInHand(InteractionHand.MAIN_HAND))
            .get(SpiritumContent.STORED_RITUAL);
        if (rite == null)
            return original;
        return SigilCrosshair::render;
    }


    public static void render(GuiGraphicsExtractor context) {
        if (Minecraft.getInstance().player == null)
            return;

        var player = Minecraft.getInstance().player;
        if (!player.isHolding(SpiritumContent.RITUAL_SCROLL))
            return;
        var rite = (player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty() ? player.getItemInHand(InteractionHand.OFF_HAND) : player.getItemInHand(InteractionHand.MAIN_HAND)).get(SpiritumContent.STORED_RITUAL);

        if (rite == null)
            return;

        context.pose().rotateAbout(Minecraft.getInstance().gui.hud.getGuiTicks()/40f,
            context.guiWidth()/2,
            context.guiHeight()/2);

        context.blitSprite(
            GuiPipeline.TEXTURED,//SpiritParticleShaders.type(rite.getPath()+"_rite", true).pipeline(),
            Spiritum.id("sigil/"+SpiritumParticles.family(rite.getPath())+"_rite"),
            16,
            16,
            0,
            0,
            context.guiWidth()/2-8,
            context.guiHeight()/2-8,
            16,
            16,
            0xFFFFFFFF
        );
        context.pose().clear();

        float value = player.getTicksUsingItem()/((float)player.getUseItem().getUseDuration(player));

        if (Math.round(8*value) != 0)
            context.blitSprite(
                GuiPipeline.TEXTURED,//SpiritParticleShaders.type(rite.getPath()+"_rite", true).pipeline(),
                Spiritum.id("bar/rite_full"),
                16,
                3,
                -Math.round(8*value)+8,
                0,
                context.guiWidth()/2-Math.round(8*value),
                context.guiHeight()/2+9,
                Math.round(8*value)*2,
                3,
                0xFFFFFFFF
            );
    }
}
