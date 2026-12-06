package net.dark.spiritum.block.entity;

import net.dark.spiritum.block.HexedCandleBlock;
import net.dark.spiritum.item.SpiritBinding;
import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.magic.visual.RitualEffects;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.UUID;

public class CandleBlockEntity extends BlockEntity {
    private BlockPos ritualOwner;
    private UUID boundPlayer;
    private ItemStack fuelGem = ItemStack.EMPTY;

    public ItemStack getFuelGem() { return fuelGem.copy(); }
    public void setFuelGem(ItemStack gem) { fuelGem = gem.copyWithCount(1); markDirty(); }

    public CandleBlockEntity(BlockPos pos, BlockState state) {
        super(SpiritumContent.CANDLE_ENTITY, pos, state);
    }

    public int flame() {
        return getCachedState().get(HexedCandleBlock.FLAME);
    }

    public UUID getBoundPlayer() {
        return boundPlayer;
    }

    public void bind(UUID player) {
        boundPlayer = player;
        changed();
    }

    public void changed() {
        markDirty();
        if (world != null)
            world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
    }

    @Override
    public BlockEntityUpdateS2CPacket toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup lookup) {
        return createNbt(lookup);
    }

    public static int getFlameIndex(ItemStack stack) {
        if (stack.isOf(Items.BLAZE_POWDER))
            return 1;
        if (stack.isOf(Items.SOUL_SOIL))
            return 2;
        if (stack.isOf(Items.FLINT_AND_STEEL))
            return 3;
        if (stack.isOf(SpiritumContent.SPIRIT_FRAGMENT))
            return 4;
        if (stack.isOf(SpiritumContent.SPIRIT_GEM))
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
        if (world == null) return;
        ritualOwner = null;
        boundPlayer = null;
        fuelGem = ItemStack.EMPTY;
        world.setBlockState(
                pos, getCachedState().with(HexedCandleBlock.FLAME, flame), Block.NOTIFY_ALL);
        changed();
        InteractionEffects.magic(world, Vec3d.ofCenter(pos).add(0, .55, 0), flame == 5);
    }

    public ActionResult light(ItemStack stack) {
        var flame = getFlameIndex(stack);
        if (flame == 0) return ActionResult.PASS;
        light(flame);
        if (flame == 5) {
            bind(SpiritBinding.player(stack).orElse(null));
            setFuelGem(stack);
        }
        if (flame == 3) {
            if (world instanceof ServerWorld serverWorld)
                stack.damage(1, serverWorld, null, ignored -> {});
        } else stack.decrement(1);

        world.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1, 1);
        changed();
        return ActionResult.SUCCESS;
    }

    public boolean claim(BlockPos owner) {
        if (flame() < 4 || ritualOwner != null && !ritualOwner.equals(owner)) return false;
        ritualOwner = owner.toImmutable();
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
        if (world == null) return;
        InteractionEffects.snuff(world, pos);
        ritualOwner = null;
        boundPlayer = null;
        fuelGem = ItemStack.EMPTY;
        world.playSound(null, pos, SoundEvents.BLOCK_CANDLE_EXTINGUISH, SoundCategory.BLOCKS, 1, 1);
        world.setBlockState(
            pos, getCachedState().with(HexedCandleBlock.FLAME, 0), Block.NOTIFY_ALL);
        changed();
    }

    @SuppressWarnings("unused")
    public static void tickClient(World world, BlockPos pos, BlockState state, CandleBlockEntity candle) {
    }
    public static void tickServer(World world, BlockPos pos, @SuppressWarnings("unused") BlockState state, CandleBlockEntity candle) {
        int flame = candle.flame();
        if (flame == 0) return;
        if (flame == 3 && world.getTime() % 20 == 0) candle.markDirty();
        boolean highRitual = candle.ritualOwner != null
                && world.getBlockEntity(candle.ritualOwner) instanceof PedestalBlockEntity pedestal
                && RitualEffects.isHighRitual(pedestal.getActiveRitual());

        if (world.getTime() % 5 == 0 && world instanceof ServerWorld server)
            server.spawnParticles(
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
        if (world.getTime() % 40 == 0 && (flame == 1 || flame == 2)) {
            Vec3d center = Vec3d.ofCenter(pos);
            for (LivingEntity entity :
                    world.getEntitiesByClass(
                            LivingEntity.class,
                            new Box(pos).expand(3),
                            e -> e.isAlive() && e.squaredDistanceTo(center) <= 9 && !e.isSpectator())) {
                if (flame == 1)
                    entity.setOnFireFor(3);
                else
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 0,true,true));
            }
        }
        if (candle.ritualOwner != null
                && world.getTime() % 40 == 0
                && world.isChunkLoaded(candle.ritualOwner)
                && !(world.getBlockEntity(candle.ritualOwner) instanceof PedestalBlockEntity)) {
            candle.ritualOwner = null;
            candle.changed();
        }
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        ritualOwner = view.read("RitualOwner", BlockPos.CODEC).orElse(null);
        boundPlayer = view.read("BoundPlayer", Uuids.CODEC).orElse(null);
        fuelGem = view.read("FuelGem", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        view.putNullable("RitualOwner", BlockPos.CODEC, ritualOwner);
        view.putNullable("BoundPlayer", Uuids.CODEC, boundPlayer);
        if (!fuelGem.isEmpty()) view.put("FuelGem", ItemStack.CODEC, fuelGem);
    }
}
