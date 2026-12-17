package net.dark.spiritum.client.hud;

import net.dark.spiritum.block.entity.HexingTableBlockEntity;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.BlockHitResult;

public class SelectedSlotCrosshair {

    public static HudElement get(HudElement original) {
        var player = Minecraft.getInstance().player;
        var world = Minecraft.getInstance().level;
        if (player == null)
            return original;
        if (world == null)
            return original;
        if (raycast(player) == null || !(world.getBlockEntity(raycast(player)) instanceof HexingTableBlockEntity))
            return original;
        return SelectedSlotCrosshair::render;
    }

    public static void render(GuiGraphicsExtractor context) {
        var player = Minecraft.getInstance().player;
        var world = Minecraft.getInstance().level;
        var pos = raycast(player);

        if (pos == null)
            return;

        if (!(world.getBlockEntity(pos) instanceof HexingTableBlockEntity hexingTable))
            return;

        context.blitSprite(
            GuiPipeline.TEXTURED,
            Identifier.withDefaultNamespace("container/slot/"+slot(hexingTable.getSelectedSlot())),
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

    private static BlockPos raycast(LocalPlayer player) {
        return player.pick(player.blockInteractionRange(),0,false) instanceof BlockHitResult hit ? hit.getBlockPos() : null;
    }
}
