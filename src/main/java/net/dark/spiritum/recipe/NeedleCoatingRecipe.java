package net.dark.spiritum.recipe;

import com.mojang.serialization.MapCodec;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class NeedleCoatingRecipe extends CustomRecipe {
    public static final NeedleCoatingRecipe INSTANCE = new NeedleCoatingRecipe();
    public static final MapCodec<NeedleCoatingRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, NeedleCoatingRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<NeedleCoatingRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public NeedleCoatingRecipe() {
        super();
    }

    public static void initialize() {
        Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER, SpiritumContent.id("needle_coating"), SERIALIZER);
    }

    @Override
    public boolean matches(CraftingInput input, Level world) {
        int needles = 0, potions = 0;
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) continue;
            if (stack.is(SpiritumContent.ARGENT_NEEDLE)
                    && !stack.has(DataComponents.POTION_CONTENTS)) needles++;
            else if ((stack.is(Items.POTION)
                            || stack.is(Items.SPLASH_POTION)
                            || stack.is(Items.LINGERING_POTION))
                    && stack.has(DataComponents.POTION_CONTENTS)) potions++;
            else return false;
        }
        return needles == 1 && potions == 1;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack needle = ItemStack.EMPTY, potion = ItemStack.EMPTY;
        for (ItemStack stack : input.items()) {
            if (stack.is(SpiritumContent.ARGENT_NEEDLE)) needle = stack.copyWithCount(1);
            else if (!stack.isEmpty()) potion = stack;
        }
        if (needle.isEmpty() || !potion.has(DataComponents.POTION_CONTENTS))
            return ItemStack.EMPTY;
        needle.set(
                DataComponents.POTION_CONTENTS, potion.get(DataComponents.POTION_CONTENTS));
        needle.set(DataComponents.MAX_STACK_SIZE, 1);
        needle.set(DataComponents.POTION_DURATION_SCALE, .25f);
        return needle;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remainders = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < input.size(); i++)
            if (input.getItem(i).is(Items.POTION)
                    || input.getItem(i).is(Items.SPLASH_POTION)
                    || input.getItem(i).is(Items.LINGERING_POTION))
                remainders.set(i, new ItemStack(Items.GLASS_BOTTLE));
        return remainders;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return SERIALIZER;
    }
}

