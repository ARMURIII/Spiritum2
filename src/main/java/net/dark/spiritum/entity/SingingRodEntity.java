package net.dark.spiritum.entity;

import net.dark.spiritum.magic.resonance.Resonance;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.world.World;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class SingingRodEntity extends PathAwareEntity {
    private static final TrackedData<String> GROUP =
            DataTracker.registerData(SingingRodEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Boolean> SEALED =
            DataTracker.registerData(SingingRodEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private UUID owner;

    public SingingRodEntity(EntityType<? extends SingingRodEntity> type, World world) {
        super(type, world);
        setPersistent();
        Resonance.watch(this);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return createMobAttributes()
                .add(EntityAttributes.MAX_HEALTH, 10)
                .add(EntityAttributes.ARMOR, 15)
                .add(EntityAttributes.MOVEMENT_SPEED, 0)
                .add(EntityAttributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(GROUP, "");
        builder.add(SEALED, false);
    }

    public void assign(UUID owner, String group) {
        this.owner = owner;
        dataTracker.set(GROUP, group);
    }

    public UUID owner() {
        return owner;
    }

    public String group() {
        return dataTracker.get(GROUP);
    }

    public boolean sealed() {
        return dataTracker.get(SEALED);
    }

    public void seal() {
        dataTracker.set(SEALED, true);
    }

    @Override
    public void tick() {
        if (getEntityWorld() instanceof ServerWorld server
                && !group().isEmpty()
                && server.getPersistentStateManager()
                        .getOrCreate(net.dark.spiritum.magic.resonance.DissolvedRodGroups.TYPE)
                        .contains(group())) {
            discard();
            return;
        }
        setNoGravity(true);
        setVelocity(0, 0, 0);
        super.tick();
        setVelocity(0, 0, 0);
        Resonance.watch(this);
    }

    @Override
    protected void mobTick(ServerWorld world) {
        super.mobTick(world);
        getNavigation().stop();
        setVelocity(0, 0, 0);
        if (age % 10 == 0) Resonance.particles(world, this);
    }

    @Override
    public void onDeath(net.minecraft.entity.damage.DamageSource source) {
        super.onDeath(source);
        Resonance.dissolve(this);
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK;
    }

    @Override
    public void addDeathParticles() {
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        if (this.isInvulnerableTo(world, source)) {
            return false;
        } else if (this.isDead()) {
            return false;
        } else if (source.isIn(DamageTypeTags.IS_FIRE) && this.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) {
            return false;
        } else {
            if (this.isSleeping()) {
                this.wakeUp();
            }

            this.despawnCounter = 0;
            if (amount < 0.0F) {
                amount = 0.0F;
            }

            float g = this.getDamageBlockedAmount(world, source, amount);
            amount -= g;
            boolean bl = g > 0.0F;

            if (Float.isNaN(amount) || Float.isInfinite(amount)) {
                amount = Float.MAX_VALUE;
            }

            boolean bl2 = true;
            if (this.timeUntilRegen > 10.0F && !source.isIn(DamageTypeTags.BYPASSES_COOLDOWN)) {
                if (amount <= this.lastDamageTaken) {
                    return false;
                }

                this.applyDamage(world, source, amount - this.lastDamageTaken);
                this.lastDamageTaken = amount;
                bl2 = false;
            } else {
                this.lastDamageTaken = amount;
                this.timeUntilRegen = 20;
                this.applyDamage(world, source, amount);
                this.maxHurtTime = 10;
                this.hurtTime = this.maxHurtTime;
            }
            if (bl2)
                world.sendEntityDamage(this, source);

            if (this.isDead())
                    this.onDeath(source);
            else if (bl2)
                this.playHurtSound(source);


            boolean bl3 = !bl || amount > 0.0F;

            if (source.getAttacker() instanceof ServerPlayerEntity serverPlayer)
                Criteria.PLAYER_HURT_ENTITY.trigger(serverPlayer, this, source, amount, amount, bl);


            return bl3;
        }
    }

    @Override
    public boolean isMobOrPlayer() {
        return false;
    }

    @Override
    public void move(MovementType type, net.minecraft.util.math.Vec3d movement) {}

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void pushAwayFrom(Entity entity) {}

    @Override
    protected void pushAway(Entity entity) {}

    @Override
    public boolean canImmediatelyDespawn(double distance) {
        return false;
    }

    @Override
    protected void writeCustomData(WriteView view) {
        super.writeCustomData(view);
        if (owner != null) view.putString("RodOwner", owner.toString());
        view.putString("RodGroup", group());
        view.putBoolean("RodSealed", sealed());
    }

    @Override
    protected void readCustomData(ReadView view) {
        super.readCustomData(view);
        try {
            owner = UUID.fromString(view.getString("RodOwner", ""));
        } catch (IllegalArgumentException ignored) {
            owner = null;
        }
        dataTracker.set(GROUP, view.getString("RodGroup", ""));
        dataTracker.set(SEALED, view.getBoolean("RodSealed", false));
    }
}
