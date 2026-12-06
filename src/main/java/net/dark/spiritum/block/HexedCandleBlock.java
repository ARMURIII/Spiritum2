package net.dark.spiritum.block;

import com.mojang.serialization.MapCodec;
import net.dark.spiritum.block.entity.CandleBlockEntity;
import net.dark.spiritum.item.SpiritBinding;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class HexedCandleBlock extends BlockWithEntity {
    public static final MapCodec<HexedCandleBlock> CODEC = createCodec(HexedCandleBlock::new);
    // 0: unlit, 1: blaze, 2: soul, 3: harvest, 4: ritual, 5: gem.
    public static final IntProperty FLAME = IntProperty.of("flame", 0, 5);

    public HexedCandleBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(FLAME, 0));
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    @Override
    protected int getComparatorOutput(BlockState state, World world, BlockPos pos, Direction direction) {
        return state.get(FLAME);
    }

    public static int getFlame(World world, BlockPos pos) {
        var i = world.getBlockState(pos).get(HexedCandleBlock.FLAME,0);
        if (i == 5)
            return world.getBlockEntity(pos) instanceof CandleBlockEntity candle && candle.getBoundPlayer() == null ? 4 : 5;
        return i;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FLAME);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new CandleBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient()
                ? validateTicker(type, SpiritumContent.CANDLE_ENTITY, CandleBlockEntity::tickClient)
                : validateTicker(type, SpiritumContent.CANDLE_ENTITY, CandleBlockEntity::tickServer);
    }

    @Override
    protected VoxelShape getOutlineShape(
            BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return Block.createCuboidShape(6, 0, 6, 10, 14, 10);
    }

    @Override
    protected ActionResult onUseWithItem(
            ItemStack stack,
            BlockState state,
            World world,
            BlockPos pos,
            PlayerEntity player,
            Hand hand,
            BlockHitResult hit) {
        if (stack.isEmpty()) return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
        if (state.get(FLAME) != 0) return ActionResult.PASS;
        int flame = CandleBlockEntity.getFlameIndex(stack);
        if (flame == 0) return ActionResult.PASS;
        if (!world.isClient() && world.getBlockEntity(pos) instanceof CandleBlockEntity candle) {
            candle.light(flame);
            if (flame == 5) {
                candle.bind(SpiritBinding.player(stack).orElse(null));
                candle.setFuelGem(stack);
            }
            if (flame == 3)
                stack.damage(
                        1,
                        player,
                        hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            else if (!player.isCreative()) stack.decrement(1);
            world.playSound(
                    null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1, 1);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    protected ActionResult onUse(
            BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (state.get(FLAME) == 0) return ActionResult.PASS;
        if (!world.isClient() && world.getBlockEntity(pos) instanceof CandleBlockEntity candle)
            candle.snuff();
        return ActionResult.SUCCESS;
    }
}
