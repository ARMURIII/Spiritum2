package net.dark.spiritum.block;

import com.mojang.serialization.MapCodec;
import net.dark.spiritum.block.entity.HexingTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class HexingTableBlock extends BaseEntityBlock {

    public HexingTableBlock(Properties hexingTable) {
        super(hexingTable);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (world.getBlockEntity(pos) instanceof HexingTableBlockEntity hexing)
            if (hexing.canInsert(stack).consumesAction()){
                hexing.insert(stack, player);
                return InteractionResult.SUCCESS;
            }else return hexing.canInsert(stack);
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (world.getBlockEntity(pos) instanceof HexingTableBlockEntity hexing) {
            hexing.extract(player);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public @Nullable HexingTableBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HexingTableBlockEntity(pos,state);
    }
}
