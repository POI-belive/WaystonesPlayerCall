# Waystones 附属模组开发教程

TODO
1.补全玩法逻辑：冷却、消耗、维度限制、距离限制、是否需要目标同意。
2.改善交互：请求弹窗、倒计时、接受/拒绝按钮、聊天提示。
3.做配置项：服务端配置开关、默认权限、冷却时间、传送消耗。
4.做兼容和稳定性：死亡/下线/跨维度/目标移动/区块未加载等边界情况。
5.打包发布准备：mod metadata、图标、CurseForge/Modrinth 描述、版本号和依赖范围。

## 1. 这份教程是干什么的

这是一份面向新手的实战教程，目标是教你把一个“给 Waystones 新增功能”的想法，做成一个**独立的 NeoForge 附属模组**。

本教程默认你的目标类似于你现在做的功能：

- 新增一个 `player_call` 物品
- 打开在线玩家列表
- 选择一个玩家
- 执行玩家到玩家的传送

但和你当前这个仓库不同的是，这份教程讲的是：

- **不修改 Waystones 本体源码**
- **新建一个独立模组工程**
- **把 Waystones 当成前置依赖**
- **最后打包成一个单独的 jar**

用户安装时应当是：

- 原版 `Waystones`
- 原版 `Balm`
- 你的附属模组

三者一起放进 `mods/` 文件夹。

---

## 2. 什么是“附属模组”

在 Minecraft 模组开发里，“附属模组”通常不是一个特殊技术类型，而是一种开发方式。

它本质上还是一个普通模组，只是：

- 有自己的 `modid`
- 有自己的源码工程
- 有自己的 `jar`
- 运行时依赖另一个模组
- 不直接修改主模组源码

所以，**附属模组 = 独立模组 + 依赖主模组**。

对于 Waystones 来说，附属模组应该是：

- 你自己的模组工程，例如 `waystones_player_call`
- 依赖 `waystones`
- 依赖 `balm`
- 通过公开 API、事件、数据或普通 Minecraft/NeoForge 机制与 Waystones 联动

---

## 3. 你现在这个项目和附属模组的区别

你现在这个仓库本质上是：

- fork 或复制了 Waystones 本体
- 在 Waystones 源码里面直接新增了功能
- 最后构建出来的仍然是 `waystones-...jar`

这不算附属模组，更像是：

- 修改版主模组
- 自定义分支
- 定制版 Waystones

如果你要做成真正的附属模组，应该新建一个独立工程，不再继续改 Waystones 本体。

---

## 4. 开发前要先理解的原则

写 Waystones 附属模组时，先记住这 5 条：

1. 不要复制 Waystones 大量核心代码。
2. 不要依赖 Waystones 的内部实现细节，优先依赖公开 API。
3. 你自己的业务逻辑要尽量独立，Waystones 只作为前置和联动对象。
4. 目录结构要从一开始就分层，否则后面会非常乱。
5. 先做“能跑通”的最小版本，再逐步补权限、请求确认、合成表、配置、测试。

---

## 5. 最终要做成什么样

你最终应该得到这样一个结果：

- 一个独立的 NeoForge 工程
- 一个独立的 `modid`
- 一个独立的 `jar`
- 运行时要求：
  - 安装 `Waystones`
  - 安装 `Balm`
- 提供你自己的：
  - 物品
  - 菜单
  - 界面
  - 网络包
  - 配置
  - 玩家传送逻辑

---

## 6. 第一步：新建一个 NeoForge 工程

### 6.1 推荐的项目名

建议项目名：

- `WaystonesPlayerCall`

建议 `modid`：

- 当前项目已经使用 `waystonesplayercall`
- 如果你还没开始写代码，也可以选择 `waystones_player_call`，但一旦确定后不要频繁改

建议 Java 包名：

- 当前项目是 `com.nekocoffee.waystonesplayercall`

### 6.2 新建方式

本项目使用的是 NeoForge 的 **ModDevGradle** 单模块模板。也就是说：

- 根目录只有一个 `build.gradle`
- 运行配置写在 `neoForge { runs { ... } }` 里
- 模组元数据模板在 `src/main/templates/META-INF/neoforge.mods.toml`
- 构建产物直接生成到 `build/libs/`

如果你是新手，推荐流程是：

1. 用 NeoForge MDK/模板创建 ModDevGradle 项目。
2. 用 IntelliJ IDEA 打开项目根目录。
3. 等 Gradle 同步完成。
4. 先不要写业务代码，先跑通 `runClient`、`runServer`、`build`。

### 6.3 建好后先确认这几件事

项目至少要能跑通：

- `runClient`
- `runServer`
- `build`

如果这三项都跑不通，不要急着写业务逻辑，先把开发环境修通。

---

## 7. 第二步：配置基础信息

### 7.1 修改 `gradle.properties`

你需要设置：

- `mod_id=waystonesplayercall`
- `mod_name=Waystones Player Call`
- `mod_version=0.1.0`
- `minecraft_version=...`
- `neo_version=...`

版本必须和你准备兼容的 Waystones 版本一致。

也就是说：

- 你的 NeoForge 版本
- 你的 Minecraft 版本
- 你的 Waystones 版本
- 你的 Balm 版本

这四者要对得上。

### 7.2 修改 `neoforge.mods.toml`

在 ModDevGradle 新模板里，通常不要去找：

```text
src/main/resources/META-INF/neoforge.mods.toml
```

本项目实际要改的是模板文件：

```text
src/main/templates/META-INF/neoforge.mods.toml
```

`build.gradle` 里的 `generateModMetadata` 任务会把 `${mod_id}`、`${mod_version}` 等变量替换后，生成真正参与打包的元数据。

这里至少要写：

- 你自己的 `modId`
- 显示名称
- 版本
- 作者
- 描述

最重要的是声明依赖：

```toml
[[dependencies.${mod_id}]]
modId="waystones"
type="required"
versionRange="[21.11.8,)"
ordering="AFTER"
side="BOTH"

[[dependencies.${mod_id}]]
modId="balm"
type="required"
versionRange="[21.11.3,)"
ordering="AFTER"
side="BOTH"
```

这表示：

- 没有 `waystones` 就不能加载
- 没有 `balm` 也不能加载

---

## 8. 第三步：把 Waystones 和 Balm 作为开发依赖

你这个附属模组要在开发环境里能编译，就必须把：

- `Waystones`
- `Balm`

加入 Gradle 依赖。

常见有两种方式。

### 8.1 方式 A：从 Maven 仓库拉取

如果这两个模组有可用 Maven 仓库，就直接加仓库和依赖。

优点：

- 干净
- 自动下载
- 更新方便

本项目可以在 `gradle.properties` 里写：

```properties
waystones_version=21.11.8
balm_version=21.11.3
```

然后在 `build.gradle` 的 `repositories` 中加入：

```gradle
repositories {
    maven {
        name = 'Twelve Iterations'
        url = 'https://maven.twelveiterations.com/repository/maven-public/'
        content {
            includeGroup 'net.blay09.mods'
        }
    }
}
```

再在 `dependencies` 中加入：

```gradle
dependencies {
    compileOnly "net.blay09.mods:waystones-neoforge:${waystones_version}"
    localRuntime "net.blay09.mods:waystones-neoforge:${waystones_version}"

    compileOnly "net.blay09.mods:balm-neoforge:${balm_version}"
    localRuntime "net.blay09.mods:balm-neoforge:${balm_version}"
}
```

这里的含义是：

- `compileOnly`：开发时能引用这些模组的类，但不会打进你的 jar。
- `localRuntime`：运行 `runClient` 和 `runServer` 时自动加载这些前置模组。
- 正式安装时，玩家仍然需要把 Waystones 和 Balm 放进 `mods/`。

### 8.2 方式 B：本地 `libs/` 依赖

如果没有 Maven，或者你想直接依赖本地构建好的 jar，也可以：

1. 把 `waystones-neoforge-...jar` 放到你的 addon 工程 `libs/`
2. 把 `balm-neoforge-...jar` 放到 `libs/`
3. 用 `flatDir` 或 `files(...)` 依赖它们

对于初学者，这种方式其实很好理解。

建议开发期优先使用：

- Maven 依赖，如果仓库稳定
- 不稳定时再退回本地 `libs/`

---

## 9. 第四步：设计项目目录

新手最容易出问题的地方，就是一开始把所有代码都堆到一起。

建议你从一开始就按职责分目录。

推荐目录结构如下。下面按你当前项目的命名写，也就是：

- `mod_id=waystonesplayercall`
- Java 根包：`com.nekocoffee.waystonesplayercall`

如果以后你把 `mod_id` 改成 `waystones_player_call`，资源目录也要跟着改。

```text
WaystonesPlayerCall/
├── build.gradle
├── gradle.properties
├── settings.gradle
├── gradlew
├── gradlew.bat
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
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
        │       ├── command/
        │       │   └── PlayerCallCommands.java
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
        │       │   ├── ClientboundTeleportRequestPacket.java
        │       │   ├── ServerboundTeleportToPlayerPacket.java
        │       │   ├── ServerboundRespondTeleportRequestPacket.java
        │       │   └── payload/
        │       │       └── PlayerSelectionEntry.java
        │       ├── registry/
        │       │   └── ModCreativeTabs.java
        │       ├── store/
        │       │   ├── PlayerTeleportSettings.java
        │       │   └── PlayerTeleportStore.java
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
        │   │   ├── textures/
        │   │   │   └── item/
        │   │   │       └── player_call.png
        │   │   └── sounds.json
        │   └── data/waystonesplayercall/
        │       ├── recipes/
        │       │   └── player_call.json
        │       └── loot_modifiers/
        └── templates/
            └── META-INF/
                └── neoforge.mods.toml
```

注意：`neoforge.mods.toml` 在 `src/main/templates`，不是 `src/main/resources`。这是 ModDevGradle 新模板的正常结构。

---

## 10. 第五步：明确每个类是干什么的

### 10.1 主入口类

`WaystonesPlayerCall.java`

职责：

- 注册物品
- 注册菜单
- 注册网络包
- 注册配置
- 注册命令
- 客户端侧注册界面

这个类不要堆业务逻辑。它应该只是“总装配点”。

### 10.2 `WaystonesBridge`

这个类非常重要。

它的职责是：

- 集中管理所有和 Waystones API 的交互
- 不让业务层到处直接 import Waystones 内部类

建议它提供的方法类似这样：

- `boolean isWaystonesLoaded()`
- `boolean hasActivatedAnyWaystone(Player player)`
- `Collection<Waystone> getActivatedWaystones(Player player)`
- `Optional<Waystone> getNearestWaystone(Player player)`

如果以后 Waystones API 版本变了，你只改这一个类，其他代码尽量不动。

### 10.3 `PlayerCallItem`

职责：

- 右键使用物品时触发逻辑
- 在服务端收集在线玩家
- 打开菜单

它只负责“入口”，不要在这里写完整传送逻辑。

### 10.4 `PlayerSelectionMenu`

职责：

- 保存当前可选玩家列表
- 保存当前使用这个物品的上下文
- 给客户端屏幕提供数据

### 10.5 `PlayerSelectionScreen`

职责：

- 画界面
- 展示在线玩家
- 处理点击
- 发送选择结果给服务端

### 10.6 `PlayerTeleportRequestManager`

职责：

- 管理传送请求
- 记录谁请求了谁
- 处理超时
- 处理同意/拒绝

以后你做正式多人功能时，这个类会非常核心。

### 10.7 `PlayerTeleportPermissionService`

职责：

- 检查目标玩家是否允许被传送
- 读取玩家个人设置
- 处理黑名单/白名单/自动接受/自动拒绝

### 10.8 `PlayerTeleportSafetyResolver`

职责：

- 计算目标玩家附近的安全落点
- 避免把传送者送进方块里
- 避免落入虚空、岩浆、狭窄空间

### 10.9 `PlayerTeleportExecutor`

职责：

- 统一执行玩家传送
- 校验经验、物品、冷却
- 调用安全落点解析
- 执行最终传送
- 写入冷却
- 发送消息和音效

业务代码应该尽量收口到这里。

---

## 11. 第六步：决定你的功能边界

在写代码之前，先明确你的附属模组究竟要做什么。

对于 `Player Call` 这种功能，建议最小闭环是：

1. 右键物品打开玩家列表
2. 选择目标玩家
3. 目标玩家允许被传送
4. 消耗经验或物品
5. 计算安全落点
6. 执行传送
7. 进入冷却

如果你一开始就想把所有内容一次做完，很容易写乱。

推荐开发顺序：

1. 先实现无请求确认的基础版
2. 再加是否允许被传送
3. 再加请求确认
4. 再加安全落点
5. 再加合成表、音效、提示文案

---

## 12. 第七步：如何调用 Waystones API

这里要先说一个非常关键的事实：

**Waystones API 原生擅长的是“到路石的传送”，不是“到玩家的传送”。**

所以你在 addon 里通常有两种使用方式。

### 12.1 方式 A：把 Waystones 当成前置和联动对象

这是最推荐的方案。

也就是说：

- 玩家传送功能由你自己的 addon 实现
- Waystones 负责提供：
  - 前置依赖
  - 世界观关联
  - 解锁条件
  - 合成材料
  - 可能的事件联动

例如：

- 没激活任何 Waystone 的玩家不能使用 `player_call`
- 合成 `player_call` 需要 Waystones 的物品材料
- 使用 `player_call` 前必须先解锁至少一个传送石碑

### 12.2 方式 B：复用 Waystones 的“到路石” API

如果你想做的是“借助路石进行的特殊传送”，就可以直接调用 Waystones API。

典型流程是：

1. 找到一个 `Waystone`
2. 创建默认传送上下文
3. 调用 Waystones 的传送入口

示意代码：

```java
WaystonesAPI.createDefaultTeleportContext(player, targetWaystone, context -> {
    context.setWarpItem(stack);
}).ifLeft(WaystonesAPI::tryTeleport);
```

这适合：

- 传送到最近的路石
- 传送到某个已发现路石
- 在原版 Waystones 规则上做扩展

但它**不适合直接“传送到另一个玩家”**，因为目标不是 `Waystone`，而是 `ServerPlayer`。

### 12.3 实际建议

对于 `Player Call` 附属模组，建议这样用 Waystones API：

- 用 Waystones API 检查玩家是否满足某些解锁条件
- 用 Waystones 的物品和玩法做内容联动
- 你的“传送到玩家”功能由你自己的系统执行

不要强行把“玩家目标”伪装成“路石目标”。

---

## 13. 第八步：核心逻辑应该怎样流转

下面是一条适合附属模组的完整流程。

### 13.1 使用物品

玩家右键 `player_call`：

1. 服务端确认 Waystones 已加载
2. 服务端确认玩家满足使用条件
3. 收集在线玩家列表
4. 打开 `PlayerSelectionMenu`

### 13.2 选择目标

客户端 `PlayerSelectionScreen`：

1. 显示在线玩家
2. 支持搜索和排序
3. 点击某个玩家
4. 发 `ServerboundTeleportToPlayerPacket`

### 13.3 服务端校验

服务端收到包后：

1. 校验当前菜单是否正确
2. 校验目标 UUID 是否在当前菜单列表里
3. 再次获取实时在线玩家对象
4. 检查目标是否在线
5. 检查目标是否允许被传送
6. 检查经验、物品、冷却

### 13.4 请求确认

如果你的设计要求目标确认：

1. 发送请求给目标玩家
2. 目标收到提示
3. 目标点击同意或输入命令
4. 服务端再次确认双方仍在线
5. 执行传送

### 13.5 安全落点

执行传送前：

1. 读取目标玩家当前位置和维度
2. 在目标周围寻找安全格
3. 找不到安全格就失败

### 13.6 执行传送

`PlayerTeleportExecutor`：

1. 扣经验
2. 消耗物品
3. 写冷却
4. 传送源玩家
5. 播放音效
6. 发送提示消息

---

## 14. 第九步：如何设计配置

新手常见错误是把配置写得很乱，后面改起来很痛苦。

建议一开始就按模块设计：

```text
playerCall.enabled
playerCall.requireRequest
playerCall.allowCrossDimension
playerCall.baseXpCost
playerCall.crossDimensionXpCost
playerCall.cooldownSeconds
playerCall.costItem
playerCall.consumeItem
playerCall.safeTeleportOnly
playerCall.transportPets
playerCall.transportLeashed
```

建议配置分成三类：

### 14.1 功能开关

- 是否启用
- 是否需要目标同意
- 是否允许跨维度

### 14.2 成本配置

- 基础经验消耗
- 跨维度额外消耗
- 物品消耗
- 冷却时间

### 14.3 安全配置

- 是否必须安全落点
- 是否允许携带宠物
- 是否允许带拴绳生物

---

## 15. 第十步：如何设计玩家个人设置

如果你想把这个功能做成正式多人玩法，玩家个人设置基本是必需的。

建议至少支持：

- 是否允许别人传送到自己
- 是否自动接受请求
- 是否自动拒绝请求
- 黑名单
- 白名单

这些内容不要只放内存里，应该有持久化存储。

推荐设计：

- `PlayerTeleportSettings`
  - 单个玩家的设置对象
- `PlayerTeleportStore`
  - 管理所有玩家设置的存储类

---

## 16. 第十一步：如何设计网络包

一个多人功能通常至少需要下面这些网络包：

### 16.1 客户端 -> 服务端

- `ServerboundTeleportToPlayerPacket`
  - 选择目标玩家
- `ServerboundRespondTeleportRequestPacket`
  - 同意或拒绝请求

### 16.2 服务端 -> 客户端

- `ClientboundTeleportRequestPacket`
  - 通知目标玩家有人请求传送
- `ClientboundPlayerSettingsPacket`
  - 同步玩家设置

设计原则：

- 客户端只负责发“意图”
- 服务端负责做所有关键校验

不要让客户端决定最终是否可以传送。

---

## 17. 第十二步：怎样实现安全落点

这是多人传送里很容易被忽视，但实际上非常重要的一部分。

你至少要避免以下情况：

- 传送到实体内部
- 传送进方块里
- 传送到岩浆或火里
- 传送到悬空高处直接摔死
- 传送到 1 格高无法站立的空间

建议策略：

1. 先尝试目标玩家所在格附近
2. 按半径扩散搜索周围可站立位置
3. 找到第一个安全格就用
4. 找不到就失败并提示

如果你后面想做得更好，可以进一步加：

- 避免与目标完全重叠
- 优先站在目标前方或侧后方
- 不允许传到受保护区域

---

## 18. 第十三步：如何设计物品与配方

既然是 Waystones 附属模组，建议你的内容和 Waystones 世界观保持一致。

`player_call` 的合成不要太廉价。

建议配方方向：

- 末影珍珠
- 紫水晶碎片
- Waystones 自带材料
- 后期资源，如回响碎片

如果你想做得更正式，可以设计多级物品：

- `player_call`
- `advanced_player_call`
- `bound_player_call`

但第一版完全没必要一次做这么多。

先做一个主物品就够了。

---

## 19. 第十四步：资源文件别忘了

一个完整的附属模组，除了 Java 代码，还要补这些资源：

- 语言文件
- 物品贴图
- 物品模型
- 配方 JSON
- 音效定义

最少你需要：

- `assets/waystonesplayercall/lang/en_us.json`
- `assets/waystonesplayercall/lang/zh_cn.json`
- `assets/waystonesplayercall/models/item/player_call.json`
- `assets/waystonesplayercall/textures/item/player_call.png`
- `data/waystonesplayercall/recipes/player_call.json`

如果你的 `mod_id` 是 `waystones_player_call`，再把上面的目录名换成 `waystones_player_call`。

如果这些资源没补齐，哪怕逻辑代码写好了，游戏里也会表现得像“半成品”。

---

## 20. 第十五步：如何本地测试

建议测试分三步。

### 20.1 单人开发测试

先跑：

- `runClient`

检查：

- 物品是否注册
- 右键是否打开界面
- 界面是否正常
- 网络包是否发出

### 20.2 本地专用服联机测试

再跑：

- `runServer`
- 两个客户端

测试：

- 同维度传送
- 跨维度传送
- 请求同意/拒绝
- 冷却
- 经验消耗
- 物品消耗
- 目标离线
- 目标移动后再点击

### 20.3 正式环境测试

最后把 jar 放进真实客户端和真实服务端 `mods/`：

- `Waystones`
- `Balm`
- 你的 addon

然后再测一次：

- 启动是否正常
- 是否与其它模组冲突
- 配置文件是否正确生成

---

## 21. 第十六步：如何打包

当功能已经稳定后，在工程根目录执行：

```bash
./gradlew build
```

构建完成后，本项目这种 ModDevGradle 单模块工程一般到：

```text
build/libs/
```

你需要的是真正的运行 jar，而不是：

- `-sources.jar`
- `-javadoc.jar`

最终安装时，把以下内容放进 `mods/`：

- `waystones-...jar`
- `balm-...jar`
- `waystonesplayercall-...jar`

---

## 22. 第十七步：推荐的开发顺序

如果你准备正式开做，我建议按这个顺序推进：

1. 新建独立 NeoForge ModDevGradle 工程
2. 配好 `modid`、Gradle、`neoforge.mods.toml`
3. 加入 Waystones/Balm 依赖
4. 先注册一个 `player_call` 空物品
5. 做最简单的玩家列表 GUI
6. 做选择玩家后的服务端回包
7. 做最基础的玩家传送
8. 加冷却和经验消耗
9. 加目标许可设置
10. 加请求确认
11. 加安全落点
12. 补合成表、贴图、语言文件
13. 联机测试
14. 打包发布

这个顺序对新手最友好，因为每一步都能看到明确结果。

---

## 23. 第十八步：新手最容易踩的坑

### 23.1 一开始就改 Waystones 本体

这会导致：

- 后续很难同步上游更新
- 难以发布成独立扩展
- 代码耦合过重

### 23.2 直接调用内部类

比如直接依赖 Waystones 的 `core`、`store`、`handler` 等内部实现。

短期也许能跑，长期会很脆弱。

### 23.3 把所有逻辑写进物品类

`PlayerCallItem` 只应该是入口，不应该承载全部业务。

### 23.4 客户端负责最终判断

多人功能必须由服务端做最终校验。

### 23.5 没有安全落点

看起来能传送，但多人实测很容易卡方块、掉虚空、掉岩浆。

### 23.6 只测单机不测专用服

单机能跑，不代表 dedicated server 能跑。

---

## 24. 第十九步：建议的第一版目标

如果你想做一个“足够完整但不过度复杂”的第一版，建议目标是：

- 一个 `player_call` 物品
- 在线玩家选择界面
- 目标玩家是否允许被传送
- 基础冷却
- 基础经验消耗
- 安全落点
- 基础中英文文本
- 一个正式配方

先把这些做好，已经足够称为一个独立 addon 原型。

---

## 25. 第二十步：和你当前项目的迁移关系

你当前这个仓库里，比较适合迁移到 addon 工程的思路有：

- `player_call` 的产品定位
- 玩家列表选择界面
- 选择目标玩家再传送的玩法链路

比较不建议直接照搬的部分有：

- 对 Waystones 内部核心类的强依赖
- 直接修改 Waystones 本体注册逻辑
- mock 测试代码
- 当前 fork 工程里的本体打包方式

更推荐的做法是：

- 重新建 addon 工程
- 把你的功能按本教程的结构重新落一遍
- 保留思路，不要原样复制内部耦合代码

---

## 26. 你做附属模组时的一句总原则

如果一句话概括这类开发方式，就是：

> 用独立模组实现自己的玩法，用 Waystones 作为前置和联动对象，而不是继续改 Waystones 本体。

---

## 27. 下一步你该做什么

如果你准备正式开始，我建议你的下一步就是：

1. 新建一个独立 NeoForge ModDevGradle 工程
2. 定义 `modid`，当前项目是 `waystonesplayercall`
3. 把 Waystones 和 Balm 接成依赖
4. 先把 `player_call` 物品和玩家选择界面跑起来

当这一步完成后，再继续做：

- 传送逻辑
- 权限
- 请求确认
- 安全落点
- 打包发布

如果你愿意，下一步我可以继续直接帮你写第二份文档：

- 一份 **NeoForge 附属模组脚手架清单**
- 里面会精确到：
  - 哪些文件要建
  - 每个文件先写什么
  - 目录树长什么样
  - 第一版代码应该怎样分步落地
