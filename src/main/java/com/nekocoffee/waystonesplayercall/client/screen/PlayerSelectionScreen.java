package com.nekocoffee.waystonesplayercall.client.screen;

import com.nekocoffee.waystonesplayercall.core.PlayerTeleportCostService;
import com.nekocoffee.waystonesplayercall.menu.PlayerSelectionMenu;
import com.nekocoffee.waystonesplayercall.network.ServerboundSetTeleportRequestModePacket;
import com.nekocoffee.waystonesplayercall.network.ServerboundTeleportToPlayerPacket;
import com.nekocoffee.waystonesplayercall.network.payload.PlayerSelectionEntry;
import com.nekocoffee.waystonesplayercall.store.TeleportRequestMode;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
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
    private static final Identifier[] ENABLED_LEVEL_SPRITES = new Identifier[]{
            Identifier.withDefaultNamespace("container/enchanting_table/level_1"),
            Identifier.withDefaultNamespace("container/enchanting_table/level_2"),
            Identifier.withDefaultNamespace("container/enchanting_table/level_3")};
    private static final Identifier[] DISABLED_LEVEL_SPRITES = new Identifier[]{
            Identifier.withDefaultNamespace("container/enchanting_table/level_1_disabled"),
            Identifier.withDefaultNamespace("container/enchanting_table/level_2_disabled"),
            Identifier.withDefaultNamespace("container/enchanting_table/level_3_disabled")};

    private List<PlayerSelectionEntry> filteredPlayers;
    private final List<Button> playerListWidgets = new ArrayList<>();
    private String searchText = "";
    private EditBox searchBox;
    private Button previousPageButton;
    private Button nextPageButton;
    private RequestModeButton requestModeButton;
    private TeleportRequestMode requestMode;
    private int pageOffset;
    private int buttonsPerPage;

    public PlayerSelectionScreen(PlayerSelectionMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        filteredPlayers = new ArrayList<>(menu.getPlayers());
        requestMode = menu.getRequestMode();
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

        searchBox = new EditBox(font, width / 2 - 99, topPos + HEADER_HEIGHT - 24, 198, 20, Component.empty());
        searchBox.setValue(searchText);
        searchBox.setResponder(text -> {
            searchText = text;
            pageOffset = 0;
            updateList();
        });
        addRenderableWidget(searchBox);
        requestModeButton = new RequestModeButton(width / 2 + 104, topPos + HEADER_HEIGHT - 24, requestMode, button -> cycleRequestMode());
        addRenderableWidget(requestModeButton);
        updateList();
    }

    private void updateList() {
        for (Button widget : playerListWidgets) {
            removeWidget(widget);
        }
        playerListWidgets.clear();

        String normalizedSearchText = searchText.toLowerCase(Locale.ROOT);
        filteredPlayers = menu.getPlayers().stream()
                .filter(entry -> entry.name().toLowerCase(Locale.ROOT).contains(normalizedSearchText))
                .toList();

        int maxPageOffset = Math.max(0, (filteredPlayers.size() - 1) / buttonsPerPage);
        pageOffset = Math.max(0, Math.min(pageOffset, maxPageOffset));

        int y = topPos + HEADER_HEIGHT;
        for (int i = 0; i < buttonsPerPage; i++) {
            int entryIndex = pageOffset * buttonsPerPage + i;
            if (entryIndex >= filteredPlayers.size()) {
                break;
            }

            PlayerSelectionEntry entry = filteredPlayers.get(entryIndex);
            PlayerButton button = new PlayerButton(width / 2 - BUTTON_WIDTH / 2, y, entry, buttonWidget -> selectPlayer(entry));
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                button.active = entry.requestMode() != TeleportRequestMode.DENY_ALL
                        && PlayerTeleportCostService.canAfford(player, PlayerTeleportCostService.calculateExperienceCost(player, entry));
            }
            addPlayerListWidget(button);
            y += ENTRY_HEIGHT;
        }

        int pageButtonY = topPos + HEADER_HEIGHT + buttonsPerPage * ENTRY_HEIGHT + (filteredPlayers.isEmpty() ? 0 : 10);
        previousPageButton = Button.builder(Component.translatable("gui.waystonesplayercall.player_selection.previous_page"), button -> {
            pageOffset--;
            updateList();
        }).pos(width / 2 - 100, pageButtonY).size(95, 20).build();
        previousPageButton.active = pageOffset > 0;
        addPlayerListWidget(previousPageButton);

        nextPageButton = Button.builder(Component.translatable("gui.waystonesplayercall.player_selection.next_page"), button -> {
            pageOffset++;
            updateList();
        }).pos(width / 2 + 5, pageButtonY).size(95, 20).build();
        nextPageButton.active = pageOffset < maxPageOffset;
        addPlayerListWidget(nextPageButton);
    }

    private void addPlayerListWidget(Button button) {
        playerListWidgets.add(button);
        addRenderableWidget(button);
    }

    private void cycleRequestMode() {
        requestMode = requestMode.next();
        menu.setRequestMode(requestMode);
        requestModeButton.setMode(requestMode);
        ClientPacketDistributor.sendToServer(new ServerboundSetTeleportRequestModePacket(requestMode));
    }

    private static Component requestModeName(TeleportRequestMode mode) {
        return switch (mode) {
            case ACCEPT_ALL -> Component.translatable("gui.waystonesplayercall.player_selection.mode.accept_all");
            case DENY_ALL -> Component.translatable("gui.waystonesplayercall.player_selection.mode.deny_all");
            case ASK_EACH -> Component.translatable("gui.waystonesplayercall.player_selection.mode.ask_each");
        };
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

            Player player = Minecraft.getInstance().player;
            if (player != null) {
                if (entry.requestMode() == TeleportRequestMode.DENY_ALL) {
                    guiGraphics.drawString(Minecraft.getInstance().font, "X", getX() + 6, getY() + 6, 0xFFFF5555);
                    if (isHovered()) {
                        guiGraphics.setTooltipForNextFrame(Minecraft.getInstance().font,
                                List.of(Component.translatable("gui.waystonesplayercall.player_selection.denied_tooltip")),
                                java.util.Optional.empty(),
                                mouseX,
                                mouseY);
                    }
                    return;
                } else if (entry.requestMode() == TeleportRequestMode.ASK_EACH) {
                    guiGraphics.drawString(Minecraft.getInstance().font, "?", getX() + 6, getY() + 6, 0xFFFFFF55);
                }

                int cost = PlayerTeleportCostService.calculateExperienceCost(player, entry);
                int levels = PlayerTeleportCostService.calculateLevelCostFromExperiencePoints(player, cost);
                if (levels > 0) {
                    boolean canAfford = PlayerTeleportCostService.canAfford(player, cost);
                    int spriteIndex = Math.max(0, Math.min(levels, 3) - 1);
                    guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, canAfford ? ENABLED_LEVEL_SPRITES[spriteIndex] : DISABLED_LEVEL_SPRITES[spriteIndex], getX() + 2, getY() + 2, 16, 16);
                    if (levels > 3) {
                        guiGraphics.drawString(Minecraft.getInstance().font, "+", getX() + 17, getY() + 6, 0xFFC8FF8F);
                    }
                }
            }
        }
    }

    private static class RequestModeButton extends Button {
        private static final Identifier ACCEPT_SPRITE = Identifier.withDefaultNamespace("pending_invite/accept");
        private static final Identifier DENY_SPRITE = Identifier.withDefaultNamespace("container/beacon/cancel");
        private static final Identifier ASK_SPRITE = Identifier.withDefaultNamespace("icon/info");

        private TeleportRequestMode mode;

        private RequestModeButton(int x, int y, TeleportRequestMode mode, OnPress onPress) {
            super(x, y, 20, 20, requestModeName(mode), onPress, Button.DEFAULT_NARRATION);
            setMode(mode);
        }

        private void setMode(TeleportRequestMode mode) {
            this.mode = mode;
            setMessage(requestModeName(mode));
            setTooltip(Tooltip.create(Component.translatable(
                    "gui.waystonesplayercall.player_selection.mode.tooltip",
                    requestModeName(mode),
                    requestModeName(mode.next())
            )));
        }

        @Override
        protected void renderContents(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            renderDefaultSprite(guiGraphics);
            Identifier sprite = switch (mode) {
                case ACCEPT_ALL -> ACCEPT_SPRITE;
                case DENY_ALL -> DENY_SPRITE;
                case ASK_EACH -> ASK_SPRITE;
            };
            int color = switch (mode) {
                case ACCEPT_ALL -> 0xFF7CFF7C;
                case DENY_ALL -> 0xFFFF7070;
                case ASK_EACH -> 0xFFFFFF70;
            };
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, getX() + 2, getY() + 2, 16, 16, color);
        }
    }
}
