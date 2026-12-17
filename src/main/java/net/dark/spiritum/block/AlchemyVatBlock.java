package net.dark.spiritum.block;

import com.mojang.serialization.MapCodec;
import net.dark.spiritum.block.entity.VatBlockEntity;
import net.dark.spiritum.registry.SpiritumContent;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BottleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AlchemyVatBlock extends BaseEntityBlock {
    public AlchemyVatBlock(Properties settings) {
        super(settings);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VatBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level world, BlockState state, BlockEntityType<T> type) {
        return world.isClientSide()
                ? createTickerHelper(type, SpiritumContent.VAT_ENTITY, VatBlockEntity::tickClient)
                : createTickerHelper(type, SpiritumContent.VAT_ENTITY, VatBlockEntity::tickServer);
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.or(
                Block.box(0, 0, 0, 3, 6, 3),
                Block.box(13, 0, 0, 16, 6, 3),
                Block.box(0, 0, 13, 3, 6, 16),
                Block.box(13, 0, 13, 16, 6, 16),
                Block.box(0, 6, 0, 16, 7, 16),
                Block.box(0, 7, 0, 2, 16, 16),
                Block.box(14, 7, 0, 16, 16, 16),
                Block.box(2, 7, 0, 14, 16, 2),
                Block.box(2, 7, 14, 14, 16, 16));
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level world,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (!stack.is(ConventionalItemTags.BUCKETS)) {
            if (world.getBlockEntity(pos) instanceof VatBlockEntity vat) {
                if (stack.getItem() instanceof BottleItem) {
                    if (vat.decrementVat(stack, player, hand).consumesAction())
                        return InteractionResult.SUCCESS;
                }
                if (stack.is(Items.POTION)) {
                    if (vat.incrementVat(stack, player, hand).consumesAction())
                        return InteractionResult.SUCCESS;
                }
                // items should be dropped
                /*if (vat.canInsert(stack)){
                    vat.insert(stack, player);
                    return ActionResult.SUCCESS;
                }*/
            }
            return InteractionResult.PASS;
        }
        if (world.getBlockEntity(pos) instanceof VatBlockEntity vat) {
            if (stack.is(Items.BUCKET)) {
                if (vat.emptyVat(stack, player, hand).consumesAction())
                    return InteractionResult.SUCCESS;
            }
            else if (vat.fillVat(stack, player, hand).consumesAction())
                    return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
