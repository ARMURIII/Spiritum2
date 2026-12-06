package net.dark.spiritum.block.entity;

import net.dark.spiritum.item.SpiritBinding;
import net.dark.spiritum.magic.visual.InteractionEffects;
import net.dark.spiritum.registry.SpiritumContent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

public class HexingTableBlockEntity extends OfferingBlockEntity {
    public HexingTableBlockEntity(BlockPos pos, BlockState state) {
        super(SpiritumContent.HEXING_ENTITY, pos, state);
    }

    protected int selectedSlot = 0;

    public void insert(ItemStack stack, PlayerEntity player) {
        if (stack.isOf(SpiritumContent.LIVING_FLESH)) {
            hex(stack, player);
            return;
        }
        if (!canInsert(stack).isAccepted()) return;
        if (world == null) return;
        add(stack.copyWithCount(1));
        if (player != null && !player.isCreative()) stack.decrement(1);
        changed();
        InteractionEffects.offering(world, pos);
    }

    public void hex(ItemStack stack, PlayerEntity player) {
        if (player != null && !player.isCreative()) stack.decrement(1);

        for (ItemStack poppet : offerings.stream().filter(s -> s.isOf(SpiritumContent.VOODOO_POPPET)).toList()) {
            if (getWorld() instanceof ServerWorld) {
                var target =
                    SpiritBinding.player(SpiritBinding.socket(poppet))
                        .map(id -> world.getServer().getPlayerManager().getPlayer(id))
                        .orElse(null);
                if (target != null && target.isAlive()) {
                    var equip = target.getEquippedStack(slot(getSelectedSlot()));
                    if (equip.isEmpty()) break;
                    var book = offerings.stream().filter(s -> s.isOf(Items.ENCHANTED_BOOK)).findFirst().orElse(ItemStack.EMPTY);
                    var builder = new ItemEnchantmentsComponent.Builder(equip.getOrDefault(SpiritumContent.HEXED_ENCHANTMENTS,ItemEnchantmentsComponent.DEFAULT));
                    for (RegistryEntry<Enchantment> enchantment : book.getOrDefault(DataComponentTypes.STORED_ENCHANTMENTS,ItemEnchantmentsComponent.DEFAULT).getEnchantments())
                        builder.add(enchantment,book.getOrDefault(DataComponentTypes.STORED_ENCHANTMENTS,ItemEnchantmentsComponent.DEFAULT).getLevel(enchantment));
                    equip.set(SpiritumContent.HEXED_ENCHANTMENTS, builder.build());
                } else break;
            }

            poppet.damage(1,player);
            offerings.set(offerings.indexOf(poppet), poppet);
            offerings.removeIf(s -> s.isOf(Items.ENCHANTED_BOOK));
            break;
        }
        changed();
        InteractionEffects.offering(world, pos);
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
    public ActionResult canInsert(ItemStack stack) {
        if (stack.isOf(SpiritumContent.VOODOO_POPPET))
            return offerings.stream().noneMatch(s -> s.isOf(SpiritumContent.VOODOO_POPPET))?
                ActionResult.SUCCESS:
                ActionResult.PASS;

        if (stack.isOf(Items.ENCHANTED_BOOK))
            return offerings.stream().noneMatch(s -> s.isOf(Items.ENCHANTED_BOOK)) &&
                stack.get(DataComponentTypes.STORED_ENCHANTMENTS).getEnchantments().stream().allMatch(e->e.isIn(EnchantmentTags.CURSE))?
                ActionResult.SUCCESS:
                ActionResult.PASS;

        if (stack.isOf(SpiritumContent.LIVING_FLESH))
            return offerings.stream().anyMatch(s -> s.isOf(SpiritumContent.VOODOO_POPPET)) &&
                offerings.stream().anyMatch(s -> s.isOf(Items.ENCHANTED_BOOK))?
                ActionResult.SUCCESS:
                ActionResult.PASS;

        return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
    }

    public void extract(PlayerEntity player) {
        if (offerings.isEmpty()) return;
        if (player.isSneaking()) {
            for (ItemStack stack : offerings.stream().filter(s -> s.isOf(SpiritumContent.VOODOO_POPPET)).toList())
                player.getInventory().offerOrDrop(stack);
            offerings.removeIf(s -> s.isOf(SpiritumContent.VOODOO_POPPET));
        } else
            for (ItemStack stack : offerings.stream().filter(s -> s.isOf(Items.ENCHANTED_BOOK)).toList()) {
                player.getInventory().offerOrDrop(stack);
                offerings.remove(stack);
                break;
            }
        InteractionEffects.offering(world, pos);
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
    protected void readData(ReadView view) {
        super.readData(view);
        selectedSlot = view.getInt("SelectedSlot", 0);
        if (world != null && world.isClient()) world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        view.putInt("SelectedSlot", selectedSlot);
    }
}
