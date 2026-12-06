package net.dark.spiritum.magic.ritual.rites;

import net.dark.spiritum.magic.ritual.SpiritumRituals;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.dynamic.Range;
import net.minecraft.util.math.BlockPos;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class NoneRitual extends Ritual {
    protected final Map<Ingredient, Integer> offerings;
    protected final Map<Integer, Range<Integer>> candles;

    public NoneRitual() {
        this.offerings = SpiritumRituals.ingredients();
        this.candles = SpiritumRituals.candles();
    }

    @Override
    public ItemStack result() {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean validateOffering(List<ItemStack> offers) {
        return false;
    }

    @Override
    public Map<Ingredient, Integer> offerings() {
        return offerings;
    }

    @Override
    public boolean validateCandles(List<Integer> candles) {
        return false;
    }

    @Override
    public Map<Integer, Range<Integer>> candles() {
        return candles;
    }

    @Override
    public boolean persistent() {
        return false;
    }

    @Override
    public boolean tick(ServerWorld world, BlockPos pos, Set<UUID> bounded, int elapsed) {
        return true;
    }
}
