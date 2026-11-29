# Effortless Building 球体修复版

首次使用请先看[下载 → 补依赖 → 构建 → 安装教程](README.md)，本页记录技术原理与历史验证。

适用于 **Minecraft 1.21.1 + NeoForge**，基于官方 4.2，修改版标记为 **4.2-spherefix.1**。

上游源码：https://github.com/Requios/effortless-building-multi

对应发布页：https://modrinth.com/mod/effortless-building/version/YxnBXtLv

## 修复内容

原版将两个二维椭圆公式叠加，在第二次计算中缺失水平投影。例如半径为 `10 × 6 × 10` 时，两个应当对称的点 `(8,3,0)` 与 `(0,3,8)` 分别得到约 `9.056673` 和 `6.0` 的方向半径，导致一侧漏生成方块。

修复版直接用三维椭球方程计算方向半径：

```text
r = sqrt((dx² + dy² + dz²) / (dx²/a² + dy²/b² + dz²/c²))
```

实心和空心球共用修正后的算法。中心点及零半径另外处理，避免 `0/0`。修改位于上游的共享 `common/` 源码，客户端预览与服务端生成使用同一逻辑。

## 安装

使用 `sphere-fix/build/libs/effortlessbuilding-neoforge-1.21.1-4.2-spherefix.1.jar` 替换原 Effortless Building JAR，同一端只保留一个版本。联机时客户端和服务端都安装相同修复版。

这个构建产物面向 NeoForge；移除了原通用包中的 Fabric 加载描述文件。游戏内请优先重试之前出现凹陷的尺寸与填充模式。

## 验证结果

- 使用 Java 21、NeoForge 21.1.267 实际依赖编译通过。
- 直接调用官方 JAR 时复现 X/Z 方向不对称；相同回归测试在修复版通过。
- 通过 15,325 项几何断言，包括实心、空心、各轴镜像及置换、反向选点、负坐标平移、半格中心、零半径及中心点。
- 此次验证运行实际模组的球体函数，没有启动 Minecraft 世界。游戏内效果仍需实际验收。

测试源码及结果分别在 `tests/SphereGeometryRegression.java` 与 `GEOMETRY_TEST_RESULT.json`。

## 源码及构建

已修改的 GitHub 源码快照在 `effortless-building-multi/`（原开发分支名为 `sphere-geometry-fix-4.2`，本仓库不包含该嵌套 Git 分支）；改动补丁为 `sphere-geometry-fix.patch`。版本及来源信息见 `SOURCE_INFO.json`。

```bash
./build-sphere-fix.sh
python3 tests/run_geometry_tests.py
```

快速构建项目 `sphere-fix/` 将共享 Sphere.java 转换为原包使用的 NeoForge 包名前缀，重新编译该类并与原版 4.2 其余内容合并。原包是必要构建输入，但未上传本仓库；需按安装教程下载并放回指定位置。修改的源码也嵌入成品 JAR 的 `META-INF/effortlessbuilding-spherefix/source/`。

原开发环境的脚本复用上级 Java 21、Gradle 和缓存；GitHub 下载不包含这些本机依赖。解压完整源码包独立构建时，安装 64 位 JDK 21，设置 `JAVA_HOME` 后运行同一脚本；Gradle 会下载所需依赖。也可以使用完整上游工程内的 Gradle 构建 common/neoforge 项目。

## 许可

原项目及本修改均遵循 **LGPL-3.0-only**。原始许可和版权信息保留在源码及 JAR 中；修改记录见 `effortless-building-multi/SPHERE_FIX_CHANGES.md`。本仓库保留完整源码快照，原开发环境的源码压缩包未上传。
