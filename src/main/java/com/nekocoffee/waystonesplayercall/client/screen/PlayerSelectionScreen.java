package com.nekocoffee.waystonesplayercall.client.screen;

import com.nekocoffee.waystonesplayercall.menu.PlayerSelectionMenu;
import com.nekocoffee.waystonesplayercall.network.ServerboundTeleportToPlayerPacket;
import com.nekocoffee.waystonesplayercall.network.payload.PlayerSelectionEntry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PlayerSelectionScreen extends AbstractContainerScreen<PlayerSelectionMenu> {
    private static final int HEADER_HEIGHT = 64;
    private static final int FOOTER_HEIGHT = 25;
    private static final int ENTRY_HEIGHT = 22;
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;

    private List<PlayerSelectionEntry> filteredPlayers;
    private String searchText = "";
    private EditBox searchBox;
    private Button previousPageButton;
    private Button nextPageButton;
    private int pageOffset;
    private int buttonsPerPage;

    public PlayerSelectionScreen(PlayerSelectionMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        filteredPlayers = new ArrayList<>(menu.getPlayers());
        imageWidth = 270;
        imageHeight = 200;
    }

    @Override
    protected void init() {
        int maxContentHeight = (int) (height * 0.6f);
        int maxButtonsPerPage = Math.max(1, (maxContentHeight - HEADER_HEIGHT - FOOTER_HEIGHT) / ENTRY_HEIGHT);
        buttonsPerPage = Math.max(4, Math.min(maxButtonsPerPage, Math.max(1, menu.getPlayers().size())));
        imageWidth = width;
        imageHeight = HEADER_HEIGHT + buttonsPerPage * ENTRY_HEIGHT + FOOTER_HEIGHT;

        super.init();
        updateList(false);
    }

    private void updateList(boolean keepSearchFocused) {
        clearWidgets();

        String normalizedSearchText = searchText.toLowerCase(Locale.ROOT);
        filteredPlayers = menu.getPlayers().stream()
                .filter(entry -> entry.name().toLowerCase(Locale.ROOT).contains(normalizedSearchText))
                .toList();

        int maxPageOffset = Math.max(0, (filteredPlayers.size() - 1) / buttonsPerPage);
        pageOffset = Math.max(0, Math.min(pageOffset, maxPageOffset));

        searchBox = new EditBox(font, width / 2 - 99, topPos + HEADER_HEIGHT - 24, 198, 20, Component.empty());
        searchBox.setValue(searchText);
        searchBox.setResponder(text -> {
            searchText = text;
            pageOffset = 0;
            updateList(true);
        });
        searchBox.setFocused(keepSearchFocused);
        addRenderableWidget(searchBox);

        int y = topPos + HEADER_HEIGHT;
        for (int i = 0; i < buttonsPerPage; i++) {
            int entryIndex = pageOffset * buttonsPerPage + i;
            if (entryIndex >= filteredPlayers.size()) {
                break;
            }

            PlayerSelectionEntry entry = filteredPlayers.get(entryIndex);
            addRenderableWidget(new PlayerButton(width / 2 - BUTTON_WIDTH / 2, y, entry, button -> selectPlayer(entry)));
            y += ENTRY_HEIGHT;
        }

        int pageButtonY = topPos + HEADER_HEIGHT + buttonsPerPage * ENTRY_HEIGHT + (filteredPlayers.isEmpty() ? 0 : 10);
        previousPageButton = Button.builder(Component.translatable("gui.waystonesplayercall.player_selection.previous_page"), button -> {
            pageOffset--;
            updateList(false);
        }).pos(width / 2 - 100, pageButtonY).size(95, 20).build();
        previousPageButton.active = pageOffset > 0;
        addRenderableWidget(previousPageButton);

        nextPageButton = Button.builder(Component.translatable("gui.waystonesplayercall.player_selection.next_page"), button -> {
            pageOffset++;
            updateList(false);
        }).pos(width / 2 + 5, pageButtonY).size(95, 20).build();
        nextPageButton.active = pageOffset < maxPageOffset;
        addRenderableWidget(nextPageButton);
    }

    private void selectPlayer(PlayerSelectionEntry entry) {
        ClientPacketDistributor.sendToServer(new ServerboundTeleportToPlayerPacket(entry.uuid()));
        onClose();
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawCenteredString(font, title, imageWidth / 2, 20, 0xFFFFFFFF);
        if (filteredPlayers.isEmpty()) {
            guiGraphics.drawCenteredString(
                    font,
                    ChatFormatting.RED + I18n.get("gui.waystonesplayercall.player_selection.no_players_online"),
                    imageWidth / 2,
                    imageHeight / 2 - 20,
                    0xFFFFFFFF
            );
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (searchBox == null) {
            return super.keyPressed(event);
        }

        if (!searchBox.isFocused() || (event.isEscape() && shouldCloseOnEsc())) {
            return super.keyPressed(event);
        }

        return searchBox.keyPressed(event);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    private static class PlayerButton extends Button.Plain {
        private final PlayerSelectionEntry entry;

        private PlayerButton(int x, int y, PlayerSelectionEntry entry, OnPress onPress) {
            super(x, y, BUTTON_WIDTH, BUTTON_HEIGHT, Component.literal(entry.name()), onPress, Button.DEFAULT_NARRATION);
            this.entry = entry;
        }

        @Override
        public void renderContents(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            super.renderContents(guiGraphics, mouseX, mouseY, partialTick);

            String dimension = entry.dimension().getPath();
            int dimensionWidth = Minecraft.getInstance().font.width(dimension);
            if (Minecraft.getInstance().font.width(getMessage()) < 120 && dimensionWidth < 70) {
                guiGraphics.drawString(Minecraft.getInstance().font, dimension, getX() + getWidth() - dimensionWidth - 4, getY() + 6, 0xFFFFFFFF);
            }
        }
    }
}
