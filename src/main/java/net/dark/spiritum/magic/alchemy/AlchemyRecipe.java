package net.dark.spiritum.magic.alchemy;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.*;
import net.minecraft.recipe.book.RecipeBookCategories;
import net.minecraft.recipe.book.RecipeBookCategory;
import net.minecraft.recipe.input.RecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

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
            Codec.either(ItemStack.VALIDATED_CODEC,SpiritumRegistries.VAT_LIQUID.getCodec()).fieldOf("result").forGetter(AlchemyRecipe::result),
            SpiritumRegistries.VAT_LIQUID.getCodec().optionalFieldOf("fluid", Fluids.WATER)
            .forGetter(AlchemyRecipe::fluid),
            ItemStack.VALIDATED_CODEC.listOf().optionalFieldOf("byproducts", List.of()).forGetter(AlchemyRecipe::byproducts),
            Codec.INT.optionalFieldOf("duration", 20).forGetter(AlchemyRecipe::duration)
    ).apply(instance, AlchemyRecipe::new));
    public static final RecipeType<AlchemyRecipe> TYPE = new RecipeType<>() {
        @Override
        public String toString() { return "spiritum:alchemy"; }
    };
    public static final RecipeSerializer<AlchemyRecipe> SERIALIZER = new RecipeSerializer<>() {
        @Override
        public MapCodec<AlchemyRecipe> codec() {
            return CODEC;
        }
        @Override
        public PacketCodec<RegistryByteBuf, AlchemyRecipe> packetCodec() {
            return PacketCodecs.registryCodec(CODEC.codec());
        }
    };

    public static void initialize() {
        Registry.register(Registries.RECIPE_TYPE, SpiritumContent.id("alchemy"), TYPE);
        Registry.register(Registries.RECIPE_SERIALIZER, SpiritumContent.id("alchemy"), SERIALIZER);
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
                ItemStack present = counts.stream().filter(s->ItemStack.areItemsAndComponentsEqual(stack.copyWithCount(s.getCount()),s)).findFirst().orElse(ItemStack.EMPTY);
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
                    stack.decrement(take);
                    needed -= take;
                    if (needed == 0) break;
                }
        }
        stacks.removeIf(ItemStack::isEmpty);
    }

    @Override
    public boolean matches(RecipeInput input, World world) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int slot = 0; slot < input.size(); slot++) stacks.add(input.getStackInSlot(slot));
        return matches(stacks);
    }

    @Override
    public ItemStack craft(RecipeInput input, RegistryWrapper.WrapperLookup registries) {
        return result.left().orElse(ItemStack.EMPTY).copy();
    }

    @Override
    public RecipeSerializer<AlchemyRecipe> getSerializer() { return SERIALIZER; }
    @Override
    public RecipeType<AlchemyRecipe> getType() { return TYPE; }
    @Override
    public boolean isIgnoredInRecipeBook() { return true; }
    @Override
    public IngredientPlacement getIngredientPlacement() { return IngredientPlacement.NONE; }
    @Override
    public RecipeBookCategory getRecipeBookCategory() { return RecipeBookCategories.CRAFTING_MISC; }
}
