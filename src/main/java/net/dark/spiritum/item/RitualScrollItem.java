package net.dark.spiritum.item;

import net.dark.spiritum.magic.ritual.RitualUtils;
import net.dark.spiritum.magic.ritual.SpiritumRituals;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.magic.visual.RitualEffects;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

public class RitualScrollItem extends Item {
    public RitualScrollItem(Properties settings) {
        super(settings);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        if (user instanceof Player player && player.isCreative())
            return 8;
        return 3*20;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (world instanceof ServerLevel serverWorld) {
            RitualEffects.enchant(serverWorld, user.position());
        }
        if (remainingUseTicks % 4 == 0)
            user.playSound(SoundEvents.BOOK_PAGE_TURN,0.125f, .75f+(
                    (getUseDuration(stack,user)-remainingUseTicks)*1.25f/getUseDuration(stack,user)
                )
            );
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        var id = stack.get(SpiritumContent.STORED_RITUAL);
        if (world instanceof ServerLevel serverWorld && id != null && user instanceof ServerPlayer player) {
            var pos = user.blockPosition().below();
            if (!user.isShiftKeyDown() && user.pick(player.isCreative() ? 20 : player.blockInteractionRange()*1.5f,0,false) instanceof BlockHitResult hit)
                pos = hit.getBlockPos();


            if (RitualUtils.triggerWithCriterion(
                SpiritumRegistries.RITUAL.getValue(id),
                serverWorld,pos, new HashSet<>(stack.getOrDefault(SpiritumContent.BOUNDED_PLAYERS, List.of())),0,player)
            ) {
                var copy = stack.copyWithCount(1);
                copy.remove(SpiritumContent.STORED_RITUAL);
                copy.remove(SpiritumContent.BOUNDED_PLAYERS);
                copy.set(DataComponents.MAX_STACK_SIZE, 16);

                InteractionEffects.offering(serverWorld,user.position());
                serverWorld.playSound(null,pos,
                    SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS,3f,.25f);
                return ItemUtils.createFilledResult(stack, player, copy);
            }else
                player.sendSystemMessage(Component.translatable("message.spiritum.ritual_failed").withStyle(ChatFormatting.RED),true);
        }
        return stack;
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        user.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    /*@Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        var id = user.getStackInHand(hand).get(SpiritumContent.STORED_RITUAL);
        if (world instanceof ServerWorld serverWorld && id != null) {
            if (user.raycast(user.getBlockInteractionRange(),0,false) instanceof BlockHitResult hit &&
                !world.getBlockState(hit.getBlockPos()).isAir()) return ActionResult.PASS;
            RitualEffects.trigger(serverWorld,user.getBlockPos(), id,
                new HashSet<>(user.getStackInHand(hand).get(SpiritumContent.BOUNDED_PLAYERS)));
            var copy = user.getStackInHand(hand).splitUnlessCreative(1,user);
            copy.remove(SpiritumContent.STORED_RITUAL);
            copy.remove(SpiritumContent.BOUNDED_PLAYERS);
            copy.remove(DataComponentTypes.MAX_STACK_SIZE);
            user.getInventory().offerOrDrop(copy);

            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getPlayer() == null) return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
        var user = context.getPlayer();
        var hand = context.getHand();
        var id = user.getStackInHand(hand).get(SpiritumContent.STORED_RITUAL);
        if (context.getWorld() instanceof ServerWorld serverWorld && id != null) {
            RitualEffects.trigger(serverWorld,context.getBlockPos(), id,
                new HashSet<>(user.getStackInHand(hand).get(SpiritumContent.BOUNDED_PLAYERS)));
            var copy = context.getStack().splitUnlessCreative(1,user);
            copy.remove(SpiritumContent.STORED_RITUAL);
            copy.remove(SpiritumContent.BOUNDED_PLAYERS);
            copy.remove(DataComponentTypes.MAX_STACK_SIZE);
            user.getInventory().offerOrDrop(copy);

            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
    }*/

    public static boolean validRitual(Ritual ritual) {
        return !ritual.persistent() && ritual.result().isEmpty() && ritual != SpiritumRituals.NONE;
    }

    public static Identifier storedRitual(ItemStack stack) {
        return stack.get(SpiritumContent.STORED_RITUAL);
    }

    public static List<UUID> boundedPlayers(ItemStack stack) {
        return stack.get(SpiritumContent.BOUNDED_PLAYERS);
    }

}
