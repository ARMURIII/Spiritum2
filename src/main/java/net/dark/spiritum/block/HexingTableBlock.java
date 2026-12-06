package net.dark.spiritum.block;

import com.mojang.serialization.MapCodec;
import net.dark.spiritum.block.entity.HexingTableBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jspecify.annotations.Nullable;

public class HexingTableBlock extends BlockWithEntity {
    public static final MapCodec<HexingTableBlock> CODEC = createCodec(HexingTableBlock::new);

    public HexingTableBlock(Settings hexingTable) {
        super(hexingTable);
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.getBlockEntity(pos) instanceof HexingTableBlockEntity hexing)
            if (hexing.canInsert(stack).isAccepted()){
                hexing.insert(stack, player);
                return ActionResult.SUCCESS;
            }else return hexing.canInsert(stack);
        return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.getBlockEntity(pos) instanceof HexingTableBlockEntity hexing) {
            hexing.extract(player);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    @Override
    public @Nullable HexingTableBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new HexingTableBlockEntity(pos,state);
    }
}
