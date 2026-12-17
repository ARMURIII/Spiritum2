package net.dark.spiritum.entity;

import net.dark.spiritum.magic.resonance.Resonance;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class SingingRodEntity extends PathfinderMob {
    private static final EntityDataAccessor<String> GROUP =
            SynchedEntityData.defineId(SingingRodEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> SEALED =
            SynchedEntityData.defineId(SingingRodEntity.class, EntityDataSerializers.BOOLEAN);
    private UUID owner;

    public SingingRodEntity(EntityType<? extends SingingRodEntity> type, Level world) {
        super(type, world);
        setPersistenceRequired();
        Resonance.watch(this);
    }

    public static AttributeSupplier.Builder attributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 4)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.MOVEMENT_SPEED, 0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(GROUP, "");
        builder.define(SEALED, false);
    }

    public void assign(UUID owner, String group) {
        this.owner = owner;
        entityData.set(GROUP, group);
    }

    public UUID owner() {
        return owner;
    }

    public String group() {
        return entityData.get(GROUP);
    }

    public boolean sealed() {
        return entityData.get(SEALED);
    }

    public void seal() {
        entityData.set(SEALED, true);
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel server
                && !group().isEmpty()
                && server.getDataStorage()
                        .computeIfAbsent(net.dark.spiritum.magic.resonance.DissolvedRodGroups.TYPE)
                        .contains(group())) {
            discard();
            return;
        }
        setNoGravity(true);
        setDeltaMovement(0, 0, 0);
        super.tick();
        setDeltaMovement(0, 0, 0);
        Resonance.watch(this);
    }

    @Override
    protected void customServerAiStep(ServerLevel world) {
        super.customServerAiStep(world);
        getNavigation().stop();
        setDeltaMovement(0, 0, 0);
        if (tickCount % 10 == 0) Resonance.particles(world, this);
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        super.die(source);
        Resonance.dissolve(this);
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.AMETHYST_BLOCK.breakSound().get().value();
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.AMETHYST_BLOCK.breakSound().get().value();
    }

    @Override
    public void makePoofParticles() {
    }

    @Override
    public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
        amount = Math.min(2f,amount);
        this.noActionTime = 0;
        boolean sendDamage = true;

        if (this.invulnerableTime > 10.0F && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
            if (amount <= this.lastHurt)
                return false;
            this.actuallyHurt(world, source, amount - this.lastHurt);
            this.lastHurt = amount;
            sendDamage = false;
        } else {
            this.lastHurt = amount;
            this.invulnerableTime = 20;
            this.actuallyHurt(world, source, amount);
            this.hurtDuration = 10;
            this.hurtTime = this.hurtDuration;
        }

        if (sendDamage)
            world.broadcastDamageEvent(this, source);

        if (this.isDeadOrDying())
            this.die(source);
        else if (sendDamage)
            this.playHurtSound(source);

        if (source.getEntity() instanceof ServerPlayer serverPlayer)
            CriteriaTriggers.PLAYER_HURT_ENTITY.trigger(serverPlayer, this, source, amount, amount, false);
        return true;
    }

    @Override
    public boolean attackable() {
        return false;
    }

    @Override
    public void move(MoverType type, net.minecraft.world.phys.Vec3 movement) {}

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(Entity entity) {}

    @Override
    protected void doPush(Entity entity) {}

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        if (owner != null) view.putString("RodOwner", owner.toString());
        view.putString("RodGroup", group());
        view.putBoolean("RodSealed", sealed());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        try {
            owner = UUID.fromString(view.getStringOr("RodOwner", ""));
        } catch (IllegalArgumentException ignored) {
            owner = null;
        }
        entityData.set(GROUP, view.getStringOr("RodGroup", ""));
        entityData.set(SEALED, view.getBooleanOr("RodSealed", false));
    }
}
