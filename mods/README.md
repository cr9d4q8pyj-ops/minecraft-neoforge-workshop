# 更好的宠物（Better Pets）

Minecraft Java 版 **1.21.1 / NeoForge 21.1.267 / Java 21** 模组，当前版本 **0.2.0**。

只处理玩家自己已驯服的狗（狼）和猫。

## 使用方法

- **Tab**：打开宠物指令菜单。优先选择准星指向、8 格内的自家宠物，否则选择 8 格内最近的一只。附近没有符合条件的宠物时，保留原版玩家列表。
- **Esc**：关闭菜单。菜单内可以查看宠物名称、血量和当前跟随／等待指令。
- **空手潜行右键**：抚摸宠物，有爱心和声音反馈，冷却 1 秒；副手也需为空。
- **手持羊毛地毯，潜行右键**：给宠物装饰背部小披毯。支持原版全部 16 种颜色，统一样式，狗与猫分别适配尺寸。

按键可以在「选项 → 控制 → 按键绑定 → 更好的宠物」中修改。宠物菜单使用时会隐藏同键触发的原版玩家列表。

## 菜单功能

- 抚摸。
- 跟随主人。
- 原地等待。
- 停止追击并等待（仅狗）：停止当前攻击并切换到等待；再次跟随后恢复正常 AI。
- 取下地毯装饰（已装备地毯时显示）。

所有命令均由服务端再次检查：宠物仍然存活、属于当前玩家、处于同一世界且距离不超过 8 格。菜单不会暂停单人世界。

## 地毯规则

- 生存模式首次装备消耗 1 张地毯；创造模式不消耗。
- 换色时返还原颜色地毯；重复使用同色地毯不消耗。
- 在菜单中取下地毯会返还物品；背包已满时掉在宠物旁边。
- 装饰颜色随宠物保存，使用 NeoForge 数据附件同步给追踪该宠物的玩家。
- 宠物正常死亡掉落流程会掉出装饰地毯。
- 装饰为独立的外观层，不占用狼铠装备栏。

## 社区扩展接口

提供 `com.vicoleagues.betterpets.api` 包，API 版本为 `PetCommands.API_VERSION == 1`。

其他模组通过 `PetCommands.register` 注册自己的指令，菜单自动显示。可控制排序、按宠物类型和状态决定是否显示，并在服务端执行功能。菜单每页 6 项，注册上限 128 项。

完整接入示例见 [docs/API.md](docs/API.md)。社区接口不依赖客户端界面类，后续内置功能也走同一套注册接口。

## 开发与打包

```bash
./dev.sh build
./dev.sh runClient
```

本机依赖已经缓存，也可使用 `./dev.sh build --offline`。产物为：

```text
build/libs/betterpets-1.21.1-0.2.0.jar
build/libs/betterpets-1.21.1-0.2.0-sources.jar
```

同一次安装只保留一个版本的 Better Pets JAR；客户端和服务端均安装 0.2.0。

`dev.sh` 优先使用项目内 `.tools/jdk-21/Contents/Home`，然后使用系统 JDK。在 IntelliJ IDEA 中打开项目并将 Project SDK、Gradle JVM 设为 Java 21；本机可直接选择上述 JDK 目录。Windows 使用 JDK 21 和 `gradlew.bat build`。

服务端世界配置：`serverconfig/betterpets-server.toml`，包含狗、猫交互及地毯功能的开关。首次加载世界后生成。

工程基于 [NeoForge 官方 1.21.1 MDK](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle)，模板许可保留在 `TEMPLATE_LICENSE.txt`。

验证以目标版本实际依赖的编译、打包和资源检查为准；游戏内体验由实际游戏环境验收。此前本机在中文项目路径下开发启动曾遇到加载器 `ClasspathLocatorUtils: Bad escape`，该开发启动问题未处理。
