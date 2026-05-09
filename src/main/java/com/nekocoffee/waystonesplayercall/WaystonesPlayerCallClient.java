package com.nekocoffee.waystonesplayercall;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// 这个类不会在专用服务端加载，因此在这里访问客户端代码是安全的。
@Mod(value = WaystonesPlayerCall.MODID, dist = Dist.CLIENT)
// 可以使用 EventBusSubscriber 自动注册本类中所有带 @SubscribeEvent 注解的静态方法。
@EventBusSubscriber(modid = WaystonesPlayerCall.MODID, value = Dist.CLIENT)
public class WaystonesPlayerCallClient {
    public WaystonesPlayerCallClient(ModContainer container) {
        // 允许 NeoForge 为本模组的配置创建配置界面。
        // 可以在 Mods 界面中点击你的模组，再点击 config 进入这个配置界面。
        // 不要忘记在 en_us.json 中为配置项添加翻译。
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // 一些客户端初始化代码
        WaystonesPlayerCall.LOGGER.info("HELLO FROM CLIENT SETUP");
        WaystonesPlayerCall.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }
}
