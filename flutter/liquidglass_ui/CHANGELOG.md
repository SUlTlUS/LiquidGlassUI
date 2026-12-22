# Changelog

## 3.0.0

- Synchronize Flutter package (`liquidglass_ui`) and example app version to `3.0.0` alongside Android native `3.0.0`.
- Add high-level `GlassMenuButton` widget aligning 1-to-1 with Android `dev.liquidglass.GlassMenuButton`.

## 2.1.7

- Synchronize package and example version declarations with Android 2.1.7 (FIFO commit queue, `SideEffect` sync, host-rejection reconciliation, and press stretch reset in `MeloXBottomChrome`).

## 2.1.6

- Synchronize package and example version declarations with Android 2.1.6.
- Version metadata only; Flutter rendering and interaction code is unchanged.

## 2.1.4

### 着色器与光学渲染
- **修复透明层色散黑边**（`shaders/liquid_glass.frag`）：重写色散后的预乘 Alpha 合成公式（按主体暗色墨水分量 `inkAlpha`、通道实际色散能量 `partedPeak` 与最小覆盖 `minAlpha` 计算），彻底解决底栏上层悬浮透镜 `_LensContent` 折射蓝/红/绿/深灰图标时外缘出现不透明黑影的问题。
- **补齐玻璃预设边缘色散**（`LiquidGlassStyle.regular` / `LiquidGlassStyle.pill`）：在 `Ultra` 画质下默认启用边缘采样色散（`regular: 4.5`，`pill: 6.0`），右侧搜索按钮、底栏、播放器与玻璃按钮均具备棱镜色散效果；`Standard` 画质自动关闭以兼顾性能。`LiquidGlassStyle.copyWith` 新增可选 `dispersion` 参数。

### 组件能力与交互对齐
- **统一玻璃材质预设**：新增 `GlassSurfacePreset`（`regular` 通透高光 / `pill` 柔雾胶囊）、`GlassSurfacePresetScope` 与统一外阴影 `glassChromeShadows`；`GlassTheme`、`GlassTabBar`、`GlassTabBarScaffold`、`GlassMiniPlayer`、`GlassButton`、`GlassButtonGroup` 均可统一或局部切换预设。
- **标签栏融合与不裁切透镜**：`GlassTabBar` 底部主胶囊与右侧搜索按钮接入同一 `GooSurface` 实现按压/拖动液态融合；扩展 `GooPane` 支持外部 `repaint` 与 `lift` 驱动；展开态保持 `Clip.none` 避免上层水珠透镜上下外扩或拖至左右边缘时被裁切；修复紧凑模式上层胶囊等比缩放与多帧点击稳定提交。
- **开关形态对齐原生**：`GlassSwitch` 新增 `GlassSwitchStyle` 枚举，默认使用横向拉长形态 `GlassSwitchStyle.elongated`（`64×28` 轨道 + `40×24` 胶囊把手 + 连续 `Ticker` 阻尼弹簧玻璃透镜 + 即时抢占手势），保留 FlClash 原版 `GlassSwitchStyle.compact`。
- **滑块物理与拖动修复**：`GlassSlider` 改用连续 `Ticker` 弹簧（解决 `AnimationController.animateWith` 每帧重启导致拖动锁死问题）与即时抢占 `_SliderGestureRecognizer`（零 18dp 死区，滚动容器内斜向拖动不中断）；`Ios27SliderRow` 支持 `leading`、`trailing` 与 5 点参考刻度 `ticks`。
- **步进器点按遮罩修复**：`Ios27Stepper` 改用独立 `StadiumBorder` `Material` 与左/右半胶囊 `InkWell` 边界，消除点按遮罩溢出为矩形的问题。
- **模态能力增强**：`GlassModal` 新增 `borderRadius`、`margin`、`useSafeArea`、`solidSurface`、`surfaceColor`、`behindSurface`，支持 Fullscreen / Fullscreen Stack / Inspector 与分享面板等 1:1 场景。

### 示例应用（`example/`）
- 全面对齐安卓原生示例页：标签栏参数面板、模态（Fullscreen / Stack / Inspector）、分享面板（Activity View）、顶部工具栏 5 变体、颜色选择器（Grid / Spectrum / Sliders / Opacity / Swatches）、菜单与上下文菜单、滑块、开关、文本框、日期与时间（Inline / Compact + 玻璃滚轮）、列表（Inset / Full Width / Section Headers）与空状态 3 配置。
- Android Release 构建开启 R8 代码混淆、资源压缩（`isMinifyEnabled = true`、`isShrinkResources = true`）及 ProGuard 规则。

## 2.1.3

- 初始发布独立 Flutter iOS 27 液态玻璃组件库 `liquidglass_ui` 与可运行示例应用（`minSdk = 24`）。
