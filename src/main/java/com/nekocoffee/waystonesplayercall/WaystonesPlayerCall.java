package com.nekocoffee.waystonesplayercall;

import com.mojang.logging.LogUtils;
import com.nekocoffee.waystonesplayercall.event.ModServerEvents;
import com.nekocoffee.waystonesplayercall.item.ModItems;
import com.nekocoffee.waystonesplayercall.menu.ModMenus;
import com.nekocoffee.waystonesplayercall.network.ModNetworking;
import com.nekocoffee.waystonesplayercall.registry.ModCreativeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

// 这里的值需要和 META-INF/neoforge.mods.toml 中的 modId 保持一致
@Mod(WaystonesPlayerCall.MODID)
public class WaystonesPlayerCall {
    public static final String MODID = "waystonesplayercall";
    public static final Logger LOGGER = LogUtils.getLogger();

    public WaystonesPlayerCall(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModNetworking::register);

        ModItems.register(modEventBus);
        ModMenus.register(modEventBus);
        ModCreativeTabs.register(modEventBus);

        NeoForge.EVENT_BUS.addListener(ModServerEvents::onServerTick);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Waystones Player Call common setup complete");
    }
}
