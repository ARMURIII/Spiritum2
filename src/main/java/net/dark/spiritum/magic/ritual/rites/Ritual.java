package net.dark.spiritum.magic.ritual.rites;

import net.dark.spiritum.registry.SpiritumRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import java.util.*;

public abstract class Ritual {
    protected Ritual() {

    }

    public boolean validate(List<ItemStack> offers, List<Integer> candles) {
        return validateOffering(offers) && validateCandles(candles);
    }

    public boolean validateOffering(List<ItemStack> offers) {
        Map<Item, Integer> counts = new HashMap<>();
        for (ItemStack stack : offers)
            if (!stack.isEmpty()) counts.merge(stack.getItem(), stack.getCount(), Integer::sum);
        return offerings().entrySet().stream()
            .allMatch(e -> counts.entrySet().stream()
                .filter(i->e.getKey().test(i.getKey().getDefaultInstance().copyWithCount(i.getValue())))
                .findFirst().map(Map.Entry::getValue).orElse(0) >= e.getValue());
    }

    public boolean validateCandles(List<Integer> candles) {
        return candles().entrySet().stream().allMatch(e-> (e.getKey()==4 &&
            candles.stream().filter(i-> Objects.equals(i, e.getKey())).toList().size() >= e.getValue().minInclusive()) ||
            e.getValue().isValueInRange(candles.stream().filter(i-> Objects.equals(i, e.getKey())).toList().size())
        );
    }

    public void consumeOffers(List<ItemStack> offers) {
        if (!validateOffering(offers)) throw new IllegalStateException("Missing ingredients when consuming offering");
        for (var entry : offerings().entrySet()) {
            int needed = entry.getValue();
            for (ItemStack stack : offers)
                if (entry.getKey().test(stack)) {
                    int take = Math.min(needed, stack.getCount());
                    var remainder = getRemainder(stack);

                    if (!remainder.isEmpty())
                        offers.add(remainder.copyWithCount(take));

                    stack.shrink(take);
                    needed -= take;
                    if (needed == 0) break;
                }
        }
        offers.removeIf(ItemStack::isEmpty);
    }

    public List<BlockPos> consumeCandles(Map<BlockPos,Integer> candles) {
        if (!validateCandles(new ArrayList<>(candles.values()))) throw new IllegalStateException("Missing ingredients when consuming candles");
        List<BlockPos> order = new ArrayList<>();
        int count = 0, type = -1;
        for (Map.Entry<BlockPos, Integer> e : candles.entrySet().stream().sorted(Comparator.comparingInt(Map.Entry::getValue)).toList()) {
            if (type != e.getValue()) {
                type = e.getValue();
                count = 0;
            }
            if (count > candles().getOrDefault(e.getValue(),new InclusiveRange<>(Integer.MIN_VALUE)).maxInclusive())
                continue;

            order.add(e.getKey());
            count++;
        }
        return order;
    }

    public static ItemStack getRemainder(ItemStack stack) {
        var remainder = stack;
        if (stack.is(Blocks.SPONGE.asItem()))
            remainder = Blocks.WET_SPONGE.asItem().getDefaultInstance();
        return remainder;
    }

    public Identifier id() {
        return SpiritumRegistries.RITUAL.getKey(this);
    }

    public abstract ItemStack result();

    public abstract Map<Ingredient,Integer> offerings();

    public abstract Map<Integer,InclusiveRange<Integer>> candles();

    public abstract boolean persistent();

    public abstract boolean tick(ServerLevel world, BlockPos pos, Set<UUID> bounded, int elapsed);
}
