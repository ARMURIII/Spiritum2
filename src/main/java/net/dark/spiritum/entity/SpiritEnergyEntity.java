package net.dark.spiritum.entity;

import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.registry.SpiritumParticles;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;

/** A healing pickup, never an XP orb: only the recorded summoner can collect it. */
public class SpiritEnergyEntity extends Entity implements ItemSupplier {
    private UUID ownerUuid;
    private int lifeTicks = 200;

    public SpiritEnergyEntity(EntityType<? extends SpiritEnergyEntity> type, Level world) {
        super(type, world);
        setNoGravity(true);
    }

    public void setOwnerUuid(UUID id) {
        ownerUuid = id;
    }

    public UUID getOwnerUuid() {
        return ownerUuid;
    }

    public int getLifeTicks() {
        return lifeTicks;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public ItemStack getItem() {
        return new ItemStack(Items.GLOWSTONE_DUST);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel world)) return;
        if (--lifeTicks <= 0) {
            discard();
            return;
        }
        var owner = ownerUuid == null ? null : world.getPlayerByUUID(ownerUuid);
        if (owner != null
                && owner.isAlive()
                && owner.getBoundingBox().inflate(.6).intersects(getBoundingBox())) {
            owner.heal(2);
            InteractionEffects.atHand(owner, false);
            discard();
            return;
        }
        if (owner != null && owner.distanceToSqr(this) < 16) {
            Vec3 movement =
                    owner.position()
                            .add(0, .7, 0)
                            .subtract(position())
                            .normalize()
                            .scale(.08);
            move(MoverType.SELF, movement);
        }
        if (tickCount % 5 == 0)
            world.sendParticles(
                    SpiritumParticles.HEXFLAME, getX(), getY(), getZ(), 1, .03, .03, .03, 0);
    }

    @Override
    public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        view.storeNullable("SpiritumOwner", UUIDUtil.AUTHLIB_CODEC, ownerUuid);
        view.putInt("LifeTicks", lifeTicks);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        ownerUuid = view.read("SpiritumOwner", UUIDUtil.AUTHLIB_CODEC).orElse(null);
        lifeTicks = view.getIntOr("LifeTicks", 200);
    }
}
