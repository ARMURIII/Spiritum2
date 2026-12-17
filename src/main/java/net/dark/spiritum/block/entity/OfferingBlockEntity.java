package net.dark.spiritum.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.*;

public abstract class OfferingBlockEntity extends BlockEntity {
    protected final List<ItemStack> offerings = new ArrayList<>();

    protected OfferingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public List<ItemStack> getOfferings() {
        return Collections.unmodifiableList(offerings);
    }

    protected void add(ItemStack incoming) {
        for (ItemStack stored : offerings) {
            if (ItemStack.isSameItemSameComponents(stored, incoming)
                    && stored.getCount() < stored.getMaxStackSize()) {
                int count = Math.min(incoming.getCount(), stored.getMaxStackSize() - stored.getCount());
                stored.grow(count);
                incoming.shrink(count);
                if (incoming.isEmpty()) break;
            }
        }
        while (!incoming.isEmpty()) {
            int count = Math.min(incoming.getCount(), incoming.getMaxStackSize());
            offerings.add(incoming.copyWithCount(count));
            incoming.shrink(count);
        }
        changed();
    }

    public void changed() {
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    protected void dropAll() {
        if (level != null && !level.isClientSide())
            for (ItemStack stack : offerings) Block.popResource(level, worldPosition.above(), stack);
        offerings.clear();
        changed();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState oldState) {
        dropAll();
        super.preRemoveSideEffects(pos, oldState);
    }

    @Override
    protected void loadAdditional(ValueInput view) {
        super.loadAdditional(view);
        offerings.clear();
        view.listOrEmpty("Offerings", ItemStack.CODEC).forEach(offerings::add);
    }

    @Override
    protected void saveAdditional(ValueOutput view) {
        super.saveAdditional(view);
        var list = view.list("Offerings", ItemStack.CODEC);
        offerings.stream().filter(s -> !s.isEmpty()).forEach(list::add);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider lookup) {
        return saveWithoutMetadata(lookup);
    }
}
