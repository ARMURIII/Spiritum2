package net.dark.spiritum.advancement.criterion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.dark.spiritum.advancement.SpiritumCriteria;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.minecraft.advancement.AdvancementCriterion;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.Optional;

public class RitualCriterion extends AbstractCriterion<RitualCriterion.Conditions> {

    @Override
    public Codec<Conditions> getConditionsCodec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayerEntity player, Ritual rite) {
        this.trigger(player, conditions -> conditions.matches(rite.id()));
    }
    public void trigger(ServerPlayerEntity player, Ritual rite, boolean scroll) {
        this.trigger(player, conditions -> conditions.matches(rite.id(),scroll));
    }

    public record Conditions(Optional<LootContextPredicate> player, Optional<RegistryEntry<Ritual>> rite, Optional<Boolean> scroll) implements AbstractCriterion.Conditions {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                    SpiritumRegistries.RITUAL.getEntryCodec().optionalFieldOf("rite").forGetter(Conditions::rite),
                    Codec.BOOL.optionalFieldOf("scroll").forGetter(Conditions::scroll)
                )
                .apply(instance, Conditions::new)
        );

        public static AdvancementCriterion<Conditions> create(RegistryEntry<Ritual> rite) {
            return SpiritumCriteria.RITUAL.create(new Conditions(Optional.empty(), Optional.of(rite),Optional.empty()));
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
