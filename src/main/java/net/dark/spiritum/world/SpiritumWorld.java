package net.dark.spiritum.world;

import net.dark.spiritum.registry.SpiritumContent;
import net.fabricmc.fabric.api.biome.v1.*;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public final class SpiritumWorld {
    public static void initialize() {
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                ResourceKey.create(Registries.PLACED_FEATURE, SpiritumContent.id("hexstone_deposit")));
        LootTableEvents.MODIFY.register(
                (key, builder, source, registries) -> {
                    if (!source.isBuiltin()) return;
                    String path = key.identifier().getPath();
                    if (path.equals("chests/ancient_city")) {
                        builder.withPool(
                                LootPool.lootPool()
                                        .setRolls(ContextIntProviders.exactly(1))
                                        .when(LootItemRandomChanceCondition.randomChance(.65f))
                                        .add(
                                                LootItem.lootTableItem(SpiritumContent.ARGENT_NUGGET)
                                                        .apply(
                                                                SetItemCountFunction.setCount(
                                                                    ContextIntProviders
                                                                                .between(2, 6)))));
                        builder.withPool(
                                LootPool.lootPool()
                                        .setRolls(ContextIntProviders.exactly(1))
                                        .when(LootItemRandomChanceCondition.randomChance(.15f))
                                        .add(LootItem.lootTableItem(SpiritumContent.ARGENT_INGOT)));
                    } else if (path.equals("chests/simple_dungeon")
                            || path.startsWith("chests/stronghold_")) {
                        builder.withPool(
                                LootPool.lootPool()
                                        .setRolls(ContextIntProviders.exactly(1))
                                        .when(LootItemRandomChanceCondition.randomChance(.25f))
                                        .add(
                                                LootItem.lootTableItem(SpiritumContent.ARGENT_NUGGET)
                                                        .apply(
                                                                SetItemCountFunction.setCount(
                                                                    ContextIntProviders
                                                                                .between(1, 3)))));
                    }
                });
    }

    private SpiritumWorld() {}
}
