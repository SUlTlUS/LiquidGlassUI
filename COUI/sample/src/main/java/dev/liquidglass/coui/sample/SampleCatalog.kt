package dev.liquidglass.coui.sample

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.liquidglass.coloros17.ColorOs17ComponentCatalog
import dev.liquidglass.coui.CouiCardPosition
import dev.liquidglass.coui.CouiComponentCategory
import dev.liquidglass.coui.CouiNativeComponentRegistry
import dev.liquidglass.coui.CouiNativeTheme

enum class SampleDemoGroup(val title: String) {
    Basic("基础控件"),
    Overlay("弹窗与反馈"),
    Structure("导航与设置"),
}

enum class SampleDemoCategory(
    val id: String,
    val backingCategory: CouiComponentCategory,
    val title: String,
    val summary: String,
    val group: SampleDemoGroup,
) {
    ButtonsAndText(
        id = "buttons",
        backingCategory = CouiComponentCategory.ButtonsAndText,
        title = "按钮与文本",
        summary = "COUIButton、加载按钮、悬浮按钮与跑马灯文本",
        group = SampleDemoGroup.Basic,
    ),
    TogglesAndSelection(
        id = "selection",
        backingCategory = CouiComponentCategory.TogglesAndSelection,
        title = "开关与选择",
        summary = "COUISwitch、三态复选框、标签芯片与分段选择",
        group = SampleDemoGroup.Basic,
    ),
    SlidersAndStepper(
        id = "sliders",
        backingCategory = CouiComponentCategory.SlidersAndStepper,
        title = "滑块与步进器",
        summary = "连续、分段、意图、垂直滑块与步进器",
        group = SampleDemoGroup.Basic,
    ),
    InputsAndSearch(
        id = "input",
        backingCategory = CouiComponentCategory.InputsAndSearch,
        title = "输入与搜索",
        summary = "编辑框、卡片输入框、验证码框与搜索栏",
        group = SampleDemoGroup.Basic,
    ),
    Pickers(
        id = "pickers",
        backingCategory = CouiComponentCategory.Pickers,
        title = "日期时间选择器",
        summary = "滚轮数字、公历/农历日期与时间选择器",
        group = SampleDemoGroup.Basic,
    ),
    DialogsSheetsAndMenus(
        id = "dialogs",
        backingCategory = CouiComponentCategory.DialogsSheetsAndMenus,
        title = "弹窗、面板与菜单",
        summary = "Alert/单选/多选/安全弹窗、底部面板与弹出菜单",
        group = SampleDemoGroup.Overlay,
    ),
    ProgressAndFeedback(
        id = "feedback",
        backingCategory = CouiComponentCategory.ProgressAndFeedback,
        title = "进度与反馈",
        summary = "进度条、加载指示、安装进度、红点、卡片与 Snackbar",
        group = SampleDemoGroup.Overlay,
    ),
    NavigationAndBars(
        id = "navigation",
        backingCategory = CouiComponentCategory.NavigationAndBars,
        title = "导航与工具栏",
        summary = "Toolbar、悬浮导航栏、附件导航栏、编辑栏与 TabLayout",
        group = SampleDemoGroup.Structure,
    ),
    Preferences(
        id = "preference",
        backingCategory = CouiComponentCategory.Preferences,
        title = "设置列表项",
        summary = "设置分组、跳转项、开关/加载开关、单多选与输入设置项",
        group = SampleDemoGroup.Structure,
    ),
    ;

    companion object {
        fun byId(id: String): SampleDemoCategory? = entries.firstOrNull { it.id == id }
    }
}

@Stable
class SampleDemo(
    val id: String,
    val title: String,
    val apiName: String,
    val suqi8Counterpart: String,
    val category: SampleDemoCategory,
    val registryKeys: List<String>,
    val keywords: List<String> = emptyList(),
    val content: LazyListScope.() -> Unit,
)

@Immutable
data class SampleSearchMatch(
    val demo: SampleDemo,
    val nativeClasses: List<String>,
)

object SampleDemoCatalog {
    val all: List<SampleDemo> = BasicDemos + OverlayDemos + StructureDemos

    private val byIdMap: Map<String, SampleDemo> = all.associateBy { it.id }
    private val byCategoryMap: Map<SampleDemoCategory, List<SampleDemo>> = all.groupBy { it.category }

    init {
        check(byIdMap.size == all.size) {
            val duplicates = all.groupBy { it.id }.filterValues { it.size > 1 }.keys
            "Duplicate demo ids: $duplicates"
        }
    }

    fun byId(id: String): SampleDemo? = byIdMap[id]

    fun byCategory(category: SampleDemoCategory): List<SampleDemo> = byCategoryMap[category].orEmpty()

    fun findByRegistryKey(key: String): SampleDemo? = all.firstOrNull { key in it.registryKeys }

    fun search(query: String): List<SampleSearchMatch> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return all.mapNotNull { demo ->
            val nativeClasses = demo.registryKeys.mapNotNull { key ->
                CouiNativeComponentRegistry.find(key)?.nativeClassName
            }
            val hit = demo.title.contains(trimmed, ignoreCase = true) ||
                demo.apiName.contains(trimmed, ignoreCase = true) ||
                demo.id.replace('_', ' ').contains(trimmed, ignoreCase = true) ||
                demo.suqi8Counterpart.contains(trimmed, ignoreCase = true) ||
                demo.category.title.contains(trimmed, ignoreCase = true) ||
                demo.keywords.any { it.contains(trimmed, ignoreCase = true) } ||
                nativeClasses.any { it.contains(trimmed, ignoreCase = true) }
            if (hit) SampleSearchMatch(demo, nativeClasses) else null
        }
    }
}

@Composable
fun CatalogHomePage(modifier: Modifier = Modifier) {
    val navigator = LocalSampleNavigator.current
    val settingsVersion = CouiNativeTheme.session?.settingsVersion.orEmpty()
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val homeListState = rememberLazyListState()
    val results = remember(query) { SampleDemoCatalog.search(query) }

    BackHandler(enabled = searching || query.isNotEmpty()) {
        searching = false
        query = ""
    }

    SampleCouiSearchPage(
        title = "COUI 组件",
        subtitle = "ColorOS 17 设置 $settingsVersion · ${CouiNativeComponentRegistry.entries.size} 项封装 · ${SampleDemoCatalog.all.size} 示例",
        query = query,
        onQueryChange = { query = it },
        searching = searching,
        onSearchingChange = { active ->
            searching = active
            if (!active) query = ""
        },
        searchPlaceholder = "搜索组件、API 或 COUI 类名",
        compactSpacer = query.isNotBlank(),
        modifier = modifier,
        listState = homeListState,
    ) {

        if (query.isNotBlank()) {
            if (results.isEmpty()) {
                item(key = "search_empty") {
                    SamplePreferenceSection(title = "搜索结果 (0)") {
                        SampleInfoRow(
                            title = "未找到匹配结果",
                            summary = "没有符合“$query”的原生 COUI 组件",
                            cardPosition = CouiCardPosition.Full,
                        )
                    }
                }
            } else {
                item(key = "search_list") {
                    SamplePreferenceSection(title = "搜索结果 (${results.size})") {
                        results.forEachIndexed { index, match ->
                            SampleNavRow(
                                title = match.demo.title,
                                summary = "${match.demo.apiName} · ${match.demo.suqi8Counterpart}",
                                assignment = match.demo.category.title,
                                cardPosition = CouiCardPosition.forIndex(index, results.size),
                                onClick = { navigator.push(SampleRoute.Demo(match.demo.id)) },
                            )
                        }
                    }
                }
            }
        } else {
            SampleDemoGroup.entries.forEach { group ->
                val categories = SampleDemoCategory.entries.filter { it.group == group }
                item(key = "group_${group.name}") {
                    SamplePreferenceSection(title = group.title) {
                        categories.forEachIndexed { index, category ->
                            val count = SampleDemoCatalog.byCategory(category).size
                            SampleNavRow(
                                title = category.title,
                                summary = category.summary,
                                assignment = "$count 项",
                                cardPosition = CouiCardPosition.forIndex(index, categories.size),
                                onClick = { navigator.push(SampleRoute.Category(category.id)) },
                            )
                        }
                    }
                }
            }

            item(key = "group_more") {
                SamplePreferenceSection(title = "更多") {
                    SampleNavRow(
                        title = "原组件单项检验 (${ColorOs17ComponentCatalog.entries.size})",
                        summary = "通过 ColorOs17ExamplePage 按原始条目逐项核验",
                        assignment = "${ColorOs17ComponentCatalog.entries.size} 项",
                        cardPosition = CouiCardPosition.Head,
                        onClick = { navigator.push(SampleRoute.SingleItemCatalog) },
                    )
                    SampleNavRow(
                        title = "声明式分类画廊",
                        summary = "单页切换 9 大分类直调预览 (CouiCatalogGallery)",
                        assignment = "画廊",
                        cardPosition = CouiCardPosition.Middle,
                        onClick = { navigator.push(SampleRoute.Gallery) },
                    )
                    SampleNavRow(
                        title = "组件映射表 (${CouiNativeComponentRegistry.entries.size})",
                        summary = "对照 suqi8/coui 与 com.coui.appcompat 原类并直达示例",
                        assignment = "${CouiNativeComponentRegistry.entries.size} 项",
                        cardPosition = CouiCardPosition.Tail,
                        onClick = { navigator.push(SampleRoute.MappingSubPage("registry")) },
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryDetailPage(
    category: SampleDemoCategory,
    modifier: Modifier = Modifier,
) {
    val navigator = LocalSampleNavigator.current
    val demos = remember(category) { SampleDemoCatalog.byCategory(category) }

    SampleCouiPage(
        title = category.title,
        subtitle = category.summary,
        onBack = { navigator.pop() },
        modifier = modifier,
    ) {
        item(key = "category_demos") {
            SamplePreferenceSection {
                demos.forEachIndexed { index, demo ->
                    SampleNavRow(
                        title = demo.title,
                        summary = "${demo.apiName} · 对照 ${demo.suqi8Counterpart}",
                        cardPosition = CouiCardPosition.forIndex(index, demos.size),
                        onClick = { navigator.push(SampleRoute.Demo(demo.id)) },
                    )
                }
            }
        }
    }
}

@Composable
fun DemoHostPage(
    demo: SampleDemo,
    modifier: Modifier = Modifier,
) {
    val navigator = LocalSampleNavigator.current
    SampleCouiPage(
        title = demo.title,
        subtitle = demo.apiName,
        onBack = { navigator.pop() },
        modifier = modifier,
    ) {
        demo.content(this)
        demoMetadata(demo.registryKeys)
    }
}
