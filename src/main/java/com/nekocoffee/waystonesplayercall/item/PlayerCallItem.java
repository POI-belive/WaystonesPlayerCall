package com.nekocoffee.waystonesplayercall.item;

import com.nekocoffee.waystonesplayercall.core.PlayerTeleportCooldownService;
import com.nekocoffee.waystonesplayercall.core.PlayerTeleportRequestManager;
import com.nekocoffee.waystonesplayercall.menu.ModMenus;
import com.nekocoffee.waystonesplayercall.menu.PlayerSelectionMenu;
import com.nekocoffee.waystonesplayercall.network.payload.PlayerSelectionEntry;
import com.nekocoffee.waystonesplayercall.store.PlayerTeleportSettings;
import com.nekocoffee.waystonesplayercall.store.TeleportRequestMode;
import com.nekocoffee.waystonesplayercall.util.PlayerListProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

public class PlayerCallItem extends Item {
    public PlayerCallItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }

        if (PlayerTeleportRequestManager.hasPendingRequestFor(serverPlayer)) {
            if (player.isShiftKeyDown()) {
                PlayerTeleportRequestManager.reject(serverPlayer);
            } else {
                PlayerTeleportRequestManager.accept(serverPlayer);
            }
            return InteractionResult.SUCCESS;
        }

        long cooldownMillisLeft = PlayerTeleportCooldownService.getCooldownMillisLeft(serverPlayer);
        if (cooldownMillisLeft > 0L) {
            long cooldownSecondsLeft = Math.max(1L, (long) Math.ceil(cooldownMillisLeft / 1000d));
            serverPlayer.sendSystemMessage(Component.translatable("chat.waystonesplayercall.teleport_cooldown", cooldownSecondsLeft).withStyle(ChatFormatting.GOLD));
            return InteractionResult.FAIL;
        }

        List<PlayerSelectionEntry> entries = PlayerListProvider.getOnlinePlayers(serverPlayer);
        TeleportRequestMode requestMode = PlayerTeleportSettings.getSavedRequestMode(serverPlayer);
        serverPlayer.openMenu(
                new SimpleMenuProvider(
                        (containerId, inventory, menuPlayer) -> new PlayerSelectionMenu(ModMenus.PLAYER_SELECTION.get(), containerId, entries, requestMode),
                        Component.translatable("container.waystonesplayercall.player_selection")
                ),
                buffer -> PlayerSelectionMenu.writeEntries(buffer, entries, requestMode)
        );
        level.playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRIGGER, SoundSource.PLAYERS, 0.1f, 2f);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
