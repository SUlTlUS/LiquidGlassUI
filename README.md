<div align="center">

# LiquidGlass UI

**将通透灵动的 iOS 26 / iOS 27 液态玻璃美学与触感交互带入 Android 与 Flutter 应用**

<p>
  <a href="https://github.com/SUlTlUS/LiquidGlassUI/releases">
    <img src="https://img.shields.io/github/v/release/SUlTlUS/LiquidGlassUI?style=flat-square&label=Release" alt="Release" />
  </a>
  <img src="https://img.shields.io/badge/Platform-Android%2013%2B%20%7C%20Flutter-0A84FF?style=flat-square" alt="Platform" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-GPL--3.0-blue?style=flat-square" alt="License" />
  </a>
  <a href="https://github.com/SUlTlUS/LiquidGlassUI/stargazers">
    <img src="https://img.shields.io/github/stars/SUlTlUS/LiquidGlassUI?style=flat-square" alt="Stars" />
  </a>
</p>

<p>
  <a href="#features">特性亮点</a> ·
  <a href="#components">组件一览</a> ·
  <a href="#platforms">多端支持</a> ·
  <a href="#get-started">立即体验</a> ·
  <a href="#docs">文档导航</a> ·
  <a href="#license">开源许可</a>
</p>

</div>

---

LiquidGlass UI（当前版本 **3.0.0**）是一套专注于现代移动界面的液态玻璃组件库。它围绕光影折射、流光高光与自然阻尼动效打造，为 Android 与 Flutter 应用提供视觉统一、手感细腻、开箱即用的新一代界面体验。

> **设计理念**：让界面拥有如同真实液体与光学玻璃般的呼吸感——背景清晰可透、边缘流光柔和、每次轻触与滑动都伴随恰到好处的弹性回馈。

<a id="features"></a>

## ✨ 特性亮点

- **通透细腻的光学质感**：呈现自然的背景折射、柔和雾化与随状态变化的流光高光，并自动适配浅色与深色界面。
- **双风格自由切换**：内置 iOS 26 与 iOS 27 两套设计标准，支持按整体切换，也可将材质、高光与按钮动效自由搭配。
- **自然灵动的流体交互**：按钮具备弹性按压与相邻液态融合效果，开关、滑块与底栏共享丝滑的阻尼过渡节奏。
- **清透与着色双外观**：既能驾驭多彩壁纸与沉浸式图片背景，也能融入极简克制的日常内容页面。
- **覆盖高频场景**：从基础按钮、表单控件到悬浮导航栏、多级菜单与模态面板，一整套风格统一、开箱即用。
- **多端协同支持**：同时覆盖 Android 原生与 Flutter 跨平台体验，并提供独立维护的 ColorOS 系统原生扩展。

<a id="components"></a>

## 🧩 组件一览

| 类别 | 包含组件与体验 |
| --- | --- |
| 基础交互 | 液态玻璃按钮、相邻按钮液态融合组、菜单按钮 |
| 表单与控制 | 开关、滑块、分段选择器、文本输入框 |
| 导航与媒体 | 悬浮标签栏、独立搜索与快捷操作按钮、迷你播放器联动 |
| 浮层与面板 | 多级形变菜单、轻弹层、确认对话框、底部与全屏模态页 |
| 主题与外观 | 浅色 / 深色模式自适应、清透 / 着色外观预览与调节 |

<a id="platforms"></a>

## 🌍 多端支持

| 平台版本 | 适用范围 | 特点说明 |
| --- | --- | --- |
| **Android 原生版** | Android 13+ | 专注原生级顺滑体验，完整提供 iOS 26 / iOS 27 双风格与丰富示例 |
| **[Flutter 跨平台版](flutter/liquidglass_ui/README.md)** | 跨平台 / 更广泛 Android 设备 | 与原生体验对齐的 iOS 27 风格组件库，开箱即用，助力多端一致呈现 |
| **[ColorOS 扩展（COUI）](COUI/README.md)** | ColorOS 17 系统环境 | 独立维护的扩展模块，直接呈现与系统风格高度一致的原生界面元素 |

<a id="get-started"></a>

## 🚀 立即体验

1. **下载体验示例应用**
   前往 [GitHub Releases](https://github.com/SUlTlUS/LiquidGlassUI/releases) 下载 Android 原生版或 Flutter 版示例安装包，在设备上直观体验液态玻璃材质、双风格切换、主题外观与完整交互动效。
2. **集成到你的应用**
   浏览下方文档导航，选择你所在的平台指南或起步模板，按步骤即可快速接入。

<a id="docs"></a>

## 📚 文档导航

| 文档 | 说明 |
| --- | --- |
| [Android 组件库指南](docs/guides/component-library.md) | 完整的接入方式、外观配置与常用组件说明 |
| [Android 应用起步模板](templates/android-app/README.md) | 从零开始搭建项目的参考模板 |
| [Flutter 版本说明](flutter/liquidglass_ui/README.md) | Flutter 跨平台组件库的使用与组件对照 |
| [ColorOS (COUI) 扩展说明](COUI/README.md) | ColorOS 17 独立扩展模块说明 |
| [视觉与背景融合说明](docs/guides/glass-backdrop-integration.md) | 图片背景、滚动页面与浮层的视觉呈现规范 |
| [项目协作规范](AGENTS.md) | 仓库维护约定与贡献前的必读准则 |

<a id="community"></a>

## 🤝 社区与反馈

LiquidGlass UI 仍在持续打磨与演进。如果你在体验过程中有新的想法、视觉建议，或遇到了任何问题：

- 欢迎前往 [GitHub Issues](https://github.com/SUlTlUS/LiquidGlassUI/issues) 提交反馈、建议或问题报告
- 关注 [GitHub Releases](https://github.com/SUlTlUS/LiquidGlassUI/releases) 获取最新版本的更新动态与示例安装包
- 欢迎参与讨论、分享你的界面作品，或提交改进建议

<a id="license"></a>

## 📄 开源许可

本仓库整体及合并分发产物采用 **[GNU General Public License v3.0 (GPL-3.0)](LICENSE)** 许可协议（因仓库包含并链接了 GPL-3.0 上游组件 FlClash 与 MeloX-Android，已移除原先与 GPL-3.0 不兼容的 MIT-NC 限制）。

### 模块许可边界

| 模块 / 产物 | 独立许可证 | 说明 |
| --- | --- | --- |
| `:liquidglass` (`dev.liquidglass:liquidglass-core`) | **Apache-2.0** | 基于 `Kyant0/AndroidLiquidGlass` 修改，单独分发时适用 Apache-2.0 |
| `:coui` (`dev.liquidglass:coui-native`) | **Apache-2.0** | ColorOS 17 系统组件声明式封装，独立于 GPL 模块 |
| `:melox-tabbar` (`dev.liquidglass:liquidglass-navigation`) | **GPL-3.0** | 提取自 `lladlam/MeloX-Android` |
| `:liquidglass-ios27` (`dev.liquidglass:liquidglass-ui`) | **GPL-3.0** | 移植自 `chen08209/FlClash`，并依赖 `:liquidglass` 与 `:melox-tabbar` |
| `flutter/liquidglass_ui` | **GPL-3.0** | 移植自 `chen08209/FlClash` Flutter 引擎与组件 |
| `:sample` 及整仓合并分发 | **GPL-3.0** | 含 GPL-3.0 组件的组合作品整体遵循 GPL-3.0 |

### 上游归属

- **[Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)** — Apache License 2.0（`:liquidglass` 核心渲染与组件基础）
- **[chen08209/FlClash](https://github.com/chen08209/FlClash)** — GNU GPL-3.0（`:liquidglass-ios27` 与 `flutter/liquidglass_ui` 光学、动效与图标）
- **[lladlam/MeloX-Android](https://github.com/lladlam/MeloX-Android)** — GNU GPL-3.0（`:melox-tabbar` 底部导航栏与迷你播放器）
- **[miuix-kotlin-multiplatform/miuix](https://github.com/miuix-kotlin-multiplatform/miuix)** — Apache License 2.0（仅 `:sample` 示例应用导航 `miuix-nav-android`）
- **[Flutter Engine](https://github.com/flutter/flutter)** — BSD-3-Clause（`FlutterRSuperellipse.kt` 圆角超椭圆拟合参考）
- **[suqi8/coui](https://github.com/suqi8/coui)** — ColorOS / COUI 接口对照参考（`:coui` 模块）

### 许可与声明文件

在分发或二次发布时，请一并保留以下许可与声明文件：

- [项目主许可（GPL-3.0）](LICENSE)
- [归属声明（NOTICE）](NOTICE)
- [第三方组件完整声明（THIRD_PARTY_NOTICES.md）](THIRD_PARTY_NOTICES.md)
- [核心模块许可（Apache-2.0）](android/liquidglass/LICENSE) / [NOTICE](android/liquidglass/NOTICE)
- [Android UI 模块许可（GPL-3.0）](android/liquidglass-ios27/LICENSE) / [NOTICE](android/liquidglass-ios27/NOTICE)
- [导航模块许可（GPL-3.0）](android/melox-tabbar/LICENSE) / [AndroidLiquidGlass 许可](android/melox-tabbar/LICENSE-AndroidLiquidGlass)
- [Flutter 模块许可（GPL-3.0）](flutter/liquidglass_ui/LICENSE) / [NOTICE](flutter/liquidglass_ui/NOTICE)

---

<div align="center">
  如果 LiquidGlass UI 对你有帮助，欢迎点亮一个 ⭐️ Star 支持本项目持续更新
</div>
