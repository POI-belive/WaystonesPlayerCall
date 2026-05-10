package com.nekocoffee.waystonesplayercall.client;

import com.nekocoffee.waystonesplayercall.client.screen.PlayerSelectionScreen;
import com.nekocoffee.waystonesplayercall.menu.ModMenus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public class ModScreens {
    public static void register(RegisterMenuScreensEvent event) {
        event.register(ModMenus.PLAYER_SELECTION.get(), PlayerSelectionScreen::new);
    }
}
