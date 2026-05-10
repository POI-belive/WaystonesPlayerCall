package com.nekocoffee.waystonesplayercall.menu;

import com.nekocoffee.waystonesplayercall.network.payload.PlayerSelectionEntry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class PlayerSelectionMenu extends AbstractContainerMenu {
    private final List<PlayerSelectionEntry> players;

    public PlayerSelectionMenu(MenuType<?> menuType, int containerId, List<PlayerSelectionEntry> players) {
        super(menuType, containerId);
        this.players = List.copyOf(players);
    }

    public PlayerSelectionMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(ModMenus.PLAYER_SELECTION.get(), containerId, readEntries(buffer));
    }

    public static void writeEntries(RegistryFriendlyByteBuf buffer, List<PlayerSelectionEntry> entries) {
        buffer.writeVarInt(entries.size());
        for (PlayerSelectionEntry entry : entries) {
            entry.write(buffer);
        }
    }

    public static List<PlayerSelectionEntry> readEntries(RegistryFriendlyByteBuf buffer) {
        int size = buffer.readVarInt();
        List<PlayerSelectionEntry> entries = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            entries.add(PlayerSelectionEntry.read(buffer));
        }
        return entries;
    }

    public List<PlayerSelectionEntry> getPlayers() {
        return players;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
