package net.dark.spiritum.entity;

import java.util.Comparator;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public abstract class OwnedDemonEntity extends PathfinderMob {
    private static final EntityDataAccessor<String> OWNER =
            SynchedEntityData.defineId(OwnedDemonEntity.class, EntityDataSerializers.STRING);

    protected OwnedDemonEntity(EntityType<? extends OwnedDemonEntity> type, Level world) {
        super(type, world);
        setPersistenceRequired();
        if (isFlyingDemon()) {
            setNoGravity(true);
            moveControl = new FlyingMoveControl(this, 20, true);
        }
    }

    protected boolean isFlyingDemon() {
        return false;
    }

    @Override
    protected PathNavigation createNavigation(Level world) {
        if (isFlyingDemon()) {
            FlyingPathNavigation navigation = new FlyingPathNavigation(this, world);
            navigation.setCanFloat(true);
            return navigation;
        }
        return super.createNavigation(world);
    }

    public static AttributeSupplier.Builder attributes(double health, double attack) {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.ATTACK_DAMAGE, attack)
                .add(Attributes.MOVEMENT_SPEED, .3)
                .add(Attributes.FLYING_SPEED, .45)
                .add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER, "");
    }

    public UUID getOwnerUuid() {
        try {
            String value = entityData.get(OWNER);
            return value.isEmpty() ? null : UUID.fromString(value);
        } catch (IllegalArgumentException badData) {
            return null;
        }
    }

    public void setOwnerUuid(UUID id) {
        entityData.set(OWNER, id == null ? "" : id.toString());
        setPersistenceRequired();
    }

    public Player getOwner() {
        UUID id = getOwnerUuid();
        return id == null ? null : level().getPlayerByUUID(id);
    }

    public boolean allied(LivingEntity target) {
        UUID owner = getOwnerUuid();
        return target == this
                || owner != null
                        && (owner.equals(target.getUUID())
                                || target instanceof OwnedDemonEntity demon
                                        && owner.equals(demon.getOwnerUuid())
                                || target instanceof TamableAnimal tame
                                        && tame.getOwner() != null
                                        && owner.equals(tame.getOwner().getUUID()));
    }

    protected LivingEntity combatTarget(Player owner) {
        LivingEntity target = getTarget();
        if (target != null
                && target.isAlive()
                && !allied(target)
                && target.distanceToSqr(owner) < 4096
                && (!(target instanceof Player)
                        || !(level() instanceof ServerLevel server)
                        || server.isPvpAllowed())) return target;
        target = owner.tickCount - owner.getLastHurtMobTimestamp() <= 200 ? owner.getLastHurtMob() : null;
        if (target == null || !target.isAlive())
            target = owner.tickCount - owner.getLastHurtByMobTimestamp() <= 200 ? owner.getLastHurtByMob() : null;
        if (target == null || !target.isAlive())
            target = tickCount - getLastHurtByMobTimestamp() <= 200 ? getLastHurtByMob() : null;
        if (target == null || !target.isAlive() || allied(target)) {
            target =
                    level()
                            .getEntitiesOfClass(
                                    Mob.class,
                                    owner.getBoundingBox().inflate(12),
                                    m ->
                                            m.isAlive()
                                                    && m.getType().getCategory()
                                                            == MobCategory.MONSTER
                                                    && !allied(m))
                            .stream()
                            .min(Comparator.comparingDouble(m -> m.distanceToSqr(owner)))
                            .orElse(null);
        }
        if (target != null && allied(target)) target = null;
        if (target instanceof Player
                && level() instanceof ServerLevel server
                && !server.isPvpAllowed()) target = null;
        setTarget(target);
        return target;
    }

    protected void approach(Vec3 destination, double speed) {
        if (tickCount % 10 == 0 || getNavigation().isDone())
            getNavigation().moveTo(getNavigation().createPath(destination.x, destination.y, destination.z, 0), speed);
        getLookControl().setLookAt(destination.x, destination.y, destination.z);
    }

    protected void follow(Player owner) {
        double distance = distanceToSqr(owner);
        if (distance > 576) {
            BlockPos candidate = owner.blockPosition().offset(2, isFlyingDemon() ? 1 : 0, 0);
            Vec3 location = Vec3.atBottomCenterOf(candidate);
            if (level()
                    .noCollision(
                            this, getBoundingBox().move(location.subtract(position())))) {
                snapTo(location.x, location.y, location.z, getYRot(), getXRot());
                getNavigation().stop();
                return;
            }
        }
        double angle = tickCount * .025 + (getId() % 8) * Math.PI / 4;
        Vec3 destination =
                isFlyingDemon()
                        ? owner.position()
                                .add(
                                        Math.cos(angle) * 1.8,
                                        1.1 + Math.sin(angle) * .2,
                                        Math.sin(angle) * 1.8)
                        : owner.position();
        if (isFlyingDemon() || distance > 4) approach(destination, 1.1);
        else getNavigation().stop();
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (getOwnerUuid() == null && player.isCreative()) {
            if (!level().isClientSide()) {
                setOwnerUuid(player.getUUID());

            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean removeWhenFarAway(double distanceSquared) {
        return false;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return !isFlyingDemon() && super.causeFallDamage(distance, multiplier, source);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        view.storeNullable("SpiritumOwner", UUIDUtil.AUTHLIB_CODEC, getOwnerUuid());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        setOwnerUuid(view.read("SpiritumOwner", UUIDUtil.AUTHLIB_CODEC).orElse(null));
    }
}
