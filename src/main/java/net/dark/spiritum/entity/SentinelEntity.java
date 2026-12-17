package net.dark.spiritum.entity;

import net.dark.spiritum.magic.ritual.fixed.Vigilance;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;

public class SentinelEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> ATTACK =
            SynchedEntityData.defineId(SentinelEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ACTIVE =
            SynchedEntityData.defineId(SentinelEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK_TICKS =
            SynchedEntityData.defineId(SentinelEntity.class, EntityDataSerializers.INT);
    private int cooldown, attackTicks;
    private boolean thrustHit;
    private UUID defendedPlayer;
    private Vec3 thrustDirection = Vec3.ZERO;
    private Vec3 home;
    private float homeYaw;
    private static final double THRUST_SPEED = 1.55 * 1.5;
    public static final int SLASH_DURATION = 13;
    public static final int THRUST_DURATION = 29;
    public static final int AWAKEN_DURATION = 13;
    private static final int THRUST_START = 13;
    private static final int THRUST_END = 20;

    public SentinelEntity(EntityType<? extends SentinelEntity> type, Level world) {
        super(type, world);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40)
                .add(Attributes.ARMOR, 20)
                .add(Attributes.ARMOR_TOUGHNESS, 12)
                .add(Attributes.ATTACK_DAMAGE, 12)
                .add(Attributes.MOVEMENT_SPEED, .20)
                .add(Attributes.FOLLOW_RANGE, 50)
                .add(Attributes.KNOCKBACK_RESISTANCE, .5);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACK, 0);
        builder.define(ACTIVE, false);
        builder.define(ATTACK_TICKS, 0);
    }

    public boolean isAwake() {
        return entityData.get(ACTIVE);
    }

    public int attackPose() {
        return entityData.get(ATTACK);
    }

    public int attackRemaining() {
        return entityData.get(ATTACK_TICKS);
    }

    public void defend(LivingEntity attacker, UUID player) {
        if (Vigilance.permits(this, attacker, player)) {
            defendedPlayer = player;
            setTarget(attacker);
            entityData.set(ACTIVE, true);
        }
    }

    public void setHome(Vec3 position, float yaw) {
        home = position;
        homeYaw = yaw;
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown() && !player.isSpectator() && !isRemoved()) {
            if (!level().isClientSide()) {
                if (Vigilance.permits(this, null, player.getUUID())) {
                    player.getInventory().placeItemBackInInventory(new ItemStack(SpiritumContent.SENTINEL), Prediction.PREDICTED);
                    discard();
                } else if (Vigilance.active(this.level(), this.blockPosition()) == null) {
                    player.getInventory().placeItemBackInInventory(new ItemStack(SpiritumContent.SENTINEL), Prediction.PREDICTED);
                    discard();

                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private void returnHome() {
        if (position().distanceToSqr(home) > .04) {
            entityData.set(ACTIVE, true);
            if (position().distanceToSqr(home) <= 1) {
                getNavigation().stop();
                getMoveControl().setWantedPosition(home.x, home.y, home.z, 1);
            } else getNavigation().moveTo(home.x, home.y, home.z, 0, 1);
            getLookControl().setLookAt(home.x, home.y + getEyeHeight(), home.z);
            return;
        }
        getNavigation().stop();
        setDeltaMovement(0, getDeltaMovement().y, 0);
        float yaw = Mth.approachDegrees(getYRot(), homeYaw, 10);
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
        entityData.set(ACTIVE, false);
    }

    @Override
    protected void customServerAiStep(ServerLevel world) {
        super.customServerAiStep(world);
        if (home == null) setHome(position(), getYRot());
        LivingEntity target = getTarget();
        if (target == null
                || !target.isAlive()
                || target.level() != world
                || !Vigilance.permits(this, target, defendedPlayer)) {
            setTarget(null);
            entityData.set(ATTACK, 0);
            attackTicks = 0;
            entityData.set(ATTACK_TICKS, 0);
            defendedPlayer = null;
            returnHome();
            return;
        }
        getLookControl().setLookAt(target, 30, 30);
        if (cooldown > 0) cooldown--;
        double distance = distanceToSqr(target);
        if (attackTicks > 0) {
            attackTicks--;
            entityData.set(ATTACK_TICKS, attackTicks);
            int elapsed = THRUST_DURATION - attackTicks;
            boolean thrusting =
                    attackPose() == 2 && elapsed >= THRUST_START && elapsed < THRUST_END;
            if (thrusting && !thrustHit) {
                setDeltaMovement(thrustDirection.scale(THRUST_SPEED).add(0, getDeltaMovement().y, 0));
                needsSync = true;
            } else setDeltaMovement(0, getDeltaMovement().y, 0);
            if (attackPose() == 1
                    && attackTicks == SLASH_DURATION - 9
                    && distance <= 6.25
                    && hasLineOfSight(target)) hit(world, target, 12, .8);
            if (thrusting
                    && !thrustHit
                    && getBoundingBox().inflate(.4).intersects(target.getBoundingBox())) {
                hit(world, target, 10, .5);
                thrustHit = true;
                setDeltaMovement(0, getDeltaMovement().y, 0);
            }
            if (attackTicks == 0) entityData.set(ATTACK, 0);
            return;
        }
        if (cooldown == 0 && hasLineOfSight(target) && distance <= 6.25) {
            getNavigation().stop();
            entityData.set(ATTACK, 1);
            attackTicks = SLASH_DURATION;
            cooldown = 20;
            entityData.set(ATTACK_TICKS, attackTicks);
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, .7f);
        } else if (cooldown == 0 && hasLineOfSight(target) && distance >= 9 && distance <= 100) {
            getNavigation().stop();
            entityData.set(ATTACK, 2);
            attackTicks = THRUST_DURATION;
            cooldown = 33;
            thrustHit = false;
            entityData.set(ATTACK_TICKS, attackTicks);
            Vec3 direction = target.position().subtract(position());
            direction = new Vec3(direction.x, 0, direction.z).normalize();
            thrustDirection = direction;
            setDeltaMovement(0, getDeltaMovement().y, 0);
            playSound(SoundEvents.IRON_GOLEM_ATTACK, 1, 1.2f);
        } else getNavigation().moveTo(target, 1);
    }

    private void hit(ServerLevel world, LivingEntity target, float damage, double knockback) {
        if (target.hurtServer(world, world.damageSources().mobAttack(this), damage))
            target.knockback(knockback, getX() - target.getX(), getZ() - target.getZ(), target.getLastDamageSource(), damage);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        if (home != null) view.store("Placement", Vec3.CODEC, home);
        view.putFloat("PlacementYaw", homeYaw);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        home = view.read("Placement", Vec3.CODEC).orElse(position());
        homeYaw = view.getFloatOr("PlacementYaw", getYRot());
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
