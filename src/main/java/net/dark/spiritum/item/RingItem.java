package net.dark.spiritum.item;

import net.dark.spiritum.magic.ring.RingBearer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class RingItem extends Item {
    public RingItem(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        user.setItemInHand(hand,((RingBearer) user).spiritum$swapRing(user.getItemInHand(hand)));
        return InteractionResult.SUCCESS;
    }
}
