package net.dark.spiritum.entity;

import net.dark.spiritum.registry.SpiritumEntities;
import net.dark.spiritum.registry.SpiritumParticles;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class LeechDemonEntity extends OwnedDemonEntity {
    private static final EntityDataAccessor<Boolean> LATCHED =
            SynchedEntityData.defineId(LeechDemonEntity.class, EntityDataSerializers.BOOLEAN);
    private LivingEntity latchedTarget;
    private int drainTicks;
    private int latchCooldown;

    public LeechDemonEntity(EntityType<? extends LeechDemonEntity> type, Level world) {
        super(type, world);
    }

    @Override
    protected boolean isFlyingDemon() {
        return true;
    }

    public boolean isLatched() {
        return entityData.get(LATCHED);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(Entity entity) {}

    @Override
    protected void doPush(Entity entity) {
        // LivingEntity otherwise asks the other entity to push both apart.
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LATCHED, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server) || !isAlive()) return;
        if (tickCount % 5 == 0) server.sendParticles(SpiritumParticles.HEXFLAME, getX(), getY() + .2, getZ(), 2, .1, .1, .1, 0);
        if (latchCooldown > 0) latchCooldown--;
        var owner = getOwner();
        if (owner == null || !owner.isAlive()) {
            unlatch();
            getNavigation().stop();
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        LivingEntity target = combatTarget(owner);
        if (latchedTarget != null
                && (target != latchedTarget || !latchedTarget.isAlive() || allied(latchedTarget)))
            unlatch();
        if (latchedTarget != null) {
            getNavigation().stop();
            setDeltaMovement(Vec3.ZERO);
            Vec3 anchor =
                    latchedTarget
                            .position()
                            .add(0, Math.min(1, latchedTarget.getBbHeight() * .65), 0);
            snapTo(anchor.x, anchor.y, anchor.z, getYRot(), getXRot());
            if (++drainTicks >= 100) {
                drainTicks = 0;
                if (latchedTarget.hurtServer(
                        server, DemonDamage.source(server, DemonDamage.LEECH, this), 2f)) {
                    SpiritEnergyEntity orb =
                            SpiritumEntities.SPIRIT_ENERGY.create(server, EntitySpawnReason.TRIGGERED);
                    if (orb != null) {
                        orb.setOwnerUuid(getOwnerUuid());
                        orb.snapTo(anchor.x + .4, anchor.y + .2, anchor.z, 0, 0);
                        server.addFreshEntity(orb);
                    }
                }
            }
        } else if (target != null) {
            approach(target.position().add(0, target.getBbHeight() * .5, 0), 1.4);
            if (latchCooldown == 0 && distanceToSqr(target) <= 2.25 && hasLineOfSight(target)) {
                latchedTarget = target;
                entityData.set(LATCHED, true);
                drainTicks = 0;
                getNavigation().stop();
            }
        } else follow(owner);
    }

    private void unlatch() {
        latchedTarget = null;
        entityData.set(LATCHED, false);
        drainTicks = 0;
    }

    @Override
    public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
        boolean damaged = super.hurtServer(world, source, amount);
        if (damaged) {
            unlatch();
            latchCooldown = 40;
            setDeltaMovement(getDeltaMovement().add(0, .15, 0));
        }
        return damaged;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        view.putInt("LatchCooldown", latchCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        latchCooldown = view.getIntOr("LatchCooldown", 0);
        unlatch();
    }
}
