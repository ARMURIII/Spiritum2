package net.dark.spiritum.advancement;

import net.dark.spiritum.Spiritum;
import net.dark.spiritum.advancement.criterion.BindingCriterion;
import net.dark.spiritum.advancement.criterion.PoppetCriterion;
import net.dark.spiritum.advancement.criterion.RitualCriterion;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class SpiritumCriteria {
    public static final RitualCriterion RITUAL = register("ritual", new RitualCriterion());
    public static final BindingCriterion BINDING = register("binding", new BindingCriterion());
    public static final PoppetCriterion POPPET = register("poppet", new PoppetCriterion());

    public static <T extends CriterionTrigger<?>> T register(String id, T criterion) {
        return Registry.register(BuiltInRegistries.TRIGGER_TYPES, Spiritum.id(id), criterion);
    }

    public static void initialize() {

    }
}
