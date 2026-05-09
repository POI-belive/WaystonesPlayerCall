package com.nekocoffee.waystonesplayercall;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

// 这里的值需要和 META-INF/neoforge.mods.toml 中的 modId 保持一致
@Mod(WaystonesPlayerCall.MODID)
public class WaystonesPlayerCall {
    // 在统一位置定义 mod id，方便其它地方引用
    public static final String MODID = "waystonesplayercall";
    // 直接引用一个 slf4j 日志记录器
    public static final Logger LOGGER = LogUtils.getLogger();
    // 创建用于注册方块的 Deferred Register，所有方块都会注册到 "waystonesplayercall" 命名空间下
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    // 创建用于注册物品的 Deferred Register，所有物品都会注册到 "waystonesplayercall" 命名空间下
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    // 创建用于注册创造模式物品栏标签页的 Deferred Register，所有标签页都会注册到 "waystonesplayercall" 命名空间下
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // 创建一个 id 为 "waystonesplayercall:example_block" 的新方块，由命名空间和路径组合而成
    public static final DeferredBlock<Block> EXAMPLE_BLOCK = BLOCKS.registerSimpleBlock("example_block", p -> p.mapColor(MapColor.STONE));
    // 创建一个 id 为 "waystonesplayercall:example_block" 的新方块物品，由命名空间和路径组合而成
    public static final DeferredItem<BlockItem> EXAMPLE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("example_block", EXAMPLE_BLOCK);

    // 创建一个 id 为 "waystonesplayercall:example_id" 的新食物物品，营养值为 1，饱和度为 2
    public static final DeferredItem<Item> EXAMPLE_ITEM = ITEMS.registerSimpleItem("example_item", p -> p.food(new FoodProperties.Builder()
            .alwaysEdible().nutrition(1).saturationModifier(2f).build()));

    // 为示例物品创建一个 id 为 "waystonesplayercall:example_tab" 的创造模式标签页，并放在战斗标签页之后
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("example_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.waystonesplayercall")) // 创造模式标签页标题对应的语言文件 key
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> EXAMPLE_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(EXAMPLE_ITEM.get()); // 将示例物品加入标签页；自定义标签页时优先使用这种方式，而不是事件
            }).build());

    // 模组类的构造方法是模组加载时最先执行的代码。
    // FML 会识别 IEventBus 或 ModContainer 等参数类型，并自动传入对应对象。
    public WaystonesPlayerCall(IEventBus modEventBus, ModContainer modContainer) {
        // 注册 commonSetup 方法，让它在模组加载流程中执行
        modEventBus.addListener(this::commonSetup);

        // 将方块 Deferred Register 注册到模组事件总线，让方块完成注册
        BLOCKS.register(modEventBus);
        // 将物品 Deferred Register 注册到模组事件总线，让物品完成注册
        ITEMS.register(modEventBus);
        // 将创造模式标签页 Deferred Register 注册到模组事件总线，让标签页完成注册
        CREATIVE_MODE_TABS.register(modEventBus);

        // 将当前类注册到 NeoForge 事件总线，用于监听服务端等游戏事件。
        // 只有当这个类本身需要直接响应事件时才需要这样做。
        // 如果这个类里没有类似 onServerStarting() 这种带 @SubscribeEvent 注解的方法，就不需要添加这一行。
        NeoForge.EVENT_BUS.register(this);

        // 注册用于把物品加入创造模式标签页的事件监听
        modEventBus.addListener(this::addCreative);

        // 注册本模组的 ModConfigSpec，让 FML 自动创建并加载配置文件
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // 一些通用初始化代码
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    // 将示例方块物品加入建筑方块标签页
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(EXAMPLE_BLOCK_ITEM);
        }
    }

    // 可以使用 SubscribeEvent，让事件总线自动发现并调用对应方法
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // 服务端启动时执行一些逻辑
        LOGGER.info("HELLO from server starting");
    }
}
