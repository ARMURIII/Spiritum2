package net.dark.spiritum.magic.alchemy;

import net.dark.spiritum.registry.SpiritumRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class VatLiquid extends FlowingFluid {

    private final Item bucket;

    public VatLiquid(Item bucket, Properties properties) {
        super(properties);
        this.bucket = bucket;
    }

    private final Holder.Reference<Fluid> registryEntry = SpiritumRegistries.VAT_LIQUID.createIntrusiveHolder(this);

    @Override
    public Holder.Reference<Fluid> builtInRegistryHolder() {
        return registryEntry;
    }

    @Override
    public FluidState getFlowing(int amount) {
        return this.defaultFluidState();
    }

    @Override
    public FluidState getSource() {
        return this.defaultFluidState();
    }

    @Override
    public ResourceKey<Item> getBucket() {
        return bucket.builtInRegistryHolder().key();
    }

    public ItemStack getPotionStack() {
        return ItemStack.EMPTY;
    }

    @Override
    public void animateTick(Level world, BlockPos pos, FluidState state, RandomSource random) {

    }

    @Nullable
    @Override
    public ParticleOptions getDripParticle() {
        return null;
    }

    @Override
    protected boolean canConvertToSource(ServerLevel world) {
        return false;
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor world, BlockPos pos, BlockState state) {
    }

    @Override
    protected void entityInside(Level world, BlockPos pos, Entity entity, InsideBlockEffectApplier handler) {
        handler.apply(InsideBlockEffectType.EXTINGUISH);
    }

    @Override
    public int getSlopeFindDistance(LevelReader world) {
        return 4;
    }

    @Override
    public BlockState createLegacyBlock(FluidState state) {
        return Blocks.WATER.defaultBlockState();
    }

    @Override
    public boolean isSource(FluidState state) {
        return true;
    }

    @Override
    public int getDropOff(LevelReader world) {
        return 1;
    }

    @Override
    public int getAmount(FluidState state) {
        return 0;
    }

    @Override
    public int getTickDelay(LevelReader world) {
        return 7;
    }

    @Override
    public boolean canBeReplacedWith(FluidState state, BlockGetter world, BlockPos pos, FluidState fluid, Direction direction) {
        return false;
    }

    @Override
    protected float getExplosionResistance() {
        return 100.0F;
    }

    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Optional.of(SoundEvents.BUCKET_FILL);
    }
}
