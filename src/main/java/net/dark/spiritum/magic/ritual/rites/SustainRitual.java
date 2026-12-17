package net.dark.spiritum.magic.ritual.rites;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class SustainRitual extends Ritual {
    protected final Map<Ingredient, Integer> offerings;
    protected final Map<Integer, InclusiveRange<Integer>> candles;
    protected final int delay;

    public SustainRitual(Map<Ingredient, Integer> offerings, Map<Integer, InclusiveRange<Integer>> candles, int delay) {
        this.offerings = offerings;
        this.candles = candles;
        this.delay = delay;
    }
    public SustainRitual(Map<Ingredient, Integer> offerings, Map<Integer, InclusiveRange<Integer>> candles) {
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
    public Map<Integer, InclusiveRange<Integer>> candles() {
        return candles;
    }

    @Override
    public boolean persistent() {
        return true;
    }

    protected void sustain(ServerLevel world, BlockPos pos, Set<UUID> bounded) {

    }

    @Override
    public boolean tick(ServerLevel world, BlockPos pos, Set<UUID> bounded, int elapsed) {
        if (this.delay == 1 | elapsed % this.delay == 0)
            sustain(world, pos, bounded);
        return true;
    }
}
