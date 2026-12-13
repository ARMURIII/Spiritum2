package net.dark.spiritum.item;

import net.dark.spiritum.magic.ritual.RitualUtils;
import net.dark.spiritum.magic.ritual.SpiritumRituals;
import net.dark.spiritum.magic.ritual.rites.Ritual;
import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.magic.visual.RitualEffects;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.consume.UseAction;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

public class RitualScrollItem extends Item {
    public RitualScrollItem(Settings settings) {
        super(settings);
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        if (user instanceof PlayerEntity player && player.isCreative())
            return 8;
        return 3*20;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.BOW;
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (world instanceof ServerWorld serverWorld) {
            RitualEffects.enchant(serverWorld, user.getEntityPos());
        }
        if (remainingUseTicks % 4 == 0)
            user.playSound(SoundEvents.ITEM_BOOK_PAGE_TURN,0.125f, .75f+(
                    (getMaxUseTime(stack,user)-remainingUseTicks)*1.25f/getMaxUseTime(stack,user)
                )
            );
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        var id = stack.get(SpiritumContent.STORED_RITUAL);
        if (world instanceof ServerWorld serverWorld && id != null && user instanceof ServerPlayerEntity player) {
            var pos = user.getBlockPos().down();
            if (!user.isSneaking() && user.raycast(player.isCreative() ? 20 : player.getBlockInteractionRange()*1.5f,0,false) instanceof BlockHitResult hit)
                pos = hit.getBlockPos();


            if (RitualUtils.triggerWithCriterion(
                SpiritumRegistries.RITUAL.get(id),
                serverWorld,pos, new HashSet<>(stack.getOrDefault(SpiritumContent.BOUNDED_PLAYERS, List.of())),0,player)
            ) {
                var copy = stack.copyWithCount(1);
                copy.remove(SpiritumContent.STORED_RITUAL);
                copy.remove(SpiritumContent.BOUNDED_PLAYERS);
                copy.set(DataComponentTypes.MAX_STACK_SIZE, 16);

                InteractionEffects.offering(serverWorld,user.getEntityPos());
                serverWorld.playSound(null,pos,
                    SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.BLOCKS,3f,.25f);
                return ItemUsage.exchangeStack(stack, player, copy);
            }else
                player.sendMessage(Text.translatable("message.spiritum.ritual_failed").formatted(Formatting.RED),true);
        }
        return stack;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        user.setCurrentHand(hand);
        return ActionResult.CONSUME;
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
