# Minecraft NeoForge Workshop

Minecraft Java / NeoForge 开发合集，按 **模组** 和 **整合包** 两大部分组织。由桌面开发目录于 2026-11-29 整理导入。

## 模组 · mods

| 项目 | 内容 | 入口 |
|---|---|---|
| 更好的宠物 Better Pets | Minecraft 1.21.1、NeoForge 21.1.267、Java 21；宠物指令菜单、抚摸、跟随/等待与地毯装饰 | [项目说明](mods/README.md)、[扩展 API](mods/docs/API.md) |
| Effortless Building 球体修复 | 实心/空心椭球几何修复、上游工程、补丁和几何回归测试 | [修复说明](mods/优化effortlessbuilding/README-球体修复.md) |
| Simurail 高速优化 | 高速脱轨判定配置、曲率更新顺序调整、上游工程和构建补丁 | [修改说明](mods/优化simurail/README-高速优化.md) |

`mods/` 本身是 Better Pets 的 Gradle 工程；两个优化工程保留原有子目录名称，以维持开发脚本的相对路径。

## 整合包 · modpacks

| 项目 | 内容 | 入口 |
|---|---|---|
| 重度机械症++ | 整合包分析、索引、模组审计与配置建议 | [整合包说明](modpacks/README.md) |
| 联机与养成补丁 | 主机权限、女仆养成与物品交互等功能调整；包含源码与回归检查 | [补丁工程](modpacks/重度机械症++/功能修改/pack-tweaks/)、[安装说明](modpacks/重度机械症++/功能修改/交付/安装说明.txt) |

## 开发

Better Pets：安装 JDK 21，在仓库中执行：

```sh
cd mods
./dev.sh build
```

Windows 可在 `mods/` 中执行 `gradlew.bat build`。其余工程按各自说明构建。优化工程和整合包补丁依赖的第三方原始 JAR/SDK 需要按 `SOURCE_INFO.json`、`CREATE_SDK_SOURCE.json` 或 `TARGET_VERSIONS.json` 获取，并放回原说明指定的位置。

## 归档范围

本仓库包含源码、必要的源码资源、Gradle Wrapper、补丁、开发文档、分析索引及已有验证结果。未上传本机 JDK、Gradle 缓存、游戏运行数据、第三方安装包/SDK、构建产物及大型整合包 ZIP。此仓库不是可直接安装的完整整合包；桌面原始目录和其中的文件保持原样。

历史构建/测试结果来自原目录，本次整理未重新编译，也未进行游戏内验收。

## 许可与来源

各子项目沿用原有许可与版权声明，见对应的 `LICENSE`、`TEMPLATE_LICENSE.txt` 和来源记录。根目录不统一覆盖各子项目许可。Better Pets 当前元数据为 All Rights Reserved；其他子项目以其自身许可文件为准。
