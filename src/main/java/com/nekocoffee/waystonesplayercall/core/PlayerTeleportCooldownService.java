package com.nekocoffee.waystonesplayercall.core;

import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerTeleportCooldownService {
    public static final int COOLDOWN_SECONDS = 10;
    public static final int COOLDOWN_TICKS = COOLDOWN_SECONDS * 20;

    private static final Map<UUID, Long> COOLDOWN_UNTIL = new ConcurrentHashMap<>();

    public static long getCooldownMillisLeft(ServerPlayer player) {
        long cooldownUntil = COOLDOWN_UNTIL.getOrDefault(player.getUUID(), 0L);
        long millisLeft = cooldownUntil - System.currentTimeMillis();
        if (millisLeft <= 0L) {
            COOLDOWN_UNTIL.remove(player.getUUID(), cooldownUntil);
            return 0L;
        }

        return millisLeft;
    }

    public static boolean isOnCooldown(ServerPlayer player) {
        return getCooldownMillisLeft(player) > 0L;
    }

    public static void startCooldown(ServerPlayer player) {
        COOLDOWN_UNTIL.put(player.getUUID(), System.currentTimeMillis() + COOLDOWN_SECONDS * 1000L);
    }
}
