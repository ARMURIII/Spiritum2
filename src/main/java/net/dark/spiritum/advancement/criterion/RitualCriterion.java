package net.dark.spiritum.advancement.criterion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.dark.spiritum.advancement.SpiritumCriteria;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

public class RitualCriterion extends SimpleCriterionTrigger<RitualCriterion.Conditions> {

    @Override
    public Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayer player, Ritual rite) {
        this.trigger(player, conditions -> conditions.matches(rite.id()));
    }
    public void trigger(ServerPlayer player, Ritual rite, boolean scroll) {
        this.trigger(player, conditions -> conditions.matches(rite.id(),scroll));
    }

    public record Conditions(Optional<Holder<LootItemCondition>> player, Optional<Holder<Ritual>> rite, Optional<Boolean> scroll) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    LootItemCondition.CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                    SpiritumRegistries.RITUAL.holderByNameCodec().optionalFieldOf("rite").forGetter(Conditions::rite),
                    Codec.BOOL.optionalFieldOf("scroll").forGetter(Conditions::scroll)
                )
                .apply(instance, Conditions::new)
        );

        public static Criterion<Conditions> create(Holder<Ritual> rite) {
            return SpiritumCriteria.RITUAL.createCriterion(new Conditions(Optional.empty(), Optional.of(rite),Optional.empty()));
        }

        public boolean matches(Identifier rite) {
            return (this.rite().isEmpty() || this.rite().get().value().id().equals(rite))  // if rite is empty, matches every ritual
                && !scroll().orElse(false);
        }

        public boolean matches(Identifier rite, boolean bl) {
            return (this.rite().isEmpty() || this.rite().get().value().id().equals(rite)) && bl == scroll().orElse(bl);
        }
    }
}
