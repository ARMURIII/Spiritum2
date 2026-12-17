package net.dark.spiritum.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TunedBladeTargetPayload(float yaw, float pitch) implements CustomPacketPayload {
    public static final Type<TunedBladeTargetPayload> ID =
            new Type<>(Identifier.fromNamespaceAndPath("spiritum", "tuned_blade_target"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TunedBladeTargetPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT,
                    TunedBladeTargetPayload::yaw,
                    ByteBufCodecs.FLOAT,
                    TunedBladeTargetPayload::pitch,
                    TunedBladeTargetPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
