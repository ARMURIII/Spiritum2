package net.dark.spiritum.registry;

import com.mojang.serialization.Lifecycle;
import net.dark.spiritum.Spiritum;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.core.DefaultedMappedRegistry;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;

public final class SpiritumRegistries {
    public static final DefaultedRegistry<Fluid> VAT_LIQUID = FabricRegistryBuilder
        .from(new DefaultedMappedRegistry<>(Identifier.parse("empty").toString(), SpiritumRegistryKeys.VAT_LIQUID_KEY, Lifecycle.stable(), true))
        .buildAndRegister();
    public static final DefaultedRegistry<Ritual> RITUAL = FabricRegistryBuilder
        .createDefaulted(SpiritumRegistryKeys.RITUAL, Spiritum.id("none"))
        .buildAndRegister();

    public static void initialize() {
    }
}
