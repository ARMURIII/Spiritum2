package net.dark.spiritum.block.entity;

import net.dark.spiritum.block.HexedCandleBlock;
import net.dark.spiritum.item.SpiritBinding;
import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.magic.visual.RitualEffects;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;

public class CandleBlockEntity extends BlockEntity {
    private BlockPos ritualOwner;
    private UUID boundPlayer;
    private ItemStack fuelGem = ItemStack.EMPTY;

    public ItemStack getFuelGem() { return fuelGem.copy(); }
    public void setFuelGem(ItemStack gem) { fuelGem = gem.copyWithCount(1); setChanged(); }

    public CandleBlockEntity(BlockPos pos, BlockState state) {
        super(SpiritumContent.CANDLE_ENTITY, pos, state);
    }

    public int flame() {
        return getBlockState().getValue(HexedCandleBlock.FLAME);
    }

    public UUID getBoundPlayer() {
        return boundPlayer;
    }

    public void bind(UUID player) {
        boundPlayer = player;
        changed();
    }

    public void changed() {
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider lookup) {
        return saveWithoutMetadata(lookup);
    }

    public static int getFlameIndex(ItemStack stack) {
        if (stack.is(Items.BLAZE_POWDER))
            return 1;
        if (stack.is(Items.SOUL_SOIL))
            return 2;
        if (stack.is(Items.FLINT_AND_STEEL))
            return 3;
        if (stack.is(SpiritumContent.SPIRIT_FRAGMENT))
            return 4;
        if (stack.is(SpiritumContent.SPIRIT_GEM))
            return 5;
        return 0;
    }

    public static Item getFlameItem(int i) {
        if (i == 1)
            return Items.BLAZE_POWDER;
        if (i == 2)
            return Items.SOUL_SOIL;
        if (i == 3)
            return Items.FLINT_AND_STEEL;
        if (i == 4)
            return SpiritumContent.SPIRIT_FRAGMENT;
        if (i == 5)
            return SpiritumContent.SPIRIT_GEM;
        return Items.AIR;
    }

    public void light(int flame) {
        if (level == null) return;
        ritualOwner = null;
        boundPlayer = null;
        fuelGem = ItemStack.EMPTY;
        level.setBlock(
                worldPosition, getBlockState().setValue(HexedCandleBlock.FLAME, flame), Block.UPDATE_ALL);
        changed();
        InteractionEffects.magic(level, Vec3.atCenterOf(worldPosition).add(0, .55, 0), flame == 5);
    }

    public InteractionResult light(ItemStack stack) {
        var flame = getFlameIndex(stack);
        if (flame == 0) return InteractionResult.PASS;
        light(flame);
        if (flame == 5) {
            bind(SpiritBinding.player(stack).orElse(null));
            setFuelGem(stack);
        }
        if (flame == 3) {
            if (level instanceof ServerLevel serverWorld)
                stack.hurtAndBreak(1, serverWorld, null, ignored -> {});
        } else stack.shrink(1);

        level.playSound(null, worldPosition, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1, 1);
        changed();
        return InteractionResult.SUCCESS;
    }

    public boolean claim(BlockPos owner) {
        if (flame() < 4 || ritualOwner != null && !ritualOwner.equals(owner)) return false;
        ritualOwner = owner.immutable();
        changed();
        return true;
    }

    public boolean availableFor(BlockPos owner) {
        return flame() >= 4 && (ritualOwner == null || ritualOwner.equals(owner));
    }

    public void release(BlockPos owner) {
        if (owner.equals(ritualOwner)) {
            ritualOwner = null;
            changed();
        }
    }

    public void snuff() {
        if (level == null) return;
        InteractionEffects.snuff(level, worldPosition);
        ritualOwner = null;
        boundPlayer = null;
        fuelGem = ItemStack.EMPTY;
        level.playSound(null, worldPosition, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1, 1);
        level.setBlock(
            worldPosition, getBlockState().setValue(HexedCandleBlock.FLAME, 0), Block.UPDATE_ALL);
        changed();
    }

    @SuppressWarnings("unused")
    public static void tickClient(Level world, BlockPos pos, BlockState state, CandleBlockEntity candle) {
    }
    public static void tickServer(Level world, BlockPos pos, @SuppressWarnings("unused") BlockState state, CandleBlockEntity candle) {
        int flame = candle.flame();
        if (flame == 0) return;
        if (flame == 3 && world.getGameTime() % 20 == 0) candle.setChanged();
        boolean highRitual = candle.ritualOwner != null
                && world.getBlockEntity(candle.ritualOwner) instanceof PedestalBlockEntity pedestal
                && RitualEffects.isHighRitual(pedestal.getActiveRitual());

        if (world.getGameTime() % 5 == 0 && world instanceof ServerLevel server)
            server.sendParticles(
                    flame == 5 || highRitual
                            ? SpiritumParticles.BIG_HEXFLAME
                            : flame == 2 ? ParticleTypes.SOUL_FIRE_FLAME : flame >= 4
                                    ? SpiritumParticles.HEXFLAME
                                    : ParticleTypes.FLAME,
                    pos.getX() + .5,
                    pos.getY() + .97,
                    pos.getZ() + .5,
                    flame == 5 ? 4 : 2,
                    .025,
                    .03,
                    .025,
                    0);
        if (world.getGameTime() % 40 == 0 && (flame == 1 || flame == 2)) {
            Vec3 center = Vec3.atCenterOf(pos);
            for (LivingEntity entity :
                    world.getEntitiesOfClass(
                            LivingEntity.class,
                            new AABB(pos).inflate(3),
                            e -> e.isAlive() && e.distanceToSqr(center) <= 9 && !e.isSpectator())) {
                if (flame == 1)
                    entity.igniteForSeconds(3);
                else
                    entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0,true,true));
            }
        }
        if (candle.ritualOwner != null
                && world.getGameTime() % 40 == 0
                && world.hasChunkAt(candle.ritualOwner)
                && !(world.getBlockEntity(candle.ritualOwner) instanceof PedestalBlockEntity)) {
            candle.ritualOwner = null;
            candle.changed();
        }
    }

    @Override
    protected void loadAdditional(ValueInput view) {
        super.loadAdditional(view);
        ritualOwner = view.read("RitualOwner", BlockPos.CODEC).orElse(null);
        boundPlayer = view.read("BoundPlayer", UUIDUtil.AUTHLIB_CODEC).orElse(null);
        fuelGem = view.read("FuelGem", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    protected void saveAdditional(ValueOutput view) {
        super.saveAdditional(view);
        view.storeNullable("RitualOwner", BlockPos.CODEC, ritualOwner);
        view.storeNullable("BoundPlayer", UUIDUtil.AUTHLIB_CODEC, boundPlayer);
        if (!fuelGem.isEmpty()) view.store("FuelGem", ItemStack.CODEC, fuelGem);
    }
}
