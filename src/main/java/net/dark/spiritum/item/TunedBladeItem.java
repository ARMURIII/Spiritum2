package net.dark.spiritum.item;

import net.dark.spiritum.magic.resonance.Resonance;
import net.dark.spiritum.network.TunedBladeTargetPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TunedBladeItem extends GemSocketItem {
    public TunedBladeItem(Properties settings) {
        super(settings);
    }

    @Override
    protected boolean acceptsGem(ItemStack stack) {
        return (super.acceptsGem(stack) && SpiritBinding.player(stack).isPresent()) || stack.is(ItemTags.COMPASSES);
    }

    @Override
    protected SoundEvent placeSound() {
        return SoundEvents.NETHERITE_BLOCK.placeSound().get().value();
    }

    @Override
    protected SoundEvent removeSound() {
        return SoundEvents.NETHERITE_BLOCK.breakSound().get().value();
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (Resonance.enabled(user.getItemInHand(hand))) return super.use(world, user, hand);
        ItemStack socket = SpiritBinding.socket(user.getItemInHand(hand));
        if (socket.isEmpty() || user.isShiftKeyDown()) return super.use(world, user, hand);
        var binding = SpiritBinding.player(socket);
        if (binding.isEmpty() && !socket.is(ItemTags.COMPASSES)) return InteractionResult.PASS;
        if (!world.isClientSide() && binding.isPresent() && world.getServer().getPlayerList().getPlayer(binding.get()) == null)
            return InteractionResult.PASS;
        user.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() == null || !Resonance.enabled(context.getItemInHand())) return InteractionResult.PASS;

        if (context.getPlayer().isShiftKeyDown())
            return Resonance.dissolve(context);
        return Resonance.place(context);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.CROSSBOW;
    }

    @Override
    public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (!(user instanceof ServerPlayer player)) return;
        if (Resonance.enabled(stack)) {
            player.releaseUsingItem();
            return;
        }
        var target =
                SpiritBinding.player(SpiritBinding.socket(stack))
                        .map(
                                id ->
                                        player.level()
                                                .getServer()
                                                .getPlayerList()
                                                .getPlayer(id))
                        .map(Entity::getEyePosition)
                        .orElse(null);
        fail: if (target == null) {
            var pos = getPos(world,player,SpiritBinding.socket(stack));
            if (SpiritBinding.socket(stack).is(ItemTags.COMPASSES) && pos != null && pos.dimension() == player.level().dimension()) {
                target = Vec3.atLowerCornerOf(pos.pos().above());
                break fail;
            }
            //player.stopUsingItem();
            return;
        }
        Vec3 direction = target.subtract(player.getEyePosition());
        if (direction.lengthSqr() < 1E-4) return;
        float yaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
        float pitch =
                (float) -Math.toDegrees(Math.atan2(direction.y, direction.horizontalDistance()));
        if (ServerPlayNetworking.canSend(player, TunedBladeTargetPayload.ID))
            ServerPlayNetworking.send(player, new TunedBladeTargetPayload(yaw, pitch));
    }

    public GlobalPos getPos(Level world, Player player, ItemStack stack) {
        if (stack.get(DataComponents.LODESTONE_TRACKER) != null)
            return lodestonePos(stack);
        if (stack.is(Items.COMPASS))
            return compassPos(world);
        if (stack.is(Items.RECOVERY_COMPASS))
            return recoveryPos(player);
        return null;
    }

    private GlobalPos lodestonePos(ItemStack stack) {
        LodestoneTracker lodestoneTrackerComponent = stack.get(DataComponents.LODESTONE_TRACKER);
        return lodestoneTrackerComponent != null ? lodestoneTrackerComponent.target().orElse(null) : null;
    }
    private GlobalPos compassPos(Level world) {
        return world.getRespawnData().globalPos();
    }

    public GlobalPos recoveryPos(Player player) {
        return player.getLastDeathLocation().orElse(null);
    }
}
