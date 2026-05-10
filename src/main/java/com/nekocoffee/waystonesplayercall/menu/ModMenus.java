package com.nekocoffee.waystonesplayercall.menu;

import com.nekocoffee.waystonesplayercall.WaystonesPlayerCall;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, WaystonesPlayerCall.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<PlayerSelectionMenu>> PLAYER_SELECTION = MENUS.register(
            "player_selection",
            () -> IMenuTypeExtension.create(PlayerSelectionMenu::new)
    );

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
