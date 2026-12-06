package net.dark.spiritum.magic.ritual.rites;

import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.dynamic.Range;
import net.minecraft.util.math.BlockPos;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TriggerRitual extends Ritual {
    protected final Map<Ingredient, Integer> offerings;
    protected final Map<Integer, Range<Integer>> candles;
    protected final ItemStack result;

    public TriggerRitual(Map<Ingredient, Integer> offerings, Map<Integer, Range<Integer>> candles, ItemStack result) {
        this.offerings = offerings;
        this.candles = candles;
        this.result = result;
    }
    public TriggerRitual(Map<Ingredient, Integer> offerings, Map<Integer, Range<Integer>> candles) {
        this(offerings,candles,ItemStack.EMPTY);
    }

    @Override
    public ItemStack result() {
        return result;
    }

    @Override
    public Map<Ingredient, Integer> offerings() {
        return offerings;
    }

    @Override
    public Map<Integer, Range<Integer>> candles() {
        return candles;
    }

    @Override
    public boolean persistent() {
        return false;
    }

    protected void trigger(ServerWorld world, BlockPos pos, Set<UUID> bounded) {

    }

    @Override
    public boolean tick(ServerWorld world, BlockPos pos, Set<UUID> bounded, int elapsed) {
        trigger(world, pos, bounded);
        return true;
    }
}
