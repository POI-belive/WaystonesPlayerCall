package com.nekocoffee.waystonesplayercall.util;

import com.nekocoffee.waystonesplayercall.network.payload.PlayerSelectionEntry;
import com.nekocoffee.waystonesplayercall.store.PlayerTeleportSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class PlayerListProvider {
    public static List<PlayerSelectionEntry> getOnlinePlayers(ServerPlayer currentPlayer) {
        MinecraftServer server = currentPlayer.level().getServer();
        if (server == null) {
            return List.of();
        }

        return server.getPlayerList().getPlayers().stream()
                .filter(player -> !player.getUUID().equals(currentPlayer.getUUID()))
                .map(player -> new PlayerSelectionEntry(
                        player.getUUID(),
                        player.getName().getString(),
                        player.level().dimension().identifier(),
                        player.blockPosition(),
                        PlayerTeleportSettings.getEffectiveRequestMode(player)
                ))
                .toList();
    }
}
