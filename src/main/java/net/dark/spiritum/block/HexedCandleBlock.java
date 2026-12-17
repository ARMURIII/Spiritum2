package net.dark.spiritum.block;

import com.mojang.serialization.MapCodec;
import net.dark.spiritum.block.entity.CandleBlockEntity;
import net.dark.spiritum.item.SpiritBinding;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HexedCandleBlock extends BaseEntityBlock {
    // 0: unlit, 1: blaze, 2: soul, 3: harvest, 4: ritual, 5: gem.
    public static final IntegerProperty FLAME = IntegerProperty.create("flame", 0, 5);

    public HexedCandleBlock(Properties settings) {
        super(settings);
        registerDefaultState(defaultBlockState().setValue(FLAME, 0));
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos, Direction direction) {
        return state.getValue(FLAME);
    }

    public static int getFlame(Level world, BlockPos pos) {
        var i = world.getBlockState(pos).getValueOrElse(HexedCandleBlock.FLAME,0);
        if (i == 5)
            return world.getBlockEntity(pos) instanceof CandleBlockEntity candle && candle.getBoundPlayer() == null ? 4 : 5;
        return i;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FLAME);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CandleBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level world, BlockState state, BlockEntityType<T> type) {
        return world.isClientSide()
                ? createTickerHelper(type, SpiritumContent.CANDLE_ENTITY, CandleBlockEntity::tickClient)
                : createTickerHelper(type, SpiritumContent.CANDLE_ENTITY, CandleBlockEntity::tickServer);
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Block.box(6, 0, 6, 10, 14, 10);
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
        if (stack.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (state.getValue(FLAME) != 0) return InteractionResult.PASS;
        int flame = CandleBlockEntity.getFlameIndex(stack);
        if (flame == 0) return InteractionResult.PASS;
        if (!world.isClientSide() && world.getBlockEntity(pos) instanceof CandleBlockEntity candle) {
            candle.light(flame);
            if (flame == 5) {
                candle.bind(SpiritBinding.player(stack).orElse(null));
                candle.setFuelGem(stack);
            }
            if (flame == 3)
                stack.hurtAndBreak(
                        1,
                        player,
                        hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            else if (!player.isCreative()) stack.shrink(1);
            world.playSound(
                    null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1, 1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(FLAME) == 0) return InteractionResult.PASS;
        if (!world.isClientSide() && world.getBlockEntity(pos) instanceof CandleBlockEntity candle)
            candle.snuff();
        return InteractionResult.SUCCESS;
    }
}
