package net.dark.spiritum.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeRingScreenMixin extends AbstractContainerScreen<AbstractContainerMenu> {
    protected CreativeRingScreenMixin(
            AbstractContainerMenu handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @ModifyArgs(
            method = "showTab",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/inventory/Slot;<init>(Lnet/minecraft/world/Container;IIILnet/minecraft/world/inventory/Slot$Section;)V"))
    private void spiritum$position(Args args) {
        if ((int) args.get(1) == 46) {
            args.set(2, 127);
            args.set(3, 20);
        }
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void spiritum$background(GuiGraphicsExtractor context, CallbackInfo ci) {
        if (menu.slots.size() != 48) return;
        int left = leftPos + 126, top = topPos + 19;
        context.fill(left, top, left + 18, top + 18, 0xFF373737);
        context.fill(left + 1, top + 1, left + 18, top + 18, 0xFFFFFFFF);
        context.fill(left + 1, top + 1, left + 17, top + 17, 0xFF8B8B8B);
        if (!menu.slots.get(46).hasItem())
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
