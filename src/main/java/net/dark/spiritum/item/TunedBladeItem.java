package net.dark.spiritum.item;

import net.dark.spiritum.magic.resonance.Resonance;
import net.dark.spiritum.network.TunedBladeTargetPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LodestoneTrackerComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.item.consume.UseAction;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class TunedBladeItem extends GemSocketItem {
    public TunedBladeItem(Settings settings) {
        super(settings);
    }

    @Override
    protected boolean acceptsGem(ItemStack stack) {
        return (super.acceptsGem(stack) && SpiritBinding.player(stack).isPresent()) || stack.isIn(ItemTags.COMPASSES);
    }

    @Override
    protected SoundEvent placeSound() {
        return SoundEvents.BLOCK_NETHERITE_BLOCK_PLACE;
    }

    @Override
    protected SoundEvent removeSound() {
        return SoundEvents.BLOCK_NETHERITE_BLOCK_BREAK;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (Resonance.enabled(user.getStackInHand(hand))) return super.use(world, user, hand);
        ItemStack socket = SpiritBinding.socket(user.getStackInHand(hand));
        if (socket.isEmpty() || user.isSneaking()) return super.use(world, user, hand);
        var binding = SpiritBinding.player(socket);
        if (binding.isEmpty() && !socket.isIn(ItemTags.COMPASSES)) return ActionResult.PASS;
        if (!world.isClient() && binding.isPresent() && world.getServer().getPlayerManager().getPlayer(binding.get()) == null)
            return ActionResult.PASS;
        user.setCurrentHand(hand);
        return ActionResult.CONSUME;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getPlayer() == null || !Resonance.enabled(context.getStack())) return ActionResult.PASS;

        if (context.getPlayer().isSneaking())
            return Resonance.dissolve(context);
        return Resonance.place(context);
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.CROSSBOW;
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (!(user instanceof ServerPlayerEntity player)) return;
        if (Resonance.enabled(stack)) {
            player.stopUsingItem();
            return;
        }
        var target =
                SpiritBinding.player(SpiritBinding.socket(stack))
                        .map(
                                id ->
                                        player.getEntityWorld()
                                                .getServer()
                                                .getPlayerManager()
                                                .getPlayer(id))
                        .map(Entity::getEyePos)
                        .orElse(null);
        fail: if (target == null) {
            var pos = getPos(world,player,SpiritBinding.socket(stack));
            if (SpiritBinding.socket(stack).isIn(ItemTags.COMPASSES) && pos != null && pos.dimension() == player.getEntityWorld().getRegistryKey()) {
                target = pos.pos().toCenterPos();
                break fail;
            }
            //player.stopUsingItem();
            return;
        }
        Vec3d direction = target.subtract(player.getEyePos());
        if (direction.lengthSquared() < 1E-4) return;
        float yaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
        float pitch =
                (float) -Math.toDegrees(Math.atan2(direction.y, direction.horizontalLength()));
        if (ServerPlayNetworking.canSend(player, TunedBladeTargetPayload.ID))
            ServerPlayNetworking.send(player, new TunedBladeTargetPayload(yaw, pitch));
    }

    public GlobalPos getPos(World world, PlayerEntity player, ItemStack stack) {
        if (stack.get(DataComponentTypes.LODESTONE_TRACKER) != null)
            return lodestonePos(stack);
        if (stack.isOf(Items.COMPASS))
            return compassPos(world);
        if (stack.isOf(Items.RECOVERY_COMPASS))
            return recoveryPos(player);
        return null;
    }

    private GlobalPos lodestonePos(ItemStack stack) {
        LodestoneTrackerComponent lodestoneTrackerComponent = stack.get(DataComponentTypes.LODESTONE_TRACKER);
        return lodestoneTrackerComponent != null ? lodestoneTrackerComponent.target().orElse(null) : null;
    }
    private GlobalPos compassPos(World world) {
        return world.getSpawnPoint().globalPos();
    }

    public GlobalPos recoveryPos(PlayerEntity player) {
        return player.getLastDeathPos().orElse(null);
    }
}
