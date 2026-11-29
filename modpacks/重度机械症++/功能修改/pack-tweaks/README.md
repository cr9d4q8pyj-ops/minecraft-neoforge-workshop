# 重度机械症 联机与养成补丁：构建与安装

本工程生成**附加补丁**：限制非房主修改 DH 设置，并让狐梦伴岁女仆收入魂符时暂停养成结算。补丁版本 **1.0.0**，面向 **Minecraft 1.21.1 / NeoForge 21.1.248 / JDK 21**。

## 1. 下载哪个目录

按[通用下载教程](../../../../docs/下载与安装.md)下载整个仓库，进入 **`modpacks/重度机械症++/功能修改/pack-tweaks/`**。该目录已包含源码、Gradle Wrapper 与回归检查。

若只整理这个工程，需要同时保留它的所有文件，并在与 `pack-tweaks/` 同级的位置新建 `原版/`。不要将依赖放到 `pack-tweaks/mods/` 或游戏的构建目录中。

## 2. 准备三个固定版本的原版 JAR

从你已安装的原始整合包实际游戏目录的 `mods/` 中**复制**对应 JAR，或从原作者发布渠道取得相同版本。整合包中的文件名可能带中文前缀；复制件请按下表重命名，原文件保留。

| 模组 | 构建输入的确切文件名 |
|---|---|
| Distant Horizons 3.0.3-b | `DistantHorizons-3.0.3-b-1.21.1-fabric-neoforge.jar` |
| 狐梦伴岁 0.9.0-r76 | `foxdream-0.9.0-r76.jar` |
| 车万女仆 1.5.3 | `touhoulittlemaid-1.5.3-neoforge+mc1.21.1.jar` |

将三个文件放成如下结构：

```text
modpacks/重度机械症++/功能修改/
├── 原版/                       ← 自行创建并补齐
│   ├── DistantHorizons-3.0.3-b-1.21.1-fabric-neoforge.jar
│   ├── foxdream-0.9.0-r76.jar
│   └── touhoulittlemaid-1.5.3-neoforge+mc1.21.1.jar
└── pack-tweaks/
    ├── build.gradle
    ├── gradlew
    ├── gradlew.bat
    └── src/
```

[TARGET_VERSIONS.json](TARGET_VERSIONS.json) 记录了三份输入的大小和 SHA-256/SHA-512。Windows 用 `Get-FileHash -Algorithm SHA256 '文件路径'`，macOS/Linux 用 `shasum -a 256 '文件路径'` 比对。改名不会改变哈希；版本不符时应重新找正确原包，不能只改文件名冒充。

## 3. 构建

JDK 21 的准备见[通用教程](../../../../docs/下载与安装.md)。以下从**仓库根目录**开始。

Windows PowerShell：

```powershell
cd "modpacks/重度机械症++/功能修改/pack-tweaks"
.\gradlew.bat build --console=plain
```

macOS/Linux：

```sh
cd "modpacks/重度机械症++/功能修改/pack-tweaks"
chmod +x gradlew
./gradlew build --console=plain
```

`build` 会执行已有的 `regressionTest`，需要三个原版输入全部到位。看到 `BUILD SUCCESSFUL` 后，安装用的文件是：

```text
modpacks/重度机械症++/功能修改/pack-tweaks/build/libs/mechanomania-tweaks-neoforge-1.21.1-1.0.0.jar
```

`-sources.jar` 只供阅读源码，不装进游戏。缺失类或回归失败时，先核对三个原版输入的路径和哈希，不要通过跳过检查解决版本不匹配。

## 4. 导入整合包：新增一个 JAR

1. 先按[整合包教程](../../README.md)安装并启动原整合包，确认原版可以进入游戏，再备份实例及存档。
2. 退出游戏，在启动器中打开该整合包实际游戏目录，进入 `mods/`。
3. 将上面生成的 `mechanomania-tweaks-neoforge-1.21.1-1.0.0.jar` 复制进去。**DH、狐梦伴岁、车万女仆三个原模组继续保留**；这是附加补丁，不是它们的替换文件。
4. 房主和所有联机玩家安装相同的补丁及对应版本前置。同一实例若已有旧版 `mechanomania_tweaks`，先将旧版移到游戏目录外备份。
5. 启动实例，在模组列表确认出现“重度机械症 联机与养成补丁”。先用测试存档检查：房主进入自己的世界后可改 DH 设置，来宾的相应控件只读；女仆收入魂符、跨日再放出后，检查养成数据。

主菜单尚未确认存档房主身份时 DH 设置只读；进入自己的世界后再检查权限。仅授予 OP 不会直接获得房主权限。旧魂符未记录的精确计时无法追溯，详细行为见[安装与功能说明](../交付/安装说明.txt)。独立服务器的权限行为需另行游戏内验收，不能将房主联机记录当作已经验证。

历史构建与回归记录在 `../交付/BUILD_RESULT.json`，本次文档更新没有重新编译或运行联机世界。
