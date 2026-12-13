package net.dark.spiritum.item.tag;

import net.dark.spiritum.Spiritum;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

public class SpiritumItemTags {
    public static final TagKey<Item> VITRIOLS = TagKey.of(RegistryKeys.ITEM, Spiritum.id("vitriols")); // this is just to remember its existence

    public static void initialize() {

    }
}
