package com.nekocoffee.waystonesplayercall.core;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerTeleportRequestManager {
    private static final long REQUEST_TIMEOUT_MILLIS = 15_000L;
    private static final Map<UUID, PendingTeleportRequest> REQUESTS_BY_TARGET = new ConcurrentHashMap<>();
    private static final Map<UUID, UUID> TARGET_BY_SOURCE = new ConcurrentHashMap<>();

    public static boolean hasPendingRequestFor(ServerPlayer targetPlayer) {
        PendingTeleportRequest request = REQUESTS_BY_TARGET.get(targetPlayer.getUUID());
        if (request == null) {
            return false;
        }

        if (request.isExpired()) {
            expire(request, targetPlayer.level().getServer());
            return false;
        }

        return true;
    }

    public static void create(ServerPlayer sourcePlayer, ServerPlayer targetPlayer) {
        cancelSourceRequest(sourcePlayer.getUUID(), sourcePlayer.level().getServer(), false);
        PendingTeleportRequest replaced = REQUESTS_BY_TARGET.remove(targetPlayer.getUUID());
        if (replaced != null) {
            TARGET_BY_SOURCE.remove(replaced.sourceUuid());
            notifySource(replaced, sourcePlayer.level().getServer(), Component.translatable("chat.waystonesplayercall.teleport_request_replaced").withStyle(ChatFormatting.RED));
        }

        PendingTeleportRequest request = new PendingTeleportRequest(sourcePlayer.getUUID(), targetPlayer.getUUID(), System.currentTimeMillis() + REQUEST_TIMEOUT_MILLIS);
        REQUESTS_BY_TARGET.put(targetPlayer.getUUID(), request);
        TARGET_BY_SOURCE.put(sourcePlayer.getUUID(), targetPlayer.getUUID());

        sourcePlayer.closeContainer();
        sourcePlayer.sendSystemMessage(Component.translatable("chat.waystonesplayercall.teleport_request_sent", targetPlayer.getDisplayName()).withStyle(ChatFormatting.GOLD));
        showRequestPrompt(sourcePlayer, targetPlayer);
    }

    public static void accept(ServerPlayer targetPlayer) {
        PendingTeleportRequest request = REQUESTS_BY_TARGET.remove(targetPlayer.getUUID());
        if (request == null) {
            return;
        }
        TARGET_BY_SOURCE.remove(request.sourceUuid());

        MinecraftServer server = targetPlayer.level().getServer();
        ServerPlayer sourcePlayer = server.getPlayerList().getPlayer(request.sourceUuid());
        if (sourcePlayer == null || request.isExpired()) {
            targetPlayer.displayClientMessage(Component.translatable("chat.waystonesplayercall.teleport_request_expired").withStyle(ChatFormatting.RED), true);
            return;
        }

        targetPlayer.displayClientMessage(Component.translatable("chat.waystonesplayercall.teleport_request_accepted_target", sourcePlayer.getDisplayName()).withStyle(ChatFormatting.GREEN), true);
        sourcePlayer.sendSystemMessage(Component.translatable("chat.waystonesplayercall.teleport_request_accepted_source", targetPlayer.getDisplayName()).withStyle(ChatFormatting.GREEN));
        PlayerTeleportExecutor.teleportToPlayer(sourcePlayer, targetPlayer);
    }

    public static void reject(ServerPlayer targetPlayer) {
        PendingTeleportRequest request = REQUESTS_BY_TARGET.remove(targetPlayer.getUUID());
        if (request == null) {
            return;
        }
        TARGET_BY_SOURCE.remove(request.sourceUuid());

        MinecraftServer server = targetPlayer.level().getServer();
        ServerPlayer sourcePlayer = server.getPlayerList().getPlayer(request.sourceUuid());
        if (sourcePlayer != null) {
            sourcePlayer.sendSystemMessage(Component.translatable("chat.waystonesplayercall.teleport_request_rejected_source", targetPlayer.getDisplayName()).withStyle(ChatFormatting.RED));
        }
        targetPlayer.displayClientMessage(Component.translatable("chat.waystonesplayercall.teleport_request_rejected_target").withStyle(ChatFormatting.RED), true);
    }

    public static void tick(MinecraftServer server) {
        Iterator<PendingTeleportRequest> iterator = REQUESTS_BY_TARGET.values().iterator();
        while (iterator.hasNext()) {
            PendingTeleportRequest request = iterator.next();
            if (request.isExpired()) {
                iterator.remove();
                TARGET_BY_SOURCE.remove(request.sourceUuid());
                notifySource(request, server, Component.translatable("chat.waystonesplayercall.teleport_request_timeout").withStyle(ChatFormatting.RED));
                ServerPlayer targetPlayer = server.getPlayerList().getPlayer(request.targetUuid());
                if (targetPlayer != null) {
                    targetPlayer.displayClientMessage(Component.translatable("chat.waystonesplayercall.teleport_request_expired").withStyle(ChatFormatting.RED), true);
                }
            } else {
                ServerPlayer sourcePlayer = server.getPlayerList().getPlayer(request.sourceUuid());
                ServerPlayer targetPlayer = server.getPlayerList().getPlayer(request.targetUuid());
                if (sourcePlayer != null && targetPlayer != null) {
                    long secondsLeft = Math.max(1L, (long) Math.ceil((request.expiresAtMillis() - System.currentTimeMillis()) / 1000d));
                    targetPlayer.displayClientMessage(
                            Component.translatable("chat.waystonesplayercall.teleport_request_prompt_countdown", sourcePlayer.getDisplayName(), secondsLeft).withStyle(ChatFormatting.GOLD),
                            true
                    );
                }
            }
        }
    }

    private static void cancelSourceRequest(UUID sourceUuid, MinecraftServer server, boolean notify) {
        UUID targetUuid = TARGET_BY_SOURCE.remove(sourceUuid);
        if (targetUuid == null) {
            return;
        }

        PendingTeleportRequest request = REQUESTS_BY_TARGET.remove(targetUuid);
        if (notify && request != null) {
            notifySource(request, server, Component.translatable("chat.waystonesplayercall.teleport_request_cancelled").withStyle(ChatFormatting.RED));
        }
    }

    private static void expire(PendingTeleportRequest request, MinecraftServer server) {
        REQUESTS_BY_TARGET.remove(request.targetUuid(), request);
        TARGET_BY_SOURCE.remove(request.sourceUuid(), request.targetUuid());
        notifySource(request, server, Component.translatable("chat.waystonesplayercall.teleport_request_timeout").withStyle(ChatFormatting.RED));
    }

    private static void notifySource(PendingTeleportRequest request, MinecraftServer server, Component message) {
        ServerPlayer sourcePlayer = server.getPlayerList().getPlayer(request.sourceUuid());
        if (sourcePlayer != null) {
            sourcePlayer.sendSystemMessage(message);
        }
    }

    private static void showRequestPrompt(ServerPlayer sourcePlayer, ServerPlayer targetPlayer) {
        targetPlayer.displayClientMessage(
                Component.translatable("chat.waystonesplayercall.teleport_request_prompt", sourcePlayer.getDisplayName()).withStyle(ChatFormatting.GOLD),
                true
        );
        targetPlayer.level().playSound(null, targetPlayer.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.35f, 1.2f);
    }

    private record PendingTeleportRequest(UUID sourceUuid, UUID targetUuid, long expiresAtMillis) {
        private boolean isExpired() {
            return System.currentTimeMillis() >= expiresAtMillis;
        }
    }
}
