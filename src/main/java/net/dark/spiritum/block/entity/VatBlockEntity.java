package net.dark.spiritum.block.entity;

import net.dark.spiritum.magic.alchemy.AlchemyRecipe;
import net.dark.spiritum.magic.alchemy.LiquidPotion;
import net.dark.spiritum.magic.alchemy.VatLiquid;
import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.mixin.accessor.BucketItemAccessor;
import net.dark.spiritum.mixin.accessor.EntityAccessor;
import net.dark.spiritum.registry.SpiritumContent;
import net.dark.spiritum.registry.SpiritumRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.Optional;

@SuppressWarnings("unused")
public class VatBlockEntity extends OfferingBlockEntity {
    private int boilTicks = -1;
    private int maxBoilTicks = 40;
    private Fluid fluid = Fluids.EMPTY;
    private Fluid prevFluid;
    private volatile int color = -1;
    private float prevHeight;
    private float height;

    private float volume;

    private float prevBoilingFactor;
    private float boilingFactor;

    public VatBlockEntity(BlockPos pos, BlockState state) {
        super(SpiritumContent.VAT_ENTITY, pos, state);
    }

    public int getBoilTicks() {
        return boilTicks;
    }

    public int getColor() {
        return color;
    }

    public Fluid getFluid() {
        return Optional.ofNullable(fluid).orElse(Fluids.EMPTY);
    }

    public Fluid getPrevFluid() {
        return Optional.ofNullable(prevFluid).orElse(Fluids.EMPTY);
    }

    private int calculateColor() {
        if (offerings.isEmpty()) return 0x3F76E4;

        int red = 0, green = 0, blue = 0, total = 0;
        for (ItemStack stack : offerings) {
            int color = ingredientColor(stack.getItem());
            int count = stack.getCount();
            red += ((color >> 16) & 255) * count;
            green += ((color >> 8) & 255) * count;
            blue += (color & 255) * count;
            total += count;
        }
        return (total == 0 ? 0xFFFFFF : ((red / total) << 16) | ((green / total) << 8) | (blue / total));
    }

    private static int ingredientColor(Item item) {
        if (item == Items.REDSTONE) return 0xC73643;
        if (item == Items.GLOWSTONE_DUST || item == Items.GLOWSTONE || item == Items.HONEY_BOTTLE) return 0xE8C65B;
        if (item == Items.CHARCOAL) return 0x494253;
        if (item == SpiritumContent.SPIRIT_FRAGMENT || item == SpiritumContent.SPIRIT_GEM) return 0x8DDD64;
        if (item == Items.ROTTEN_FLESH || item == SpiritumContent.LIVING_FLESH) return 0xB67473;
        if (item == SpiritumContent.HEX_ASH || item == SpiritumContent.CALX_OF_HADES) return 0x8F70B2;
        if (item == SpiritumContent.ARGENT_INGOT) return 0xB9D5CF;
        return 0xCEC7AD;
    }

    public float getHeight(float tickDelta) {
        return Mth.lerp(tickDelta, this.prevHeight, this.height);
    }

    public float getBoilingFactor(float tickDelta) {
        return Mth.lerp(tickDelta, this.prevBoilingFactor, this.boilingFactor);
    }

    public InteractionResult fillVat(ItemStack stack, Player player, InteractionHand hand) {
        if (level == null) return InteractionResult.PASS;
        if (stack.isEmpty()) return InteractionResult.PASS; // avoid liquids that have no bucket item.
        if (fluid != Fluids.EMPTY) return InteractionResult.PASS;

        var liquid = Fluids.EMPTY;
        if (stack.getItem() instanceof BucketItem bucketItem)
            liquid = bucketItem.getContent();
        else if (SpiritumRegistries.VAT_LIQUID.stream().anyMatch(f-> stack.is(f.getBucket())))
            liquid = SpiritumRegistries.VAT_LIQUID.stream().filter(f-> stack.is(f.getBucket())).findAny().orElse(Fluids.EMPTY);

        if (liquid == Fluids.EMPTY)
            return InteractionResult.PASS;

        changed();
        boilTicks = -1;
        prevFluid = fluid;
        volume = 1000;
        fluid = liquid;
        if (fluid == Fluids.WATER)
            InteractionEffects.splash(level, worldPosition);
        if (stack.getItem() instanceof BucketItem bucketItem)
            ((BucketItemAccessor) bucketItem).spiritum$playEmptyingSound(player, level, worldPosition);
        else
            ((BucketItemAccessor)Items.WATER_BUCKET).spiritum$playEmptyingSound(player,level,worldPosition);

        color = calculateColor();
        checkValidRecipe();

        if (player != null)
            player.setItemInHand(
                hand, ItemUtils.createFilledResult(stack, player, Items.BUCKET.getDefaultInstance()));

        return InteractionResult.SUCCESS;
    }

    public InteractionResult incrementVat(ItemStack stack, Player player, InteractionHand hand) { // when a potion is used
        if (level == null) return InteractionResult.PASS;
        if (stack.get(DataComponents.POTION_CONTENTS) == null) return InteractionResult.PASS;
        if (LiquidPotion.ofFluid(fluid) != null && !stack.get(DataComponents.POTION_CONTENTS).is(LiquidPotion.ofFluid(fluid))) return InteractionResult.PASS;
        if (volume+333.33f > 1000) return InteractionResult.PASS;
        volume+=333.33f;
        prevFluid = fluid;
        fluid = LiquidPotion.ofPotion(stack.get(DataComponents.POTION_CONTENTS).potion().orElse(Potions.WATER));
        color = calculateColor();
        level.playLocalSound(worldPosition,SoundEvents.BOTTLE_EMPTY,SoundSource.BLOCKS,1f,1f,true);
        level.gameEvent(null, GameEvent.FLUID_PICKUP, worldPosition);
        if (player != null)
            player.setItemInHand(
                hand, ItemUtils.createFilledResult(stack, player, Items.GLASS_BOTTLE.getDefaultInstance()));
        changed();
        return InteractionResult.SUCCESS;
    }

    public InteractionResult decrementVat(ItemStack stack, Player player, InteractionHand hand) { // when a glass bottle is used
        if (level == null) return InteractionResult.PASS;
        if (!(fluid instanceof VatLiquid vatLiquid)) return InteractionResult.PASS;
        if (volume < 333.33f) return InteractionResult.PASS;
        volume-=333.33f;
        level.playLocalSound(worldPosition,SoundEvents.BOTTLE_FILL,SoundSource.BLOCKS,1f,1f,true);
        level.gameEvent(null, GameEvent.FLUID_PICKUP, worldPosition);
        if (player != null)
            player.setItemInHand(
                hand, ItemUtils.createFilledResult(stack, player,
                    vatLiquid.getPotionStack()
                )
            );
        if (volume <= 0.1)
            emptyVat();
        changed();
        return InteractionResult.SUCCESS;
    }

    public InteractionResult emptyVat(ItemStack stack, Player player, InteractionHand hand) {
        if (level == null) return InteractionResult.PASS;
        if (fluid == Fluids.EMPTY) return InteractionResult.PASS;
        if (Math.round(volume) != 1000) return InteractionResult.PASS;
        if (fluid.defaultFluidState().isEmpty()) return InteractionResult.PASS;

        emptyVat();
        if (prevFluid.getPickupSound().isPresent())
            level.playLocalSound(worldPosition,prevFluid.getPickupSound().get(),SoundSource.BLOCKS,1f,1f,true);
        level.gameEvent(null, GameEvent.FLUID_PICKUP, worldPosition);
        if (player != null)
            player.setItemInHand(
                hand, ItemUtils.createFilledResult(stack, player, new ItemStack(BuiltInRegistries.ITEM.getValue(prevFluid.getBucket()))));
        return InteractionResult.SUCCESS;
    }

    private void emptyVat() {
        changed();
        boilTicks = -1;
        prevFluid = fluid;
        fluid = Fluids.EMPTY;
        volume = 0;
        dropAll();
    }

    public void insert(ItemStack stack, Player player) {
        if (!canInsert(stack)) return;
        if (level == null) return;
        int amount = player == null || player.isShiftKeyDown() ? stack.getCount() : 1;
        add(stack.copyWithCount(amount));
        if (player != null && !player.isCreative()) stack.shrink(amount);
        InteractionEffects.offering(level, worldPosition);
        checkValidRecipe();
        level.playSound(
            null,
            worldPosition,
            SoundEvents.GENERIC_SPLASH,
            SoundSource.BLOCKS,
            0.25f,
            0.8f
        );
        color = calculateColor();
        changed();
    }

    public void checkValidRecipe() {
        if (Math.round(volume) != 1000) return;

        var recipes =
            getLevel() instanceof ServerLevel server ?
            server.recipeAccess().getAllOfType(AlchemyRecipe.TYPE) :
            getLevel() instanceof ClientLevel client ?
            client.recipeAccess().getSynchronizedRecipes().getAllOfType(AlchemyRecipe.TYPE) :
            new ArrayList<RecipeHolder<AlchemyRecipe>>();

        for (RecipeHolder<AlchemyRecipe> entry : recipes) {
            if (entry.value().matches(offerings) && entry.value().fluid() == fluid)
                boilTicks = maxBoilTicks = entry.value().duration();
        }
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean canInsert(ItemStack stack) {
        if (level instanceof ServerLevel server) {
            var recipes = server.recipeAccess().getAllOfType(AlchemyRecipe.TYPE);

            return recipes.stream().filter(recipe -> recipe.value().fluid() == getFluid())
                .anyMatch(r -> r.value().inputs().stream()
                    .anyMatch(input -> input.ingredient().test(stack)));
        }
        if (level instanceof ClientLevel client) {
            var recipes = client.recipeAccess().getSynchronizedRecipes().getAllOfType(AlchemyRecipe.TYPE);

            return recipes.stream().filter(recipe -> recipe.value().fluid() == getFluid())
                .anyMatch(r -> r.value().inputs().stream()
                    .anyMatch(input -> input.ingredient().test(stack)));
        }
        return false;
    }

    public static void tickClient(Level world, BlockPos pos, BlockState state, VatBlockEntity vat) {
        vat.prevHeight = vat.height;

        if (vat.fluid != Fluids.EMPTY)
            vat.height = Mth.lerp(0.25f,vat.height,vat.volume/1000);
        else
            vat.height = Mth.lerp(0.5f,vat.height,0f);
        if (vat.height < 1E-5)
            vat.height = 0f;

        vat.prevBoilingFactor = vat.boilingFactor;

        if (vat.boilTicks == 0)
            vat.boilTicks = -1;

        if (vat.boilTicks>0) vat.boilTicks--;

        vat.boilingFactor = Math.max(1E-4f,Mth.lerp(0.5f,vat.boilingFactor,vat.boilTicks == -1 ? 1 : vat.boilTicks/(float)vat.maxBoilTicks));

        if (vat.fluid != Fluids.EMPTY) {
            RandomSource random = world.getRandom();
            if (world.getGameTime() % 20 == 0) {
                world.addParticle(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    pos.getX() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
                    pos.getY() + random.nextDouble(),
                    pos.getZ() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
                    0.0,
                    0.04,
                    0.0
                );
            }

            if (world.getGameTime() % Math.max(1,Math.round(5L * vat.boilingFactor)) == 0 && LiquidPotion.ofFluid(vat.fluid) != null) {
                world.addParticle(
                    ParticleTypes.BUBBLE_POP,
                    pos.getX() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
                    pos.getY() + 0.4 + (0.4 * vat.height),
                    pos.getZ() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
                    0,
                    .05,
                    0
                );
                world.playLocalSound(
                    pos,
                    SoundEvents.BUBBLE_COLUMN_BUBBLE_POP,
                    SoundSource.BLOCKS,
                    Math.min(1f,.3f/vat.boilingFactor),
                    Math.max(.5f,Mth.sqrt(vat.boilingFactor)),
                    true
                );
            }
        }
    }

    public static void tickServer(Level world, BlockPos pos, BlockState state, VatBlockEntity vat) {
        if (vat.fluid == Fluids.EMPTY) return;
        ServerLevel server = (ServerLevel) world;
        AABB opening =
                new AABB(
                        pos.getX() + .12,
                        pos.getY() + .25,
                        pos.getZ() + .12,
                        pos.getX() + .88,
                        pos.getY() + 1,
                        pos.getZ() + .88);

        for (Entity entity :
                world.getEntitiesOfClass(
                        Entity.class, opening, Entity::isAlive)) {
            // Accept only ingredients of at least one known recipe; accidental tools are safe.
            if (entity instanceof ItemEntity itemEntity && !itemEntity.getItem().isEmpty()){
                ItemStack stack = itemEntity.getItem();
                if (!vat.canInsert(stack)) continue;
                vat.insert(stack.copy(), null);
                entity.discard();
            }
            if (vat.fluid != Fluids.EMPTY && !entity.isRemoved()) {
                vat.fluid.defaultFluidState().entityInside(world,pos,entity,((EntityAccessor)entity).spiritum$getCollisionHandler());
                ((EntityAccessor)entity).spiritum$getCollisionHandler().applyAndClear(entity);
            }
        }
        if (vat.getBoilTicks() == -1)
            return;

        if (vat.boilTicks == 0) { // craft is finished
            var recipes = server.recipeAccess().getAllOfType(AlchemyRecipe.TYPE);
            for (var entry : recipes) {
                if (entry.value().matches(vat.offerings) && entry.value().fluid() == vat.fluid) {
                    entry.value().consume(vat.offerings);
                    InteractionEffects.magic(world, Vec3.atCenterOf(pos).add(0, .5, 0), true);
                    vat.emptyVat();
                    var result = entry.value().result();
                    if (result.left().isPresent()){
                        ItemEntity itemEntity =
                            new ItemEntity(
                                world,
                                pos.getX() + .5,
                                pos.getY() + .65,
                                pos.getZ() + .5,
                                result.left().get());
                        itemEntity.setDeltaMovement(0, .16, 0);
                        world.addFreshEntity(itemEntity);
                    }
                    if (result.right().isPresent()){
                        vat.volume = 1000;
                        vat.fluid = result.right().get();
                    }
                    for (ItemStack byproduct : entry.value().byproducts())
                        world.addFreshEntity(
                            new ItemEntity(
                                world,
                                pos.getX() + .5,
                                pos.getY() + 1,
                                pos.getZ() + .5,
                                byproduct.copy()));
                    server.sendParticles(
                        ParticleTypes.ENCHANT,
                        pos.getX() + .5,
                        pos.getY() + 1,
                        pos.getZ() + .5,
                        25,
                        .25,
                        .25,
                        .25,
                        .1
                    );
                    world.playSound(
                        null,
                        pos,
                        SoundEvents.BREWING_STAND_BREW,
                        SoundSource.BLOCKS,
                        1,
                        1
                    );
                }
            }
        }

        if (vat.boilTicks>0) vat.boilTicks--;
    }

    @Override
    protected void loadAdditional(ValueInput view) {
        super.loadAdditional(view);
        boilTicks = view.getIntOr("BoilTicks", -1);
        volume = view.getFloatOr("Volume", 0);
        fluid = Optional.of(SpiritumRegistries.VAT_LIQUID.getValue(Identifier.tryParse(view.getStringOr("Fluid","")))).orElse(Fluids.EMPTY);
        prevFluid = Optional.of(SpiritumRegistries.VAT_LIQUID.getValue(Identifier.tryParse(view.getStringOr("PrevFluid","")))).orElse(fluid);
        color = view.getIntOr("Color",-1);
        if (level != null && level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(ValueOutput view) {
        super.saveAdditional(view);
        view.putInt("BoilTicks", boilTicks);
        view.putInt("Color", color);
        view.putFloat("Volume", volume);
        view.putString("Fluid", SpiritumRegistries.VAT_LIQUID.getKey(fluid).toString());
        view.putString("PrevFluid", SpiritumRegistries.VAT_LIQUID.getKey(prevFluid).toString());
    }
}
