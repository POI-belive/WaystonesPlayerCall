安装说明
=======

这个模板仓库可以直接克隆，用来开始开发一个新的模组。你可以按照
[GitHub 模板仓库说明](https://docs.github.com/en/repositories/creating-and-managing-repositories/creating-a-repository-from-a-template)，
基于本仓库创建一个新的仓库。

克隆完成后，直接用你常用的 IDE 打开项目即可。通常推荐使用 IntelliJ IDEA 或 Eclipse。

如果 IDE 中出现依赖库缺失，或者你遇到了依赖相关的问题，可以运行：

```bash
./gradlew --refresh-dependencies
```

这会刷新本地依赖缓存。你也可以运行：

```bash
./gradlew clean
```

来清理构建产物并重新开始构建流程。这个命令不会影响你的源码。

映射名称
=======

默认情况下，MDK 配置为使用 Mojang 官方提供的 Minecraft 方法名和字段名映射。
这些映射名称受特定许可证约束，所有模组开发者都应该了解该许可证。

最新许可证文本可以查看映射文件本身，也可以参考这里的副本：

https://github.com/NeoForged/NeoForm/blob/main/Mojang.md

更多资料
=======

社区文档：https://docs.neoforged.net/

NeoForged Discord：https://discord.neoforged.net/
