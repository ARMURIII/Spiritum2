package net.dark.spiritum.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ToolMaterial;

public final class SpiritumToolMaterials {
    public static final ToolMaterial HEXBLADE = material(ToolMaterial.IRON, "hexblade_repairs");
    public static final ToolMaterial TUNED_BLADE =
            material(ToolMaterial.NETHERITE, "tuned_blade_repairs");

    private SpiritumToolMaterials() {}

    private static ToolMaterial material(ToolMaterial base, String repairTag) {
        return new ToolMaterial(
                base.incorrectBlocksForDrops(),
                base.durability(),
                base.speed(),
                base.attackDamageBonus(),
                base.enchantmentValue(),
                TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("spiritum", repairTag)));
    }
}
