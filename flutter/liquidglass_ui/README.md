# liquidglass_ui (Flutter · iOS 27 · v3.0.0)

基于 FlClash 原生 Flutter 液态玻璃引擎（`liquid_glass.dart`、`liquid_glass_capture.dart`、`shaders/liquid_glass.frag`、`goo.dart`、`navigation_dock.dart`、`popup.dart`、`dialog.dart`、`switch.dart` 与 124 个矢量图标）剥离业务依赖后封装的 **iOS 27 Flutter 组件库**，公开 API 与原生 Jetpack Compose 库（`dev.liquidglass`）一一对应，供 **Android 13 以下系统（API 24+）** 及跨平台 Flutter 项目使用。

## 依赖接入

本地路径或 Git 仓库方式任选其一：

```yaml
dependencies:
  # 方式 1：Git 依赖（推荐）
  liquidglass_ui:
    git:
      url: https://github.com/SUlTlUS/LiquidGlassUI.git
      path: flutter/liquidglass_ui
      ref: v3.0.0

  # 方式 2：本地路径
  # liquidglass_ui:
  #   path: ../flutter/liquidglass_ui
```

- **高层主入口**：`import 'package:liquidglass_ui/liquidglass_ui.dart';`（`GlassApp`、`GlassTheme`、`GlassButton`、`GlassMenuButton`、`GlassTabBarScaffold` 等）
- **底层原语入口**：`import 'package:liquidglass_ui/primitives.dart';`（需要直接定制 `LiquidGlass`、`LiquidGlassHost`、`GooSurface`、`FloatingNavigationBar` 时按需引入）

## 快速上手

```dart
import 'package:flutter/material.dart';
import 'package:liquidglass_ui/liquidglass_ui.dart';

GlassApp(
  darkTheme: false,
  accentColor: const Color(0xFF0066D8),
  quality: LiquidGlassQuality.ultra, // 中低端机可切为 LiquidGlassQuality.standard
  surfacePreset: GlassSurfacePreset.regular, // 或 GlassSurfacePreset.pill
  home: GlassTabBarScaffold(
    items: const [
      GlassTab('首页', glyph: GlassGlyphs.dashboard),
      GlassTab('设置', glyph: GlassGlyphs.settings),
    ],
    selectedIndex: selected,
    onSelectedIndexChange: (i) => setState(() => selected = i),
    layout: const GlassTabBarLayout(showSearchButton: true),
    onSearchClick: () {},
    body: ListView(
      children: [
        GlassButtonGroup(
          child: Row(
            children: [
              GlassButton(onPressed: () {}, child: const Text('左侧')),
              const SizedBox(width: 10),
              GlassMenuButton(
                actions: [GlassMenuAction('复制', onPressed: () {})],
                child: const Text('更多'),
              ),
            ],
          ),
        ),
        // 默认横向拉长形态（64×28 对齐原生）；可选 GlassSwitchStyle.compact
        GlassSwitch(
          checked: checked,
          onChanged: (v) => setState(() => checked = v),
        ),
        GlassSlider(
          value: volume,
          onChanged: (v) => setState(() => volume = v),
        ),
      ],
    ),
  ),
);
```

## 统一玻璃材质预设（`GlassSurfacePreset`）

标签栏胶囊、迷你播放器、右侧搜索按钮以及普通 `GlassButton` / `GlassButtonGroup` 共用同一套玻璃材质预设与外阴影，可通过 `GlassTheme(surfacePreset: ...)` 全局切换，或在 `GlassTabBar` / `GlassSurfacePresetScope` 局部覆写：

- **`GlassSurfacePreset.regular`**（默认）：`LiquidGlassStyle.regular`，通透轻磨砂 + 聚焦亮边高光 + 边缘棱镜色散（`Ultra` 画质）。
- **`GlassSurfacePreset.pill`**：`LiquidGlassStyle.pill`，FlClash 原版大半径雾化玻璃 + 边缘色散（`Ultra` 画质）。

## 与原生 Compose (`dev.liquidglass`) 组件对照

| 原生 Compose (`dev.liquidglass`) | Flutter (`liquidglass_ui`) | 说明与底层来源 |
| :--- | :--- | :--- |
| `GlassTheme` / `GlassColorStyle` / `glassColorScheme` | `GlassTheme` / `GlassColorStyle` / `GlassSurfacePreset` / `GlassSurfacePresetScope` / `glassColorScheme` | FlClash `color.dart` + `LiquidGlassScope` + 统一材质预设 |
| `GlassScene` / `GlassPane` / `GlassStyle` | `GlassScene` / `GlassPane` / `GlassStyle` | FlClash `LiquidGlassHost` + `LiquidGlass` |
| `GlassButton` / `GlassButtonGroup` | `GlassButton` / `GlassButtonGroup` | FlClash `ElasticPress` + `GooSurface` / `GooPane` |
| `GlassSwitch` | `GlassSwitch` / `GlassSwitchStyle` | 默认横向拉长形态（`elongated`，`64×28` 对齐原生 `LiquidToggle`），可选 `compact`（FlClash `CommonSwitch`） |
| `GlassSlider` | `GlassSlider` | 连续 `Ticker` 阻尼弹簧 + 即时抢占手势 + `LiquidGlass` 折射透镜与端点对齐规范 |
| `GlassTabBar` / `GlassTabBarScaffold` / `GlassTab` / `GlassTabBarLayout` | `GlassTabBar` / `GlassTabBarScaffold` / `GlassTab` / `GlassTabBarLayout` | FlClash `FloatingNavigationBar` + 与右侧搜索按钮共享 `GooSurface` 融合 + 展开态无裁切水珠透镜 + 收缩/播放器联动画 |
| `MeloXIOSMiniPlayer` / `MeloXPlayerScaffold` | `GlassMiniPlayer` / `GlassPlayerScaffold` / `GlassPlaybackState` / `GlassTrack` | 48dp 胶囊迷你播放器（横滑切歌、收缩联动、点击展开全屏播放页） |
| `GlassMorphMenu` / `GlassMenuButton` / `GlassMenuAction` / `GlassMenuSection` | `GlassMorphMenu` / `GlassMenuButton` / `GlassMenuAction` / `GlassMenuSection` / `showGlassMorphMenu` | FlClash `CommonPopupBox` + `CommonPopupMenu` |
| `GlassPopup` / `GlassPopupBox` / `GlassPopupState` / `GlassPopupProperties` | `GlassPopupBox<T>` / `GlassPopupController<T>` / `GlassPopupProperties` / `showGlassPopup` | FlClash `CommonPopupRoute<T>` + `PopupCardSurface` |
| `GlassModal` / `GlassModalTransition` | `GlassModal` / `GlassModalTransition` | 支持折射玻璃 / 实色 / 堆叠背景层（`behindSurface`）与自定义圆角边距 |
| `GlassDialog` / `GlassAlert` / `GlassDialogAction` / `GlassDialogTextField` | `GlassDialog` / `GlassAlert` / `GlassDialogAction` / `GlassDialogTextField` / `showGlassDialog` | FlClash `CommonDialog` + `showFloatingDialog` + `FilledInputTheme` |
| `GlassGlyphs` / `GlassGlyphIcon` / `AnimatedGlassGlyph` | `GlassGlyphs`（全部 124 图标） / `GlassGlyphIcon` / `AnimatedGlassGlyph` | FlClash `icons/` |
| `Ios27PageTheme` / `Ios27ListSection` / `Ios27ListRows` / `Ios27ListRow` / `Ios27SwitchRow` / `Ios27SliderRow` / `Ios27Stepper` / `Ios27BackButton` | 同名 1:1 导出（含 `Ios27Tokens` 全部色值/间距/字号规范） | 对齐 `dev.liquidglass.ios27`（含步进器半胶囊遮罩、滑块 5 点刻度与左右图标区） |
| `ListeningModeSelector` / `ListeningMode` | `ListeningModeSelector` / `ListeningMode` | 4 档液态玻璃分段胶囊 |
| `ExampleTopChrome` / `ProgressiveBlurContent` | `GlassTopChrome` | 滚动驱动顶部渐进模糊栏 |

## Android < 13 与 Release 构建说明

- 着色器通过 `LiquidGlassHost` 离屏捕获 `ui.Image` + `FragmentProgram.fromAsset('packages/liquidglass_ui/shaders/liquid_glass.frag')` 渲染，已修复透明离屏层色散预乘 Alpha 黑边，并保留 `liquid_glass_capture.dart` 中 Skia 不跨帧复用的防内存链式引用保护；若底层渲染器不支持 FragmentShader，仍会自动平滑降级为模糊玻璃。
- 示例 App 位于 `example/`（`minSdk = 24`），Release 已开启 R8 混淆与资源压缩：

```powershell
cd flutter\liquidglass_ui\example
flutter run
# 或构建混淆压缩 Release APK
flutter build apk --release --obfuscate --split-debug-info=build/app/outputs/symbols
```

## 许可与归属

底层液态玻璃与交互算法直接移植自 FlClash（chen08209 与贡献者），沿用 **GNU GPL-3.0** 许可协议（见 [LICENSE](LICENSE)）。
