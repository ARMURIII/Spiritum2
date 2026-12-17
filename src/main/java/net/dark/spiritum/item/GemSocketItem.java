package net.dark.spiritum.item;

import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.Optional;

public class GemSocketItem extends Item {
    public GemSocketItem(Properties settings) {
        super(settings);
    }

    protected boolean acceptsGem(ItemStack stack) { return stack.is(SpiritumContent.SPIRIT_GEM); }

    protected boolean canRemoveGem() { return true; }

    protected SoundEvent placeSound() {
        return SoundEvents.STONE.placeSound().get().value();
    }

    protected SoundEvent removeSound() {
        return SoundEvents.STONE.breakSound().get().value();
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new GemSocketTooltipData(stack,SpiritBinding.socket(stack)));
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack holder, ItemStack cursor, Slot slot, ClickAction click, Player player, SlotAccess cursorReference) {
        if (!slot.allowModification(player)) return false;
        ItemStack gem = SpiritBinding.socket(holder);
        if (click == ClickAction.PRIMARY && gem.isEmpty() && acceptsGem(cursor)) {
            SpiritBinding.socket(holder, cursor);
            cursor.shrink(1);
            player.playSound(placeSound(), .8f, 2);
            slot.setChanged();
            return true;
        }
        if (canRemoveGem() && click == ClickAction.SECONDARY && cursor.isEmpty() && !gem.isEmpty()) {
            cursorReference.set(gem);
            SpiritBinding.socket(holder, ItemStack.EMPTY);
            player.playSound(removeSound(), .8f, 2);
            slot.setChanged();
            return true;
        }
        return false;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack holder, Slot slot, ClickAction click, Player player) {
        ItemStack gem = SpiritBinding.socket(holder);
        if (click == ClickAction.PRIMARY && gem.isEmpty() && acceptsGem(slot.getItem())) {
            ItemStack taken = slot.safeTake(1, 1, player);
            if (taken.isEmpty()) return false;
            SpiritBinding.socket(holder, taken);
            player.playSound(placeSound(), .8f, 2);
            return true;
        }
        if (canRemoveGem() && click == ClickAction.SECONDARY && !gem.isEmpty() && slot.getItem().isEmpty() && slot.mayPlace(gem)) {
            if (!slot.safeInsert(gem.copy()).isEmpty()) return false;
            SpiritBinding.socket(holder, ItemStack.EMPTY);
            player.playSound(removeSound(), .8f, 2);
            return true;
        }
        return false;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        var weapon = stack.get(DataComponents.WEAPON);
        if (weapon != null
                && stack.getDamageValue() + weapon.itemDamagePerAttack() >= stack.getMaxDamage()
                && !attacker.level().isClientSide()) {
            ItemStack gem = SpiritBinding.socket(stack);
            if (!gem.isEmpty()) {
                SpiritBinding.socket(stack, ItemStack.EMPTY);
                if (attacker instanceof Player player) player.getInventory().placeItemBackInInventory(gem, Prediction.PREDICTED);
                else
                    attacker.level()
                            .addFreshEntity(
                                    new ItemEntity(
                                            attacker.level(),
                                            attacker.getX(),
                                            attacker.getY(),
                                            attacker.getZ(),
                                            gem));
            }
        }
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack holder = user.getItemInHand(hand);
        ItemStack gem = SpiritBinding.socket(holder);
        if (canRemoveGem() && user.isShiftKeyDown() && !gem.isEmpty()) {
            if (!world.isClientSide()) {
                SpiritBinding.socket(holder, ItemStack.EMPTY);
                InteractionEffects.atHand(user, false);
                user.getInventory().placeItemBackInInventory(gem, Prediction.PREDICTED);

            }
            return InteractionResult.SUCCESS;
        }
        ItemStack other =
                user.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!gem.isEmpty() || !acceptsGem(other)) return InteractionResult.PASS;
        if (!world.isClientSide()) {
            SpiritBinding.socket(holder, other);
            InteractionEffects.atHand(user, true);
            if (!user.isCreative()) other.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
