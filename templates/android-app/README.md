# LiquidGlass Android 应用模板

基于 `soundbar` 的界面架构整理而成的独立 Jetpack Compose 应用模板，消费本仓库本地 Maven 分发包 `dev.liquidglass:liquidglass-ui:3.0.0` 与 `dev.liquidglass:coui-native:3.0.0`，不包含任何 LSPosed / Xposed / SystemUI Hook 业务代码。

## 包含内容

- **三页主框架**：`TemplatePageScaffold` + `TemplateTabBar`（`GlassTabBarPreset.MeloX` + 右侧独立操作按钮），采用 `LayerBackdrop` 与兄弟层隔离策略，避免递归采样。
- **顶部渐进模糊**：`TopProgressiveBlur`，液态玻璃模式下使用 AGSL `SoftwareProgressiveBlurMaskShader` + `drawPlainBackdrop`，ColorOS 17 原组件模式下委托 `ProgressiveBlurContent`。
- **二级详情页**：`DetailActivity` + `SecondaryPageScaffold`，支持系统原生转场与 Predictive Back；液态玻璃模式使用悬浮 `GlassButton` 返回键，ColorOS 17 模式使用 `CouiToolbar`。
- **运行时材质切换**：通过 `GlassMorphMenu`（或 `CouiPopupListWindow`）在 `iOS 27`、`iOS 26`、`ColorOS 17` 三种材质间切换并持久保存。
- **通用列表与表单控件**：`TemplateListRows`、`TemplateSwitchRow`、`TemplateSwitchDetailRow`、`TemplateSlider`、`OptionPopupRow`。
- **浮层示例**：`TemplateInspectorSheet`（`GlassBottomSheet` + `rememberTransformAwareBackdrop`）与 `TemplateConfirmDialog`（`GlassDialog` / `CouiAlertDialog`）。
- **ColorOS 17 原组件兼容**：`NativeCouiControls.kt` 封装 `CouiNativeTheme` 会话管理、原生开关/滑块/底栏/弹窗/BottomSheet，非 ColorOS 17 环境会显示明确提示与切回入口。

## 目录结构

```text
templates/android-app/
  settings.gradle.kts        # 通过 exclusiveContent 指向 ../../dist/maven
  build.gradle.kts
  app/
    build.gradle.kts         # minSdk = 33, compileSdk = 37, JDK 21
    src/main/
      AndroidManifest.xml    # 含 com.android.settings <queries>
      java/com/example/liquidglassapp/
        AppAppearance.kt     # 材质枚举、偏好存储、主题与系统栏
        TemplateScaffold.kt  # 主页/二级页脚手架与顶部渐进模糊
        TemplateTabs.kt      # 底栏与切页过渡动画
        TemplateControls.kt  # 分隔线列表、开关、滑块、菜单行、对话框
        TemplateModals.kt    # Modal / BottomSheet / Inspector 面板
        NativeCouiControls.kt# ColorOS 17 COUI 原组件桥接
        MainActivity.kt      # 主页 / 功能 / 设置三页演示
        DetailActivity.kt    # 二级详情页演示
      res/                   # 中英文字符串、深浅色样式、自适应图标
    src/test/                # JVM 单元测试
```

## 复制与定制

1. 将 `templates/android-app/` 复制到你的项目目录。
2. 修改 `app/build.gradle.kts` 中的 `namespace` 与 `applicationId`，并重命名 Kotlin 包名 `com.example.liquidglassapp`。
3. 如模板不在本仓库相对路径下，可通过以下方式指定 `dist/maven` 路径：
   - 修改 `settings.gradle.kts` 中的 `file("../../dist/maven").absolutePath`；
   - 或在构建时传入 `-PliquidglassRepo=/path/to/dist/maven`。
4. 修改 `app/src/main/res/values/strings.xml` 与 `values-en/strings.xml` 替换应用名称和文案，替换 `res/mipmap-anydpi/ic_launcher.xml` 及相关图标资源。

## 构建步骤

先在本仓库根目录生成本地 Maven 仓库：

```powershell
.\gradlew.bat packageLibrary packageCouiLibrary --no-daemon --console=plain
```

然后在本模板目录构建并运行单元测试：

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --no-daemon --console=plain
```

输出 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。如机器未配置 `ANDROID_HOME`，可设置环境变量或添加本地 `local.properties`（已被 `.gitignore` 忽略）。
