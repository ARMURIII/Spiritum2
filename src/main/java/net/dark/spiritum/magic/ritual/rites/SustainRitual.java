package net.dark.spiritum.magic.ritual.rites;

import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.dynamic.Range;
import net.minecraft.util.math.BlockPos;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SustainRitual extends Ritual {
    protected final Map<Ingredient, Integer> offerings;
    protected final Map<Integer, Range<Integer>> candles;
    protected final int delay;

    public SustainRitual(Map<Ingredient, Integer> offerings, Map<Integer, Range<Integer>> candles, int delay) {
        this.offerings = offerings;
        this.candles = candles;
        this.delay = delay;
    }
    public SustainRitual(Map<Ingredient, Integer> offerings, Map<Integer, Range<Integer>> candles) {
        this(offerings,candles,1);
    }

    @Override
    public ItemStack result() {
        return ItemStack.EMPTY;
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
        return true;
    }

    protected void sustain(ServerWorld world, BlockPos pos, Set<UUID> bounded) {

    }

    @Override
    public boolean tick(ServerWorld world, BlockPos pos, Set<UUID> bounded, int elapsed) {
        if (this.delay == 1 | elapsed % this.delay == 0)
            sustain(world, pos, bounded);
        return true;
    }
}
