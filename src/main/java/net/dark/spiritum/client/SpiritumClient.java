package net.dark.spiritum.client;

import net.dark.spiritum.Spiritum;
import net.dark.spiritum.block.HexedCandleBlock;
import net.dark.spiritum.client.block.HexingTableRenderer;
import net.dark.spiritum.client.block.PedestalRenderer;
import net.dark.spiritum.client.block.VatRenderer;
import net.dark.spiritum.client.entity.DemonRenderers;
import net.dark.spiritum.client.hud.SelectedSlotCrosshair;
import net.dark.spiritum.client.hud.SigilCrosshair;
import net.dark.spiritum.client.hud.VatHudTooltip;
import net.dark.spiritum.client.item.TunedBladeGuidance;
import net.dark.spiritum.client.item.TunedBladeInHandAnimation;
import net.dark.spiritum.client.particle.SpiritParticles;
import net.dark.spiritum.event.vanilla.ItemPreTooltipCallback;
import net.dark.spiritum.item.*;
import net.dark.spiritum.magic.alchemy.LiquidPotion;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.dark.spiritum.registry.SpiritumVatLiquids;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRenderHandler;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class SpiritumClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        TunedBladeGuidance.initialize();
        ClientEntityEvents.ENTITY_UNLOAD.register((entity,world)-> {
            if (entity instanceof LivingEntity)
                TunedBladeInHandAnimation.e.remove(entity.getUUID());
        });
        DemonRenderers.initialize();
        SpiritParticles.initialize();
        ClientTooltipComponentCallback.EVENT.register(
                data ->
                        data instanceof GemSocketTooltipData gem
                                ? new GemSocketTooltip(gem)
                                : null);

        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?,?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, SpiritumContent.PEDESTAL_ENTITY, PedestalRenderer::new);
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?,?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, SpiritumContent.VAT_ENTITY, VatRenderer::new);
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?,?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, SpiritumContent.HEXING_ENTITY, HexingTableRenderer::new);

        BlockColorRegistry.register(List.of(state -> {
            switch (state.getValue(HexedCandleBlock.FLAME)) {
                case 2, 4 -> {
                    return 0x70E9EF;
                }
                case 5 -> {
                    return 0xB291FF;
                }
                default -> {
                    return 0xFFFFFF;
                }
            }
        }), SpiritumContent.HEXED_CANDLE);
        ItemPreTooltipCallback.BEFORE.register(
                (stack, context, type, lines) -> {
                    var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                    if (!id.getNamespace().equals("spiritum")) return;
                    if (stack.is(SpiritumContent.VOODOO_POPPET)
                            || stack.is(SpiritumContent.SENTINEL)
                            || stack.getItem() instanceof TunedBladeItem)
                        lines.add(
                            getTooltip(Component.translatable("tooltip.spiritum." + id.getPath())
                                        .withStyle(ChatFormatting.GRAY)));
                    if (stack.is(SpiritumContent.SUMMONERS_RING)) {
                        lines.add(CommonComponents.EMPTY);
                        lines.add(
                            Component.translatable("tooltip.spiritum.equipped")
                                .withStyle(ChatFormatting.GRAY));
                        lines.add(
                            Component.translatable("tooltip.spiritum." + id.getPath()+".1")
                                .withStyle(ChatFormatting.BLUE));
                        lines.add(
                            Component.translatable("tooltip.spiritum." + id.getPath()+".2")
                                .withStyle(ChatFormatting.BLUE));
                        lines.add(
                            Component.translatable("tooltip.spiritum." + id.getPath()+".3")
                                .withStyle(ChatFormatting.RED));
                    }
                    if (stack.is(SpiritumContent.SOULBIND_RING) || stack.is(SpiritumContent.WARDING_RING)) {
                        lines.add(CommonComponents.EMPTY);
                        lines.add(
                            Component.translatable("tooltip.spiritum.equipped")
                                .withStyle(ChatFormatting.GRAY));
                        lines.add(
                            getTooltip(Component.translatable("tooltip.spiritum." + id.getPath())
                                .withStyle(ChatFormatting.DARK_GRAY)));
                    }
                    var gem =
                            stack.is(SpiritumContent.SPIRIT_GEM) ? stack : SpiritBinding.socket(stack);
                    SpiritBinding.player(gem)
                            .ifPresent(
                                    uuid ->
                                            lines.add(
                                                    Component.translatable(
                                                                    "tooltip.spiritum.bound",
                                                                    SpiritBinding.playerName(gem))
                                                            .withStyle(ChatFormatting.AQUA)));
                    if (stack.is(SpiritumContent.BOTTLE_OF_HADES))
                        lines.add(
                                Component.translatable(
                                                "tooltip.spiritum.bottle_contents",
                                                BottleOfHadesItem.count(stack))
                                        .withStyle(ChatFormatting.AQUA));
                    if (stack.is(SpiritumContent.RITUAL_SCROLL) && RitualScrollItem.storedRitual(stack) != null)
                        lines.add(
                                    Component.translatable(RitualScrollItem.storedRitual(stack).toLanguageKey("ritual"))
                                        .withStyle(ChatFormatting.GRAY));
                });

        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
            Spiritum.id("vat_tooltip"), VatHudTooltip::render);
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, SigilCrosshair::get);
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, SelectedSlotCrosshair::get);

        for (Fluid fluid : SpiritumRegistries.VAT_LIQUID) {
            if (fluid instanceof LiquidPotion liquidPotion) {
                FluidRenderingRegistry.register(fluid, FluidStateModelSet.WATER_MODEL);
                FluidVariantRendering.register(fluid, new FluidVariantRenderHandler(){
                    @Override
                    public void appendTooltip(FluidVariant fluidVariant, List<Component> tooltip, TooltipFlag tooltipType) {
                        FluidVariantRenderHandler.super.appendTooltip(fluidVariant, tooltip, tooltipType);
                        PotionContents.addPotionTooltip(liquidPotion.getPotion().getEffects(), tooltip::add,1f,20);
                    }
                });
            }
        }

        FluidRenderingRegistry.register(SpiritumVatLiquids.MILK_LIQUID, new FluidModel.Unbaked(new Material(Spiritum.id("block/milk_still")), FluidStateModelSet.WATER_MODEL.flowingMaterial(), null, null));

        FluidRenderingRegistry.register(SpiritumVatLiquids.BALM_LIQUID, new FluidModel.Unbaked(new Material(Spiritum.id("block/balm_still")), FluidStateModelSet.WATER_MODEL.flowingMaterial(), null, null));
    }

    public Component getTooltip(Component text) {
        return Minecraft.getInstance().hasShiftDown() ? text :
            Component.translatable("tooltip.spiritum.show",Component.translatable("tooltip.spiritum.key").withStyle(ChatFormatting.GRAY)).withStyle(ChatFormatting.DARK_GRAY);
    }
}
