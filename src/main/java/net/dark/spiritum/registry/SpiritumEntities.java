package net.dark.spiritum.registry;

import net.dark.spiritum.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class SpiritumEntities {
    public static final EntityType<SingingRodEntity> SINGING_ROD =
            register(
                    "singing_rod",
                    EntityType.Builder.of(SingingRodEntity::new, MobCategory.MISC)
                            .sized(.25f, 4f)
                            .clientTrackingRange(64)
                            .updateInterval(1));
    public static final EntityType<PoppetEntity> POPPET =
            register(
                    "poppet",
                    EntityType.Builder.of(PoppetEntity::new, MobCategory.MISC)
                            .sized(.6f, .8f)
                            .clientTrackingRange(10)
                            .updateInterval(1));

    public static final EntityType<SentinelEntity> SENTINEL = register("sentinel",
    EntityType.Builder.of(SentinelEntity::new, MobCategory.CREATURE)
            .sized(.7f, 2f).clientTrackingRange(10));
    private static <T extends Entity> EntityType<T> register(
            String id, EntityType.Builder<T> builder) {
        var key = ResourceKey.create(Registries.ENTITY_TYPE, SpiritumContent.id(id));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static final EntityType<LeechDemonEntity> LEECH =
            register(
                    "leech_demon",
                    EntityType.Builder.of(LeechDemonEntity::new, MobCategory.CREATURE)
                            .sized(.45f, .45f)
                            .clientTrackingRange(8));
    public static final EntityType<ImpDemonEntity> IMP =
            register(
                    "imp_demon",
                    EntityType.Builder.of(ImpDemonEntity::new, MobCategory.CREATURE)
                            .sized(.45f, .65f)
                            .clientTrackingRange(8));
    public static final EntityType<LemureDemonEntity> LEMURE =
            register(
                    "lemure_demon",
                    EntityType.Builder.of(LemureDemonEntity::new, MobCategory.CREATURE)
                            .sized(.45f, .65f)
                            .clientTrackingRange(8));
    public static final EntityType<SpiritEnergyEntity> SPIRIT_ENERGY =
            register(
                    "spirit_energy",
                    EntityType.Builder.<SpiritEnergyEntity>of(
                                    SpiritEnergyEntity::new, MobCategory.MISC)
                            .sized(.25f, .25f)
                            .clientTrackingRange(6));

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(SINGING_ROD, SingingRodEntity.attributes());
        FabricDefaultAttributeRegistry.register(SENTINEL, SentinelEntity.attributes());
        FabricDefaultAttributeRegistry.register(LEECH, OwnedDemonEntity.attributes(10, 4));
        FabricDefaultAttributeRegistry.register(IMP, OwnedDemonEntity.attributes(10, 2));
        FabricDefaultAttributeRegistry.register(LEMURE, OwnedDemonEntity.attributes(15, 0));
    }

    private SpiritumEntities() {}
}
