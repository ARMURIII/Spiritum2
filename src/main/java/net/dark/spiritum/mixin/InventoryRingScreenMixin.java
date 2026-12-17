package net.dark.spiritum.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryRingScreenMixin extends AbstractContainerScreen<InventoryMenu> {
    protected InventoryRingScreenMixin(
            InventoryMenu handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void spiritum$background(GuiGraphicsExtractor context, CallbackInfo ci) {
        int left = leftPos + 76, top = topPos + 43;
        context.fill(left, top, left + 18, top + 18, 0xFF373737);
        context.fill(left + 1, top + 1, left + 18, top + 18, 0xFFFFFFFF);
        context.fill(left + 1, top + 1, left + 17, top + 17, 0xFF8B8B8B);
        if (!menu.slots.get(46).hasItem()) {
            context.blit(
                    GuiPipeline.of(GuiRenderPipelineVariant.TEXTURED),
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("spiritum", "textures/item/ring_icon.png"),
                    left + 1,
                    top + 1,
                    0,
                    0,
                    16,
                    16,
                    16,
                    16);
        }
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void spiritum$tooltip(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!menu.slots.get(46).hasItem()
                && graphics.mouseX() >= leftPos + 77
                && graphics.mouseX() < leftPos + 93
                && graphics.mouseY() >= topPos + 44
                && graphics.mouseY() < topPos + 60)
            graphics.setTooltipForNextFrame(
                    font, Component.translatable("container.spiritum.ring"), graphics.mouseX(), graphics.mouseY());
    }
}
