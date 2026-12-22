# LiquidGlass Sketch 项目规范

本文件是后续 agent 修改本项目时的强制约束。用户最新明确授权可以修改某个组件时，授权范围优先于本文件，但仍必须更新变更清单和测试。

## 修改边界

- 2026-12-22 发布 `3.0.0`：保留高层/底层两层入口（新增 `GlassBackdropState`/`rememberGlassBackdropState`/`glassBackdropSource`/`GlassBackdropScope`、`GlassMenuButton`，浮层组件 `dark` 默认跟随 `isGlassDarkTheme()`，收口 `Ios26FusionGroup`/`GlassMotion` 为 `internal`；保留 `GlassBackdropProvider`/`GlassPane`/`dev.liquidglass.backdrop.*` 底层入口并新增纯原生 Android View 入口 `dev.liquidglass.view.GlassViewEffect` 供系统 App Hook 使用）；修复 `ui/commom` 拼写为 `dev.liquidglass.ui.common` 并重命名 `flclash_control_highlight.agsl` 为 `glass_control_highlight.agsl`；修复遗留单测与示例编译警告。

- 2026-12-22 按用户明确授权将底层 `:liquidglass` 模块包名从 `com.zeaze.tianyinwallpaper.*` 统一重构为 `dev.liquidglass.*`（源码目录迁移至 `android/liquidglass/src/main/java/dev/liquidglass/{backdrop,catalog,ui}`，单测与 sample `WheelPicker` 同步迁移），并更新全部引用、校验脚本、指南文档与审计清单。

- 2026-12-22 按用户明确授权让 iOS 27 复用 iOS 26 相同的机制和交互，不再单开一套：`GlassButton` 统一复用 `LiquidButton`（`LiquidButtonCore` + `InteractiveHighlight` + `LocalGlassButtonMotion` + `LocalGlassButtonLighting`），`GlassButtonGroup` 统一复用 `Ios26FusionGroup`（单遍连续 SDF 融合层绘制于前景下方，26/27 均对齐原 27 `blur → gooAwareSketchLens(12dp, 24dp) → vibrancy`），不再路由至独立的 `ElasticGlassButton` / `GooGlassGroup` / `24.dp` 外扩包装；iOS 27 仅通过 `resolveGlassButtonParams` 调整材质参数（常规/着色 `surfaceColor`、关闭 `BlendMode.Hue` 叠色、关闭外阴影 `showShadow = false`、通过 `LocalGlassButtonTinted` / `tintedHighlight` 保留常规与着色高光参数）。同日按用户授权将 `FlClashDockShape` 重命名为 `GlassDockShape` 并让 iOS 26/27 底栏统一使用，随后删除已废弃的非 Sketch 位图抓帧/GPU Atlas/FlClash 旁路文件及无用着色器（`GlassBackdropBlur.kt`、`GlassCapturePlanner.kt`、`GlassCaptureRoot.kt`、`GlassCombinedAtlas.kt`、`GlassControlFallback.kt`、`GlassGpuFrostAtlas.kt`、`GlassGpuResidentAtlas.kt`、`FlClashContrastTint.kt`、`FlClashHazeEffect.kt`、`FlClashDockMotion.kt` 及 `flclash_glass.agsl`、`flclash_glass_compat.agsl`、`sketch_contrast_tint.agsl`），并移除剩余旧版兼容项（`HighlightStyle.Default` `@Deprecated` 构造、`Ios27DisclosureVariant` 别名、`meloXLiquidBottomBar` 冗余 `refractionHeight` 参数、`GlassMenuAction.symbol` 字段）。

- 2026-12-03 按用户明确授权对照 `suqi8/coui` 与本地 `Settings 17.0.0` 提取基线在独立模块 `COUI/`（`:coui`）中构建声明式 ColorOS 17 系统组件库 `dev.liquidglass.coui`（保留原 `dev.liquidglass.coloros17` 底层会话 API 兼容）：新增 `CouiNativeTheme` / `CouiSessionState` / `CouiCatalogGallery` 及全部真实存在系统组件的声明式 Compose 封装（跳过 Settings 17.0.0 中不存在的相机、锁屏/数字键盘等），仅直接调用系统组件不仿制假控件，并提供独立本地 Maven 发布任务 `packageCouiLibrary`（`dev.liquidglass:coui-native:2.1.7`，与 `packageLibrary` 完全分离）。

- 2026-12-02 按用户明确授权重构 `MeloXBottomChrome` / `TabBarDockMotion`（将 2.1.6 的 `pendingCommit`/`supersededCommits: Set` 替换为有序 FIFO `pendingCommits` 队列、`SideEffect` 同步 `selectedIndex`、250ms 宿主拒绝切页超时回正 `reconcileWithHost`，并在双指接管 `press()` 时复位残留 `stretch`），新增单测，发布 `2.1.7`（见 `docs/audits/changes/release-2.1.7.json`）。

- 2026-12-02 按用户明确授权将安卓原生中调用 ColorOS/COUI 系统组件的代码（`ColorOs17SettingsComponents`、`ColorOs17ComponentCatalog`、`ColorOs17MaterialOwners`、`ColorOs17SliderBinding`、对应单测、`com.android.settings` 的 `<queries>` 声明及 `ColorOs17ExamplePage`）移入仓库根目录独立模块 `COUI/`（Gradle 模块 `:coui`，新增 `ColorOs17RomPolicy` 替代对 `:liquidglass` 的内部依赖），并从 `android/sample/` 移除 `ColorOS 17` 入口，使 `android/` 下模块与 `COUI/` 完全解耦；Oplus 顶部渐进模糊（`ColorOs17ProgressiveBlur.kt`、`ColorOs17BlurPolicy.kt`、`ColorOs17BlurPolicyTest.kt`、`ProgressiveBlurContent.kt`）仍保留在 `:liquidglass` 中。

- 2026-11-26 按用户明确授权优化项目目录结构：4 个 Android Gradle 模块移入 `android/`（与 `flutter/` 形成双端对称布局）；`docs/` 分类整理为 `guides/`、`notes/`（含原根目录 `handoff.md`）、`audits/`（含 `changes/`）、`baselines/`（含冻结提取基线与 Figma 原稿）、`ios27/`、`validation/`；`tools/` 分类整理为 `verify/`、`generate/`、`device/`、`tests/`、`figma-reader/`、`ios27/`、`vendor/`；删除已废弃的 `melox-tabbar-demo/` 残留产物、一次性 `*-real-40085*` / `scan` 调试目录、散落日志截图以及旧 QQ/剪贴板 `.ps1` 脚本（同步移除 `android/sample/build.gradle.kts` 中的 QQ 发送任务），并更新所有校验脚本与清单路径。模块内部 `.kt` 目录与源码内容保持不变。

- 2026-11-24 按用户明确授权新增独立 Flutter Package：`flutter/liquidglass_ui/`（纯 iOS 27，直接基于 `C:\IDE\Android\liquidglass27\FlClash` 的 Dart + `shaders/liquid_glass.frag` 剥离业务依赖并封装成与 `dev.liquidglass` 一一对应的组件，附 `example/` 演示应用，`minSdk = 24` 供 Android < 13 及跨平台 Flutter 使用）。此独立目录不改变既有三个 Android 原生 Gradle 模块（`:liquidglass`、`:melox-tabbar`、`:liquidglass-ios27`）的 `minSdk = 33`、无 Flutter 引擎依赖及冻结基线约束；底层沿用 FlClash GPL-3.0 许可。

- Goo 按钮组的布局内距不是裁切边界。`GooPaintLayer` 根据实时轮廓扩展材质画布，轮廓和高光坐标同步平移，按钮前景、布局与输入坐标保持原位；不得用恢复拖拽限制或固定加大 padding 掩盖关闭限制后的裁切。

- 2026-11-03 深度精简：按钮 26/27 的位移与形变只由 `ButtonDrag.kt` 计算；核心独立运行时的默认变换由 `applyDefaultButtonTransform` 共用。底栏、滑块、开关共享 `DampedDragState`，保留底栏独立点击判定、帧时钟与搜索返回弹簧。按压高光统一 `InteractiveHighlight`；底栏明确使用 `cancelOnConsumed=false`，其他控件默认 true，不得因合并改变事件消费行为。Android 13 以下不可达分支已清理，厂商能力检查及运行失败回退仍保留。删除审计见 `docs/audits/changes/deep-cleanup-changes.json`。

- 用户纠正 26/27 绑定反了，现已整套对调：26 拉伸原始轮廓，27 按实时尺寸重画轮廓；位移、缩放、Goo、颜色覆盖和高光必须随同一选择切换，与材质独立。轮廓分支统一读取 `usesStretchedButtonContour`，不得各自硬编码旧对应关系。DrawBackdrop 更新形状提供者时必须同步内部裁切层，不能继续缓存初次挂载的形状。仍不做真机交互测试。

- 按用户最新要求，`GlassEffects.limitButtonDrag` 同时控制 26 和 27 拖拽效果，默认 true。关闭时取消对应实现额外的距离衰减及绘制余量限制，位移、扭曲仍整套计算，各自轮廓样式和按压尺寸不变。所有材质、独立按钮和 Goo 前景/轮廓必须读取同一开关。示例设置使用液态玻璃开关，持久保存，整体标准切换不重置此偏好。

- 设置项为“按钮拖拽效果”，API 为 `GlassEffects.buttonDragEffect`，旧 `animation` 参数和 26 弹窗动画分支删除，不保留别名。此选项只切换按钮整套按压、位移和扭曲，null 跟随整体标准；菜单、Popup、子菜单、模态始终共用 27 动画。原版 27 轻微形变分支已删除，当前两种效果以上方最新对调规则为准。`LocalGlassButtonMotion` 注入形变与轮廓，原组件继续拥有输入与动画状态；Goo 前景和轮廓读取同一函数。此条覆盖下文旧动画约束。

- 26/27 整体选择由 `GlassStandard` 管理，材质/高光覆盖由 `GlassEffects` 管理（null 跟随整体）。局部使用 `GlassEffectScope`，不得把高光选择再次用于菜单着色、来源阴影、底栏形状或按钮材质路由。核心通过 `LocalGlassButtonLighting` 接收材质层高光，不反向依赖高层库；27 高光仍不得加入逆采样 layerBlock。按压、拖拽与共用动画保持已确认实现。

- 2026-11-03 组件库整理：用户授权直接换新 API、删除旧别名。当前公开入口在 `dev.liquidglass`：`GlassTheme`、`GlassStandard`、`GlassScene`、`GlassBackdropProvider`、`GlassButton` / `GlassButtonGroup`、`GlassSwitch` / `GlassSlider`、`GlassTabBar` / `GlassTabBarScaffold`。底栏的唯一布局入口是 `GlassTabBarLayout`，文字与图标使用 `GlassTab`。旧 Dock 转接、旧 Demo 包装和 `MeloXTabBarScaffold` 已删除，不得重新加入兼容别名。此条覆盖下文历史入口名称，历史冻结来源不动。接入见 `docs/guides/component-library.md`，删除/移动审计见 `docs/audits/changes/component-library-changes.json`。本轮用户要求只构建并安装，不执行测试、Lint、验证脚本或真机交互；测试源码随接口迁移，效果由用户验收。
- 消费者依赖 `dev.liquidglass:liquidglass-ui:2.1.0`，`packageLibrary` 仅生成 `dist/maven` 本地仓库；三个模块保留单向共享核心，禁止用 fat AAR 复制依赖类。构建不再自动发送 QQ 文件。2.0.1 的输入参数补充见 `docs/guides/toscreen-input-2.0.1.md`。

- 2026-11-03 标准划分：本次合并前的 `:liquidglass` 运行实现归为 **iOS 26**；新增 `:liquidglass-ios27` 中 `dev.liquidglass27.glass` 的全部非演示机制归为 **iOS 27**。旧 `dev.liquidglass.ios27`、`Ios27*`、tokens/Figma 文件名是保留的兼容名称，不代表新版机制。
- iOS 27 标准入口使用 `Ios27GlassScene`（固定 `sketchMaterial=true`）或 `Ios27BackdropScope`（已有独立 Backdrop）。共享光学仍由 `:liquidglass` 提供，禁止形成反向依赖或复制第二份核心。按用户最新要求，全部模块最低 SDK 为 Android 13（API 33），不再要求 API 33 以下回退。26 的弹窗和模态统一使用 27 框架、26 高光；不得用 `overrideLibrary` 绕过安装下限。
- 按用户最新“合并精简旧底栏，现有功能和效果不变”要求，主界面和标签栏示例统一使用 `UnifiedGlassTabBar`。`Ios27NavigationDock` 和 `GlassNavigationDock` 只做兼容转接，不携带第二套绘制/手势。已删除无运行调用的旧 `LiquidBottomTabs` 函数、`LiquidBottomTabsStyle` 和分离搜索封装；原文件只保留共享 `LiquidBottomTabsSurface` 类型。`LiquidBottomTab` / `LocalLiquidBottomTabScale` 仍被分段选择器使用，不得连带删除。MeloX 布局/交互复用 Sketch 光学核心；26 / 27 高光与参数预设独立。依赖方向 `:liquidglass-ios27 → :melox-tabbar → :liquidglass`，不得反向依赖。高光仍走 `DrawBackdropModifier.surfaceLayerBlock` 独立材质层。原基线不刷新，删除和精简必须登记清单。Popup 与菜单共用 `SketchMenuRootSurface`、圆角过渡和高光；内容等比缩放，不使用宽高独立拉伸。
- 底栏截图反馈后，`DrawBackdropModifier.kt` 增加默认 null 的 `surfaceLayerBlock`：27 高光必须放在外阴影之后的独立材质层，不得再注入参与背景逆变换的 `layerBlock`，也不得用外层裁切隐藏矩形阴影。两个已授权核心文件的改动均保留基线并单独审核。
- 机制库不包含演示 UI。按用户最新“演示要融入当前项目，不要直接把原来的搬过来”的要求，七个组件示例由 `android/sample/src/main/java/dev/liquidglass/sample/Ios27NativeExamples.kt` 实现，从“手机示例 → iOS 27”进入，复用现有导航、页面框架、tokens 与新机制库；禁止重新导入源项目的 `GlassShowcase` / `GlassVerificationPage`。新机制源码、资产、工具、测试及宿主改动哈希在 `docs/ios27/merge-manifest.json`；旧运行源码哈希不可通过更新清单掩盖修改。新机制修改后需维护清单并执行 `node tools/verify/verify-ios27-merge.mjs`、`node --test tools/ios27/native-examples.test.mjs`、新库单测、Lint 和产物校验。接入说明见 `docs/ios27/README.md`。用户本次明确要求先完成代码和构建，真机由用户验收。

- `android/liquidglass/src/main/java/dev/liquidglass/{backdrop,catalog,ui}/` 是玻璃运行源码（原 `com/zeaze/tianyinwallpaper/`，2026-12-22 经用户授权统一包名）。默认只读，不得整目录覆盖。
- 原始基线在 `docs/baselines/liquid-glass-extracted/source/`，不能刷新或覆盖来掩盖改动。
- 允许改玻璃源码时，只改用户明确授权的文件；把文件、原因、baseline SHA-256、merged SHA-256 写入 `docs/audits/liquid-glass-merged-files.json`。
- 页面、列表、颜色、间距和 Figma 适配放在 `dev/liquidglass/ios27` 或 sample 宿主；不要通过修改玻璃组件解决页面布局问题。

## 背景采样安全

- 原版底栏高光使用 Kotlin / Compose / AGSL 的原生移植，不引入 Flutter SDK、引擎或组件。27 通过 `surfaceShape` 将原版连续圆角算法形成的 Android Path 传入统一底栏，让裁切、阴影和高光一致；26 默认仍为 Capsule。底栏走圆角解析分支，不走 64/256 射线自定义轮廓分支。

- 按用户“所有按钮都可以 goo”及“彩色留在原按钮内”的要求，iOS 27 通用 `ElasticGlassButton` 可通过 `GooGlassGroup` 参与融合，前景与输入保留在按钮自身。同排同采样源允许透明/彩色按钮连接；异色连接处透明，各自颜色按自身实时轮廓裁切，不做颜色混合或渐变。26 仍保留原按钮绘制，仅补连接，光学参数/采样源不同仍隔离。组内按物理位置排序并遵守每批六个 shader 上限。Popup 隐藏来源时必须同步退出共享 Goo 材质，不能只隐藏前景；分组背景仍使用独立兄弟采样层。

- 页面背景先用独立 `LayerBackdrop` 录制，玻璃控件和浮动底栏作为兄弟层采样。
- 禁止让包含玻璃控件的父层通过 `layerBackdrop` 录制自身，否则可能触发 RenderThread/Skia 递归闪退。
- 纯色列表内的行内玻璃控件使用颜色一致的独立 `CanvasBackdrop`。需要透出图片的 Inline 面板必须读取独立背景兄弟层的 `LayerBackdrop`，不得读取录制了自身的父页面。
- 顶部 `ProgressiveBlurContent` 和底部玻璃栏必须位于被采样页面之外。
- 修改图片背景、Inline 或 Popup 前，先读 `docs/guides/glass-backdrop-integration.md`，按其中的源码入口复用。禁止把整张图片缩放到玻璃尺寸伪装成位置正确的背景采样。
- 外部阴影需要 `drawBackdrop(...).clip(shape)` 的顺序；禁止在玻璃绘制外层先 `clip(shape)` 裁掉阴影。
- 参数必须注明来自 Figma、上游 Dialog 或本地适配；不能把上游的 24/48dp 折射称为 Figma 原值。
- 视觉验收必须检查玻璃覆盖范围内的对应内容。截图仍像实色卡片或滚动未产生位移时，不得宣称透视或滚动验收完成。

## Figma 页面规范

### 可操作示例入口

- 1.0.19 起，“手机示例库”默认必须进入 `NativeExamplePage`，复用 `dev/liquidglass/ios27/Ios27InteractiveControls.kt` 和已有玻璃控件。禁止再次把矢量查看器作为默认应用页面。
- `FigmaSceneView` 只用于显式“原稿对照”。对照往返使用 `SaveableStateProvider(entry.key)` 保留原页面状态。
- 点击测试必须验证实际结果：数值变化、开关状态、输入提交、面板保存、菜单动作；仅验证能打开页面或出现控件不够。
- 新增页面色值仍来自 tokens；紧凑滑块行采用 `showLabel=false`，保持 52dp 行高。控件的主题由页面颜色决定，不要求调用者猜玻璃参数。
- 新接口与验证入口见 `docs/guides/native-framework-examples.md`。新增静态检查：`node --test tools/figma-reader/native-framework.test.mjs`；操作回归：`node tools/figma-reader/check-native-interactions.mjs <设备序列号>`。

全套手机示例的新增范围来自用户提供的 `iOS and iPadOS 27 (Community).fig`，解包在 `docs/baselines/figma-community-source/`。iPhone Examples 共 56 个原稿变体，入口是组件页的“手机示例库”。历史 `Untitled.fig` 的 Slider 规范仍适用于旧参考页，但不再代表整个项目的示例范围。

- 手机示例资源由 `node tools/figma-reader/export-examples.mjs` 生成到 `android/sample/src/main/assets/iphone-examples/`，不得手工改生成 JSON 掩盖解析错误。
- 原稿颜色变量、实例覆盖、字形轮廓、独立四角圆角和遮罩必须保留；实例身份用 `instancePath`，不能用重复的源节点 ID 存交互状态。
- 原稿矢量渲染不等于已有 LiquidGlass 组件的真实折射。当前缺口见 `docs/guides/iphone-examples.md`，不得把 56 页可打开宣称为全部像素级或交互验收通过。
- 修改示例解析器后必须执行 `node --test tools/figma-reader/examples.test.mjs`，并在重新构建安装后重拍受影响页面。`docs/validation/iphone-examples-previews/` 是简化渲染，不是 Figma 原图金标准。

早期 Slider 参考页的本地原稿是 `docs/baselines/Untitled.fig`，目标为 `Examples/Slider`。这一单页仍使用 `tools/figma-reader/read.mjs` 读取；新增全套手机示例使用上面的完整原稿与导出工具，不要混用来源或凭截图猜参数。

- 页面浅色 `#F2F2F7`，普通分组浅色 `#FFFFFF`。
- 页面深色 `#000000`，普通分组深色 `#1C1C1E`。
- Slider 原稿参考页可单独使用黑色分组，必须通过 `Ios27PageSurface.SliderReference` 选择，不能污染普通分组页。
- 普通行 52dp，双行 68dp，水平内容内距 16dp。
- 本地 Slider 示例分组圆角 26dp、组间距 10dp；不可将这两个值误套到玻璃按钮或其他页面。
- 分隔线只放在行与行之间，左右各缩进 16dp，厚度 1dp；每组第一行上方禁止画线。
- 多行连续列表优先使用 `Ios27ListRows(items) { ... }`：它自动套用规范分隔线，首行不会出现多余顶线；只有跨行自定义布局才直接使用 `ios27RowTopSeparator`。
- 颜色必须来自 `Ios27Tokens.kt`，该文件只能由 `node tools/generate/generate-ios27-tokens.mjs` 生成。

## Slider 规范

- 把手静止定位范围是 `0 .. trackWidth - thumbWidth`，左右端点是把手实体边缘与轨道边缘对齐。
- 不得使用会让把手中心在端点停留的旧范围 `-thumbWidth/4 .. trackWidth-thumbWidth*3/4`。
- 40dp 把手的静止位置不得超出轨道；按压放大产生的视觉阴影外扩不等于静止实体越界。
- 当前静止阴影为本地 Figma `Knob` 的两层：13dp/下移6dp/黑12%，以及 4dp/下移0.5dp/黑12%。按压态恢复原有 4dp/黑5% 近层。
- Slider 的数值映射、Float 状态、左右释放和 `onValueChangeFinished` 必须一起测试。

## 上游同步规范

- 上游仓库是 `vendor/AndroidLiquidGlass`，不要只升级 Gradle 版本号。
- 先对比上游 commit，再手工融合；不得直接覆盖本地 Button、Toggle、Slider、BottomTabs 的产品定制。
- 保留低版本降级、外部主题参数、触觉反馈、回调、边界保护和本项目防递归层级。
- 上游同步和用户授权的本地组件修改都必须进入 `docs/audits/liquid-glass-merged-files.json`。

## 构建方法与产物地址

### 1. 构建环境与版本单一来源

- **Android 原生**（`android/` 下 4 个 Gradle 模块：`:liquidglass`、`:melox-tabbar`、`:liquidglass-ios27`、`:sample`）：JDK 21、Gradle Wrapper `9.7.1`、AGP `9.3.1`、Kotlin Compose `2.4.10`、`compileSdk = 37`、`minSdk = 33`。组件库版本号唯一定义在根目录 `build.gradle.kts`（当前 `3.0.0`，覆盖上文历史记录中的旧版本号）。
- **Flutter 端**（`flutter/liquidglass_ui/`，纯 iOS 27）：Dart SDK `>=3.10.0 <4.0.0`、Flutter `>=3.29.0`；示例工程 Android `minSdk = 24`、JDK 17、Gradle Wrapper `9.7.1`。版本号定义在 `flutter/liquidglass_ui/pubspec.yaml`（当前 `3.0.0`，发布时与 Android 端保持一致）。

### 2. Android 原生构建命令

必须在仓库根目录通过 Gradle Wrapper 执行，统一携带 `--no-daemon --console=plain`：

```powershell
# 示例 Debug APK
.\gradlew.bat :sample:assembleDebug --no-daemon --console=plain

# 示例 Release APK（已在 android/sample/build.gradle.kts 配置 debug keystore 签名，可直接安装）
.\gradlew.bat :sample:assembleRelease --no-daemon --console=plain

# 本地 Maven 分发仓库（发布 :liquidglass / :melox-tabbar / :liquidglass-ios27 的 release AAR、-sources.jar、.pom 与 .module 元数据，不上传远端）
.\gradlew.bat packageLibrary --no-daemon --console=plain

# 单模块 Debug / Release AAR（按需；Release 将 assembleDebug 替换为 assembleRelease）
.\gradlew.bat :liquidglass:assembleDebug :melox-tabbar:assembleDebug :liquidglass-ios27:assembleDebug --no-daemon --console=plain

# 单元测试与产物校验
.\gradlew.bat :liquidglass:testDebugUnitTest :melox-tabbar:testDebugUnitTest :liquidglass-ios27:testDebugUnitTest :verifyDebugArtifacts --no-daemon --console=plain

# 独立 COUI 系统组件模块单测、Debug/Release AAR 与独立本地 Maven 发布（dev.liquidglass:coui-native）
.\gradlew.bat :coui:testDebugUnitTest :coui:assembleDebug :coui:assembleRelease packageCouiLibrary --no-daemon --console=plain

# 独立 COUI 演示应用 Debug / Release APK（COUI/sample/）
.\gradlew.bat :coui-sample:assembleDebug :coui-sample:assembleRelease --no-daemon --console=plain
```

### 3. Flutter 端构建命令

独立于根目录 Android Gradle 执行：

```powershell
# 组件库依赖、静态分析与单测（工作目录：flutter/liquidglass_ui/）
flutter pub get
flutter analyze
flutter test

# 示例 Debug APK（工作目录：flutter/liquidglass_ui/example/）
flutter build apk --debug

# 示例 Release APK（工作目录：flutter/liquidglass_ui/example/，已开启 R8 混淆与资源压缩，必须分离调试符号）
flutter build apk --release --obfuscate --split-debug-info=build/app/outputs/symbols
```

### 4. 标准产物地址一览

| 产物 | 标准路径 |
| --- | --- |
| Android 示例 Debug APK | `android/sample/build/outputs/apk/debug/sample-debug.apk` |
| Android 示例 Release APK | `android/sample/build/outputs/apk/release/sample-release.apk` |
| Android 本地 Maven 仓库 | `dist/maven/dev/liquidglass/{liquidglass-core,liquidglass-navigation,liquidglass-ui}/<version>/` |
| Android 单模块 AAR | `android/{liquidglass,melox-tabbar,liquidglass-ios27}/build/outputs/aar/<module>-{debug,release}.aar` |
| COUI 演示 Debug / Release APK | `COUI/sample/build/outputs/apk/{debug,release}/coui-sample-{debug,release}.apk` |
| Flutter 示例 Debug APK | `flutter/liquidglass_ui/example/build/app/outputs/flutter-apk/app-debug.apk` |
| Flutter 示例 Release APK | `flutter/liquidglass_ui/example/build/app/outputs/flutter-apk/app-release.apk` |
| Flutter Release 调试符号 | `flutter/liquidglass_ui/example/build/app/outputs/symbols/` |
| Flutter Release R8 混淆映射 | `flutter/liquidglass_ui/example/build/app/outputs/mapping/release/mapping.txt` |
| 对外交付归档包（按需） | `dist/releases/<version>/`（或 `dist/<tag>-<YYYYMMDD>/`） |
| 构建日志与临时排查输出 | `.tmp/<scope>/`（通过 `tools/temp-output.mjs` 管理） |

### 5. 产物目录与构建约束

- 保留 `**/build/outputs/` 默认输出位置供 `tools/verify/verify-android-artifacts.ps1` 及本地安装直接读取，不得改动默认构建输出路径或将产物写入源码目录。
- `dist/` 为分发与交付专用目录（Git 忽略，不受 `.tmp/` 清理影响）：消费者接入本地 Maven 时必须引入整个 `dist/maven/` 并依赖 `dev.liquidglass:liquidglass-ui:<version>`，禁止单拷顶层 AAR 或打 fat AAR；汇总对外交付的 APK/压缩包统一归档到 `dist/releases/<version>/`（或 `dist/<tag>-<YYYYMMDD>/`）。
- 构建日志、截图、对比输出及临时排查文件必须写入 `.tmp/<scope>/`；严禁在仓库根目录或 `docs/` 散落 APK/AAR/ZIP、`build-*.log`、临时截图或解压依赖 JAR（`androidx/`、`META-INF/`）。
- 构建与打包只生成本地产物，严禁自动上传远端、自动发送 QQ/剪贴板文件，或在未经用户要求时自动安装或操作真机。

## 必须执行的校验

```powershell
node tools/verify/verify-extraction.mjs
node tools/generate/generate-ios27-tokens.mjs --check
node tools/verify/verify-ios27-merge.mjs
.\gradlew.bat :verifyLiquidGlassSpec :liquidglass:testDebugUnitTest :sample:assembleDebug --no-daemon --console=plain
```

涉及 `flutter/liquidglass_ui/` 改动时，需在 `flutter/liquidglass_ui/` 执行 `flutter analyze` 与 `flutter test`。

构建成功不等于真机验收成功。连接设备后还要检查启动、浅/深色、滚动时顶部模糊、底栏透视、Slider 两端停靠和 `logcat` 崩溃日志。
