package net.dark.spiritum.item;

import net.dark.spiritum.advancement.SpiritumCriteria;
import net.dark.spiritum.magic.ring.RingMagic;
import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class ArgentNeedleItem extends Item {
    public ArgentNeedleItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack poppet =
                user.getStackInHand(hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND);
        if (!poppet.isOf(SpiritumContent.VOODOO_POPPET)) return ActionResult.PASS;
        if (world.isClient()) return ActionResult.SUCCESS;
        return stab((ServerWorld)world, user, hand, poppet);
    }

    public ActionResult stab(ServerWorld world, PlayerEntity user, Hand hand, ItemStack poppet) {
        ItemStack needle = user.getStackInHand(hand);
        if (user.getItemCooldownManager().isCoolingDown(needle)) return ActionResult.FAIL;
        var bound = SpiritBinding.player(SpiritBinding.socket(poppet));
        var target =
                bound.map(id -> world.getServer().getPlayerManager().getPlayer(id)).orElse(null);
        if (target == null || !target.isAlive()) {

            return ActionResult.FAIL;
        }
        ServerWorld targetWorld = target.getEntityWorld();
        if (RingMagic.warded(target)) {

            return ActionResult.FAIL;
        }
        target.damage(targetWorld, targetWorld.getDamageSources().indirectMagic(user, user), 1f);
        PotionContentsComponent potion =
                needle.getOrDefault(
                        DataComponentTypes.POTION_CONTENTS, PotionContentsComponent.DEFAULT);
        for (StatusEffectInstance effect : potion.getEffects()) {
            if (effect.getEffectType().value().isInstant())
                effect.getEffectType()
                        .value()
                        .applyInstantEffect(
                                targetWorld, user, user, target, effect.getAmplifier(), 1.0);
            else
                target.addStatusEffect(
                        new StatusEffectInstance(
                                effect.getEffectType(),
                                effect.isInfinite() ? -1 : Math.max(1, effect.getDuration() / 4),
                                effect.getAmplifier(),
                                effect.isAmbient(),
                                effect.shouldShowParticles(),
                                effect.shouldShowIcon()),
                        user);
        }
        InteractionEffects.atHand(user, false);
        InteractionEffects.atHand(target, true);
        poppet.damage(1, world, (ServerPlayerEntity)user, item -> {});
        user.getItemCooldownManager().set(needle, 20);
        needle.decrement(1);

        if (user instanceof ServerPlayerEntity serverPlayer)
            SpiritumCriteria.POPPET.trigger(serverPlayer);

        return ActionResult.SUCCESS;
    }
}
