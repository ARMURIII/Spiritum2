package net.dark.spiritum;

import net.dark.spiritum.advancement.SpiritumCriteria;
import net.dark.spiritum.block.entity.HexingTableBlockEntity;
import net.dark.spiritum.block.entity.OfferingBlockEntity;
import net.dark.spiritum.exaldrenaline.Exaldrenaline;
import net.dark.spiritum.item.tag.SpiritumItemTags;
import net.dark.spiritum.magic.alchemy.AlchemyRecipe;
import net.dark.spiritum.magic.ring.RingMagic;
import net.dark.spiritum.magic.ritual.SpiritumRituals;
import net.dark.spiritum.magic.ritual.fixed.Warding;
import net.dark.spiritum.network.SelectedHexingSlotPayload;
import net.dark.spiritum.network.TunedBladeTargetPayload;
import net.dark.spiritum.registry.*;
import net.dark.spiritum.world.CandleHarvest;
import net.dark.spiritum.world.SpiritumWorld;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.SwingAnimation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Spiritum implements ModInitializer {
    public static final String MOD_ID = "spiritum";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID,path);
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay()
                .register(
                    TunedBladeTargetPayload.ID,
                    TunedBladeTargetPayload.CODEC
                );
        PayloadTypeRegistry.serverboundPlay()
                .register(
                    SelectedHexingSlotPayload.ID,
                    SelectedHexingSlotPayload.CODEC
                );
        ServerPlayNetworking.registerGlobalReceiver(
            SelectedHexingSlotPayload.ID,
            (payload, context) -> {
                if (context.player().level().getBlockEntity(payload.pos()) instanceof HexingTableBlockEntity hexingTable) {
                    hexingTable.select(payload.slot());
                }
            });

        SpiritumRegistryKeys.initialize();
        SpiritumRegistries.initialize();
        SpiritumRituals.NONE.result();
        SpiritumVatLiquids.initialize();
        SpiritumContent.initialize();
        SpiritumItemTags.initialize();
        AlchemyRecipe.initialize();
        SpiritumEntities.initialize();
        SpiritumParticles.initialize();
        SpiritumWorld.initialize();
        SpiritumCriteria.initialize();
        CandleHarvest.initialize();
        Warding.initialize();
        RingMagic.initialize();
        // Sneaking with a held block item normally bypasses block use; support bulk offerings explicitly.
        UseBlockCallback.EVENT.register(
                (player, world, hand, hit) -> {
                    if (player.isSpectator()
                            || !player.isShiftKeyDown()
                            || player.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
                    if (world.getBlockEntity(hit.getBlockPos()) instanceof OfferingBlockEntity)
                        if (world.getBlockState(hit.getBlockPos()).useItemOn(player.getItemInHand(hand),world,player,hand,hit).consumesAction()) {
                            player.swing(hand, SwingAnimation.DEFAULT, false);
                            return InteractionResult.SUCCESS; // SUCCESS still sends C2S packets, unlike FAIL
                        }
                    return InteractionResult.PASS;
                });

//        try {
//            new Exaldrenaline().onInitialize();
//        }catch (Exception ignored) {
//            LOGGER.info("Spiritum couldn't load something... Other features are unaffected.");
//        }
    }
}
