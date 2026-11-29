package dev.liquidglass.sample

import dev.liquidglass.*

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.liquidglass.GlassTabBarLayout
import dev.liquidglass.GlassTabBarPreset
import com.zeaze.tianyinwallpaper.backdrop.backdrops.rememberCanvasBackdrop
import dev.liquidglass.ios27.*
import java.io.Serializable
import kotlin.math.roundToInt

/** Page-local settings; defaults preserve the existing advanced tab bar example. */
@Immutable
internal data class TabBarDemoOptions(
    val compact: Boolean = false,
    val scrollMinimize: Boolean = true,
    val expandOnSelect: Boolean = true,
    val frosted: Boolean = false,
    val automaticTone: Boolean = true,
    val media: Boolean = true,
    val showVolumeSlider: Boolean = true,
    val showSearchButton: Boolean = true,
    val searchEnabled: Boolean = true,
    val avoidNavigationBar: Boolean = true,
    val showIcons: Boolean = true,
    val showLabels: Boolean = true,
    val originalFont: Boolean = true,
    val customLayout: Boolean = false,
    val presetChoice: Int = 0,
    val standardChoice: Int = 0,
    val themeChoice: Int = 0,
    val accentChoice: Int = 0,
    val tabCount: Int = 4,
    val height: Float = 57f,
    val horizontalMargin: Float = 12f,
    val bottomMargin: Float = 8f,
    val searchSpacing: Float = 7f,
    val labels: List<String> = listOf("首页", "发现", "资料库", "设置"),
) : Serializable {
    fun layout(preset: GlassTabBarPreset) = GlassTabBarLayout(
        compact = compact, showSearchButton = showSearchButton, avoidNavigationBar = avoidNavigationBar,
        height = (if (customLayout) height else if (preset == GlassTabBarPreset.MeloX) 57f else 62f).dp,
        horizontalMargin = (if (customLayout) horizontalMargin else if (avoidNavigationBar) 12f else 0f).dp,
        bottomMargin = (if (customLayout) bottomMargin else if (avoidNavigationBar) 8f else 0f).dp,
        searchSpacing = (if (customLayout) searchSpacing else if (preset == GlassTabBarPreset.MeloX) 7f else 16f).dp,
    )
}

private data class TabBarSwitch(val label: String, val checked: Boolean, val change: (Boolean) -> Unit)

private data class OptionSwitchSpec(
    val key: String,
    val label: String,
    val checked: (TabBarDemoOptions) -> Boolean,
    val update: (TabBarDemoOptions, Boolean) -> TabBarDemoOptions,
)

private val PrimaryFeatureSwitches = listOf(
    OptionSwitchSpec("compact", "紧凑模式", { it.compact }, { o, v -> o.copy(compact = v) }),
)

private val PrimaryFeatureSwitchesAfterMinimize = listOf(
    OptionSwitchSpec("frosted", "毛玻璃模式", { it.frosted }, { o, v -> o.copy(frosted = v) }),
    OptionSwitchSpec("media", "显示播放器", { it.media }, { o, v -> o.copy(media = v) }),
    OptionSwitchSpec("playerVolume", "显示播放器音量滑块", { it.showVolumeSlider }, { o, v -> o.copy(showVolumeSlider = v) }),
)

private val ExtraFeatureSwitches = listOf(
    OptionSwitchSpec("scrollMinimize", "滚动时自动收缩", { it.scrollMinimize }, { o, v -> o.copy(scrollMinimize = v) }),
    OptionSwitchSpec("expandOnSelect", "选择后自动展开", { it.expandOnSelect }, { o, v -> o.copy(expandOnSelect = v) }),
    OptionSwitchSpec("automaticTone", "自动明暗采样", { it.automaticTone }, { o, v -> o.copy(automaticTone = v) }),
    OptionSwitchSpec("showSearchButton", "显示搜索按钮", { it.showSearchButton }, { o, v -> o.copy(showSearchButton = v) }),
    OptionSwitchSpec("searchEnabled", "允许点击搜索", { it.searchEnabled }, { o, v -> o.copy(searchEnabled = v) }),
    OptionSwitchSpec("avoidNavigationBar", "避让系统导航区", { it.avoidNavigationBar }, { o, v -> o.copy(avoidNavigationBar = v) }),
    OptionSwitchSpec("showIcons", "显示图标", { it.showIcons }, { o, v -> o.copy(showIcons = v) }),
    OptionSwitchSpec("showLabels", "显示标签文字", { it.showLabels }, { o, v -> o.copy(showLabels = v) }),
    OptionSwitchSpec("originalFont", "MeloX 字体", { it.originalFont }, { o, v -> o.copy(originalFont = v) }),
)

internal fun LazyListScope.TabBarParameterPanel(
    options: TabBarDemoOptions,
    onChange: (TabBarDemoOptions) -> Unit,
    minimized: () -> Boolean,
    onMinimizedChange: (Boolean) -> Unit,
    searchSelected: Boolean,
    onSearchSelectedChange: (Boolean) -> Unit,
    showMoreFeatures: Boolean,
    onToggleMoreFeatures: () -> Unit,
    onReset: () -> Unit,
) {
    val extraCount = ExtraFeatureSwitches.size + (if (options.showSearchButton) 1 else 0)
    val featureCount = PrimaryFeatureSwitches.size + 1 + PrimaryFeatureSwitchesAfterMinimize.size +
        1 + (if (showMoreFeatures) extraCount else 0)

    item(key = "section-features-header", contentType = "section-header") {
        SectionHeader("功能")
    }
    PrimaryFeatureSwitches.forEachIndexed { index, spec ->
        item(key = "switch-${spec.key}", contentType = "switch-row") {
            OptionSwitchRow(spec, options, onChange, index, featureCount)
        }
    }
    item(key = "switch-minimized", contentType = "switch-row") {
        val colors = LocalIos27PageColors.current
        val controlBackdrop = rememberCanvasBackdrop { drawRect(colors.group) }
        val item = TabBarSwitch("收缩标签栏", minimized(), onMinimizedChange)
        GroupedLazyRow(PrimaryFeatureSwitches.size, featureCount) {
            Ios27ListRow(item.label, trailing = {
                GlassSwitch(item.checked, item.change, backdrop = controlBackdrop,
                    modifier = Modifier.graphicsLayer().semantics { contentDescription = item.label })
            })
        }
    }
    PrimaryFeatureSwitchesAfterMinimize.forEachIndexed { offset, spec ->
        val index = PrimaryFeatureSwitches.size + 1 + offset
        item(key = "switch-${spec.key}", contentType = "switch-row") {
            OptionSwitchRow(spec, options, onChange, index, featureCount)
        }
    }
    val moreToggleIndex = PrimaryFeatureSwitches.size + 1 + PrimaryFeatureSwitchesAfterMinimize.size
    item(key = "feature-more-toggle", contentType = "action-row") {
        GroupedLazyRow(moreToggleIndex, featureCount) {
            Ios27ListRow(
                title = "更多功能",
                detail = if (showMoreFeatures) "收起" else "${extraCount} 项",
                onClick = onToggleMoreFeatures,
                disclosure = false,
            )
        }
    }
    if (showMoreFeatures) {
        ExtraFeatureSwitches.forEachIndexed { offset, spec ->
            val index = moreToggleIndex + 1 + offset
            item(key = "switch-${spec.key}", contentType = "switch-row") {
                OptionSwitchRow(spec, options, onChange, index, featureCount)
            }
        }
        if (options.showSearchButton) {
            item(key = "switch-search-selected", contentType = "switch-row") {
                val colors = LocalIos27PageColors.current
                val controlBackdrop = rememberCanvasBackdrop { drawRect(colors.group) }
                val item = TabBarSwitch("选中搜索", searchSelected, onSearchSelectedChange)
                GroupedLazyRow(featureCount - 1, featureCount) {
                    Ios27ListRow(item.label, trailing = {
                        GlassSwitch(item.checked, item.change, backdrop = controlBackdrop,
                            modifier = Modifier.graphicsLayer().semantics { contentDescription = item.label })
                    })
                }
            }
        }
    }
    item(key = "section-features-footer", contentType = "section-footer") {
        SectionFooter("修改只影响本页预览。开关使用液态玻璃组件。")
    }

    item(key = "section-style", contentType = "style-section") {
        Ios27ListSection(
            title = "样式",
            footer = "点击选项切换。玻璃标准与材质预设默认跟随设置。",
            modifier = Modifier.padding(bottom = 12.dp),
        ) {
            Ios27ListRows(listOf(0, 1, 2, 3)) { index ->
                when (index) {
                    0 -> Ios27ListRow("玻璃标准", detail = listOf("跟随设置", "iOS 26", "iOS 27")[options.standardChoice],
                        onClick = { onChange(options.copy(standardChoice = (options.standardChoice + 1) % 3)) })
                    1 -> Ios27ListRow("材质预设", detail = listOf("跟随设置", "MeloX", "通用")[options.presetChoice],
                        onClick = { onChange(options.copy(presetChoice = (options.presetChoice + 1) % 3)) })
                    2 -> Ios27ListRow("标签栏主题", detail = listOf("跟随页面", "浅色", "深色")[options.themeChoice],
                        onClick = { onChange(options.copy(themeChoice = (options.themeChoice + 1) % 3)) })
                    else -> Ios27ListRow("选中颜色", detail = listOf("默认", "红色", "绿色", "橙色")[options.accentChoice],
                        onClick = { onChange(options.copy(accentChoice = (options.accentChoice + 1) % 4)) })
                }
            }
        }
    }

    val layoutCount = if (options.customLayout) 5 else 1
    item(key = "section-layout-header", contentType = "section-header") {
        SectionHeader("布局")
    }
    item(key = "layout-custom-switch", contentType = "switch-row") {
        val colors = LocalIos27PageColors.current
        val controlBackdrop = rememberCanvasBackdrop { drawRect(colors.group) }
        GroupedLazyRow(0, layoutCount) {
            Ios27ListRow("自定义尺寸", trailing = {
                GlassSwitch(options.customLayout, { onChange(options.copy(customLayout = it)) },
                    backdrop = controlBackdrop,
                    modifier = Modifier.graphicsLayer().semantics { contentDescription = "自定义尺寸" })
            })
        }
    }
    if (options.customLayout) {
        item(key = "layout-height", contentType = "slider-row") {
            GroupedLazyRow(1, layoutCount) {
                TabBarDimension("展开高度", options.height, 48f..80f) { onChange(options.copy(height = it)) }
            }
        }
        item(key = "layout-horizontal-margin", contentType = "slider-row") {
            GroupedLazyRow(2, layoutCount) {
                TabBarDimension("水平外边距", options.horizontalMargin, 0f..32f) { onChange(options.copy(horizontalMargin = it)) }
            }
        }
        item(key = "layout-bottom-margin", contentType = "slider-row") {
            GroupedLazyRow(3, layoutCount) {
                TabBarDimension("底部外边距", options.bottomMargin, 0f..32f) { onChange(options.copy(bottomMargin = it)) }
            }
        }
        item(key = "layout-search-spacing", contentType = "slider-row") {
            GroupedLazyRow(4, layoutCount) {
                TabBarDimension("搜索按钮间距", options.searchSpacing, 0f..32f) { onChange(options.copy(searchSpacing = it)) }
            }
        }
    }
    item(key = "section-layout-footer", contentType = "section-footer") {
        SectionFooter("关闭自定义尺寸后恢复当前材质预设的布局。")
    }

    val labelRowCount = 1 + options.tabCount
    item(key = "section-labels-header", contentType = "section-header") {
        SectionHeader("标签内容")
    }
    item(key = "labels-stepper", contentType = "stepper-row") {
        GroupedLazyRow(0, labelRowCount) {
            Ios27StepperRow("标签数量", options.tabCount, { onChange(options.copy(tabCount = it)) }, 2..4)
        }
    }
    options.labels.take(options.tabCount).forEachIndexed { index, label ->
        item(key = "labels-field-$index", contentType = "textfield-row") {
            GroupedLazyRow(1 + index, labelRowCount) {
                Ios27TextFieldRow("标签 ${index + 1}", label, { text ->
                    onChange(options.copy(labels = options.labels.mapIndexed { i, old -> if (i == index) text else old }))
                })
            }
        }
    }
    item(key = "section-labels-spacer", contentType = "section-spacer") {
        Spacer(Modifier.height(12.dp))
    }

    item(key = "section-reset", contentType = "reset-button") {
        val colors = LocalIos27PageColors.current
        val controlBackdrop = rememberCanvasBackdrop { drawRect(colors.group) }
        Column(Modifier.padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassButton(onReset, controlBackdrop, Modifier.fillMaxWidth().graphicsLayer()) { Text("恢复默认参数", color = colors.label) }
            Text("向下滚动查看标签栏在不同背景上的效果。", color = colors.secondaryLabel)
        }
    }
}

@Composable
private fun OptionSwitchRow(
    spec: OptionSwitchSpec,
    options: TabBarDemoOptions,
    onChange: (TabBarDemoOptions) -> Unit,
    index: Int,
    count: Int,
) {
    val colors = LocalIos27PageColors.current
    val controlBackdrop = rememberCanvasBackdrop { drawRect(colors.group) }
    val latestOptions by rememberUpdatedState(options)
    val latestOnChange by rememberUpdatedState(onChange)
    val item = TabBarSwitch(spec.label, spec.checked(options)) { checked ->
        latestOnChange(spec.update(latestOptions, checked))
    }
    GroupedLazyRow(index, count) {
        Ios27ListRow(item.label, trailing = {
            GlassSwitch(item.checked, item.change, backdrop = controlBackdrop,
                modifier = Modifier.graphicsLayer().semantics { contentDescription = item.label })
        })
    }
}

@Composable
private fun SectionHeader(title: String) {
    val colors = LocalIos27PageColors.current
    Box(
        Modifier.fillMaxWidth().heightIn(min = Ios27Tokens.SectionHeaderHeight.dp)
            .padding(horizontal = Ios27Tokens.RowPadding.dp, vertical = Ios27Tokens.SectionHeaderPadding.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            title,
            style = Ios27Tokens.Type.Footnote.copy(fontWeight = LocalIos27ListTypography.current.sectionWeight),
            color = colors.secondaryLabel,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun SectionFooter(footer: String) {
    val colors = LocalIos27PageColors.current
    Text(
        footer,
        color = colors.secondaryLabel,
        style = Ios27Tokens.Type.Footnote,
        modifier = Modifier.fillMaxWidth().heightIn(min = Ios27Tokens.SectionFooterHeight.dp)
            .padding(start = Ios27Tokens.RowPadding.dp, end = Ios27Tokens.RowPadding.dp, top = 8.dp, bottom = 18.dp),
    )
}

@Composable
private fun GroupedLazyRow(
    index: Int,
    count: Int,
    content: @Composable () -> Unit,
) {
    val colors = LocalIos27PageColors.current
    val radius = Ios27Tokens.GroupRadius.dp
    val shape = when {
        count <= 1 -> RoundedCornerShape(radius)
        index == 0 -> RoundedCornerShape(topStart = radius, topEnd = radius)
        index == count - 1 -> RoundedCornerShape(bottomStart = radius, bottomEnd = radius)
        else -> RectangleShape
    }
    Box(
        Modifier.fillMaxWidth()
            .clip(shape)
            .background(colors.group)
            .then(if (index == 0) Modifier else Modifier.ios27RowTopSeparator()),
    ) {
        content()
    }
}

@Composable
private fun TabBarDimension(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    val colors = LocalIos27PageColors.current
    val backdrop = rememberCanvasBackdrop { drawRect(colors.group) }
    Column {
        Text("$label · ${value.roundToInt()} dp", Modifier.padding(start = 16.dp, top = 10.dp),
            color = colors.label, style = Ios27Tokens.Type.Footnote)
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(min = Ios27Tokens.RowHeight.dp),
            contentAlignment = Alignment.Center) {
            GlassSlider((value - range.start) / (range.endInclusive - range.start),
                { onChange((range.start + it * (range.endInclusive - range.start)).roundToInt().toFloat()) },
                backdrop = backdrop, modifier = Modifier.graphicsLayer().semantics { contentDescription = label })
        }
    }
}
