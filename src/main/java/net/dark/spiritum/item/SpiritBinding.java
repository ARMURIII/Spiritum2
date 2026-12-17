package net.dark.spiritum.item;

import net.dark.spiritum.advancement.SpiritumCriteria;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Vanilla data components provide save and multiplayer synchronization for bound gems and sockets.
 */
public final class SpiritBinding {
    public static Optional<UUID> player(ItemStack gem) {
        String id =
                gem.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                        .copyTag()
                        .getStringOr("SpiritumPlayer", "");
        try {
            return id.isEmpty() ? Optional.empty() : Optional.of(UUID.fromString(id));
        } catch (IllegalArgumentException invalid) {
            return Optional.empty();
        }
    }

    public static String playerName(ItemStack gem) {
        return gem.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag()
                .getStringOr("SpiritumPlayerName", "");
    }

    public static void bind(ItemStack gem, Player player) {
        if (player instanceof ServerPlayer serverPlayer)
            SpiritumCriteria.BINDING.trigger(serverPlayer);
        CustomData.update(
                DataComponents.CUSTOM_DATA,
                gem,
                nbt -> {
                    nbt.putString("SpiritumPlayer", player.getStringUUID());
                    nbt.putString("SpiritumPlayerName", player.getName().getString());
                });
        gem.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
    }

    public static ItemStack socket(ItemStack holder) {
        return holder.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                .copyOne();
    }

    public static void socket(ItemStack holder, ItemStack gem) {
        if (gem.isEmpty()) holder.remove(DataComponents.CONTAINER);
        else
            holder.set(
                    DataComponents.CONTAINER,
                    ItemContainerContents.fromItems(List.of(gem.copyWithCount(1))));
    }

    private SpiritBinding() {}
}
