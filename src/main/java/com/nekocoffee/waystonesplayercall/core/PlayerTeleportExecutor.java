package com.nekocoffee.waystonesplayercall.core;

import com.nekocoffee.waystonesplayercall.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

public class PlayerTeleportExecutor {
    public static boolean teleportToPlayer(ServerPlayer sourcePlayer, ServerPlayer targetPlayer) {
        long cooldownMillisLeft = PlayerTeleportCooldownService.getCooldownMillisLeft(sourcePlayer);
        if (cooldownMillisLeft > 0L) {
            long cooldownSecondsLeft = Math.max(1L, (long) Math.ceil(cooldownMillisLeft / 1000d));
            sourcePlayer.sendSystemMessage(Component.translatable("chat.waystonesplayercall.teleport_cooldown", cooldownSecondsLeft).withStyle(ChatFormatting.GOLD));
            return false;
        }

        int experienceCost = PlayerTeleportCostService.calculateExperienceCost(sourcePlayer, targetPlayer);
        if (!PlayerTeleportCostService.canAfford(sourcePlayer, experienceCost)) {
            return false;
        }

        ServerLevel targetLevel = (ServerLevel) targetPlayer.level();
        boolean success = sourcePlayer.teleportTo(
                targetLevel,
                targetPlayer.getX(),
                targetPlayer.getY(),
                targetPlayer.getZ(),
                Set.of(),
                targetPlayer.getYRot(),
                targetPlayer.getXRot(),
                false
        );

        if (!success) {
            sourcePlayer.sendSystemMessage(Component.translatable("chat.waystonesplayercall.teleport_failed").withStyle(ChatFormatting.RED));
            return false;
        }

        PlayerTeleportCostService.consume(sourcePlayer, experienceCost);
        PlayerTeleportCooldownService.startCooldown(sourcePlayer);
        sourcePlayer.getCooldowns().addCooldown(new ItemStack(ModItems.PLAYER_CALL.get()), PlayerTeleportCooldownService.COOLDOWN_TICKS);

        sourcePlayer.setYHeadRot(targetPlayer.getYHeadRot());
        sourcePlayer.closeContainer();
        sourcePlayer.level().playSound(null, sourcePlayer.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.1f, 1f);
        targetLevel.playSound(null, targetPlayer.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.1f, 1f);
        sourcePlayer.sendSystemMessage(Component.translatable("chat.waystonesplayercall.teleported_to_player", targetPlayer.getDisplayName()).withStyle(ChatFormatting.GREEN));
        return true;
    }
}
