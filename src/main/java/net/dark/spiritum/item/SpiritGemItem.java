package net.dark.spiritum.item;

import net.dark.spiritum.magic.visual.InteractionEffects;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class SpiritGemItem extends Item {
    public SpiritGemItem(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (!user.isShiftKeyDown()) return InteractionResult.PASS;
        if (!world.isClientSide()) {
            var stack = user.getItemInHand(hand);
            if (stack.getCount() == 1) {
                SpiritBinding.bind(stack, user);
            } else {
                var gem = stack.split(1);
                SpiritBinding.bind(gem, user);
                user.getInventory().placeItemBackInInventory(gem, Prediction.PREDICTED);
            }
            InteractionEffects.atHand(user, true);
        }
        return InteractionResult.SUCCESS;
    }
}
