package net.dark.spiritum.entity;

import net.dark.spiritum.entity.poppet.PoppetModelDefinition;
import net.dark.spiritum.entity.poppet.RigidBodyPiece;
import net.dark.spiritum.item.ArgentNeedleItem;
import net.dark.spiritum.item.SpiritBinding;
import net.dark.spiritum.magic.ring.RingMagic;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** A thrown poppet, with limb poses synced from the server. */
public class PoppetEntity extends Entity {
    private static final EntityDataAccessor<ItemStack> STACK =
            SynchedEntityData.defineId(PoppetEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final List<EntityDataAccessor<Vector3fc>> POSITIONS = new ArrayList<>();
    private static final List<EntityDataAccessor<Quaternionfc>> ROTATIONS = new ArrayList<>();

    static {
        for (int i = 0; i < 6; i++) {
            POSITIONS.add(
                    SynchedEntityData.defineId(
                            PoppetEntity.class, EntityDataSerializers.VECTOR3));
            ROTATIONS.add(
                    SynchedEntityData.defineId(
                            PoppetEntity.class, EntityDataSerializers.QUATERNION));
        }
    }

    private final RigidBodyPiece[] pieces = new RigidBodyPiece[6];
    private UUID thrower;
    private int impactCooldown;
    private int restTicks;
    private boolean sleeping;

    public PoppetEntity(EntityType<? extends PoppetEntity> type, Level world) {
        super(type, world);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(STACK, ItemStack.EMPTY);
        for (int i = 0; i < 6; i++) {
            var part = PoppetModelDefinition.PARTS.get(i);
            builder.define(
                    POSITIONS.get(i),
                    new Vector3f(
                            (float) part.offset().x,
                            (float) part.offset().y,
                            (float) part.offset().z));
            builder.define(ROTATIONS.get(i), new Quaternionf().rotationZ(part.restRoll()));
        }
    }

    public ItemStack getStack() {
        return entityData.get(STACK);
    }

    public Vector3fc partPosition(int index) {
        return entityData.get(POSITIONS.get(index));
    }

    public Quaternionfc partRotation(int index) {
        return entityData.get(ROTATIONS.get(index));
    }

    public void launch(ItemStack stack, Player user, Vec3 velocity) {
        entityData.set(STACK, stack.copyWithCount(1));
        thrower = user.getUUID();
        initializeBodies(velocity);
        syncPose();
    }

    private void initializeBodies(Vec3 velocity) {
        restTicks = 0;
        sleeping = false;
        for (int i = 0; i < 6; i++) {
            var part = PoppetModelDefinition.PARTS.get(i);
            pieces[i] =
                    new RigidBodyPiece(
                            position().add(part.offset()),
                            velocity,
                            part.half(),
                            i == 0 ? .8 : .2,
                            new Vec3(.12, .03 * (i - 2), .08 * (i % 2 == 0 ? 1 : -1)));
            pieces[i].orientation.rotationZ(part.restRoll());
            if (i > 0) {
                pieces[i].parentAnchor = part.joint();
                Vec3 anchor = part.joint().subtract(part.offset());
                Vector3f local =
                        new Quaternionf(pieces[i].orientation)
                                .conjugate()
                                .transform(
                                        new Vector3f(
                                                (float) anchor.x,
                                                (float) anchor.y,
                                                (float) anchor.z));
                pieces[i].childAnchor = new Vec3(local.x, local.y, local.z);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel world)) {
            AABB box = null;
            for (int i = 0; i < 6; i++) {
                Vector3fc p = partPosition(i);
                var body =
                        new RigidBodyPiece(
                                position().add(p.x(), p.y(), p.z()),
                                Vec3.ZERO,
                                PoppetModelDefinition.PARTS.get(i).half(),
                                1,
                                Vec3.ZERO);
                body.orientation.set(partRotation(i));
                box = box == null ? body.bounds() : box.minmax(body.bounds());
            }
            setBoundingBox(box.inflate(.08));
            return;
        }
        if (getStack().isEmpty()) {
            discard();
            return;
        }
        if (pieces[0] == null) initializeBodies(getDeltaMovement());
        if (impactCooldown > 0) impactCooldown--;
        if (sleeping) {
            if (hasSupport(world) && getDeltaMovement().lengthSqr() < 1e-6
                    && Arrays.stream(pieces).allMatch(part -> world.noCollision(this, part.bounds())))
                return;
            sleeping = false;
            restTicks = 0;
            for (RigidBodyPiece part : pieces) part.velocity = part.velocity.add(getDeltaMovement());
        }
        Vec3[] previousPositions = Arrays.stream(pieces).map(part -> part.position).toArray(Vec3[]::new);
        double impact = 0;
        // Substeps keep fast throws from tunneling through walls.
        for (int step = 0; step < 4; step++) {
            for (RigidBodyPiece part : pieces) {
                part.velocity = part.velocity.add(0, -.04 / 4, 0).scale(.997);
                Quaternionf oldOrientation = new Quaternionf(part.orientation);
                part.orientation
                        .rotateLocalX((float) (part.angularVelocity.x / 4))
                        .rotateLocalY((float) (part.angularVelocity.y / 4))
                        .rotateLocalZ((float) (part.angularVelocity.z / 4))
                        .normalize();
                if (!world.noCollision(this, part.bounds())) part.orientation.set(oldOrientation);
                part.angularVelocity = part.angularVelocity.scale(.985);
                Vec3 requested = part.velocity.scale(.25);
                Vec3 allowed =
                        collideBoundingBox(
                                this, requested, part.bounds(), world, List.of());
                part.position = part.position.add(allowed);
                Vec3 normal = Vec3.ZERO;
                if (Math.abs(allowed.x - requested.x) > 1e-6) {
                    impact = Math.max(impact, Math.abs(part.velocity.x));
                    normal = new Vec3(-Math.signum(requested.x), 0, 0);
                }
                if (Math.abs(allowed.z - requested.z) > 1e-6) {
                    impact = Math.max(impact, Math.abs(part.velocity.z));
                    normal = new Vec3(0, 0, -Math.signum(requested.z));
                }
                if (Math.abs(allowed.y - requested.y) > 1e-6) {
                    part.velocity =
                            new Vec3(
                                    part.velocity.x * .8,
                                    Math.abs(part.velocity.y) < .08 ? 0 : -part.velocity.y * .15,
                                    part.velocity.z * .8);
                    part.angularVelocity = part.angularVelocity.scale(.7);
                }
                if (normal.lengthSqr() > 0) {
                    Vec3 before = part.velocity;
                    part.velocity = RigidBodyPiece.reflect(before, normal);
                    part.impulse(
                            part.position.add(0, .06, 0),
                            normal.scale(Math.abs(before.dot(normal)) * .025));
                }
            }
            for (int iteration = 0; iteration < 6; iteration++) solveJoints(world);
            // Damp contact motion after joint impulses, which otherwise keep reawakening the doll.
            for (RigidBodyPiece part : pieces) {
                if (supported(world, part)) {
                    part.velocity = new Vec3(part.velocity.x * .65,
                            Math.abs(part.velocity.y) < .08 ? 0 : part.velocity.y,
                            part.velocity.z * .65);
                    part.angularVelocity = part.angularVelocity.scale(.5);
                }
            }
        }
        boolean resting = hasSupport(world);
        for (int i = 0; i < pieces.length; i++) {
            resting &= pieces[i].position.distanceToSqr(previousPositions[i]) < .0004
                    && pieces[i].velocity.lengthSqr() < .0025
                    && pieces[i].angularVelocity.lengthSqr() < .0025;
        }
        restTicks = resting ? restTicks + 1 : 0;
        if (restTicks >= 20) {
            sleeping = true;
            for (RigidBodyPiece part : pieces) {
                part.velocity = Vec3.ZERO;
                part.angularVelocity = Vec3.ZERO;
            }
        }
        setPos(pieces[0].position);
        setDeltaMovement(pieces[0].velocity);
        if (impact > .15 && impactCooldown == 0) {
            wallImpact(world, impact);
            impactCooldown = 10;
        }
        syncPose();
        if (getY() < world.getMinY() - 32) {
            world.addFreshEntity(
                    new ItemEntity(
                            world, getX(), world.getMinY() + 1, getZ(), getStack().copy()));
            discard();
        }
    }

    private boolean supported(ServerLevel world, RigidBodyPiece part) {
        Vec3 down = new Vec3(0, -.02, 0);
        return collideBoundingBox(this, down, part.bounds(), world, List.of()).y > -.019;
    }

    private boolean hasSupport(ServerLevel world) {
        for (RigidBodyPiece part : pieces) if (supported(world, part)) return true;
        return false;
    }

    /**
     * Adapted from Asterion DismembermentEngine.solveJoints: sockets and inverse-mass corrections.
     */
    private void solveJoints(ServerLevel world) {
        RigidBodyPiece parent = pieces[0];
        for (int i = 1; i < 6; i++) {
            RigidBodyPiece child = pieces[i];
            Vec3 delta =
                    child.position
                            .add(child.rotate(child.childAnchor))
                            .subtract(parent.position.add(parent.rotate(child.parentAnchor)));
            double length = Math.max(1e-5, delta.length());
            Vec3 correction = delta.scale(Math.min(length * .82, .025) / length);
            double childWeight = (1 / child.mass) / (1 / child.mass + 1 / parent.mass);
            Vec3 childMove = correction.scale(-childWeight),
                    parentMove = correction.scale(1 - childWeight);
            child.position =
                    child.position.add(
                            collideBoundingBox(
                                    this, childMove, child.bounds(), world, List.of()));
            parent.position =
                    parent.position.add(
                            collideBoundingBox(
                                    this, parentMove, parent.bounds(), world, List.of()));
            Vec3 axis = delta.scale(1 / length);
            double speed = child.velocity.subtract(parent.velocity).dot(axis);
            Vec3 impulse = axis.scale(-speed * .12);
            child.impulse(child.position.add(child.rotate(child.childAnchor)), impulse);
            parent.impulse(
                    parent.position.add(parent.rotate(child.parentAnchor)), impulse.scale(-1));
            Vec3 relative = child.angularVelocity.subtract(parent.angularVelocity);
            child.angularVelocity =
                    child.angularVelocity.subtract(relative.scale(.012)).scale(.9985);
            // Asterion's angular projection keeps limbs inside a loose cone/twist range.
            Vector3f angles =
                    new Quaternionf(parent.orientation)
                            .conjugate()
                            .mul(child.orientation)
                            .getEulerAnglesXYZ(new Vector3f());
            float limit = i == 1 ? .7f : 1.5f;
            Quaternionf legal =
                    new Quaternionf(parent.orientation)
                            .mul(
                                    new Quaternionf()
                                            .rotationXYZ(
                                                    Mth.clampedLerp(angles.x, -limit, limit),
                                                    Mth.clampedLerp(angles.y, -limit, limit),
                                                    Mth.clampedLerp(angles.z, -limit, limit)));
            Quaternionf original = new Quaternionf(child.orientation);
            child.orientation.slerp(legal, .14f).normalize();
            if (!world.noCollision(this, child.bounds())) child.orientation.set(original);
        }
    }

    private void syncPose() {
        AABB bounds = pieces[0].bounds();
        for (int i = 0; i < 6; i++) {
            Vec3 offset = pieces[i].position.subtract(position());
            entityData.set(
                    POSITIONS.get(i),
                    new Vector3f((float) offset.x, (float) offset.y, (float) offset.z));
            entityData.set(ROTATIONS.get(i), new Quaternionf(pieces[i].orientation));
            bounds = bounds.minmax(pieces[i].bounds());
        }
        setBoundingBox(bounds.inflate(.08));
    }

    private void wallImpact(ServerLevel world, double speed) {
        var id = SpiritBinding.player(SpiritBinding.socket(getStack()));
        var target =
                id.map(uuid -> world.getServer().getPlayerList().getPlayer(uuid)).orElse(null);
        if (target == null || !target.isAlive() || RingMagic.warded(target)) return;
        var owner =
                thrower == null ? null : world.getServer().getPlayerList().getPlayer(thrower);
        ServerLevel targetWorld = (ServerLevel) target.level();
        target.hurtServer(
                targetWorld,
                targetWorld.damageSources().indirectMagic(this, owner),
                (float) Math.min(5, speed * 4));
    }

    @Override
    public boolean canInteractWithLevel() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }



    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (player.isSpectator() || isRemoved() || getStack().isEmpty()) return InteractionResult.PASS;
        if (player.isShiftKeyDown()) {
            if (!level().isClientSide()) {
                player.getInventory().placeItemBackInInventory(getStack().copy(), Prediction.PREDICTED);
                discard();
            }
            return InteractionResult.SUCCESS;
        }
        if (player.getItemInHand(hand).getItem() instanceof ArgentNeedleItem needle) {
            if (level().isClientSide()) return InteractionResult.SUCCESS;
            ItemStack stack = getStack().copy();
            InteractionResult result = needle.stab((ServerLevel) level(), player, hand, stack);
            entityData.set(STACK, stack);
            if (stack.isEmpty()) discard();
            return result;
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        view.store("Poppet", ItemStack.CODEC, getStack());
        view.storeNullable("Thrower", UUIDUtil.AUTHLIB_CODEC, thrower);
        view.putInt("ImpactCooldown", impactCooldown);
        view.putBoolean("Sleeping", sleeping);
        if (pieces[0] != null)
            for (int i = 0; i < 6; i++) {
                ValueOutput part = view.child("Part" + i);
                part.store("Position", Vec3.CODEC, pieces[i].position);
                part.store("Velocity", Vec3.CODEC, pieces[i].velocity);
                part.store("Spin", Vec3.CODEC, pieces[i].angularVelocity);
                Quaternionf q = pieces[i].orientation;
                part.putFloat("X", q.x);
                part.putFloat("Y", q.y);
                part.putFloat("Z", q.z);
                part.putFloat("W", q.w);
            }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        entityData.set(STACK, view.read("Poppet", ItemStack.CODEC).orElse(ItemStack.EMPTY));
        thrower = view.read("Thrower", UUIDUtil.AUTHLIB_CODEC).orElse(null);
        impactCooldown = view.getIntOr("ImpactCooldown", 0);
        initializeBodies(getDeltaMovement());
        for (int i = 0; i < 6; i++) {
            ValueInput part = view.childOrEmpty("Part" + i);
            pieces[i].position = part.read("Position", Vec3.CODEC).orElse(pieces[i].position);
            pieces[i].velocity = part.read("Velocity", Vec3.CODEC).orElse(Vec3.ZERO);
            pieces[i].angularVelocity = part.read("Spin", Vec3.CODEC).orElse(Vec3.ZERO);
            pieces[i]
                    .orientation
                    .set(
                            part.getFloatOr("X", 0),
                            part.getFloatOr("Y", 0),
                            part.getFloatOr("Z", 0),
                            part.getFloatOr("W", 1))
                    .normalize();
        }
        sleeping = view.getBooleanOr("Sleeping", false);
        syncPose();
    }
}
