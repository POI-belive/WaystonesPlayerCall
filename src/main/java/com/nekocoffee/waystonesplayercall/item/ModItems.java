package com.nekocoffee.waystonesplayercall.item;

import com.nekocoffee.waystonesplayercall.WaystonesPlayerCall;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(WaystonesPlayerCall.MODID);

    public static final DeferredItem<Item> PLAYER_CALL = ITEMS.registerItem("player_call", properties -> new PlayerCallItem(properties.stacksTo(1)));

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
