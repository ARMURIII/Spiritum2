package net.dark.spiritum.entity;

import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.mixin.ItemPickupOwnerAccessor;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.Comparator;

public class ImpDemonEntity extends OwnedDemonEntity {
    private static final EntityDataAccessor<ItemStack> CARRIED =
            SynchedEntityData.defineId(ImpDemonEntity.class, EntityDataSerializers.ITEM_STACK);
    private int attackCooldown;
    private int deliveryCooldown;

    public ImpDemonEntity(EntityType<? extends ImpDemonEntity> type, Level world) {
        super(type, world);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CARRIED, ItemStack.EMPTY);
    }

    public ItemStack getCarriedStack() {
        return entityData.get(CARRIED);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel world) || !isAlive()) return;
        if (attackCooldown > 0) attackCooldown--;
        if (deliveryCooldown > 0) deliveryCooldown--;
        var owner = getOwner();
        if (owner == null || !owner.isAlive()) {
            getNavigation().stop();
            return;
        }
        LivingEntity target = combatTarget(owner);
        if (target != null) {
            approach(target.position(), 1.4);
            if (attackCooldown == 0 && distanceToSqr(target) < 2.25 && hasLineOfSight(target)) {
                target.hurtServer(world, DemonDamage.source(world, DemonDamage.IMP, this), 4f);
                attackCooldown = 20;
            }
            return;
        }
        ItemStack carried = getCarriedStack();
        if (!carried.isEmpty()) {
            approach(owner.position(), 1.2);
            if (distanceToSqr(owner) < 4) {
                ItemStack delivery = carried.copy();
                owner.getInventory().add(delivery);
                InteractionEffects.atHand(owner, false);
                entityData.set(CARRIED, ItemStack.EMPTY);
                if (!delivery.isEmpty()) {
                    ItemEntity dropped =
                            new ItemEntity(
                                    world, owner.getX(), owner.getY() + .4, owner.getZ(), delivery);
                    dropped.setTarget(owner.getUUID());
                    dropped.setPickUpDelay(20);
                    world.addFreshEntity(dropped);
                }
                deliveryCooldown = 20;
            }
            return;
        }
        if (deliveryCooldown == 0) {
            ItemEntity item =
                    world
                            .getEntitiesOfClass(
                                    ItemEntity.class,
                                    owner.getBoundingBox().inflate(12),
                                    e -> {
                                        var pickupOwner =
                                                ((ItemPickupOwnerAccessor) e)
                                                        .spiritum$getPickupOwner();
                                        return e.isAlive()
                                                && !e.hasPickUpDelay()
                                                && !e.getItem().isEmpty()
                                                && (pickupOwner == null
                                                        || owner.getUUID().equals(pickupOwner));
                                    })
                            .stream()
                            .min(Comparator.comparingDouble(e -> e.distanceToSqr(this)))
                            .orElse(null);
            if (item != null) {
                approach(item.position(), 1.25);
                if (distanceToSqr(item) < 2 && hasLineOfSight(item)) {
                    entityData.set(CARRIED, item.getItem().copy());
                    item.discard();
                    InteractionEffects.magic(world, position().add(0, .3, 0), false);
                }
                return;
            }
        }
        follow(owner);
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide() && !getCarriedStack().isEmpty()) {
            level()
                    .addFreshEntity(
                            new ItemEntity(
                                    level(),
                                    getX(),
                                    getY(),
                                    getZ(),
                                    getCarriedStack().copy()));
            entityData.set(CARRIED, ItemStack.EMPTY);
        }
        super.die(source);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        view.store("CarriedItem", ItemStack.OPTIONAL_CODEC, getCarriedStack());
        view.putInt("AttackCooldown", attackCooldown);
        view.putInt("DeliveryCooldown", deliveryCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        entityData.set(
                CARRIED,
                view.read("CarriedItem", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
        attackCooldown = view.getIntOr("AttackCooldown", 0);
        deliveryCooldown = view.getIntOr("DeliveryCooldown", 0);
    }
}
