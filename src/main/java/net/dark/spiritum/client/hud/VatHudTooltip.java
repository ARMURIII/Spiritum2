package net.dark.spiritum.client.hud;

import net.dark.spiritum.block.entity.VatBlockEntity;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import java.util.ArrayList;
import java.util.Comparator;

public class VatHudTooltip {
    public static void render(GuiGraphicsExtractor context) {
        if (Minecraft.getInstance().player == null)
            return;

        var player = Minecraft.getInstance().player;
        var hitResult = player.pick(player.getAttributeValue(
            Attributes.BLOCK_INTERACTION_RANGE), Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaTicks(), false
        );

        if (!(hitResult.getType() == HitResult.Type.BLOCK && hitResult instanceof BlockHitResult blockHitResult))
            return;
        if (!(Minecraft.getInstance().level != null && Minecraft.getInstance().level.getBlockEntity(blockHitResult.getBlockPos()) instanceof VatBlockEntity vat))
            return;

        if (!vat.getOfferings().isEmpty()) {
            var offerings = new ArrayList<>(vat.getOfferings());
            offerings.sort(Comparator.comparingInt(ItemStack::getCount));
            int height = 4;
            if (vat.getBoilTicks() == -1)
                for (ItemStack stack : offerings) {
                    context.item(stack,context.guiWidth()/2+4,context.guiHeight()/2+height);
                    context.itemDecorations(Minecraft.getInstance().font, stack, context.guiWidth()/2+4,context.guiHeight()/2+height);
                    height += 16;
                }
            if (vat.getBoilTicks() != -1) {
                String duration = vat.getBoilTicks() % 20 == 0 || vat.getBoilTicks() > 100 ?
                    Integer.toString(vat.getBoilTicks()/20) :
                    Float.toString(Math.round(vat.getBoilTicks()/2f)/10F);
                context.text(Minecraft.getInstance().font,
                    Component.literal(duration + "s"), context.guiWidth() / 2 + 6, context.guiHeight() / 2 - 4,
                    -1, true
                );
            }
        }
    }
}
