# Simurail 0.1.4 高速行驶修改

首次使用请先看[下载 → 补依赖 → 构建 → 安装教程](README.md)，本页记录改动原理与历史验证。

基于归档时选用的 **0.1.4+mc1.21.1 Beta（2026-11-18）**。

- GitHub 源码：https://github.com/Crystaelix/Create-Simurail
- 基线提交：`369a05004e859de15a59947204e941c0a5c48659`
- 发布页：https://modrinth.com/mod/create-simurail/version/FxqnnYs6
- 源码目录：`Create-Simurail`，原开发分支名 `highspeed-stability-0.1.4`（本仓库仅保留源码快照）。
- 下载信息及 SHA-512 校验值：`SOURCE_INFO.json`。

## 这版调整了什么

原逻辑根据速度平方和轨道曲率计算过弯限制，超出阈值会放开侧向或垂向轮轨约束，允许车辆脱轨。

修改版增加服务端配置 `physics.axle.speedDerailmentEnabled`，**默认 false**。车辆不会仅因这项超速判定而被主动解除轮轨约束。设为 true 可以恢复原先的超速判定。

同时调整曲率更新顺序：先计算当前物理步的轨道曲率，再计算侧向、垂向曲率，避免使用上一个物理步的数据。

配置位于世界的 `serverconfig/simurail-server.toml`，首次加载修改版后会生成新选项：

```toml
[physics.axle]
    speedDerailmentEnabled = false
```

仍然保留轨道识别、实际碰撞、车钩和轮轨物理。这项调整针对超速主动放开约束的机制；急弯、断轨或碰撞等情况下的实际表现以游戏内测试为准。

## 安装

使用构建输出的 `highspeed-patch/build/libs/simurail-0.1.4+mc1.21.1-highspeed.1.jar` 替换旧 Simurail，同一端只保留一个 Simurail JAR。联机时客户端和服务端安装相同修改版。

前置按作者 0.1.4 发布页配套更新。此次源码对应的主要构建版本为 Create 6.0.10、Sable 2.0.6、Create Simulated 1.3.1。修改版针对 Minecraft 1.21.1，使用 Java 21 编译。

## 构建方式

```bash
./build-highspeed.sh
```

`highspeed-patch` 使用已校验的官方 0.1.4 JAR 作为基线，重新编译两个修改过的 GitHub 源文件及其内部类，再合并回完整模组。其余类和资源取自官方发布包。构建脚本不会发布到外部平台，也不需要作者的发布凭据。

两个基线源文件已经与作者发布的 0.1.4 `-sources.jar` 逐字核对一致。本目录保留修改后的 GitHub 源码快照；原始发布包和源码 JAR 未上传，需按教程补齐构建输入。

此构建工程复用上级目录的 Gradle Wrapper；Java 21 与依赖缓存需使用者自行准备，NeoForge 编译环境为 21.1.267。上游原始构建文件保留在 `Create-Simurail/build.gradle`。

## 本次验证结果

Java 21 编译及打包通过。成品中 3 个重新编译的类与构建输出一致，另外 596 个上游文件保持逐字节一致；模组 ID、前置依赖和原始资源完整保留。游戏内高速行驶效果待实测。

产物校验信息见 `BUILD_RESULT.json`。Create 编译 SDK 使用经过官方 SHA-512 校验的 6.0.10 发布包；SDK 来源记录在 `highspeed-patch/libs/CREATE_SDK_SOURCE.json`。
