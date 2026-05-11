package com.nekocoffee.waystonesplayercall.network;

import com.nekocoffee.waystonesplayercall.WaystonesPlayerCall;
import com.nekocoffee.waystonesplayercall.menu.PlayerSelectionMenu;
import com.nekocoffee.waystonesplayercall.store.PlayerTeleportSettings;
import com.nekocoffee.waystonesplayercall.store.TeleportRequestMode;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ServerboundSetTeleportRequestModePacket(TeleportRequestMode mode) implements CustomPacketPayload {
    public static final Type<ServerboundSetTeleportRequestModePacket> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(WaystonesPlayerCall.MODID, "set_teleport_request_mode")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundSetTeleportRequestModePacket> STREAM_CODEC = StreamCodec.of(
            (buffer, packet) -> buffer.writeVarInt(packet.mode.ordinal()),
            buffer -> new ServerboundSetTeleportRequestModePacket(TeleportRequestMode.byOrdinal(buffer.readVarInt()))
    );

    public static void handle(ServerboundSetTeleportRequestModePacket packet, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer serverPlayer)) {
            return;
        }

        PlayerTeleportSettings.setRequestMode(serverPlayer, packet.mode());
        if (serverPlayer.containerMenu instanceof PlayerSelectionMenu menu) {
            menu.setRequestMode(packet.mode());
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
