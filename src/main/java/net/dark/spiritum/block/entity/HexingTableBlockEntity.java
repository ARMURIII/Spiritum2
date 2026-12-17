package net.dark.spiritum.block.entity;

import net.dark.spiritum.item.SpiritBinding;
import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class HexingTableBlockEntity extends OfferingBlockEntity {
    public HexingTableBlockEntity(BlockPos pos, BlockState state) {
        super(SpiritumContent.HEXING_ENTITY, pos, state);
    }

    protected int selectedSlot = 0;

    public void insert(ItemStack stack, Player player) {
        if (stack.is(SpiritumContent.LIVING_FLESH)) {
            hex(stack, player);
            return;
        }
        if (!canInsert(stack).consumesAction()) return;
        if (level == null) return;
        add(stack.copyWithCount(1));
        if (player != null && !player.isCreative()) stack.shrink(1);
        changed();
        InteractionEffects.offering(level, worldPosition);
    }

    public void hex(ItemStack stack, Player player) {
        if (player != null && !player.isCreative()) stack.shrink(1);

        for (ItemStack poppet : offerings.stream().filter(s -> s.is(SpiritumContent.VOODOO_POPPET)).toList()) {
            if (getLevel() instanceof ServerLevel) {
                var target =
                    SpiritBinding.player(SpiritBinding.socket(poppet))
                        .map(id -> level.getServer().getPlayerList().getPlayer(id))
                        .orElse(null);
                if (target != null && target.isAlive()) {
                    var equip = target.getItemBySlot(slot(getSelectedSlot()));
                    if (equip.isEmpty()) break;
                    var book = offerings.stream().filter(s -> s.is(Items.ENCHANTED_BOOK)).findFirst().orElse(ItemStack.EMPTY);
                    var builder = new ItemEnchantments.Mutable(equip.getOrDefault(SpiritumContent.HEXED_ENCHANTMENTS,ItemEnchantments.EMPTY));
                    for (Holder<Enchantment> enchantment : book.getOrDefault(DataComponents.STORED_ENCHANTMENTS,ItemEnchantments.EMPTY).keySet())
                        builder.upgrade(enchantment,book.getOrDefault(DataComponents.STORED_ENCHANTMENTS,ItemEnchantments.EMPTY).getLevel(enchantment));
                    equip.set(SpiritumContent.HEXED_ENCHANTMENTS, builder.toImmutable());
                } else break;
            }

            poppet.hurtWithoutBreaking(1,player);
            offerings.set(offerings.indexOf(poppet), poppet);
            offerings.removeIf(s -> s.is(Items.ENCHANTED_BOOK));
            break;
        }
        changed();
        InteractionEffects.offering(level, worldPosition);
    }

    private static EquipmentSlot slot(int i) {
        return switch (i) {
            case 0 -> EquipmentSlot.HEAD;
            case 1 -> EquipmentSlot.CHEST;
            case 2 -> EquipmentSlot.LEGS;
            case 3 -> EquipmentSlot.FEET;
            default -> EquipmentSlot.MAINHAND;
        };
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public InteractionResult canInsert(ItemStack stack) {
        if (stack.is(SpiritumContent.VOODOO_POPPET))
            return offerings.stream().noneMatch(s -> s.is(SpiritumContent.VOODOO_POPPET))?
                InteractionResult.SUCCESS:
                InteractionResult.PASS;

        if (stack.is(Items.ENCHANTED_BOOK))
            return offerings.stream().noneMatch(s -> s.is(Items.ENCHANTED_BOOK)) &&
                stack.get(DataComponents.STORED_ENCHANTMENTS).keySet().stream().allMatch(e->e.is(EnchantmentTags.CURSE))?
                InteractionResult.SUCCESS:
                InteractionResult.PASS;

        if (stack.is(SpiritumContent.LIVING_FLESH))
            return offerings.stream().anyMatch(s -> s.is(SpiritumContent.VOODOO_POPPET)) &&
                offerings.stream().anyMatch(s -> s.is(Items.ENCHANTED_BOOK))?
                InteractionResult.SUCCESS:
                InteractionResult.PASS;

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    public void extract(Player player) {
        if (offerings.isEmpty()) return;
        if (player.isShiftKeyDown()) {
            for (ItemStack stack : offerings.stream().filter(s -> s.is(SpiritumContent.VOODOO_POPPET)).toList())
                player.getInventory().placeItemBackInInventory(stack, Prediction.PREDICTED);
            offerings.removeIf(s -> s.is(SpiritumContent.VOODOO_POPPET));
        } else
            for (ItemStack stack : offerings.stream().filter(s -> s.is(Items.ENCHANTED_BOOK)).toList()) {
                player.getInventory().placeItemBackInInventory(stack, Prediction.PREDICTED);
                offerings.remove(stack);
                break;
            }
        InteractionEffects.offering(level, worldPosition);
        changed();
    }

    public void select(int slot) {
        this.selectedSlot = slot % 4;
        changed();
    }

    public int getSelectedSlot() {
        return this.selectedSlot;
    }

    @Override
    protected void loadAdditional(ValueInput view) {
        super.loadAdditional(view);
        selectedSlot = view.getIntOr("SelectedSlot", 0);
        if (level != null && level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(ValueOutput view) {
        super.saveAdditional(view);
        view.putInt("SelectedSlot", selectedSlot);
    }
}
