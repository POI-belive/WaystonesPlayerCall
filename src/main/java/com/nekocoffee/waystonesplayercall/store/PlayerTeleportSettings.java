package com.nekocoffee.waystonesplayercall.store;

import com.nekocoffee.waystonesplayercall.WaystonesPlayerCall;
import com.nekocoffee.waystonesplayercall.item.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class PlayerTeleportSettings {
    private static final String DATA_KEY = WaystonesPlayerCall.MODID;
    private static final String REQUEST_MODE_KEY = "requestMode";

    public static TeleportRequestMode getSavedRequestMode(ServerPlayer player) {
        CompoundTag data = player.getPersistentData().getCompoundOrEmpty(DATA_KEY);
        return TeleportRequestMode.byOrdinal(data.getIntOr(REQUEST_MODE_KEY, TeleportRequestMode.ACCEPT_ALL.ordinal()));
    }

    public static TeleportRequestMode getEffectiveRequestMode(ServerPlayer player) {
        if (!hasPlayerCallStone(player)) {
            return TeleportRequestMode.ACCEPT_ALL;
        }

        return getSavedRequestMode(player);
    }

    public static void setRequestMode(ServerPlayer player, TeleportRequestMode mode) {
        CompoundTag root = player.getPersistentData();
        CompoundTag data = root.getCompoundOrEmpty(DATA_KEY);
        data.putInt(REQUEST_MODE_KEY, mode.ordinal());
        root.put(DATA_KEY, data);
    }

    public static boolean hasPlayerCallStone(ServerPlayer player) {
        return player.getInventory().contains(stack -> stack.is(ModItems.PLAYER_CALL.get()));
    }
}
