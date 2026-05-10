package com.nekocoffee.waystonesplayercall.client.screen;

import com.nekocoffee.waystonesplayercall.menu.PlayerSelectionMenu;
import com.nekocoffee.waystonesplayercall.network.ServerboundTeleportToPlayerPacket;
import com.nekocoffee.waystonesplayercall.network.payload.PlayerSelectionEntry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.List;

public class PlayerSelectionScreen extends AbstractContainerScreen<PlayerSelectionMenu> {
    private static final int PANEL_WIDTH = 240;
    private static final int HEADER_HEIGHT = 30;
    private static final int ENTRY_HEIGHT = 24;
    private static final int FOOTER_HEIGHT = 12;

    public PlayerSelectionScreen(PlayerSelectionMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = PANEL_WIDTH;
        imageHeight = Math.max(80, HEADER_HEIGHT + menu.getPlayers().size() * ENTRY_HEIGHT + FOOTER_HEIGHT);
    }

    @Override
    protected void init() {
        super.init();

        int y = topPos + HEADER_HEIGHT;
        for (PlayerSelectionEntry entry : menu.getPlayers()) {
            addRenderableWidget(Button.builder(entryLabel(entry), button -> selectPlayer(entry))
                    .pos(leftPos + 20, y)
                    .size(imageWidth - 40, 20)
                    .build());
            y += ENTRY_HEIGHT;
        }
    }

    private Component entryLabel(PlayerSelectionEntry entry) {
        return Component.literal(entry.name() + "  [" + entry.dimension().getPath() + "]");
    }

    private void selectPlayer(PlayerSelectionEntry entry) {
        ClientPacketDistributor.sendToServer(new ServerboundTeleportToPlayerPacket(entry.uuid()));
        onClose();
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xCC101010);
        guiGraphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + 1, 0xFF707070);
        guiGraphics.fill(leftPos, topPos + imageHeight - 1, leftPos + imageWidth, topPos + imageHeight, 0xFF707070);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawCenteredString(font, title, imageWidth / 2, 10, 0xFFFFFF);
        if (menu.getPlayers().isEmpty()) {
            guiGraphics.drawCenteredString(
                    font,
                    ChatFormatting.RED + I18n.get("gui.waystonesplayercall.player_selection.no_players_online"),
                    imageWidth / 2,
                    imageHeight / 2 - 5,
                    0xFFFFFF
            );
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
