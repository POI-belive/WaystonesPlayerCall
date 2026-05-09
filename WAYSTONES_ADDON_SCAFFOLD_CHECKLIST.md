# Waystones 附属模组脚手架清单

## 1. 这份清单怎么用

这份文档不是讲概念，而是讲“现在就开始搭工程时，具体要建什么”。

适用场景：

- 你准备新建一个独立的 NeoForge 附属模组
- 目标功能是给 Waystones 增加玩家传送能力
- 你想按步骤把第一版工程先跑起来

建议你配合这两份文档一起看：

- [WAYSTONES_ADDON_TUTORIAL.md](/Users/zyb/IdeaProjects/waystonesplayercall-template-1.21.11/WAYSTONES_ADDON_TUTORIAL.md)
- [PLAYER_CALL_DEVELOPMENT_PLAN.md](/Users/zyb/IdeaProjects/WayStonePro/Waystonespro/PLAYER_CALL_DEVELOPMENT_PLAN.md)

这份文档的定位是：

- 直接告诉你先建哪些目录
- 先建哪些 Java 文件
- 每个文件先写到什么程度
- 第一版功能应该怎样一点点拼起来

---

## 2. 第一版目标

脚手架阶段不要一开始就追求“完整成品”。

第一版目标建议只做到下面这些：

1. 模组能启动
2. 能识别 Waystones 和 Balm 依赖
3. 能注册一个 `player_call` 物品
4. 右键物品能打开玩家选择菜单
5. 客户端能显示玩家列表界面
6. 点击玩家后能把选择结果发到服务端
7. 服务端能收到并打印日志或返回提示
8. 最后再接入真正的玩家传送

这就是一个合格的“第一版脚手架”。

---

## 3. 推荐工程命名

建议统一使用下面这套命名：

- 项目名：`WaystonesPlayerCall`
- `modid`：当前项目是 `waystonesplayercall`
- Java 根包：当前项目是 `com.nekocoffee.waystonesplayercall`

如果你后面准备公开发布，建议名字不要太随意，最好从一开始就稳定下来。

---

## 4. 目录树

建议第一版按 ModDevGradle 单模块项目建成下面这样：

```text
WaystonesPlayerCall/
├── build.gradle
├── gradle.properties
├── settings.gradle
├── gradlew
├── gradlew.bat
├── gradle/
└── src/
    └── main/
        ├── java/
        │   └── com/nekocoffee/waystonesplayercall/
        │       ├── WaystonesPlayerCall.java
        │       ├── WaystonesPlayerCallClient.java
        │       ├── client/
        │       │   ├── ModScreens.java
        │       │   └── screen/
        │       │       └── PlayerSelectionScreen.java
        │       ├── compat/
        │       │   └── waystones/
        │       │       └── WaystonesBridge.java
        │       ├── config/
        │       │   └── PlayerCallConfig.java
        │       ├── core/
        │       │   ├── PlayerTeleportExecutor.java
        │       │   ├── PlayerTeleportPermissionService.java
        │       │   ├── PlayerTeleportRequestManager.java
        │       │   └── PlayerTeleportSafetyResolver.java
        │       ├── item/
        │       │   ├── ModItems.java
        │       │   └── PlayerCallItem.java
        │       ├── menu/
        │       │   ├── ModMenus.java
        │       │   └── PlayerSelectionMenu.java
        │       ├── network/
        │       │   ├── ModNetworking.java
        │       │   ├── ServerboundTeleportToPlayerPacket.java
        │       │   └── payload/
        │       │       └── PlayerSelectionEntry.java
        │       ├── registry/
        │       │   └── ModCreativeTabs.java
        │       └── util/
        │           └── PlayerListProvider.java
        ├── resources/
        │   ├── assets/waystonesplayercall/
        │   │   ├── lang/
        │   │   │   ├── en_us.json
        │   │   │   └── zh_cn.json
        │   │   ├── models/
        │   │   │   └── item/
        │   │   │       └── player_call.json
        │   │   └── textures/
        │   │       └── item/
        │   │           └── player_call.png
        │   └── data/waystonesplayercall/
        │       └── recipes/
        │           └── player_call.json
        └── templates/
            └── META-INF/
                └── neoforge.mods.toml
```

如果你使用的是 `mod_id=waystones_player_call`，那资源目录就应该是：

```text
src/main/resources/assets/waystones_player_call/
src/main/resources/data/waystones_player_call/
```

当前项目使用的是 `mod_id=waystonesplayercall`，所以资源目录不带下划线。

旧教程里常见的 `src/main/resources/META-INF/neoforge.mods.toml` 不适用于这个模板。ModDevGradle 会从 `src/main/templates/META-INF/neoforge.mods.toml` 生成最终元数据。

如果你是第一次写模组，这个目录已经足够清晰，而且后面扩展也不会乱。

---

## 5. 必建文件清单

下面这些文件，建议你在工程刚开始时一次建好。

### 5.1 根目录文件

必须有：

- `build.gradle`
- `settings.gradle`
- `gradle.properties`
- `gradlew`
- `gradlew.bat`
- `gradle/`

这些由 NeoForge 模板一般都会带。

### 5.2 模组描述文件

必须有：

- `src/main/templates/META-INF/neoforge.mods.toml`

它决定：

- 你的模组叫什么
- `modid` 是什么
- 依赖哪些模组

在 ModDevGradle 模板里，它是模板文件。构建时 `generateModMetadata` 会把 `${mod_id}` 等变量替换成 `gradle.properties` 中的值。

### 5.3 主入口类

必须有：

- `WaystonesPlayerCall.java`

这个类是整个模组的装配中心。

### 5.4 物品注册类

必须有：

- `ModItems.java`
- `PlayerCallItem.java`

### 5.5 菜单与界面

必须有：

- `ModMenus.java`
- `PlayerSelectionMenu.java`
- `ClientSetup.java`
- `PlayerSelectionScreen.java`

### 5.6 网络层

必须有：

- `ModNetworking.java`
- `ServerboundTeleportToPlayerPacket.java`
- `PlayerSelectionEntry.java`

### 5.7 兼容层

建议一开始就有：

- `WaystonesBridge.java`

### 5.8 核心逻辑层

建议先留空壳：

- `PlayerTeleportExecutor.java`
- `PlayerTeleportPermissionService.java`
- `PlayerTeleportRequestManager.java`
- `PlayerTeleportSafetyResolver.java`

### 5.9 配置类

建议先有：

- `PlayerCallConfig.java`

---

## 6. 每个文件先写什么

这一节是最关键的。

很多新手的问题不是“文件不会建”，而是“文件建好了，不知道先往里面写什么”。

下面按文件逐个说明。

---

## 7. `WaystonesPlayerCall.java`

### 7.1 作用

这是模组主入口。

### 7.2 第一版先做什么

第一版它只需要负责：

- 注册物品
- 注册菜单
- 注册网络
- 注册配置
- 注册客户端初始化

### 7.3 不要做什么

不要在这个类里直接写：

- 玩家传送算法
- 玩家列表过滤逻辑
- 网络包业务处理
- 安全落点查找

这些都应该分出去。

---

## 8. `ModItems.java`

### 8.1 作用

负责统一注册模组物品。

### 8.2 第一版要有的内容

至少注册：

- `player_call`

### 8.3 第一版完成标准

当你进入游戏后，能通过命令拿到：

```mcfunction
/give @p waystones_player_call:player_call
```

就算通过。

当前项目的 `mod_id` 是 `waystonesplayercall`，所以实际命令应当是：

```mcfunction
/give @p waystonesplayercall:player_call
```

---

## 9. `PlayerCallItem.java`

### 9.1 作用

这是玩家使用物品时的入口逻辑。

### 9.2 第一版先写什么

第一版先只做：

1. 玩家右键
2. 仅服务端处理
3. 获取在线玩家列表
4. 打开菜单

### 9.3 第一版不要做什么

不要在这里直接：

- 执行传送
- 扣经验
- 写冷却
- 安全落点搜索

这个类只负责“打开菜单”。

---

## 10. `PlayerSelectionEntry.java`

### 10.1 作用

这是一个轻量数据对象，用于在菜单和客户端之间传输“一个玩家条目”。

### 10.2 建议字段

第一版建议至少有：

- `UUID uuid`
- `String name`
- `ResourceLocation dimensionId`

如果你以后要做更丰富的 UI，可以再加：

- `BlockPos displayPos`
- `boolean canTeleportTo`
- `boolean requiresApproval`

### 10.3 为什么要单独建这个类

因为你不应该把 `ServerPlayer` 这种服务端对象直接传给客户端。

客户端界面只需要一个“可显示的数据模型”。

---

## 11. `PlayerListProvider.java`

### 11.1 作用

负责收集可显示的玩家列表。

### 11.2 第一版先写什么

先实现一个最基础的方法：

- 传入当前玩家
- 从服务端取在线玩家
- 排除自己
- 转成 `PlayerSelectionEntry` 列表

### 11.3 为什么单独抽出来

因为后面你很可能会加：

- 排序规则
- 隐藏离线玩家
- 只显示允许被传送的玩家
- 权限过滤

把它抽出来，后面更好改。

---

## 12. `ModMenus.java`

### 12.1 作用

统一注册菜单类型。

### 12.2 第一版先做什么

只注册一个：

- `player_selection`

---

## 13. `PlayerSelectionMenu.java`

### 13.1 作用

这是服务端菜单对象。

### 13.2 第一版先做什么

它至少需要保存：

- 发起传送的玩家
- 当前可选玩家列表
- 物品上下文

### 13.3 第一版菜单要能做到什么

只要客户端能拿到玩家列表并渲染出来，就算过关。

你不需要在这个阶段把所有规则都塞进去。

---

## 14. `ClientSetup.java`

### 14.1 作用

客户端初始化入口。

### 14.2 第一版要做什么

这里只要完成：

- 把 `player_selection` 菜单绑定到 `PlayerSelectionScreen`

就够了。

---

## 15. `PlayerSelectionScreen.java`

### 15.1 作用

负责显示玩家列表，并处理点击。

### 15.2 第一版先写什么

第一版建议功能最小化：

- 显示一个简单的玩家列表
- 能点某个玩家
- 点击后发包到服务端

### 15.3 可以后面再加的内容

- 搜索框
- 分页
- tooltip
- 当前维度图标
- 距离显示
- 是否允许传送的状态标签

不要一开始就把 UI 做复杂。

---

## 16. `ModNetworking.java`

### 16.1 作用

统一注册网络包。

### 16.2 第一版先做什么

先注册一个客户端到服务端的包：

- `ServerboundTeleportToPlayerPacket`

---

## 17. `ServerboundTeleportToPlayerPacket.java`

### 17.1 作用

玩家在客户端界面点击目标后，把选择的 UUID 发给服务端。

### 17.2 第一版先写什么

第一版建议只做到：

1. 接收 UUID
2. 确认当前菜单类型正确
3. 确认 UUID 在当前菜单的玩家列表里
4. 找到目标玩家
5. 先发送一条调试消息或打印日志

例如：

- “你选择了玩家 X”
- “服务器已收到目标 UUID”

### 17.3 为什么第一版不要直接上真正传送

因为多人功能很容易出错。

先确认：

- 菜单打开正常
- 客户端点击正常
- 包发送正常
- 服务端校验正常

再接传送，会更稳。

---

## 18. `PlayerCallConfig.java`

### 18.1 作用

统一存放这个附属模组的配置。

### 18.2 第一版建议先放哪些字段

先放最基础的：

- `enabled`
- `xpCost`
- `cooldownSeconds`
- `requireApproval`
- `allowCrossDimension`
- `consumeItem`
- `costItem`

### 18.3 第一版不要过度设计

先让配置结构稳定，再慢慢扩展。

---

## 19. `WaystonesBridge.java`

### 19.1 作用

这是你和 Waystones API 交互的唯一入口层。

### 19.2 第一版建议先提供哪些方法

- `boolean isWaystonesLoaded()`
- `boolean hasActivatedAnyWaystone(ServerPlayer player)`
- `Collection<?> getActivatedWaystones(ServerPlayer player)`

### 19.3 第一版为什么不需要写很多

因为附属模组早期最关键的是：

- 先保证依赖正确
- 先保证能检测到 Waystones 存在

Waystones 的更多联动可以后面再接。

---

## 20. `PlayerTeleportPermissionService.java`

### 20.1 作用

检查目标玩家是否允许别人传送到自己。

### 20.2 第一版先怎么做

先实现最简单版本：

- 直接返回 `true`

### 20.3 为什么还要先建这个类

因为以后你肯定会在这里扩展：

- 玩家个人开关
- 白名单
- 黑名单
- 自动接受
- 自动拒绝

先留好结构，后面不乱。

---

## 21. `PlayerTeleportRequestManager.java`

### 21.1 作用

管理传送请求。

### 21.2 第一版先怎么做

如果第一版还没有请求确认机制，这个类可以先建空壳。

建议先只写：

- 类定义
- 注释
- 预留方法名

例如：

- `createRequest(...)`
- `acceptRequest(...)`
- `denyRequest(...)`
- `cleanupExpiredRequests()`

---

## 22. `PlayerTeleportSafetyResolver.java`

### 22.1 作用

给传送寻找安全位置。

### 22.2 第一版先怎么做

第一版你可以先写一个非常简单的版本：

- 直接返回目标玩家当前位置附近某个位置

然后第二版再升级成：

- 真正检查碰撞箱
- 真正检查可站立方块

### 22.3 为什么它值得早建

因为“多人传送不安全”几乎一定会成为后续问题。

---

## 23. `PlayerTeleportExecutor.java`

### 23.1 作用

统一执行业务层的传送。

### 23.2 第一版先做什么

等菜单和网络都跑通后，再在这个类里实现：

1. 读取源玩家和目标玩家
2. 检查权限服务
3. 检查配置
4. 调用安全落点解析
5. 执行真正的传送
6. 发送成功或失败消息

### 23.3 第一版推荐顺序

建议你第一次写它时，先只做到：

- 简单同维度传送

确认成功后，再补：

- 跨维度
- 经验
- 冷却
- 物品消耗

---

## 24. `ModCreativeTabs.java`

### 24.1 作用

可选，用于把你的物品放进创造标签页。

### 24.2 第一版是否必须

不是必须。

但如果你想更方便测试，建议加上。

---

## 25. 资源文件第一版应该怎么建

### 25.1 语言文件

必须有：

- `en_us.json`
- `zh_cn.json`

第一版至少写这些键：

- 物品名
- 菜单标题
- 基础提示消息

### 25.2 模型文件

必须有：

- `models/item/player_call.json`

### 25.3 贴图文件

必须有：

- `textures/item/player_call.png`

### 25.4 配方文件

第一版可以先不做。

建议等逻辑跑通后再补。

如果你一开始就做配方，容易被资源问题干扰调试。

---

## 26. 第一版开发顺序清单

这是最推荐照着做的顺序。

### 阶段 1：工程能跑

1. 新建 NeoForge 工程
2. 配置 `modid`
3. 配置 `src/main/templates/META-INF/neoforge.mods.toml`
4. 配置 Waystones/Balm 依赖
5. 跑通 `runClient`

### 阶段 2：空模组成型

1. 建主入口类
2. 建物品注册类
3. 注册 `player_call`
4. 进入游戏测试能否 `/give`

### 阶段 3：菜单和界面

1. 建 `ModMenus`
2. 建 `PlayerSelectionMenu`
3. 建 `ClientSetup`
4. 建 `PlayerSelectionScreen`
5. 右键物品能打开列表

### 阶段 4：网络

1. 建 `ModNetworking`
2. 建 `ServerboundTeleportToPlayerPacket`
3. 点击列表项能发包
4. 服务端能收到并校验 UUID

### 阶段 5：基础传送

1. 建 `PlayerTeleportExecutor`
2. 建 `PlayerTeleportSafetyResolver`
3. 实现同维度传送
4. 实现跨维度传送

### 阶段 6：规则

1. 建 `PlayerCallConfig`
2. 接经验消耗
3. 接冷却
4. 接物品消耗

### 阶段 7：多人规则

1. 建 `PlayerTeleportPermissionService`
2. 接目标许可
3. 建 `PlayerTeleportRequestManager`
4. 接同意/拒绝机制

### 阶段 8：资源补全

1. 贴图
2. 模型
3. 配方
4. 中英文文本

### 阶段 9：测试和打包

1. `runServer`
2. 双客户端联机
3. dedicated server 测试
4. `build`

---

## 27. 第一版联机测试清单

当你的脚手架进入“基础传送可用”阶段后，建议测试以下内容。

### 27.1 基础流程

- 物品能拿到
- 右键能打开菜单
- 能显示另一名玩家
- 点击后服务端能收到

### 27.2 传送结果

- 同维度传送成功
- 跨维度传送成功
- 目标移动后再点击仍正常
- 目标下线后点击会失败提示

### 27.3 规则

- 冷却正常
- 经验消耗正常
- 物品消耗正常
- 禁止传送时能拦截

### 27.4 安全

- 不会传进方块
- 不会落在岩浆里
- 不会因跨维度产生奇怪坐标错误

---

## 28. 你可以暂时不做的东西

为了让第一版尽快落地，下面这些内容可以先延后：

- 好看的复杂 UI
- 请求弹窗动画
- 朋友系统
- 高级黑名单
- 宠物/拴绳生物跟随传送
- 复杂权限节点
- 地图模组集成

这些都不是脚手架阶段最需要的。

---

## 29. 推荐的第一批提交节点

如果你用 Git，我建议按下面节奏提交。

### 提交 1

- 新建工程
- 配好依赖
- 跑通客户端

### 提交 2

- 注册物品
- 能拿到 `player_call`

### 提交 3

- 菜单和界面跑通

### 提交 4

- 点击玩家能发包到服务端

### 提交 5

- 基础玩家传送可用

### 提交 6

- 配置、冷却、经验、物品消耗

### 提交 7

- 请求确认和目标许可

这样回滚和排错都方便。

---

## 30. 建议你现在的下一步

如果你准备开始真正搭附属模组脚手架，最合适的起点是：

1. 新建独立 NeoForge ModDevGradle 工程
2. 建本文档列出的目录树
3. 先写：
   - `WaystonesPlayerCall.java`
   - `ModItems.java`
   - `PlayerCallItem.java`
   - `ModMenus.java`
   - `PlayerSelectionMenu.java`
   - `ClientSetup.java`
   - `PlayerSelectionScreen.java`
   - `ModNetworking.java`
   - `ServerboundTeleportToPlayerPacket.java`
4. 先把“打开玩家菜单 -> 点击 -> 服务端收到”这条链路跑通

只要这条链路跑通，后面的传送、权限、请求、配置，都是往上叠加。

---

## 31. 一句总结

附属模组脚手架阶段的核心目标不是“把所有功能一次写完”，而是：

> 先把工程结构搭对，再把最小功能链路跑通，最后再逐步把规则补完整。
