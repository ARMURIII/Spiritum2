package net.dark.spiritum.magic.ring;

import net.dark.spiritum.entity.OwnedDemonEntity;
import net.dark.spiritum.item.SpiritBinding;
import net.dark.spiritum.registry.SpiritumContent;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import java.util.UUID;

public final class RingMagic {
    private static final Identifier REACH = SpiritumContent.id("summoner_reach");
    private static final Identifier ATTACK = SpiritumContent.id("soulbind_attack");
    public static final ResourceKey<DamageType> TRANSFER =
            ResourceKey.create(Registries.DAMAGE_TYPE, SpiritumContent.id("soulbind_transfer"));

    public static ItemStack equipped(Player player) {
        return player instanceof RingBearer bearer ? bearer.spiritum$getRing() : ItemStack.EMPTY;
    }

    public static boolean isRing(ItemStack stack) {
        return stack.is(SpiritumContent.SUMMONERS_RING)
                || stack.is(SpiritumContent.SOULBIND_RING)
                || stack.is(SpiritumContent.WARDING_RING);
    }

    public static boolean warded(Player player) {
        return equipped(player).is(SpiritumContent.WARDING_RING);
    }

    public static boolean soulBound(Player player, UUID id) {
        return equipped(player).is(SpiritumContent.SOULBIND_RING) &&
            SpiritBinding.player(SpiritBinding.socket(equipped(player))).map(self -> self.equals(id)).orElse(false);
    }

    private static boolean summoner(Player player) {
        return player != null && equipped(player).is(SpiritumContent.SUMMONERS_RING);
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(
                server -> server.getPlayerList().getPlayers().forEach(RingMagic::update));
    }

    public static void update(Player player) {
        if (player.level().isClientSide()) return;
        modifier(
                player,
                Attributes.ENTITY_INTERACTION_RANGE,
                REACH,
                -0.5,
                AttributeModifier.Operation.ADD_VALUE,
                summoner(player));
        var ring = equipped(player);
        var bound = boundPlayer(player, ring);
        boolean nearby =
                bound != null
                        && bound != player
                        && bound.isAlive()
                        && bound.level() == player.level()
                        && bound.distanceToSqr(player) <= 256;
        modifier(
                player,
                Attributes.ATTACK_DAMAGE,
                ATTACK,
                .15,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                nearby);
    }

    private static ServerPlayer boundPlayer(Player wearer, ItemStack ring) {
        if (!ring.is(SpiritumContent.SOULBIND_RING)) return null;
        var id = SpiritBinding.player(SpiritBinding.socket(ring)).orElse(null);
        if (id == null) return null;
        return wearer.level().getServer().getPlayerList().getPlayer(id);
    }

    private static void modifier(
            Player player,
            Holder<Attribute> attribute,
            Identifier id,
            double value,
            AttributeModifier.Operation operation,
            boolean enabled) {
        var instance = player.getAttribute(attribute);
        if (instance == null) return;
        if (!enabled) instance.removeModifier(id);
        else if (!instance.hasModifier(id))
            instance.addTransientModifier(new AttributeModifier(id, value, operation));
    }

    /** A 50% defense increase divides received damage by 1.5. */
    public static float adjust(LivingEntity victim, DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof OwnedDemonEntity demon) {
            if (summoner(demon.getOwner())) amount *= 1.5f;
            if (victim instanceof Player player && warded(player)) amount *= .5f;
        }
        if (victim instanceof OwnedDemonEntity demon && summoner(demon.getOwner())) amount /= 1.5f;
        return amount;
    }

    /** Share after armor and resistance; transfer damage cannot feed back through other rings. */
    public static float share(LivingEntity victim, DamageSource source, float damage) {
        if (!(victim instanceof ServerPlayer target) || damage <= 0 || source.is(TRANSFER))
            return damage;
        var wearers =
                List.copyOf(target.level().getServer().getPlayerList().getPlayers());
        for (var wearer : wearers) {
            if (wearer == target
                    || !wearer.isAlive()
                    || wearer.isSpectator()
                    || wearer.isCreative()) continue;
            ItemStack ring = equipped(wearer);
            if (!ring.is(SpiritumContent.SOULBIND_RING)) continue;
            var bound = SpiritBinding.player(SpiritBinding.socket(ring)).orElse(null);
            if (!target.getUUID().equals(bound)) continue;
            var world = wearer.level();
            DamageSource transfer =
                    new DamageSource(
                            world.registryAccess()
                                    .lookupOrThrow(Registries.DAMAGE_TYPE)
                                    .getOrThrow(TRANSFER));
            float half = damage * .5f;
            if (wearer.hurtServer(world, transfer, half)) damage -= half;
        }
        return damage;
    }

    private RingMagic() {}
}
