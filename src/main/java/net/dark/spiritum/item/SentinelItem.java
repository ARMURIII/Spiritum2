package net.dark.spiritum.item;

import net.dark.spiritum.registry.SpiritumEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class SentinelItem extends Item {
    public SentinelItem(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel world)) return InteractionResult.SUCCESS;
        var sentinel = SpiritumEntities.SENTINEL.create(world, EntitySpawnReason.TRIGGERED);
        if (sentinel == null) return InteractionResult.FAIL;
        var pos = context.getClickedPos().relative(context.getClickedFace());
        sentinel.snapTo(
                pos.getX() + .5,
                pos.getY(),
                pos.getZ() + .5,
                context.getPlayer() == null ? 0 : context.getPlayer().getYRot()+180,
                0);
        sentinel.setHome(sentinel.position(), sentinel.getYRot());
        if (!world.noCollision(sentinel, sentinel.getBoundingBox())
                || !world.addFreshEntity(sentinel)) return InteractionResult.FAIL;
        if (context.getPlayer() == null || !context.getPlayer().isCreative())
            context.getItemInHand().shrink(1);
        return InteractionResult.SUCCESS;
    }
}
