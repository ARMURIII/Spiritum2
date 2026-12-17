package net.dark.spiritum.magic.alchemy;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A datapack recipe for the vat; counts can span multiple dropped stacks. */
public record AlchemyRecipe(List<Input> inputs, Either<ItemStack, Fluid> result, Fluid fluid, List<ItemStack> byproducts, int duration)
        implements Recipe<RecipeInput> {
    public record Input(Ingredient ingredient, int count) {
        public static final Codec<Input> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Ingredient.CODEC.fieldOf("ingredient").forGetter(Input::ingredient),
                Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(Input::count)
        ).apply(instance, Input::new));
    }

    public static final MapCodec<AlchemyRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Input.CODEC.listOf(1, 64).fieldOf("ingredients").forGetter(AlchemyRecipe::inputs),
            Codec.either(ItemStack.CODEC,SpiritumRegistries.VAT_LIQUID.byNameCodec()).fieldOf("result").forGetter(AlchemyRecipe::result),
            SpiritumRegistries.VAT_LIQUID.byNameCodec().optionalFieldOf("fluid", Fluids.WATER)
            .forGetter(AlchemyRecipe::fluid),
            ItemStack.CODEC.listOf().optionalFieldOf("byproducts", List.of()).forGetter(AlchemyRecipe::byproducts),
            Codec.INT.optionalFieldOf("duration", 20).forGetter(AlchemyRecipe::duration)
    ).apply(instance, AlchemyRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, AlchemyRecipe> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());
    public static final RecipeType<AlchemyRecipe> TYPE = new RecipeType<>() {
        @Override
        public String toString() { return "spiritum:alchemy"; }
    };

    public static final RecipeSerializer<AlchemyRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    public static void initialize() {
        Registry.register(BuiltInRegistries.RECIPE_TYPE, SpiritumContent.id("alchemy"), TYPE);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, SpiritumContent.id("alchemy"), SERIALIZER);
        RecipeSynchronization.synchronizeRecipeSerializer(SERIALIZER);
    }

    public Map<Ingredient,Integer> ingredients() {
        Map<Ingredient, Integer> ingredients = new LinkedHashMap<>();
        inputs().forEach(input -> ingredients.merge(input.ingredient(), input.count(), Integer::sum));
        return ingredients;
    }


    public boolean matches(List<ItemStack> stacks) {
        List<ItemStack> counts = new ArrayList<>();
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) {
                ItemStack present = counts.stream().filter(s->ItemStack.isSameItemSameComponents(stack.copyWithCount(s.getCount()),s)).findFirst().orElse(ItemStack.EMPTY);
                if (present.isEmpty())
                    counts.add(stack);
                else
                    counts.set(counts.indexOf(present),present.copyWithCount(present.getCount()+stack.getCount()));
            }
        }
        Map<Ingredient, Integer> ingredients = new LinkedHashMap<>();
        inputs().forEach(input -> ingredients.merge(input.ingredient(), input.count(), Integer::sum));
        return ingredients.entrySet().stream()
            .allMatch(e -> {
                ItemStack present = counts.stream().filter(s -> e.getKey().test(s)).findFirst().orElse(ItemStack.EMPTY);
                return present.getCount() >= e.getValue();
            });
    }

    public void consume(List<ItemStack> stacks) {
        if (!matches(stacks)) throw new IllegalStateException("Missing ingredients for alchemy recipe");
        Map<Ingredient, Integer> ingredients = new LinkedHashMap<>();
        inputs().forEach(input -> ingredients.merge(input.ingredient(), input.count(), Integer::sum));
        for (var entry : ingredients.entrySet()) {
            int needed = entry.getValue();
            for (ItemStack stack : stacks)
                if (entry.getKey().test(stack)) {
                    int take = Math.min(needed, stack.getCount());
                    stack.shrink(take);
                    needed -= take;
                    if (needed == 0) break;
                }
        }
        stacks.removeIf(ItemStack::isEmpty);
    }

    @Override
    public boolean matches(RecipeInput input, Level world) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int slot = 0; slot < input.size(); slot++) stacks.add(input.getItem(slot));
        return matches(stacks);
    }

    @Override
    public ItemStack assemble(RecipeInput input) {
        return result.left().orElse(ItemStack.EMPTY).copy();
    }

    @Override
    public RecipeSerializer<AlchemyRecipe> getSerializer() { return SERIALIZER; }
    @Override
    public RecipeType<AlchemyRecipe> getType() { return TYPE; }
    @Override
    public boolean isSpecial() { return true; }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }
    @Override
    public RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.CRAFTING_MISC; }
}
