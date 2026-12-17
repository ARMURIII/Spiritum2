package net.dark.spiritum.item;

import net.dark.spiritum.magic.ring.RingBearer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SoulbindRingItem extends GemSocketItem {
    public SoulbindRingItem(Properties settings) {
        super(settings);
    }

    @Override
    protected boolean acceptsGem(ItemStack stack) {
        return super.acceptsGem(stack) && SpiritBinding.player(stack).isPresent();
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        /*ItemStack ring = user.getStackInHand(hand);
        ItemStack other =
                user.getStackInHand(hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND);
        if (SpiritBinding.socket(ring).isEmpty()
                && other.isOf(SpiritumContent.SPIRIT_GEM)
                && SpiritBinding.player(other).isEmpty()) {
            return ActionResult.FAIL;
        }*/
        if (super.use(world, user, hand).consumesAction());
        else
            user.setItemInHand(hand,((RingBearer) user).spiritum$swapRing(user.getItemInHand(hand)));
        return InteractionResult.SUCCESS;
    }
}
