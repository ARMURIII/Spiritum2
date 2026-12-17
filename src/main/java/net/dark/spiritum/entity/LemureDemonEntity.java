package net.dark.spiritum.entity;

import net.dark.spiritum.registry.SpiritumParticles;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.*;

public class LemureDemonEntity extends OwnedDemonEntity {
    private int repairTicks;

    public LemureDemonEntity(EntityType<? extends LemureDemonEntity> type, Level world) {
        super(type, world);
    }

    @Override
    protected boolean isFlyingDemon() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel world) || !isAlive()) return;
        setTarget(null); // Lemures never acquire or attack combat targets.
        var owner = getOwner();
        if (owner == null || !owner.isAlive()) {
            getNavigation().stop();
            return;
        }
        follow(owner);
        if (++repairTicks < 400) return;
        repairTicks = 0;
        if (distanceToSqr(owner) > 64) return;
        // Five durability total per pulse, apportioned among held tools and worn armor.
        List<ItemStack> damaged = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot == EquipmentSlot.MAINHAND
                    || slot == EquipmentSlot.OFFHAND
                    || slot.isArmor()) {
                ItemStack stack = owner.getItemBySlot(slot);
                if (stack.isDamageableItem() && stack.isDamaged() && !damaged.contains(stack))
                    damaged.add(stack);
            }
        }
        if (damaged.isEmpty()) return;
        int restored = 0, index = 0;
        while (restored < 5 && !damaged.isEmpty()) {
            ItemStack stack = damaged.get(index % damaged.size());
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - 1));
            restored++;
            if (!stack.isDamaged()) damaged.remove(stack);
            else index++;
        }
        world.sendParticles(
                SpiritumParticles.HEXFLAME,
                owner.getX(),
                owner.getY() + 1,
                owner.getZ(),
                12,
                .3,
                .4,
                .3,
                0);
        world.sendParticles(
                ParticleTypes.HAPPY_VILLAGER,
                owner.getX(),
                owner.getY() + 1,
                owner.getZ(),
                5,
                .3,
                .3,
                .3,
                0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        view.putInt("RepairTicks", repairTicks);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        repairTicks = view.getIntOr("RepairTicks", 0);
    }
}
