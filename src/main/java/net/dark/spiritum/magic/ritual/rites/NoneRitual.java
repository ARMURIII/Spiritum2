package net.dark.spiritum.magic.ritual.rites;

import net.dark.spiritum.magic.ritual.SpiritumRituals;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class NoneRitual extends Ritual {
    protected final Map<Ingredient, Integer> offerings;
    protected final Map<Integer, InclusiveRange<Integer>> candles;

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
    public Map<Integer, InclusiveRange<Integer>> candles() {
        return candles;
    }

    @Override
    public boolean persistent() {
        return false;
    }

    @Override
    public boolean tick(ServerLevel world, BlockPos pos, Set<UUID> bounded, int elapsed) {
        return true;
    }
}
