# COUI Native — ColorOS 17 系统组件直调 Compose 库

`COUI/`（Gradle 模块 `:coui`）是完全独立于 `android/` 液态玻璃模块的 Android 库（`minSdk = 33`），面向 **ColorOS 17** 真机直接通过跨包上下文（`createPackageContext("com.android.settings")` + 平台签名校验 + `Theme.COUI` / `Theme.COUI.Dark`）调用系统内置的 `com.coui.appcompat.*` 原生组件，并提供与 [`suqi8/coui`](https://github.com/suqi8/coui) 对齐的声明式 Jetpack Compose 封装。

> 边界说明：本库**只调用真实系统设置包中的原生组件，不在 Compose 中仿制绘制 COUI 控件**；非 ColorOS 17 或系统接口不可用时进入 `CouiSessionState.Unavailable`，由 `CouiUnavailableNotice` 或宿主自定义 `unavailable` 占位槽位承接。

## 本地 Maven 发布与接入

在仓库根目录执行：

```powershell
.\gradlew.bat packageCouiLibrary --no-daemon --console=plain
```

产物将生成至 `dist/maven/dev/liquidglass/coui-native/2.1.7/`（包含 `.aar`、`-sources.jar`、`.pom`、`.module`），与 LiquidGlass 的 `packageLibrary` 完全独立。

消费者项目配置：

```kotlin
repositories {
    google()
    mavenCentral()
    maven { url = uri("path/to/dist/maven") }
}

dependencies {
    implementation("dev.liquidglass:coui-native:2.1.7")
}
```

## 快速使用

```kotlin
import dev.liquidglass.coui.*

@Composable
fun SettingsScreen() {
    var checked by remember { mutableStateOf(true) }
    var progress by remember { mutableIntStateOf(40) }
    var showDialog by remember { mutableStateOf(false) }

    CouiNativeTheme {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CouiPreferenceCategory("常规")
            CouiSwitchPreference(
                title = "系统开关",
                summary = "直接驱动 COUISwitchPreference",
                checked = checked,
                onCheckedChange = { checked = it },
            )
            CouiSlider(
                value = progress,
                onValueChange = { progress = it },
                onValueChangeFinished = { /* 提交最终值 */ },
            )
            CouiButton(text = "打开确认弹窗", onClick = { showDialog = true })
        }

        CouiAlertDialog(
            visible = showDialog,
            title = "ColorOS 17",
            message = "直接调用系统 COUIAlertDialogBuilder。",
            positiveText = "确认",
            negativeText = "取消",
            onDismissRequest = { showDialog = false },
        )
    }
}
```

也可以直接挂载内置画廊页浏览与验证全部分类组件，或构建独立演示应用 `:coui-sample`（`COUI/sample/`）。`:coui-sample` 在界面层级、26dp 圆角分组卡片、三标签底部悬浮导航、切换过渡曲线、`SharedPreferences` 设置持久化以及调试模式 `example_key` 直达路由等方面与项目原生示例 `android/sample/` 对齐，并承载面向 ColorOS 17 系统组件的三个根页面：`组件`（无顶栏大标题 + 搜索框 + 3 组 9 大分类 + 54 个交互式原生示例页 + 原组件单项检验 / 画廊 / 映射入口）、`说明`（使用说明、组件规模与封装层、映射/诊断/跳过清单索引）以及`设置`（底栏材质模糊开关、系统显示密度开关、三项勾选配色选择与关于页）：

```kotlin
CouiCatalogGallery(onBack = { /* 返回 */ })
```

```powershell
.\gradlew.bat :coui-sample:assembleDebug :coui-sample:assembleRelease --no-daemon --console=plain
# Debug APK: COUI/sample/build/outputs/apk/debug/coui-sample-debug.apk
# Release APK: COUI/sample/build/outputs/apk/release/coui-sample-release.apk
```

## 与 `suqi8/coui` 的组件对照表

| 分类 | `suqi8/coui` 组件 | 本库声明式入口 (`dev.liquidglass.coui`) | 对应系统原类 (`com.coui.appcompat.*`) |
| --- | --- | --- | --- |
| 按钮与文本 | `Button` / `TextButton` | `CouiButton` | `button.COUIButton` |
| 按钮与文本 | `LoadingButton` | `CouiLoadingButton` | `button.COUILoadingButton` |
| 按钮与文本 | `FloatingActionButton` | `CouiFloatingActionButton` | `floatingactionbutton.COUIFloatingButton` |
| 按钮与文本 | `Text` / `MarqueeText` | `CouiText` / `CouiMarqueeText` | `textview.COUITextView` / `tips.COUIMarqueeTextView` |
| 开关与选择 | `Switch` | `CouiSwitch` | `couiswitch.COUISwitch` |
| 开关与选择 | `Checkbox` | `CouiCheckbox` | `checkbox.COUICheckBox` |
| 开关与选择 | `Chip` / `ChipGroup` | `CouiChip` / `CouiChipGroup` | `chip.COUIChip` / `chip.COUIChipGroup` |
| 开关与选择 | `SegmentButton` | `CouiSegmentButton` | `segmentbutton.COUISegmentButtonLayout` |
| 滑块与步进器 | `Slider` / `IntentSlider` / `VerticalSlider` | `CouiSlider` / `CouiSectionSlider` / `CouiIntentSlider` / `CouiVerticalSlider` | `seekbar.COUISeekBar` / `COUISectionSeekBar` / `COUIIntentSeekBar` / `COUIVerticalSeekBar` |
| 滑块与步进器 | `Stepper` | `CouiStepper` | `stepper.COUIStepperView` |
| 输入与搜索 | `TextField` | `CouiTextField` | `edittext.COUIEditText` |
| 输入与搜索 | `InputView` | `CouiInputView` | `edittext.COUIInputView` / `COUICardSingleInputView` / `COUICardMultiInputView` |
| 输入与搜索 | `CodeTextField` | `CouiCodeInput` | `edittext.COUICodeInputView` |
| 输入与搜索 | `SearchBar` | `CouiSearchBar` | `searchview.COUISearchBar` |
| 导航与工具栏 | `TopAppBar` | `CouiToolbar` | `toolbar.COUIToolbar` |
| 导航与工具栏 | `FloatingNavigationBar` / `FloatingAccessoryNavigationBar` | `CouiFloatingNavigationBar` / `CouiFloatingAccessoryNavigationBar` | `bottomfloatingnavigationbar.COUIBottomFloatingNavigationBar` / `bottomfloatingaccessorynavigationbar.COUIBottomFloatingAccessoryNavigationBar` |
| 导航与工具栏 | `NavigationBar` | `CouiNavigationBar` | `bottomnavigation.COUINavigationView` |
| 导航与工具栏 | `FloatingToolbar` / `FloatingEditToolbar` | `CouiFloatingToolbar` / `CouiFloatingEditToolbar` | `bottomfloatingtoolbar.COUIBottomFloatingToolbar` / `bottomfloatingedittoolbar.COUIBottomFloatingEditToolbar` |
| 导航与工具栏 | `TabRow` | `CouiTabRow` | `tablayout.COUITabLayout` |
| 选择器 | `NumberPicker` | `CouiNumberPicker` | `picker.COUINumberPicker` |
| 选择器 | `DatePicker` / `LunarDatePicker` | `CouiDatePicker` / `CouiLunarDatePicker` | `picker.COUIDatePicker` / `picker.COUILunarDatePicker` |
| 选择器 | `TimePicker` | `CouiTimePicker` / `CouiTimeLimitPicker` | `picker.COUITimePicker` / `picker.COUITimeLimitPicker` |
| 进度与反馈 | `LinearProgressIndicator` / `CircularProgressIndicator` | `CouiHorizontalProgressBar` / `CouiCircularProgressBar` | `progressbar.COUIHorizontalProgressBar` / `progressbar.COUICircularProgressBar` |
| 进度与反馈 | `InfiniteProgressIndicator` / `CompProgressIndicator` / `InstallLoadProgress` | `CouiLoadingView` / `CouiCompProgressIndicator` / `CouiInstallLoadProgress` | `progressbar.COUILoadingView` / `COUICompProgressIndicator` / `COUIInstallLoadProgress` |
| 进度与反馈 | `Badge` / `Card` | `CouiHintRedDot` / `CouiCardView` | `reddot.COUIHintRedDot` / `cardview.COUICardView` |
| 进度与反馈 | `Snackbar` / `NotificationSnackbar` / `Tooltip` | `CouiNativeFeedback.showSnackbar` / `showNotificationSnackbar` / `showTooltip` | `snackbar.COUISnackBar` / `COUINotificationSnackBar` / `tooltips.COUIToolTips` |
| 弹窗、面板与菜单 | `OverlayDialog` / `OverlaySecurityDialog` | `CouiAlertDialog` / `CouiSingleChoiceDialog` / `CouiMultiChoiceDialog` / `CouiSecurityDialog` | `dialog.COUIAlertDialogBuilder` / `COUISecurityAlertDialogBuilder` |
| 弹窗、面板与菜单 | `OverlayBottomSheet` | `CouiBottomSheet` / `CouiListBottomSheet` | `panel.COUIBottomSheetDialog` / `COUIListBottomSheetDialog` |
| 弹窗、面板与菜单 | `OverlayDropdownMenu` / `OverlayListPopup` | `CouiPopupMenu` / `CouiPopupListWindow` | `poplist.COUIPopupMenu` / `poplist.COUIPopupListWindow` |
| 设置列表项 | `PreferenceCategory` / `BasicComponent` / `ArrowPreference` | `CouiPreferenceCategory` / `CouiPreference` / `CouiJumpPreference` | `preference.COUIPreferenceCategory` / `COUIPreference` / `COUIJumpPreference` |
| 设置列表项 | `SwitchPreference` / `SwitchLoadingPreference` / `SwitchWithDividerPreference` | `CouiSwitchPreference` / `CouiSwitchLoadingPreference` / `CouiSwitchWithDividerPreference` | `preference.COUISwitchPreference` / `COUISwitchLoadingPreference` / `COUISwitchWithDividerPreference` |
| 设置列表项 | `CheckboxPreference` / `MarkPreference` | `CouiCheckboxPreference` / `CouiMarkPreference` | `preference.COUICheckBoxPreference` / `COUIMarkPreference` |
| 设置列表项 | `StepperPreference` / `ButtonPreference` / `InputPreference` | `CouiStepperPreference` / `CouiButtonPreference` / `CouiInputPreference` | `preference.COUIStepperPreference` / `COUIButtonPreference` / `COUIInputPreference` |
| 设置列表项 | `ListPreference` / `MultiSelectListPreference` | `CouiListPreference` / `CouiMultiSelectListPreference` | `preference.COUIListPreference` / `COUIMultiSelectListPreference` |

## 明确未包含的 `suqi8/coui` 组件

以下 `suqi8/coui` 组件在 ColorOS 17 系统设置 APK（`com.android.settings` 17.0.0）中不存在对应原生实现，本库不编造替代品：

- 相机专用控件：`CameraShutterButton`、`CameraZoomBar`、`CameraZoomDial`、`CameraModeBar`、`CameraLensBar`、`ExposureBar` 等
- 锁屏与数字键盘：`LockPatternView`、`SimpleLock`、`LockScreenPasswordInput`、`NumericKeyboard`
- 其他独立重写组件：`ColorPicker`、`CalendarPicker`、`ScrollBar`、`SwipeActionItem`、`PullToRefresh`、`NavigationRail`、`SideNavigationBar`、`ListDetailLayout`
