package net.dark.spiritum.item;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public record GemSocketTooltipData(ItemStack holder,ItemStack gem) implements TooltipComponent {}
