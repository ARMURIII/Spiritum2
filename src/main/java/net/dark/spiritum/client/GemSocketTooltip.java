package net.dark.spiritum.client;

import net.dark.spiritum.item.GemSocketTooltipData;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.item.ItemStack;
import org.apache.commons.lang3.tuple.Pair;

public record GemSocketTooltip(GemSocketTooltipData data) implements TooltipComponent {
    @Override public int getHeight(TextRenderer font) { return 22; }
    @Override public int getWidth(TextRenderer font) { return 22; }
    @Override
    public void drawItems(TextRenderer font, int x, int y, int width, int height, DrawContext context) {
        var palette = holderColor(data.holder());
        context.fill(x, y, x + 20, y + 20,palette.getLeft());
        context.fill(x + 1, y + 1, x + 19, y + 19,palette.getRight());
        if (!data.gem().isEmpty()) {
            context.drawItem(data.gem(), x + 2, y + 2);
            context.drawStackOverlay(font, data.gem(), x + 2, y + 2);
        }
    }

    public static Pair<Integer,Integer> holderColor(ItemStack stack) {
        if (stack.isOf(SpiritumContent.RETROSONUS))
            return Pair.of( 0xFFAE4855,0xFF5B1040);
        if (stack.isOf(SpiritumContent.TUNING_BLADE))
            return Pair.of( 0xFF833C4B,0xFF31161B);
        if (stack.isOf(SpiritumContent.HEXBLADE))
            return Pair.of( 0xFF8AA298,0xFF353A43);

        return Pair.of( 0xFF6C5882,0xFF20152B);
    }
}
