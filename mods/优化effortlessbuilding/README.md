# Effortless Building 球体修复：从下载到安装

修正实心/空心球体、椭球生成时的方向不对称。目标为 **Minecraft 1.21.1 + NeoForge**；快速构建环境是 **JDK 21 / NeoForge 21.1.267**，修复版版本号为 **4.2-spherefix.1**。

## 1. 下载哪个目录

按[通用下载教程](../../docs/下载与安装.md)下载并解压整个仓库，使用其中的 **`mods/优化effortlessbuilding/`**。保留与它同级的 `mods/dev.sh`、`mods/gradlew` 和 `mods/gradle/`。

本目录里的 `effortless-building-multi/` 是已修改的源码，`sphere-fix/` 是本教程使用的快速构建工程，二者都需要保留。不要只下载其中一个文件夹，也不必再次应用 `.patch`。

## 2. 补齐一个构建输入

从[原作者 4.2 发布页](https://modrinth.com/mod/effortless-building/version/YxnBXtLv)下载 **`effortlessbuilding-4.2+1.21.1.jar`**，放在当前 README 同级。不要拿其他版本或 `-sources.jar` 代替。

```text
mods/优化effortlessbuilding/
├── effortlessbuilding-4.2+1.21.1.jar  ← 需要自行下载
├── effortless-building-multi/       ← 仓库已包含
├── sphere-fix/                      ← 仓库已包含
└── README.md
```

来源与 SHA-512 在 [SOURCE_INFO.json](SOURCE_INFO.json)。Windows 可用 `Get-FileHash -Algorithm SHA512 '文件路径'`，macOS/Linux 可用 `shasum -a 512 '文件路径'`，将输出与记录比对。

## 3. 构建

先按[通用教程](../../docs/下载与安装.md)准备 JDK 21。以下命令均从**仓库根目录**开始，按系统选一组。

Windows PowerShell：

```powershell
cd mods
.\gradlew.bat -p "优化effortlessbuilding/sphere-fix" build --console=plain
```

macOS/Linux：

```sh
cd mods
chmod +x dev.sh gradlew
./dev.sh -p "优化effortlessbuilding/sphere-fix" build --console=plain
```

看到 `BUILD SUCCESSFUL` 后，取这个文件：

```text
mods/优化effortlessbuilding/sphere-fix/build/libs/effortlessbuilding-neoforge-1.21.1-4.2-spherefix.1.jar
```

## 4. 导入游戏：替换旧版

1. 准备 Minecraft 1.21.1 的 NeoForge 实例，按该构建版本可使用 NeoForge 21.1.267。更新已有整合包加载器前，先核对整合包其他模组要求。
2. 退出游戏，打开启动器中该实例的游戏目录，进入 `mods/`。
3. 将旧的 Effortless Building JAR 移到游戏目录外备份，再复制上面生成的 `effortlessbuilding-neoforge-1.21.1-4.2-spherefix.1.jar` 进去。同一实例只保留一个 Effortless Building。
4. 联机时客户端和服务端都安装这份修复版；其他模组继续保留。
5. 启动游戏，在模组列表检查版本。进入测试世界，按默认 **Alt** 打开建筑菜单，选择 **Sphere**，按界面提示选点，分别测试实心/空心和不等轴尺寸；观察此前缺块方向是否恢复对称。

该成品面向 NeoForge，不能直接装进 Fabric 实例。原作者 JAR 仅作为构建输入，不要和修复版一起放入游戏。

## 5. 可选：运行几何回归

构建成功后，安装 Python 3，在 `mods/优化effortlessbuilding/` 下执行：

```sh
python3 tests/run_geometry_tests.py
```

Windows 若 Python 命令为 `python`，改为 `python tests/run_geometry_tests.py`。测试会调用 JDK 21 和实际模组 JAR，需要保留刚生成的构建目录与 Gradle 缓存。

[修复原理、历史验证与许可](README-球体修复.md)。历史记录不表示本次教程更新重新执行过构建或游戏内测试。
