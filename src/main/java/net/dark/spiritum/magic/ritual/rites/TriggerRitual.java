package net.dark.spiritum.magic.ritual.rites;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class TriggerRitual extends Ritual {
    protected final Map<Ingredient, Integer> offerings;
    protected final Map<Integer, InclusiveRange<Integer>> candles;
    protected final ItemStack result;

    public TriggerRitual(Map<Ingredient, Integer> offerings, Map<Integer, InclusiveRange<Integer>> candles, ItemStack result) {
        this.offerings = offerings;
        this.candles = candles;
        this.result = result;
    }
    public TriggerRitual(Map<Ingredient, Integer> offerings, Map<Integer, InclusiveRange<Integer>> candles) {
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
    public Map<Integer, InclusiveRange<Integer>> candles() {
        return candles;
    }

    @Override
    public boolean persistent() {
        return false;
    }

    protected void trigger(ServerLevel world, BlockPos pos, Set<UUID> bounded) {

    }

    @Override
    public boolean tick(ServerLevel world, BlockPos pos, Set<UUID> bounded, int elapsed) {
        trigger(world, pos, bounded);
        return true;
    }
}
