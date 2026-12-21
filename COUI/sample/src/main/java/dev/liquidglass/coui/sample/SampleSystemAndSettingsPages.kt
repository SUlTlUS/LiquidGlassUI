package dev.liquidglass.coui.sample

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import dev.liquidglass.coloros17.ColorOs17ComponentCatalog
import dev.liquidglass.coloros17.ColorOs17RomPolicy
import dev.liquidglass.coloros17.ColorOs17SettingsComponents
import dev.liquidglass.coui.CouiCardPosition
import dev.liquidglass.coui.CouiComponentCategory
import dev.liquidglass.coui.CouiNativeComponentRegistry
import dev.liquidglass.coui.CouiNativeTheme
import dev.liquidglass.coui.CouiSessionState

@Composable
fun NotesPage(modifier: Modifier = Modifier) {
    val navigator = LocalSampleNavigator.current
    val session = CouiNativeTheme.session
    val versionLabel = session?.settingsVersion.orEmpty()

    SampleCouiPage(
        title = "使用说明",
        subtitle = "ColorOS 17 原生直调，与液态玻璃模块独立",
        modifier = modifier,
    ) {
        item(key = "notes_overview") {
            SamplePreferenceSection(
                title = "系统组件直调",
                footer = "直接加载 ${ColorOs17SettingsComponents.SETTINGS_PACKAGE} $versionLabel 的原生 COUI 控件与 Theme.COUI 主题，不在 Compose 中仿制假控件。",
            ) {
                SampleInfoRow(
                    title = "声明式封装",
                    summary = "dev.liquidglass.coui · 9 大分类",
                    assignment = "${CouiNativeComponentRegistry.entries.size} 项",
                    cardPosition = CouiCardPosition.Head,
                )
                SampleInfoRow(
                    title = "交互式示例页",
                    summary = "覆盖全部已映射 ColorOS 17 原生控件",
                    assignment = "${SampleDemoCatalog.all.size} 页",
                    cardPosition = CouiCardPosition.Middle,
                )
                SampleInfoRow(
                    title = "冻结基线检验",
                    summary = "ColorOs17ComponentCatalog 单项原始检验",
                    assignment = "${ColorOs17ComponentCatalog.entries.size} 项",
                    cardPosition = CouiCardPosition.Middle,
                )
                SampleInfoRow(
                    title = "最低系统版本",
                    summary = "跨包上下文与平台签名校验",
                    assignment = "Android 13 (API 33)",
                    cardPosition = CouiCardPosition.Tail,
                )
            }
        }

        item(key = "notes_layers") {
            SamplePreferenceSection(title = "封装层") {
                SampleInfoRow(
                    title = "CouiNativeTheme",
                    summary = "负责平台签名校验、跨包上下文生命周期与系统密度保护。",
                    cardPosition = CouiCardPosition.Head,
                )
                SampleInfoRow(
                    title = "CouiNativeViewHost",
                    summary = "通过 AndroidView 挂载原生 COUI 控件并同步受控状态与异常槽位。",
                    cardPosition = CouiCardPosition.Middle,
                )
                SampleInfoRow(
                    title = "CouiPreferences / Dialogs / Bars",
                    summary = "对齐 suqi8/coui 命名，直接调用 com.coui.appcompat.* 原类。",
                    cardPosition = CouiCardPosition.Tail,
                )
            }
        }

        item(key = "notes_refs") {
            SamplePreferenceSection(title = "参考与诊断") {
                SampleNavRow(
                    title = "组件映射表 (${CouiNativeComponentRegistry.entries.size})",
                    summary = "按 9 大分类对照 suqi8/coui 与 com.coui.appcompat 原类，点击直达交互示例",
                    assignment = "${CouiNativeComponentRegistry.entries.size} 项",
                    cardPosition = CouiCardPosition.forIndex(0, 5),
                    onClick = { navigator.push(SampleRoute.MappingSubPage("registry")) },
                )
                SampleNavRow(
                    title = "系统会话与材质诊断",
                    summary = "ROM 策略、Settings 跨包签名校验、系统密度与底栏材质状态",
                    assignment = if (versionLabel.isNotEmpty()) "已连接 $versionLabel" else "未连接",
                    cardPosition = CouiCardPosition.forIndex(1, 5),
                    onClick = { navigator.push(SampleRoute.MappingSubPage("session")) },
                )
                SampleNavRow(
                    title = "对照跳过清单",
                    summary = "Settings 17.0.0 中不存在、依据约定不仿制的 suqi8/coui 控件",
                    assignment = "说明",
                    cardPosition = CouiCardPosition.forIndex(2, 5),
                    onClick = { navigator.push(SampleRoute.MappingSubPage("omitted")) },
                )
                SampleNavRow(
                    title = "原组件单项检验 (${ColorOs17ComponentCatalog.entries.size})",
                    summary = "打开底层 ColorOs17ExamplePage 对 29 个冻结基线条目逐项检验",
                    assignment = "${ColorOs17ComponentCatalog.entries.size} 项",
                    cardPosition = CouiCardPosition.forIndex(3, 5),
                    onClick = { navigator.push(SampleRoute.SingleItemCatalog) },
                )
                SampleNavRow(
                    title = "关于本应用",
                    summary = "Maven 坐标、分类统计与直调约束",
                    cardPosition = CouiCardPosition.forIndex(4, 5),
                    onClick = { navigator.push(SampleRoute.About) },
                )
            }
        }
    }
}

@Composable
fun RegistryMappingPage(modifier: Modifier = Modifier) {
    val navigator = LocalSampleNavigator.current
    val grouped = remember {
        CouiComponentCategory.entries.map { it to CouiNativeComponentRegistry.byCategory(it) }
    }

    SampleCouiPage(
        title = "组件映射表",
        subtitle = "共 ${CouiNativeComponentRegistry.entries.size} 个原生声明式封装",
        onBack = { navigator.pop() },
        modifier = modifier,
    ) {
        grouped.forEach { (category, entries) ->
            item(key = "registry_${category.name}") {
                SamplePreferenceSection(title = "${category.title} (${entries.size})") {
                    entries.forEachIndexed { index, info ->
                        val linkedDemo = remember(info.key) { SampleDemoCatalog.findByRegistryKey(info.key) }
                        val sourceNote = if (info.extractedSource) "" else "（仅运行期探测）"
                        SampleNavRow(
                            title = info.composableName,
                            summary = "suqi8/coui：${info.suqi8Counterpart}\n${info.nativeClassName}$sourceNote",
                            assignment = if (linkedDemo != null) "示例" else null,
                            cardPosition = CouiCardPosition.forIndex(index, entries.size),
                            onClick = {
                                if (linkedDemo != null) {
                                    navigator.push(SampleRoute.Demo(linkedDemo.id))
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SessionDiagnosticsPage(modifier: Modifier = Modifier) {
    val navigator = LocalSampleNavigator.current
    val settings = LocalSampleSettings.current
    val density = LocalDensity.current
    val sessionState = CouiNativeTheme.sessionState

    val oplusRom = remember { readSystemProperty("ro.build.version.oplusrom") }
    val oppoRom = remember { readSystemProperty("ro.build.version.opporom") }
    val romMatched = remember(oplusRom, oppoRom) { ColorOs17RomPolicy.isColorOs17(oplusRom, oppoRom) }

    val sessionSummary = when (sessionState) {
        is CouiSessionState.Loading -> "Loading"
        is CouiSessionState.Ready -> "Ready (Settings ${sessionState.session.settingsVersion})"
        is CouiSessionState.Unavailable -> "Unavailable (${sessionState.message})"
    }

    SampleCouiPage(
        title = "系统会话与材质诊断",
        subtitle = ColorOs17SettingsComponents.SETTINGS_PACKAGE,
        onBack = { navigator.pop() },
        modifier = modifier,
    ) {
        item(key = "diag_rom") {
            SamplePreferenceSection(title = "系统与 ROM 策略") {
                SampleInfoRow(
                    title = "Android SDK",
                    assignment = "${Build.VERSION.SDK_INT} (minSdk = 33)",
                    cardPosition = CouiCardPosition.forIndex(0, 4),
                )
                SampleInfoRow(
                    title = "ro.build.version.oplusrom",
                    assignment = oplusRom.ifBlank { "<未设置>" },
                    cardPosition = CouiCardPosition.forIndex(1, 4),
                )
                SampleInfoRow(
                    title = "ro.build.version.opporom",
                    assignment = oppoRom.ifBlank { "<未设置>" },
                    cardPosition = CouiCardPosition.forIndex(2, 4),
                )
                SampleInfoRow(
                    title = "ColorOs17RomPolicy",
                    assignment = if (romMatched) "匹配 ColorOS 17" else "非 ColorOS 17",
                    cardPosition = CouiCardPosition.forIndex(3, 4),
                )
            }
        }

        item(key = "diag_session") {
            SamplePreferenceSection(
                title = "跨包会话与材质开关",
                footer = "仅通过 createPackageContext(\"com.android.settings\") + 平台签名校验 + Theme.COUI / Theme.COUI.Dark 实例化系统组件；在非 ColorOS 17 设备上保留显式不可用提示，绝不仿制假控件。",
            ) {
                SampleInfoRow(
                    title = "会话状态",
                    summary = sessionSummary,
                    cardPosition = CouiCardPosition.forIndex(0, 4),
                )
                SampleInfoRow(
                    title = "系统设置包名",
                    assignment = ColorOs17SettingsComponents.SETTINGS_PACKAGE,
                    cardPosition = CouiCardPosition.forIndex(1, 4),
                )
                SampleInfoRow(
                    title = "底栏系统材质模糊",
                    summary = if (settings.useFrameworkMaterial) "TYPE_FRAMEWORK_BOTTOM_BAR 已启用" else "已关闭",
                    cardPosition = CouiCardPosition.forIndex(2, 4),
                )
                SampleInfoRow(
                    title = "强制系统显示密度",
                    summary = "density=${density.density}, fontScale=${density.fontScale}",
                    assignment = if (settings.enforceSystemDensity) "开启" else "关闭",
                    cardPosition = CouiCardPosition.forIndex(3, 4),
                )
            }
        }
    }
}

@Composable
fun OmittedComponentsPage(modifier: Modifier = Modifier) {
    val navigator = LocalSampleNavigator.current
    val omittedGroups = remember {
        listOf(
            "相机专用控件" to "CameraShutterButton、CameraZoomBar、CameraZoomDial、CameraModeBar、CameraLensBar、ExposureBar、CameraGridOverlay、CameraLevelIndicator 等（com.android.settings 17.0.0 不包含相机拍照控件）",
            "锁屏与数字键盘" to "LockPatternView、SimpleLock、LockScreenPasswordInput、NumericKeyboard（未在 Settings 17.0.0 提取基线中出现）",
            "其他独立重写控件" to "ColorPicker、CalendarPicker、ScrollBar、SwipeActionItem、PullToRefresh、NavigationRail、SideNavigationBar、ListDetailLayout、Lab 着色器实验页",
        )
    }

    SampleCouiPage(
        title = "对照跳过清单",
        subtitle = "仅保留 Settings 17.0.0 真实存在的原生控件",
        onBack = { navigator.pop() },
        modifier = modifier,
    ) {
        item(key = "omitted_list") {
            SamplePreferenceSection(title = "未包含的 suqi8/coui 组件") {
                omittedGroups.forEachIndexed { index, (title, desc) ->
                    SampleInfoRow(
                        title = title,
                        summary = desc,
                        cardPosition = CouiCardPosition.forIndex(index, omittedGroups.size),
                    )
                }
            }
        }
    }
}

@Composable
fun SingleItemCatalogPage(modifier: Modifier = Modifier) {
    val navigator = LocalSampleNavigator.current
    val grouped = remember { ColorOs17ComponentCatalog.entries.groupBy { it.category } }

    SampleCouiPage(
        title = "原组件单项检验",
        subtitle = "ColorOs17ComponentCatalog · 共 ${ColorOs17ComponentCatalog.entries.size} 项",
        onBack = { navigator.pop() },
        modifier = modifier,
    ) {
        grouped.forEach { (category, specs) ->
            item(key = "single_cat_$category") {
                SamplePreferenceSection(title = "$category (${specs.size})") {
                    specs.forEachIndexed { index, spec ->
                        SampleNavRow(
                            title = spec.title,
                            summary = spec.className,
                            assignment = spec.kind.name,
                            cardPosition = CouiCardPosition.forIndex(index, specs.size),
                            onClick = { navigator.push(SampleRoute.SingleItemDetail(spec.key)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsPage(modifier: Modifier = Modifier) {
    val navigator = LocalSampleNavigator.current
    val settings = LocalSampleSettings.current
    val session = CouiNativeTheme.session
    val statusAssignment = if (session != null) "已连接 ${session.settingsVersion}" else "未连接"

    SampleCouiPage(
        title = "设置",
        subtitle = "原生 COUI 运行选项",
        modifier = modifier,
    ) {
        item(key = "settings_material") {
            SamplePreferenceSection(
                title = "底栏材质",
                footer = "控制底栏 COUIBottomFloatingNavigationBar 的 TYPE_FRAMEWORK_BOTTOM_BAR 模糊材质，选择保存在本机。",
            ) {
                SampleSwitchRow(
                    title = "底栏系统材质模糊",
                    checked = settings.useFrameworkMaterial,
                    onCheckedChange = { settings.useFrameworkMaterial = it },
                    cardPosition = CouiCardPosition.Full,
                )
            }
        }

        item(key = "settings_density") {
            SamplePreferenceSection(
                title = "显示密度",
                footer = "开启后使用系统 displayMetrics.density 与 fontScale 渲染，避免宿主缩放干扰 COUI 原生控件测量。",
            ) {
                SampleSwitchRow(
                    title = "强制系统显示密度",
                    checked = settings.enforceSystemDensity,
                    onCheckedChange = { settings.enforceSystemDensity = it },
                    cardPosition = CouiCardPosition.Full,
                )
            }
        }

        item(key = "settings_theme") {
            SamplePreferenceSection(
                title = "配色",
                footer = "选择会保存在本机。“跟随系统”自动适应系统深浅色，并同步切换 Theme.COUI / Theme.COUI.Dark。",
            ) {
                SampleColorMode.entries.forEachIndexed { index, mode ->
                    SampleMarkRow(
                        title = mode.label,
                        selected = settings.colorMode == mode,
                        onSelect = { settings.colorMode = mode },
                        cardPosition = CouiCardPosition.forIndex(index, SampleColorMode.entries.size),
                    )
                }
            }
        }

        item(key = "settings_other") {
            SamplePreferenceSection(title = "检验与关于") {
                SampleNavRow(
                    title = "原组件单项检验 (${ColorOs17ComponentCatalog.entries.size})",
                    summary = "通过底层 ColorOs17ExamplePage 逐项验证",
                    assignment = "${ColorOs17ComponentCatalog.entries.size} 项",
                    cardPosition = CouiCardPosition.Head,
                    onClick = { navigator.push(SampleRoute.SingleItemCatalog) },
                )
                SampleNavRow(
                    title = "系统会话与材质诊断",
                    summary = "查看 ROM 策略、Settings 版本与会话状态",
                    assignment = statusAssignment,
                    cardPosition = CouiCardPosition.Middle,
                    onClick = { navigator.push(SampleRoute.MappingSubPage("session")) },
                )
                SampleNavRow(
                    title = "关于本应用",
                    summary = "v2.1.7 · 分类计数与直调约束",
                    cardPosition = CouiCardPosition.Tail,
                    onClick = { navigator.push(SampleRoute.About) },
                )
            }
        }
    }
}

@Composable
fun AboutPage(modifier: Modifier = Modifier) {
    val navigator = LocalSampleNavigator.current
    val session = CouiNativeTheme.session
    val categories = CouiComponentCategory.entries

    SampleCouiPage(
        title = "关于",
        subtitle = "COUI Native Demo · v2.1.7",
        onBack = { navigator.pop() },
        modifier = modifier,
    ) {
        item(key = "about_details") {
            SamplePreferenceSection(
                title = "库与系统来源",
                footer = "本演示应用与 :coui 模块独立于 android/ 液态玻璃模块，所有 COUI 控件均通过系统包上下文真实创建，不在 Compose 中仿制假控件。",
            ) {
                SampleInfoRow(
                    title = "Maven 坐标",
                    assignment = "dev.liquidglass:coui-native:2.1.7",
                    cardPosition = CouiCardPosition.forIndex(0, 5),
                )
                SampleInfoRow(
                    title = "系统设置版本",
                    assignment = session?.settingsVersion ?: "未连接",
                    cardPosition = CouiCardPosition.forIndex(1, 5),
                )
                SampleInfoRow(
                    title = "演示页面与映射",
                    assignment = "${SampleDemoCatalog.all.size} 页 / ${CouiNativeComponentRegistry.entries.size} 项",
                    cardPosition = CouiCardPosition.forIndex(2, 5),
                )
                SampleInfoRow(
                    title = "原组件冻结基线",
                    assignment = "${ColorOs17ComponentCatalog.entries.size} 项",
                    cardPosition = CouiCardPosition.forIndex(3, 5),
                )
                SampleInfoRow(
                    title = "最低系统版本",
                    assignment = "Android 13 (API 33)",
                    cardPosition = CouiCardPosition.forIndex(4, 5),
                )
            }
        }

        item(key = "about_categories") {
            SamplePreferenceSection(title = "分类统计 (${categories.size} 分类)") {
                categories.forEachIndexed { index, category ->
                    val count = remember(category) { CouiNativeComponentRegistry.byCategory(category).size }
                    SampleInfoRow(
                        title = category.title,
                        assignment = "$count 项",
                        cardPosition = CouiCardPosition.forIndex(index, categories.size),
                    )
                }
            }
        }
    }
}

private fun readSystemProperty(key: String): String = runCatching {
    Class.forName("android.os.SystemProperties")
        .getMethod("get", String::class.java)
        .invoke(null, key) as? String
}.getOrNull().orEmpty()
