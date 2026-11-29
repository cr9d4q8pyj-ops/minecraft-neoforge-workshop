# Simurail 高速优化：从下载到安装

基于 **Simurail 0.1.4+mc1.21.1**，增加高速脱轨判定开关并修正曲率更新顺序。修复版为 **0.1.4+mc1.21.1-highspeed.1**；快速构建使用 **JDK 21 / NeoForge 21.1.267**。

## 1. 下载哪个目录

按[通用下载教程](../../docs/下载与安装.md)下载整个仓库，使用 **`mods/优化simurail/`**。需要保留 `Create-Simurail/`、`highspeed-patch/`，以及同级的 `mods/dev.sh`、`mods/gradlew` 和 `mods/gradle/`。

`Create-Simurail/` 已包含修改后的源码；本教程通过 `highspeed-patch/` 构建，不在上游工程中直接运行 `build`，也不重复应用 `.patch`。

## 2. 下载构建输入并放对位置

| 下载文件 | 来源 | 放置位置（从仓库根目录算起） |
|---|---|---|
| `simurail-0.1.4+mc1.21.1.jar` | [原作者 0.1.4 发布页](https://modrinth.com/mod/create-simurail/version/FxqnnYs6) | `mods/优化simurail/` |
| `create-1.21.1-6.0.10.jar` | [Create 6.0.10 固定文件](https://cdn.modrinth.com/data/LNytGWDc/versions/UjX6dr61/create-1.21.1-6.0.10.jar) | `mods/优化simurail/highspeed-patch/libs/` |

JAR 不随仓库分发。Simurail 原包不要下载成 `-sources.jar`；Create 的版本不要随意升级。分别按 [SOURCE_INFO.json](SOURCE_INFO.json) 和 [CREATE_SDK_SOURCE.json](highspeed-patch/libs/CREATE_SDK_SOURCE.json) 核对文件名、版本、SHA-512。校验命令见[通用说明](../优化effortlessbuilding/README.md)。

### 将 Create 内置依赖提取到编译目录

JDK 自带 `jar` 命令。下面从 **仓库根目录**进入 `libs/`，将 Create 中的三个内置 JAR 复制到 `create-bundled/`，供编译器读取。

Windows PowerShell：

```powershell
cd "mods/优化simurail/highspeed-patch/libs"
jar xf create-1.21.1-6.0.10.jar META-INF/jarjar
New-Item -ItemType Directory -Force create-bundled | Out-Null
Get-ChildItem .\META-INF\jarjar -Recurse -Filter *.jar | Copy-Item -Destination .\create-bundled
```

macOS/Linux：

```sh
cd "mods/优化simurail/highspeed-patch/libs"
jar xf create-1.21.1-6.0.10.jar META-INF/jarjar
mkdir -p create-bundled
find META-INF/jarjar -name '*.jar' -exec cp {} create-bundled/ \;
```

完成后 `create-bundled/` 应有 Flywheel、Ponder、Registrate 的 JAR。此处提取操作只用于源码编译；游戏安装时，不要把整个提取目录复制进游戏。

## 3. 构建

**另开一个位于仓库根目录的终端**，确认 JDK 21 可用，再按系统选择命令：

Windows PowerShell：

```powershell
cd mods
.\gradlew.bat -p "优化simurail/highspeed-patch" build --console=plain
```

macOS/Linux：

```sh
cd mods
chmod +x dev.sh gradlew
./dev.sh -p "优化simurail/highspeed-patch" build --console=plain
```

Gradle 会另外下载构建脚本声明的 Sable、Simulated 等依赖。成功后取出：

```text
mods/优化simurail/highspeed-patch/build/libs/simurail-0.1.4+mc1.21.1-highspeed.1.jar
```

若提示缺少 `simurail` 类，检查原版 Simurail JAR；若提示缺少 Create/Flywheel/Registrate 类，检查 Create JAR 和上一节的 `create-bundled/`。

## 4. 导入游戏：替换 Simurail，保留前置

1. 在 Minecraft 1.21.1 + NeoForge 实例中，先按[原作者发布页](https://modrinth.com/mod/create-simurail/version/FxqnnYs6)装好前置。此补丁构建对应 Create 6.0.10、Sable 2.0.6、Create Simulated 1.3.1；涉及 Aeronautics 等组合时，按原整合包和发布页匹配完整前置。
2. 退出游戏，打开该实例的 `mods/`，把旧 Simurail JAR 移到游戏目录外备份。
3. 复制新构建的 `simurail-0.1.4+mc1.21.1-highspeed.1.jar` 进去。只替换 Simurail，其他前置保留；客户端和服务端使用同一份修复版。
4. 启动游戏并进入测试世界。配置生成后退出世界，检查该世界的 `serverconfig/simurail-server.toml`：单人通常在 `saves/<世界名>/serverconfig/`，独立服务器在实际世界目录的 `serverconfig/`。
5. 在 `[physics.axle]` 下确认 `speedDerailmentEnabled = false`，保存后重新进入世界或重启服务器。不要仅修改另一个实例或另一个存档的配置。
6. 在备份/测试存档中测试高速行驶。该开关控制超速主动放开轮轨约束的机制，碰撞、断轨等仍按实际物理处理。

[修改原理与历史验证记录](README-高速优化.md)。仓库未附构建成品，也未在本次文档更新中重新完成游戏内验收。
