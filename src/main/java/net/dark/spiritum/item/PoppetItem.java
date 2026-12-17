package net.dark.spiritum.item;

import net.dark.spiritum.advancement.SpiritumCriteria;
import net.dark.spiritum.magic.ring.RingMagic;
import net.dark.spiritum.registry.SpiritumEntities;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

public class PoppetItem extends GemSocketItem {
    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (SpiritBinding.socket(stack).isEmpty()) return super.use(world, user, hand);
        user.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    protected SoundEvent placeSound() {
        return SoundEvents.BUNDLE_INSERT_FAIL;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public boolean useOnRelease(ItemStack stack) {
        return true;
    }

    public static float throwSpeed(int chargeTicks) {
        return .5f + .65f * Math.min(1, Math.max(0, chargeTicks) / 20f);
    }

    @Override
    public boolean releaseUsing(
            ItemStack stack, Level world, LivingEntity entity, int remainingUseTicks) {
        if (world.isClientSide()
                || !(entity instanceof Player user)
                || SpiritBinding.socket(stack).isEmpty()) return false;
        float speed = throwSpeed(getUseDuration(stack, user) - remainingUseTicks);
        var doll = SpiritumEntities.POPPET.create(world, EntitySpawnReason.TRIGGERED);
        if (doll == null) return false;
        var direction = user.getViewVector(1);
        var pos = user.getEyePosition().add(direction.scale(.6));
        doll.setPos(pos);
        doll.launch(stack, user, direction.scale(speed).add(user.getDeltaMovement().scale(.3)));
        if (!world.noCollision(doll, doll.getBoundingBox()) || !world.addFreshEntity(doll))
            return false;
        var target =
                SpiritBinding.player(SpiritBinding.socket(stack))
                        .map(id -> world.getServer().getPlayerList().getPlayer(id))
                        .orElse(null);
        if (target != null && target.isAlive() && !RingMagic.warded(target)) {
            target.push(direction.scale(speed).scale(1.5));
            target.needsSync = true;
            target.connection.send(new ClientboundSetEntityMotionPacket(target));
        }
        user.getCooldowns().addCooldown(stack, 10);
        stack.shrink(1);
        if (user instanceof ServerPlayer serverPlayer)
            SpiritumCriteria.POPPET.trigger(serverPlayer);
        return true;
    }

    public PoppetItem(Properties settings) {
        super(settings);
    }

    @Override
    protected boolean acceptsGem(ItemStack stack) {
        return super.acceptsGem(stack) && SpiritBinding.player(stack).isPresent();
    }

    @Override
    protected boolean canRemoveGem() {
        return false;
    }
}
