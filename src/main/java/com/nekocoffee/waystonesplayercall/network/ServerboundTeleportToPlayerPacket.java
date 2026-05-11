package com.nekocoffee.waystonesplayercall.network;

import com.nekocoffee.waystonesplayercall.WaystonesPlayerCall;
import com.nekocoffee.waystonesplayercall.core.PlayerTeleportExecutor;
import com.nekocoffee.waystonesplayercall.core.PlayerTeleportRequestManager;
import com.nekocoffee.waystonesplayercall.menu.PlayerSelectionMenu;
import com.nekocoffee.waystonesplayercall.store.PlayerTeleportSettings;
import com.nekocoffee.waystonesplayercall.store.TeleportRequestMode;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

public record ServerboundTeleportToPlayerPacket(UUID targetPlayerUuid) implements CustomPacketPayload {
    public static final Type<ServerboundTeleportToPlayerPacket> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(WaystonesPlayerCall.MODID, "teleport_to_player")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundTeleportToPlayerPacket> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            ServerboundTeleportToPlayerPacket::targetPlayerUuid,
            ServerboundTeleportToPlayerPacket::new
    );

    public static void handle(ServerboundTeleportToPlayerPacket packet, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer sourcePlayer)) {
            return;
        }

        if (!(sourcePlayer.containerMenu instanceof PlayerSelectionMenu selectionMenu)) {
            WaystonesPlayerCall.LOGGER.warn("{} tried to teleport without an open player selection menu.", sourcePlayer.getName().getString());
            return;
        }

        boolean wasOffered = selectionMenu.getPlayers().stream()
                .anyMatch(entry -> entry.uuid().equals(packet.targetPlayerUuid()));
        if (!wasOffered) {
            WaystonesPlayerCall.LOGGER.warn("{} tried to teleport to a player that was not in their selection menu: {}",
                    sourcePlayer.getName().getString(), packet.targetPlayerUuid());
            return;
        }

        MinecraftServer server = sourcePlayer.level().getServer();
        if (server == null) {
            return;
        }

        ServerPlayer targetPlayer = server.getPlayerList().getPlayer(packet.targetPlayerUuid());
        if (targetPlayer == null) {
            sourcePlayer.sendSystemMessage(Component.translatable("chat.waystonesplayercall.player_not_found").withStyle(ChatFormatting.RED));
            return;
        }

        if (targetPlayer.getUUID().equals(sourcePlayer.getUUID())) {
            return;
        }

        TeleportRequestMode requestMode = PlayerTeleportSettings.getEffectiveRequestMode(targetPlayer);
        if (requestMode == TeleportRequestMode.DENY_ALL) {
            return;
        } else if (requestMode == TeleportRequestMode.ASK_EACH) {
            PlayerTeleportRequestManager.create(sourcePlayer, targetPlayer);
        } else {
            PlayerTeleportExecutor.teleportToPlayer(sourcePlayer, targetPlayer);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
