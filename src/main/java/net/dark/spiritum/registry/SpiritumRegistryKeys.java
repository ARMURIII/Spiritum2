package net.dark.spiritum.registry;

import net.dark.spiritum.Spiritum;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.Fluid;

public final class SpiritumRegistryKeys {
    public static final ResourceKey<Registry<Fluid>> VAT_LIQUID_KEY = ResourceKey.createRegistryKey(Spiritum.id("vat_liquid"));

    public static final ResourceKey<Registry<Ritual>> RITUAL = ResourceKey.createRegistryKey(Spiritum.id("ritual"));

    public static void initialize() {}
}
