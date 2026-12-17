package net.dark.spiritum.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SelectedHexingSlotPayload(BlockPos pos, int slot) implements CustomPacketPayload {
    public static final Type<SelectedHexingSlotPayload> ID =
            new Type<>(Identifier.fromNamespaceAndPath("spiritum", "selected_hexing_slot"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SelectedHexingSlotPayload> CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    SelectedHexingSlotPayload::pos,
                    ByteBufCodecs.INT,
                    SelectedHexingSlotPayload::slot,
                    SelectedHexingSlotPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
