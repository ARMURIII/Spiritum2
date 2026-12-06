package net.dark.spiritum.client.hud;

import net.dark.spiritum.block.entity.HexingTableBlockEntity;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

public class SelectedSlotCrosshair {

    public static HudElement get(HudElement original) {
        var player = MinecraftClient.getInstance().player;
        var world = MinecraftClient.getInstance().world;
        if (player == null)
            return original;
        if (world == null)
            return original;
        if (raycast(player) == null || !(world.getBlockEntity(raycast(player)) instanceof HexingTableBlockEntity))
            return original;
        return SelectedSlotCrosshair::render;
    }


    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        var player = MinecraftClient.getInstance().player;
        var world = MinecraftClient.getInstance().world;
        var pos = raycast(player);

        if (pos == null)
            return;

        if (!(world.getBlockEntity(pos) instanceof HexingTableBlockEntity hexingTable))
            return;

        context.drawGuiTexture(
            RenderPipelines.GUI_TEXTURED,//SpiritParticleShaders.type(rite.getPath()+"_rite", true).pipeline(),
            Identifier.ofVanilla("container/slot/"+slot(hexingTable.getSelectedSlot())),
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
    }

    private static String slot(int i) {
        return switch (i) {
            case 0 -> "helmet";
            case 1 -> "chestplate";
            case 2 -> "leggings";
            case 3 -> "boots";
            default -> "saddle"; // Saddle hehe we do a little trolling
        };
    }

    private static BlockPos raycast(ClientPlayerEntity player) {
        return player.raycast(player.getBlockInteractionRange(),0,false) instanceof BlockHitResult hit ? hit.getBlockPos() : null;
    }
}
