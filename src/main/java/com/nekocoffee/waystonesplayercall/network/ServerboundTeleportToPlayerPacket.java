package com.nekocoffee.waystonesplayercall.network;

import com.nekocoffee.waystonesplayercall.WaystonesPlayerCall;
import com.nekocoffee.waystonesplayercall.core.PlayerTeleportCooldownService;
import com.nekocoffee.waystonesplayercall.core.PlayerTeleportCostService;
import com.nekocoffee.waystonesplayercall.item.ModItems;
import com.nekocoffee.waystonesplayercall.menu.PlayerSelectionMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Set;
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

        long cooldownMillisLeft = PlayerTeleportCooldownService.getCooldownMillisLeft(sourcePlayer);
        if (cooldownMillisLeft > 0L) {
            long cooldownSecondsLeft = Math.max(1L, (long) Math.ceil(cooldownMillisLeft / 1000d));
            sourcePlayer.sendSystemMessage(Component.translatable("chat.waystonesplayercall.teleport_cooldown", cooldownSecondsLeft).withStyle(ChatFormatting.GOLD));
            return;
        }

        int experienceCost = PlayerTeleportCostService.calculateExperienceCost(sourcePlayer, targetPlayer);
        if (!PlayerTeleportCostService.canAfford(sourcePlayer, experienceCost)) {
            return;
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
            return;
        }

        PlayerTeleportCostService.consume(sourcePlayer, experienceCost);
        PlayerTeleportCooldownService.startCooldown(sourcePlayer);
        sourcePlayer.getCooldowns().addCooldown(new ItemStack(ModItems.PLAYER_CALL.get()), PlayerTeleportCooldownService.COOLDOWN_TICKS);

        sourcePlayer.setYHeadRot(targetPlayer.getYHeadRot());
        sourcePlayer.closeContainer();
        sourcePlayer.level().playSound(null, sourcePlayer.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.1f, 1f);
        targetLevel.playSound(null, targetPlayer.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.1f, 1f);
        sourcePlayer.sendSystemMessage(Component.translatable("chat.waystonesplayercall.teleported_to_player", targetPlayer.getDisplayName()).withStyle(ChatFormatting.GREEN));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
