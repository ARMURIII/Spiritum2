package net.dark.spiritum.item.tag;

import net.dark.spiritum.Spiritum;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class SpiritumItemTags {
    public static final TagKey<Item> VITRIOLS = TagKey.create(Registries.ITEM, Spiritum.id("vitriols")); // this is just to remember its existence

    public static void initialize() {

    }
}
