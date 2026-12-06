package net.dark.spiritum.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record SelectedHexingSlotPayload(BlockPos pos, int slot) implements CustomPayload {
    public static final Id<SelectedHexingSlotPayload> ID =
            new Id<>(Identifier.of("spiritum", "selected_hexing_slot"));
    public static final PacketCodec<RegistryByteBuf, SelectedHexingSlotPayload> CODEC =
            PacketCodec.tuple(
                    BlockPos.PACKET_CODEC,
                    SelectedHexingSlotPayload::pos,
                    PacketCodecs.INTEGER,
                    SelectedHexingSlotPayload::slot,
                    SelectedHexingSlotPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
