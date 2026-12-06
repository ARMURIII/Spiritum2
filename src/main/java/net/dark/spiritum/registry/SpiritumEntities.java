package net.dark.spiritum.registry;

import net.dark.spiritum.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

public final class SpiritumEntities {
    public static final EntityType<SingingRodEntity> SINGING_ROD =
            register(
                    "singing_rod",
                    EntityType.Builder.create(SingingRodEntity::new, SpawnGroup.MISC)
                            .dimensions(.25f, 4f)
                            .maxTrackingRange(64)
                            .trackingTickInterval(1));
    public static final EntityType<PoppetEntity> POPPET =
            register(
                    "poppet",
                    EntityType.Builder.create(PoppetEntity::new, SpawnGroup.MISC)
                            .dimensions(.6f, .8f)
                            .maxTrackingRange(10)
                            .trackingTickInterval(1));

    public static final EntityType<SentinelEntity> SENTINEL = register("sentinel",
    EntityType.Builder.create(SentinelEntity::new, SpawnGroup.CREATURE)
            .dimensions(.7f, 2f).maxTrackingRange(10));
    private static <T extends Entity> EntityType<T> register(
            String id, EntityType.Builder<T> builder) {
        var key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, SpiritumContent.id(id));
        return Registry.register(Registries.ENTITY_TYPE, key, builder.build(key));
    }

    public static final EntityType<LeechDemonEntity> LEECH =
            register(
                    "leech_demon",
                    EntityType.Builder.create(LeechDemonEntity::new, SpawnGroup.CREATURE)
                            .dimensions(.45f, .45f)
                            .maxTrackingRange(8));
    public static final EntityType<ImpDemonEntity> IMP =
            register(
                    "imp_demon",
                    EntityType.Builder.create(ImpDemonEntity::new, SpawnGroup.CREATURE)
                            .dimensions(.45f, .65f)
                            .maxTrackingRange(8));
    public static final EntityType<LemureDemonEntity> LEMURE =
            register(
                    "lemure_demon",
                    EntityType.Builder.create(LemureDemonEntity::new, SpawnGroup.CREATURE)
                            .dimensions(.45f, .65f)
                            .maxTrackingRange(8));
    public static final EntityType<SpiritEnergyEntity> SPIRIT_ENERGY =
            register(
                    "spirit_energy",
                    EntityType.Builder.<SpiritEnergyEntity>create(
                                    SpiritEnergyEntity::new, SpawnGroup.MISC)
                            .dimensions(.25f, .25f)
                            .maxTrackingRange(6));

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(SINGING_ROD, SingingRodEntity.attributes());
        FabricDefaultAttributeRegistry.register(SENTINEL, SentinelEntity.attributes());
        FabricDefaultAttributeRegistry.register(LEECH, OwnedDemonEntity.attributes(10, 4));
        FabricDefaultAttributeRegistry.register(IMP, OwnedDemonEntity.attributes(10, 2));
        FabricDefaultAttributeRegistry.register(LEMURE, OwnedDemonEntity.attributes(15, 0));
    }

    private SpiritumEntities() {}
}
