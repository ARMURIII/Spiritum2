package net.dark.spiritum.item;

import net.dark.spiritum.advancement.SpiritumCriteria;
import net.dark.spiritum.magic.ring.RingMagic;
import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;

public class ArgentNeedleItem extends Item {
    public ArgentNeedleItem(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack poppet =
                user.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!poppet.is(SpiritumContent.VOODOO_POPPET)) return InteractionResult.PASS;
        if (world.isClientSide()) return InteractionResult.SUCCESS;
        return stab((ServerLevel)world, user, hand, poppet);
    }

    public InteractionResult stab(ServerLevel world, Player user, InteractionHand hand, ItemStack poppet) {
        ItemStack needle = user.getItemInHand(hand);
        if (user.getCooldowns().isOnCooldown(needle)) return InteractionResult.FAIL;
        var bound = SpiritBinding.player(SpiritBinding.socket(poppet));
        var target =
                bound.map(id -> world.getServer().getPlayerList().getPlayer(id)).orElse(null);
        if (target == null || !target.isAlive()) {

            return InteractionResult.FAIL;
        }
        ServerLevel targetWorld = target.level();
        if (RingMagic.warded(target)) {

            return InteractionResult.FAIL;
        }
        target.hurtServer(targetWorld, targetWorld.damageSources().indirectMagic(user, user), 1f);
        PotionContents potion =
                needle.getOrDefault(
                        DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        for (MobEffectInstance effect : potion.getAllEffects()) {
            if (effect.getEffect().value().isInstantaneous())
                effect.getEffect()
                        .value()
                        .applyInstantaneousEffect(
                                targetWorld, user, user, target, effect.getAmplifier(), 1.0);
            else
                target.addEffect(
                        new MobEffectInstance(
                                effect.getEffect(),
                                effect.isInfiniteDuration() ? -1 : Math.max(1, effect.getDuration() / 4),
                                effect.getAmplifier(),
                                effect.isAmbient(),
                                effect.isVisible(),
                                effect.showIcon()),
                        user);
        }
        InteractionEffects.atHand(user, false);
        InteractionEffects.atHand(target, true);
        poppet.hurtAndBreak(1, world, (ServerPlayer)user, item -> {});
        user.getCooldowns().addCooldown(needle, 20);
        needle.shrink(1);

        if (user instanceof ServerPlayer serverPlayer)
            SpiritumCriteria.POPPET.trigger(serverPlayer);

        return InteractionResult.SUCCESS;
    }
}
