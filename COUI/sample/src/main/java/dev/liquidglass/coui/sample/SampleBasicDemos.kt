package dev.liquidglass.coui.sample

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import dev.liquidglass.coui.CouiButton
import dev.liquidglass.coui.CouiCardPosition
import dev.liquidglass.coui.CouiCheckState
import dev.liquidglass.coui.CouiCheckbox
import dev.liquidglass.coui.CouiChip
import dev.liquidglass.coui.CouiChipGroup
import dev.liquidglass.coui.CouiChipItem
import dev.liquidglass.coui.CouiCodeInput
import dev.liquidglass.coui.CouiDatePicker
import dev.liquidglass.coui.CouiFloatingActionButton
import dev.liquidglass.coui.CouiInputView
import dev.liquidglass.coui.CouiIntentSlider
import dev.liquidglass.coui.CouiLoadingButton
import dev.liquidglass.coui.CouiLunarDatePicker
import dev.liquidglass.coui.CouiMarqueeText
import dev.liquidglass.coui.CouiNumberPicker
import dev.liquidglass.coui.CouiSearchBar
import dev.liquidglass.coui.CouiSectionSlider
import dev.liquidglass.coui.CouiSegmentButton
import dev.liquidglass.coui.CouiSlider
import dev.liquidglass.coui.CouiStepper
import dev.liquidglass.coui.CouiSwitch
import dev.liquidglass.coui.CouiText
import dev.liquidglass.coui.CouiTextField
import dev.liquidglass.coui.CouiTimeLimitPicker
import dev.liquidglass.coui.CouiTimePicker
import dev.liquidglass.coui.CouiVerticalSlider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val BasicDemos: List<SampleDemo> = listOf(
    // 1. Buttons & Text
    SampleDemo(
        id = "button",
        title = "按钮",
        apiName = "CouiButton",
        suqi8Counterpart = "Button / TextButton",
        category = SampleDemoCategory.ButtonsAndText,
        registryKeys = listOf("coui-button"),
        keywords = listOf("COUIButton", "button", "desc", "icon"),
    ) {
        demoPlayground {
            var enabled by rememberSaveable { mutableStateOf(true) }
            var withIcon by rememberSaveable { mutableStateOf(false) }
            var withDescription by rememberSaveable { mutableStateOf(false) }
            var clickCount by rememberSaveable { mutableIntStateOf(0) }
            val palette = LocalSamplePalette.current
            val addIcon = if (withIcon) {
                rememberTintedDrawable(R.drawable.ic_coui_add, palette.labelPrimary.toArgb())
            } else {
                null
            }

            DemoPlaygroundPreview(caption = "点击次数：$clickCount") {
                CouiButton(
                    text = "系统原生按钮",
                    onClick = { clickCount++ },
                    enabled = enabled,
                    icon = addIcon,
                    description = if (withDescription) "带辅助说明文本" else null,
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("启用状态", enabled, { enabled = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("左侧图标", withIcon, { withIcon = it }, cardPosition = CouiCardPosition.Middle)
                SampleSwitchRow("双行描述样式", withDescription, { withDescription = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
        demoVariant(key = "button_variants", title = "常见变体") {
            val palette = LocalSamplePalette.current
            val shareIcon = rememberTintedDrawable(R.drawable.ic_coui_share, palette.labelPrimary.toArgb())
            var variantClick by rememberSaveable { mutableStateOf("点击下方按钮验证回调") }
            CouiButton(
                text = "自定义圆角与实色背景",
                solidColor = Color(0xFF0A84FF).toArgb(),
                cornerRadiusPx = 42,
                onClick = { variantClick = "已点击：自定义圆角实色按钮" },
            )
            CouiButton(
                text = "带图标按钮",
                icon = shareIcon,
                onClick = { variantClick = "已点击：带图标按钮" },
            )
            CouiButton(
                text = "禁用按钮",
                enabled = false,
                onClick = {},
            )
            DemoValueCaption(variantClick)
        }
    },

    SampleDemo(
        id = "loading_button",
        title = "加载按钮",
        apiName = "CouiLoadingButton",
        suqi8Counterpart = "LoadingButton",
        category = SampleDemoCategory.ButtonsAndText,
        registryKeys = listOf("coui-loading-button"),
        keywords = listOf("COUILoadingButton", "loading"),
    ) {
        demoPlayground {
            var loading by rememberSaveable { mutableStateOf(false) }
            var showLoadingText by rememberSaveable { mutableStateOf(true) }
            var enabled by rememberSaveable { mutableStateOf(true) }

            DemoPlaygroundPreview(
                caption = "当前状态：${if (loading) "加载中" else "空闲"}",
            ) {
                CouiLoadingButton(
                    text = "立即提交",
                    loading = loading,
                    loadingText = "提交中…",
                    showLoadingText = showLoadingText,
                    enabled = enabled,
                    onClick = { loading = !loading },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("加载状态 (loading)", loading, { loading = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("显示加载提示文案", showLoadingText, { showLoadingText = it }, cardPosition = CouiCardPosition.Middle)
                SampleSwitchRow("启用状态", enabled, { enabled = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "fab",
        title = "悬浮按钮",
        apiName = "CouiFloatingActionButton",
        suqi8Counterpart = "FloatingActionButton",
        category = SampleDemoCategory.ButtonsAndText,
        registryKeys = listOf("coui-fab"),
        keywords = listOf("COUIFloatingButton", "fab"),
    ) {
        demoPlayground {
            var useEditIcon by rememberSaveable { mutableStateOf(false) }
            var clickCount by rememberSaveable { mutableIntStateOf(0) }
            val palette = LocalSamplePalette.current
            val iconRes = if (useEditIcon) R.drawable.ic_coui_edit else R.drawable.ic_coui_add
            val drawable = rememberTintedDrawable(iconRes, palette.labelPrimary.toArgb())

            DemoPlaygroundPreview(caption = "悬浮按钮点击次数：$clickCount") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (drawable != null) {
                        CouiFloatingActionButton(
                            contentDescription = if (useEditIcon) "编辑" else "新建",
                            icon = drawable,
                            onClick = { clickCount++ },
                        )
                    }
                }
            }
            DemoPlaygroundControls {
                SampleSwitchRow("切换为编辑图标", useEditIcon, { useEditIcon = it })
            }
        }
    },

    SampleDemo(
        id = "text",
        title = "原生文本",
        apiName = "CouiText",
        suqi8Counterpart = "Text",
        category = SampleDemoCategory.ButtonsAndText,
        registryKeys = listOf("coui-text"),
        keywords = listOf("COUITextView", "text"),
    ) {
        demoPlayground {
            val presets = remember {
                listOf(
                    "ColorOS 17 系统 COUITextView",
                    "字体渲染、行高与语言回退由系统设置资源驱动",
                    "ABCDEFGHIJKLMNOPQRSTUVWXYZ 0123456789",
                )
            }
            var presetIndex by rememberSaveable { mutableIntStateOf(0) }

            DemoPlaygroundPreview {
                CouiText(text = presets[presetIndex])
            }
            DemoPlaygroundControls {
                SampleListRow(
                    title = "文本示例",
                    entries = listOf("标题文本", "长句说明", "字母数字"),
                    selectedIndex = presetIndex,
                    onSelected = { presetIndex = it },
                )
            }
        }
    },

    SampleDemo(
        id = "marquee_text",
        title = "跑马灯文本",
        apiName = "CouiMarqueeText",
        suqi8Counterpart = "MarqueeText",
        category = SampleDemoCategory.ButtonsAndText,
        registryKeys = listOf("coui-marquee-text"),
        keywords = listOf("COUIMarqueeTextView", "marquee"),
    ) {
        demoPlayground {
            var marqueeEnabled by rememberSaveable { mutableStateOf(true) }

            DemoPlaygroundPreview(
                caption = "滚动状态：${if (marqueeEnabled) "开启" else "暂停"}",
            ) {
                CouiMarqueeText(
                    text = "ColorOS 17 COUIMarqueeTextView 原生横向自动滚动通知文本演示 · 不使用 Compose 仿制绘制",
                    marqueeEnabled = marqueeEnabled,
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("自动滚动 (marqueeEnabled)", marqueeEnabled, { marqueeEnabled = it })
            }
        }
    },

    // 2. Toggles & Selection
    SampleDemo(
        id = "switch",
        title = "开关",
        apiName = "CouiSwitch",
        suqi8Counterpart = "Switch",
        category = SampleDemoCategory.TogglesAndSelection,
        registryKeys = listOf("coui-switch"),
        keywords = listOf("COUISwitch", "switch", "toggle"),
    ) {
        demoPlayground {
            var checked by rememberSaveable { mutableStateOf(true) }
            var loading by rememberSaveable { mutableStateOf(false) }
            var enabled by rememberSaveable { mutableStateOf(true) }

            DemoPlaygroundPreview(caption = "当前开关值：${if (checked) "开" else "关"}") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CouiSwitch(
                        checked = checked,
                        onCheckedChange = { checked = it },
                        enabled = enabled,
                        loading = loading,
                    )
                }
            }
            DemoPlaygroundControls {
                SampleSwitchRow("选中状态 (checked)", checked, { checked = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("加载状态 (loading)", loading, { loading = it }, cardPosition = CouiCardPosition.Middle)
                SampleSwitchRow("启用状态 (enabled)", enabled, { enabled = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
        demoVariant(key = "switch_states", title = "全部状态对比") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CouiSwitch(checked = false, onCheckedChange = {})
                CouiSwitch(checked = true, onCheckedChange = {})
                CouiSwitch(checked = false, onCheckedChange = {}, enabled = false)
                CouiSwitch(checked = true, onCheckedChange = {}, enabled = false)
                CouiSwitch(checked = true, onCheckedChange = {}, loading = true)
            }
            DemoValueCaption("依次为：关 / 开 / 禁用关 / 禁用开 / 加载中")
        }
    },

    SampleDemo(
        id = "checkbox",
        title = "复选框",
        apiName = "CouiCheckbox",
        suqi8Counterpart = "Checkbox",
        category = SampleDemoCategory.TogglesAndSelection,
        registryKeys = listOf("coui-checkbox"),
        keywords = listOf("COUICheckBox", "checkbox", "tristate"),
    ) {
        demoPlayground {
            var stateIndex by rememberSaveable { mutableIntStateOf(2) }
            var enabled by rememberSaveable { mutableStateOf(true) }
            val currentState = CouiCheckState.entries[stateIndex]

            DemoPlaygroundPreview(caption = "当前状态：${currentState.name}") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CouiCheckbox(
                        state = currentState,
                        onStateChange = { stateIndex = it.ordinal },
                        enabled = enabled,
                    )
                }
            }
            DemoPlaygroundControls {
                SampleListRow(
                    title = "三态切换",
                    entries = listOf("未选 (Unchecked)", "半选 (Indeterminate)", "已选 (Checked)"),
                    selectedIndex = stateIndex,
                    onSelected = { stateIndex = it },
                    cardPosition = CouiCardPosition.Head,
                )
                SampleSwitchRow("启用状态", enabled, { enabled = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
        demoVariant(key = "checkbox_bool", title = "布尔重载") {
            var boolChecked by rememberSaveable { mutableStateOf(true) }
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CouiCheckbox(checked = boolChecked, onCheckedChange = { boolChecked = it })
                CouiCheckbox(checked = false, onCheckedChange = {}, enabled = false)
                CouiCheckbox(checked = true, onCheckedChange = {}, enabled = false)
            }
            DemoValueCaption("布尔重载状态：${if (boolChecked) "已选" else "未选"}")
        }
    },

    SampleDemo(
        id = "chip",
        title = "标签芯片",
        apiName = "CouiChip",
        suqi8Counterpart = "Chip",
        category = SampleDemoCategory.TogglesAndSelection,
        registryKeys = listOf("coui-chip"),
        keywords = listOf("COUIChip", "chip"),
    ) {
        demoPlayground {
            var checked by rememberSaveable { mutableStateOf(true) }
            var checkable by rememberSaveable { mutableStateOf(true) }
            var withIcon by rememberSaveable { mutableStateOf(true) }
            var closeVisible by rememberSaveable { mutableStateOf(false) }
            var enabled by rememberSaveable { mutableStateOf(true) }
            var closeClicks by rememberSaveable { mutableIntStateOf(0) }
            val palette = LocalSamplePalette.current
            val chipIcon = if (withIcon) {
                rememberTintedDrawable(R.drawable.ic_coui_edit, palette.labelPrimary.toArgb())
            } else {
                null
            }

            DemoPlaygroundPreview(caption = "选中：$checked · 关闭图标点击：$closeClicks") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CouiChip(
                        text = "ColorOS 标签",
                        checked = checked,
                        onCheckedChange = { checked = it },
                        enabled = enabled,
                        checkable = checkable,
                        icon = chipIcon,
                        closeIconVisible = closeVisible,
                        onCloseClick = { closeClicks++ },
                    )
                }
            }
            DemoPlaygroundControls {
                SampleSwitchRow("选中状态", checked, { checked = it }, cardPosition = CouiCardPosition.forIndex(0, 5))
                SampleSwitchRow("允许切换选中 (checkable)", checkable, { checkable = it }, cardPosition = CouiCardPosition.forIndex(1, 5))
                SampleSwitchRow("显示图标", withIcon, { withIcon = it }, cardPosition = CouiCardPosition.forIndex(2, 5))
                SampleSwitchRow("显示关闭图标", closeVisible, { closeVisible = it }, cardPosition = CouiCardPosition.forIndex(3, 5))
                SampleSwitchRow("启用状态", enabled, { enabled = it }, cardPosition = CouiCardPosition.forIndex(4, 5))
            }
        }
    },

    SampleDemo(
        id = "chip_group",
        title = "芯片组",
        apiName = "CouiChipGroup",
        suqi8Counterpart = "ChipGroup",
        category = SampleDemoCategory.TogglesAndSelection,
        registryKeys = listOf("coui-chip-group"),
        keywords = listOf("COUIChipGroup", "chipgroup"),
    ) {
        demoPlayground {
            var singleSelection by rememberSaveable { mutableStateOf(true) }
            var selectionRequired by rememberSaveable { mutableStateOf(true) }
            var selectedIds by remember { mutableStateOf(setOf(101)) }
            val items = remember {
                listOf(
                    CouiChipItem(101, "推荐"),
                    CouiChipItem(102, "系统主题"),
                    CouiChipItem(103, "动效"),
                    CouiChipItem(104, "禁用项", enabled = false),
                )
            }

            DemoPlaygroundPreview(caption = "已选 ID：${selectedIds.sorted().joinToString().ifEmpty { "无" }}") {
                CouiChipGroup(
                    items = items,
                    selectedIds = selectedIds,
                    onSelectionChange = { selectedIds = it },
                    singleSelection = singleSelection,
                    selectionRequired = selectionRequired,
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("单选模式 (singleSelection)", singleSelection, {
                    singleSelection = it
                    if (it && selectedIds.size > 1) selectedIds = setOf(selectedIds.first())
                }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("至少保留一项 (selectionRequired)", selectionRequired, {
                    selectionRequired = it
                }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "segment_button",
        title = "分段按钮",
        apiName = "CouiSegmentButton",
        suqi8Counterpart = "SegmentButton",
        category = SampleDemoCategory.TogglesAndSelection,
        registryKeys = listOf("coui-segment-button"),
        keywords = listOf("COUISegmentButtonLayout", "segment"),
    ) {
        demoPlayground {
            val segments = remember { listOf("日视图", "周视图", "月视图") }
            var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
            var enabled by rememberSaveable { mutableStateOf(true) }
            var materialEffect by rememberSaveable { mutableStateOf(true) }

            DemoPlaygroundPreview(caption = "当前选中：${segments[selectedIndex]}") {
                CouiSegmentButton(
                    segments = segments,
                    selectedIndex = selectedIndex,
                    onSelectedIndexChange = { selectedIndex = it },
                    enabled = enabled,
                    materialEffectEnabled = materialEffect,
                )
            }
            DemoPlaygroundControls {
                SampleListRow(
                    title = "当前分段",
                    entries = segments,
                    selectedIndex = selectedIndex,
                    onSelected = { selectedIndex = it },
                    cardPosition = CouiCardPosition.Head,
                )
                SampleSwitchRow("系统材质效果", materialEffect, { materialEffect = it }, cardPosition = CouiCardPosition.Middle)
                SampleSwitchRow("启用状态", enabled, { enabled = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    // 3. Sliders & Stepper
    SampleDemo(
        id = "slider",
        title = "滑块",
        apiName = "CouiSlider",
        suqi8Counterpart = "Slider",
        category = SampleDemoCategory.SlidersAndStepper,
        registryKeys = listOf("coui-slider"),
        keywords = listOf("COUISeekBar", "slider", "seekbar"),
    ) {
        demoPlayground {
            val maxOptions = remember { listOf(50, 100, 200) }
            var maxIndex by rememberSaveable { mutableIntStateOf(1) }
            var value by rememberSaveable { mutableIntStateOf(45) }
            var finishedCount by rememberSaveable { mutableIntStateOf(0) }
            var enabled by rememberSaveable { mutableStateOf(true) }
            val currentMax = maxOptions[maxIndex]

            DemoPlaygroundPreview(
                caption = "当前值：$value / $currentMax · 松手提交次数：$finishedCount",
            ) {
                CouiSlider(
                    value = value.coerceAtMost(currentMax),
                    max = currentMax,
                    enabled = enabled,
                    onValueChange = { value = it },
                    onValueChangeFinished = { finishedCount++ },
                )
            }
            DemoPlaygroundControls {
                SampleListRow(
                    title = "最大值 (max)",
                    entries = listOf("50", "100", "200"),
                    selectedIndex = maxIndex,
                    onSelected = {
                        maxIndex = it
                        value = value.coerceAtMost(maxOptions[it])
                    },
                    cardPosition = CouiCardPosition.Head,
                )
                SampleSwitchRow("启用状态", enabled, { enabled = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "section_slider",
        title = "分段滑块",
        apiName = "CouiSectionSlider",
        suqi8Counterpart = "Slider (sections)",
        category = SampleDemoCategory.SlidersAndStepper,
        registryKeys = listOf("coui-section-slider"),
        keywords = listOf("COUISectionSeekBar", "section"),
    ) {
        demoPlayground {
            val sectionOptions = remember { listOf(3, 5, 8) }
            var sectionIndex by rememberSaveable { mutableIntStateOf(1) }
            var value by rememberSaveable { mutableIntStateOf(2) }
            var enabled by rememberSaveable { mutableStateOf(true) }
            val sections = sectionOptions[sectionIndex]

            DemoPlaygroundPreview(caption = "当前档位：$value / $sections") {
                CouiSectionSlider(
                    value = value.coerceAtMost(sections),
                    sections = sections,
                    enabled = enabled,
                    onValueChange = { value = it },
                )
            }
            DemoPlaygroundControls {
                SampleListRow(
                    title = "分段数量",
                    entries = listOf("3 段", "5 段", "8 段"),
                    selectedIndex = sectionIndex,
                    onSelected = {
                        sectionIndex = it
                        value = value.coerceAtMost(sectionOptions[it])
                    },
                    cardPosition = CouiCardPosition.Head,
                )
                SampleSwitchRow("启用状态", enabled, { enabled = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "intent_slider",
        title = "意图滑块",
        apiName = "CouiIntentSlider",
        suqi8Counterpart = "IntentSlider",
        category = SampleDemoCategory.SlidersAndStepper,
        registryKeys = listOf("coui-intent-slider"),
        keywords = listOf("COUIIntentSeekBar", "intent"),
    ) {
        demoPlayground {
            var value by rememberSaveable { mutableIntStateOf(60) }
            var enabled by rememberSaveable { mutableStateOf(true) }

            DemoPlaygroundPreview(caption = "当前强度：$value / 100") {
                CouiIntentSlider(
                    value = value,
                    max = 100,
                    enabled = enabled,
                    onValueChange = { value = it },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("启用状态", enabled, { enabled = it })
            }
        }
    },

    SampleDemo(
        id = "vertical_slider",
        title = "垂直滑块",
        apiName = "CouiVerticalSlider",
        suqi8Counterpart = "VerticalSlider",
        category = SampleDemoCategory.SlidersAndStepper,
        registryKeys = listOf("coui-vertical-slider"),
        keywords = listOf("COUIVerticalSeekBar", "vertical"),
    ) {
        demoPlayground {
            var value by rememberSaveable { mutableIntStateOf(70) }
            var enabled by rememberSaveable { mutableStateOf(true) }

            DemoPlaygroundPreview(caption = "垂直亮度值：$value / 100") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CouiVerticalSlider(
                        value = value,
                        max = 100,
                        enabled = enabled,
                        onValueChange = { value = it },
                        modifier = Modifier.height(180.dp),
                    )
                }
            }
            DemoPlaygroundControls {
                SampleSwitchRow("启用状态", enabled, { enabled = it })
            }
        }
    },

    SampleDemo(
        id = "stepper",
        title = "步进器",
        apiName = "CouiStepper",
        suqi8Counterpart = "Stepper",
        category = SampleDemoCategory.SlidersAndStepper,
        registryKeys = listOf("coui-stepper"),
        keywords = listOf("COUIStepperView", "stepper"),
    ) {
        demoPlayground {
            val stepOptions = remember { listOf(1, 2, 5) }
            var stepIndex by rememberSaveable { mutableIntStateOf(0) }
            var value by rememberSaveable { mutableIntStateOf(6) }
            var enabled by rememberSaveable { mutableStateOf(true) }
            val step = stepOptions[stepIndex]

            DemoPlaygroundPreview(caption = "当前数值：$value（范围 0..30，步长 $step）") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CouiStepper(
                        value = value,
                        onValueChange = { value = it },
                        min = 0,
                        max = 30,
                        step = step,
                        enabled = enabled,
                    )
                }
            }
            DemoPlaygroundControls {
                SampleListRow(
                    title = "步长 (step)",
                    entries = listOf("1", "2", "5"),
                    selectedIndex = stepIndex,
                    onSelected = { stepIndex = it },
                    cardPosition = CouiCardPosition.Head,
                )
                SampleSwitchRow("启用状态", enabled, { enabled = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    // 4. Inputs & Search
    SampleDemo(
        id = "text_field",
        title = "文本输入框",
        apiName = "CouiTextField",
        suqi8Counterpart = "TextField",
        category = SampleDemoCategory.InputsAndSearch,
        registryKeys = listOf("coui-text-field"),
        keywords = listOf("COUIEditText", "edittext", "textfield"),
    ) {
        demoPlayground {
            var text by rememberSaveable { mutableStateOf("ColorOS 17") }
            var singleLine by rememberSaveable { mutableStateOf(true) }
            var enabled by rememberSaveable { mutableStateOf(true) }

            DemoPlaygroundPreview(caption = "当前输入（${text.length} 字）：$text") {
                CouiTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = "请输入文本内容…",
                    singleLine = singleLine,
                    enabled = enabled,
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("单行输入 (singleLine)", singleLine, { singleLine = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("启用状态", enabled, { enabled = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "input_view",
        title = "复合输入框",
        apiName = "CouiInputView",
        suqi8Counterpart = "InputView",
        category = SampleDemoCategory.InputsAndSearch,
        registryKeys = listOf("coui-input-view", "coui-card-single-input", "coui-card-multi-input"),
        keywords = listOf("COUIInputView", "COUICardSingleInputView", "COUICardMultiInputView"),
    ) {
        demoPlayground {
            var styleIndex by rememberSaveable { mutableIntStateOf(0) }
            var enablePassword by rememberSaveable { mutableStateOf(false) }
            var enableCount by rememberSaveable { mutableStateOf(true) }
            var enabled by rememberSaveable { mutableStateOf(true) }
            var text by rememberSaveable { mutableStateOf("示例输入") }

            DemoPlaygroundPreview(caption = "输入字符数：${text.length} / 30") {
                CouiInputView(
                    value = text,
                    onValueChange = { text = it },
                    title = "标题字段",
                    placeholder = "请输入内容…",
                    maxCount = if (enableCount) 30 else null,
                    enableInputCount = enableCount,
                    enablePassword = enablePassword,
                    enabled = enabled,
                    cardStyle = styleIndex == 1,
                    multiLine = styleIndex == 2,
                )
            }
            DemoPlaygroundControls {
                SampleListRow(
                    title = "原生容器样式",
                    entries = listOf("标准 (COUIInputView)", "单行卡片 (COUICardSingleInputView)", "多行卡片 (COUICardMultiInputView)"),
                    selectedIndex = styleIndex,
                    onSelected = { styleIndex = it },
                    cardPosition = CouiCardPosition.forIndex(0, 4),
                )
                SampleSwitchRow("显示字数统计", enableCount, { enableCount = it }, cardPosition = CouiCardPosition.forIndex(1, 4))
                SampleSwitchRow("密码模式", enablePassword, { enablePassword = it }, cardPosition = CouiCardPosition.forIndex(2, 4))
                SampleSwitchRow("启用状态", enabled, { enabled = it }, cardPosition = CouiCardPosition.forIndex(3, 4))
            }
        }
    },

    SampleDemo(
        id = "code_input",
        title = "验证码输入框",
        apiName = "CouiCodeInput",
        suqi8Counterpart = "CodeTextField",
        category = SampleDemoCategory.InputsAndSearch,
        registryKeys = listOf("coui-code-input"),
        keywords = listOf("COUICodeInputView", "code", "otp"),
    ) {
        demoPlayground {
            var clearTrigger by rememberSaveable { mutableIntStateOf(0) }
            var inputEvents by rememberSaveable { mutableIntStateOf(0) }
            var lastCode by rememberSaveable { mutableStateOf("未完成") }

            DemoPlaygroundPreview(caption = "最近完成：$lastCode · 输入触发：$inputEvents 次") {
                CouiCodeInput(
                    onInput = { inputEvents++ },
                    onComplete = { lastCode = it },
                    clearTrigger = clearTrigger,
                )
                CouiButton(
                    text = "清空验证码",
                    onClick = {
                        clearTrigger++
                        lastCode = "已清空"
                    },
                )
            }
        }
    },

    SampleDemo(
        id = "search_bar",
        title = "搜索栏",
        apiName = "CouiSearchBar",
        suqi8Counterpart = "SearchBar",
        category = SampleDemoCategory.InputsAndSearch,
        registryKeys = listOf("coui-search-bar"),
        keywords = listOf("COUISearchBar", "search"),
    ) {
        demoPlayground {
            var query by rememberSaveable { mutableStateOf("") }
            var editState by rememberSaveable { mutableStateOf(false) }
            var inContentStyle by rememberSaveable { mutableStateOf(true) }
            var scrollPercent by rememberSaveable { mutableIntStateOf(0) }
            val scrollProgress = scrollPercent / 100f

            BackHandler(enabled = editState) {
                editState = false
            }

            DemoPlaygroundPreview(
                caption = "样式：${if (inContentStyle) "设置内容态" else "浮动材质态"} · 滚动悬浮：$scrollPercent% · 编辑态：${if (editState) "激活" else "静止"} · 关键词：${query.ifEmpty { "空" }}",
                horizontalPadding = 0.dp,
            ) {
                CouiSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "搜索系统组件或设置项",
                    editState = editState,
                    onStateChange = { editState = it },
                    noMaterialInContent = inContentStyle,
                    noShadowInNormalState = inContentStyle,
                    materialProgress = if (inContentStyle) scrollProgress else 1f,
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow(
                    title = "系统设置内容态（静止无阴影/无浮动材质）",
                    checked = inContentStyle,
                    onCheckedChange = { inContentStyle = it },
                    cardPosition = CouiCardPosition.Head,
                )
                SampleSwitchRow(
                    title = "搜索激活态 (editState)",
                    checked = editState,
                    onCheckedChange = { editState = it },
                    cardPosition = CouiCardPosition.Tail,
                )
            }
            SamplePreferenceSection(title = "滚动材质进度（0% 平铺 -> 100% 悬浮）") {
                CouiSlider(
                    value = scrollPercent,
                    max = 100,
                    enabled = inContentStyle,
                    onValueChange = { scrollPercent = it },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    },

    // 5. Pickers
    SampleDemo(
        id = "number_picker",
        title = "数字滚轮选择器",
        apiName = "CouiNumberPicker",
        suqi8Counterpart = "NumberPicker",
        category = SampleDemoCategory.Pickers,
        registryKeys = listOf("coui-number-picker"),
        keywords = listOf("COUINumberPicker", "number", "wheel"),
    ) {
        demoPlayground {
            val labels = remember { listOf("极小", "偏小", "标准", "偏大", "超大") }
            var customLabels by rememberSaveable { mutableStateOf(false) }
            var wrapWheel by rememberSaveable { mutableStateOf(true) }
            var value by rememberSaveable { mutableIntStateOf(3) }

            val min = 0
            val max = if (customLabels) labels.lastIndex else 20
            val currentDisplay = if (customLabels) {
                labels.getOrElse(value.coerceIn(min, max)) { "" }
            } else {
                value.coerceIn(min, max).toString()
            }

            DemoPlaygroundPreview(caption = "当前选中值：$currentDisplay") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CouiNumberPicker(
                        value = value.coerceIn(min, max),
                        onValueChange = { value = it },
                        minValue = min,
                        maxValue = max,
                        displayedValues = if (customLabels) labels else null,
                        wrapSelectorWheel = wrapWheel,
                    )
                }
            }
            DemoPlaygroundControls {
                SampleSwitchRow("自定义文本标签 (displayedValues)", customLabels, {
                    customLabels = it
                    value = 0
                }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("循环滚动 (wrapSelectorWheel)", wrapWheel, { wrapWheel = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "date_picker",
        title = "日期选择器",
        apiName = "CouiDatePicker",
        suqi8Counterpart = "DatePicker",
        category = SampleDemoCategory.Pickers,
        registryKeys = listOf("coui-date-picker"),
        keywords = listOf("COUIDatePicker", "date"),
    ) {
        demoPlayground {
            var year by rememberSaveable { mutableIntStateOf(2026) }
            var month by rememberSaveable { mutableIntStateOf(11) }
            var day by rememberSaveable { mutableIntStateOf(3) }

            DemoPlaygroundPreview(caption = "已选公历日期：$year-${month + 1}-$day") {
                CouiDatePicker(
                    year = year,
                    month = month,
                    dayOfMonth = day,
                    onDateChanged = { y, m, d ->
                        year = y
                        month = m
                        day = d
                    },
                )
            }
        }
    },

    SampleDemo(
        id = "lunar_date_picker",
        title = "农历日期选择器",
        apiName = "CouiLunarDatePicker",
        suqi8Counterpart = "LunarDatePicker",
        category = SampleDemoCategory.Pickers,
        registryKeys = listOf("coui-lunar-date-picker"),
        keywords = listOf("COUILunarDatePicker", "lunar"),
    ) {
        demoPlayground {
            var year by rememberSaveable { mutableIntStateOf(2026) }
            var month by rememberSaveable { mutableIntStateOf(10) }
            var day by rememberSaveable { mutableIntStateOf(24) }

            DemoPlaygroundPreview(caption = "回调公历映射：$year-${month + 1}-$day") {
                CouiLunarDatePicker(
                    year = year,
                    month = month,
                    dayOfMonth = day,
                    onDateChanged = { y, m, d ->
                        year = y
                        month = m
                        day = d
                    },
                )
            }
        }
    },

    SampleDemo(
        id = "time_picker",
        title = "完整时间选择器",
        apiName = "CouiTimePicker",
        suqi8Counterpart = "TimePicker",
        category = SampleDemoCategory.Pickers,
        registryKeys = listOf("coui-time-picker"),
        keywords = listOf("COUITimePicker", "time"),
    ) {
        demoPlayground {
            var timeMillis by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
            var minuteStepFive by rememberSaveable { mutableStateOf(false) }
            val formatted = remember(timeMillis) {
                SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(timeMillis))
            }

            DemoPlaygroundPreview(caption = "当前时间：$formatted") {
                CouiTimePicker(
                    initialTimeMillis = timeMillis,
                    onTimeChanged = { timeMillis = it },
                    minuteStepFive = minuteStepFive,
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("分钟 5 分步进", minuteStepFive, { minuteStepFive = it })
            }
        }
    },

    SampleDemo(
        id = "time_limit_picker",
        title = "时分滚轮选择器",
        apiName = "CouiTimeLimitPicker",
        suqi8Counterpart = "TimePicker (limit)",
        category = SampleDemoCategory.Pickers,
        registryKeys = listOf("coui-time-limit-picker"),
        keywords = listOf("COUITimeLimitPicker", "hour", "minute"),
    ) {
        demoPlayground {
            var hour by rememberSaveable { mutableIntStateOf(9) }
            var minute by rememberSaveable { mutableIntStateOf(30) }
            var is24Hour by rememberSaveable { mutableStateOf(true) }

            DemoPlaygroundPreview(
                caption = String.format(Locale.getDefault(), "当前时段：%02d:%02d", hour, minute),
            ) {
                CouiTimeLimitPicker(
                    hour = hour,
                    minute = minute,
                    is24Hour = is24Hour,
                    onTimeChanged = { h, m ->
                        hour = h
                        minute = m
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("24 小时制", is24Hour, { is24Hour = it })
            }
        }
    },
)
