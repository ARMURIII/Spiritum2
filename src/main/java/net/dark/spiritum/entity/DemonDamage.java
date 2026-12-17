package net.dark.spiritum.entity;

import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

public final class DemonDamage {
    public static final ResourceKey<DamageType> LEECH =
            ResourceKey.create(Registries.DAMAGE_TYPE, SpiritumContent.id("leech"));
    public static final ResourceKey<DamageType> IMP =
            ResourceKey.create(Registries.DAMAGE_TYPE, SpiritumContent.id("imp"));

    public static DamageSource source(
            ServerLevel world, ResourceKey<DamageType> type, OwnedDemonEntity demon) {
        return new DamageSource(
                world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type),
                demon,
                demon.getOwner() == null ? demon : demon.getOwner());
    }

    private DemonDamage() {}
}
