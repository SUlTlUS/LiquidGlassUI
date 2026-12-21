package dev.liquidglass.coui.sample

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import dev.liquidglass.coui.CouiButtonPreference
import dev.liquidglass.coui.CouiCardPosition
import dev.liquidglass.coui.CouiCheckboxPreference
import dev.liquidglass.coui.CouiFloatingAccessoryNavigationBar
import dev.liquidglass.coui.CouiFloatingEditToolbar
import dev.liquidglass.coui.CouiFloatingNavigationBar
import dev.liquidglass.coui.CouiFloatingToolbar
import dev.liquidglass.coui.CouiInputPreference
import dev.liquidglass.coui.CouiJumpPreference
import dev.liquidglass.coui.CouiListPreference
import dev.liquidglass.coui.CouiMarkPreference
import dev.liquidglass.coui.CouiMenuPreference
import dev.liquidglass.coui.CouiMultiSelectListPreference
import dev.liquidglass.coui.CouiNavItem
import dev.liquidglass.coui.CouiNavigationBar
import dev.liquidglass.coui.CouiPreference
import dev.liquidglass.coui.CouiPreferenceCategory
import dev.liquidglass.coui.CouiStepperPreference
import dev.liquidglass.coui.CouiSwitchLoadingPreference
import dev.liquidglass.coui.CouiSwitchPreference
import dev.liquidglass.coui.CouiSwitchWithDividerPreference
import dev.liquidglass.coui.CouiTabRow
import dev.liquidglass.coui.CouiToolbar
import dev.liquidglass.coui.CouiToolbarAction

val StructureDemos: List<SampleDemo> = listOf(
    // 8. Navigation & Bars
    SampleDemo(
        id = "toolbar",
        title = "顶部工具栏",
        apiName = "CouiToolbar",
        suqi8Counterpart = "TopAppBar",
        category = SampleDemoCategory.NavigationAndBars,
        registryKeys = listOf("coui-toolbar"),
        keywords = listOf("COUIToolbar", "appbar", "toolbar"),
    ) {
        demoPlayground {
            val palette = LocalSamplePalette.current
            val backIcon = rememberTintedDrawable(R.drawable.ic_coui_back, palette.labelPrimary.toArgb())
            val searchIcon = rememberTintedDrawable(R.drawable.ic_coui_search, palette.labelPrimary.toArgb())
            val moreIcon = rememberTintedDrawable(R.drawable.ic_coui_more, palette.labelPrimary.toArgb())
            var showSubtitle by rememberSaveable { mutableStateOf(true) }
            var showNavIcon by rememberSaveable { mutableStateOf(true) }
            var lastEvent by rememberSaveable { mutableStateOf("点击工具栏导航或右上角动作图标") }
            val actions = remember(searchIcon, moreIcon) {
                listOf(
                    CouiToolbarAction(1, "搜索", icon = searchIcon),
                    CouiToolbarAction(2, "更多", icon = moreIcon),
                )
            }

            DemoPlaygroundPreview(caption = lastEvent) {
                CouiToolbar(
                    title = "页面标题",
                    subtitle = if (showSubtitle) "副标题信息" else null,
                    navigationIcon = if (showNavIcon) backIcon else null,
                    onNavigationClick = { lastEvent = "点击：导航返回图标" },
                    actions = actions,
                    onActionClick = { id ->
                        val label = actions.firstOrNull { it.id == id }?.title ?: id.toString()
                        lastEvent = "点击动作：$label (id=$id)"
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("显示副标题", showSubtitle, { showSubtitle = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("显示返回导航图标", showNavIcon, { showNavIcon = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "floating_nav_bar",
        title = "悬浮底栏",
        apiName = "CouiFloatingNavigationBar",
        suqi8Counterpart = "FloatingNavigationBar",
        category = SampleDemoCategory.NavigationAndBars,
        registryKeys = listOf("coui-floating-nav"),
        keywords = listOf("COUIBottomFloatingNavigationBar", "bottombar", "blur"),
    ) {
        demoPlayground {
            val palette = LocalSamplePalette.current
            val selectedTint = palette.accent.toArgb()
            val unselectedTint = palette.labelPrimary.toArgb()
            val compIcon = rememberStatefulTintedDrawable(R.drawable.ic_coui_tab_components, selectedTint, unselectedTint)
            val mapIcon = rememberStatefulTintedDrawable(R.drawable.ic_coui_tab_mapping, selectedTint, unselectedTint)
            val setIcon = rememberStatefulTintedDrawable(R.drawable.ic_coui_tab_settings, selectedTint, unselectedTint)
            var selectedId by rememberSaveable { mutableIntStateOf(1) }
            var useMaterial by rememberSaveable { mutableStateOf(true) }
            var showRedDot by rememberSaveable { mutableStateOf(true) }

            val items = remember(compIcon, mapIcon, setIcon, showRedDot) {
                listOf(
                    CouiNavItem(1, "组件", compIcon),
                    CouiNavItem(2, "探索", mapIcon, redDotMode = if (showRedDot) 2 else 0, redDotCount = 3),
                    CouiNavItem(3, "设置", setIcon),
                )
            }

            DemoPlaygroundPreview(
                caption = "当前选中 ID：$selectedId · 系统模糊材质：${if (useMaterial) "开启" else "关闭"}",
                horizontalPadding = 0.dp,
            ) {
                CouiFloatingNavigationBar(
                    items = items,
                    selectedId = selectedId,
                    onSelected = { selectedId = it },
                    useFrameworkMaterial = useMaterial,
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("框架底部材质模糊 (TYPE_FRAMEWORK_BOTTOM_BAR)", useMaterial, { useMaterial = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("第 2 项显示数字红点", showRedDot, { showRedDot = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "floating_accessory_nav_bar",
        title = "带附件悬浮底栏",
        apiName = "CouiFloatingAccessoryNavigationBar",
        suqi8Counterpart = "FloatingAccessoryNavigationBar",
        category = SampleDemoCategory.NavigationAndBars,
        registryKeys = listOf("coui-floating-accessory-nav"),
        keywords = listOf("COUIBottomFloatingAccessoryNavigationBar", "accessory"),
    ) {
        demoPlayground {
            val palette = LocalSamplePalette.current
            val selectedTint = palette.accent.toArgb()
            val unselectedTint = palette.labelPrimary.toArgb()
            val compIcon = rememberStatefulTintedDrawable(R.drawable.ic_coui_tab_components, selectedTint, unselectedTint)
            val mapIcon = rememberStatefulTintedDrawable(R.drawable.ic_coui_tab_mapping, selectedTint, unselectedTint)
            val searchIcon = rememberTintedDrawable(R.drawable.ic_coui_search, unselectedTint)
            val addIcon = rememberTintedDrawable(R.drawable.ic_coui_add, unselectedTint)
            var selectedId by rememberSaveable { mutableIntStateOf(1) }
            var showStart by rememberSaveable { mutableStateOf(true) }
            var showEnd by rememberSaveable { mutableStateOf(true) }
            var event by rememberSaveable { mutableStateOf("点击底栏项或左右附件胶囊按钮") }
            val items = remember(compIcon, mapIcon) {
                listOf(
                    CouiNavItem(1, "首页", compIcon),
                    CouiNavItem(2, "分类", mapIcon),
                )
            }

            DemoPlaygroundPreview(
                caption = "当前 Tab=$selectedId · $event",
                horizontalPadding = 0.dp,
            ) {
                CouiFloatingAccessoryNavigationBar(
                    items = items,
                    selectedId = selectedId,
                    onSelected = {
                        selectedId = it
                        event = "切换导航至 ID=$it"
                    },
                    startAccessoryIcon = searchIcon,
                    onStartAccessoryClick = { event = "点击了左侧搜索附件" },
                    endAccessoryIcon = addIcon,
                    onEndAccessoryClick = { event = "点击了右侧新建附件" },
                    showStartAccessory = showStart,
                    showEndAccessory = showEnd,
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("显示左侧附件按钮", showStart, { showStart = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("显示右侧附件按钮", showEnd, { showEnd = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "navigation_bar",
        title = "传统底部导航栏",
        apiName = "CouiNavigationBar",
        suqi8Counterpart = "NavigationBar",
        category = SampleDemoCategory.NavigationAndBars,
        registryKeys = listOf("coui-nav-bar"),
        keywords = listOf("COUINavigationView", "navigationbar"),
    ) {
        demoPlayground {
            val palette = LocalSamplePalette.current
            val selectedTint = palette.accent.toArgb()
            val unselectedTint = palette.labelPrimary.toArgb()
            val compIcon = rememberStatefulTintedDrawable(R.drawable.ic_coui_tab_components, selectedTint, unselectedTint)
            val mapIcon = rememberStatefulTintedDrawable(R.drawable.ic_coui_tab_mapping, selectedTint, unselectedTint)
            val setIcon = rememberStatefulTintedDrawable(R.drawable.ic_coui_tab_settings, selectedTint, unselectedTint)
            var selectedId by rememberSaveable { mutableIntStateOf(1) }
            val items = remember(compIcon, mapIcon, setIcon) {
                listOf(
                    CouiNavItem(1, "文件", compIcon),
                    CouiNavItem(2, "共享", mapIcon),
                    CouiNavItem(3, "我的", setIcon),
                )
            }

            DemoPlaygroundPreview(caption = "当前选中 ID：$selectedId") {
                CouiNavigationBar(
                    items = items,
                    selectedId = selectedId,
                    onSelected = { selectedId = it },
                )
            }
        }
    },

    SampleDemo(
        id = "floating_toolbar",
        title = "悬浮工具栏",
        apiName = "CouiFloatingToolbar",
        suqi8Counterpart = "FloatingToolbar",
        category = SampleDemoCategory.NavigationAndBars,
        registryKeys = listOf("coui-floating-toolbar"),
        keywords = listOf("COUIBottomFloatingToolbar", "toolbar"),
    ) {
        demoPlayground {
            val palette = LocalSamplePalette.current
            val shareIcon = rememberTintedDrawable(R.drawable.ic_coui_share, palette.labelPrimary.toArgb())
            val editIcon = rememberTintedDrawable(R.drawable.ic_coui_edit, palette.labelPrimary.toArgb())
            val delIcon = rememberTintedDrawable(R.drawable.ic_coui_delete, palette.labelPrimary.toArgb())
            var deleteEnabled by rememberSaveable { mutableStateOf(true) }
            var showRedDot by rememberSaveable { mutableStateOf(true) }
            var lastAction by rememberSaveable { mutableStateOf("点击工具栏动作") }
            val actions = remember(shareIcon, editIcon, delIcon, deleteEnabled, showRedDot) {
                listOf(
                    CouiToolbarAction(1, "分享", icon = shareIcon),
                    CouiToolbarAction(2, "编辑", icon = editIcon, showRedDot = showRedDot),
                    CouiToolbarAction(3, "删除", icon = delIcon, enabled = deleteEnabled),
                )
            }

            DemoPlaygroundPreview(
                caption = lastAction,
                horizontalPadding = 0.dp,
            ) {
                CouiFloatingToolbar(
                    actions = actions,
                    onActionClick = { id ->
                        val title = actions.firstOrNull { it.id == id }?.title ?: id.toString()
                        lastAction = "点击动作：$title (id=$id)"
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("允许“删除”操作", deleteEnabled, { deleteEnabled = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("“编辑”显示红点", showRedDot, { showRedDot = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "floating_edit_toolbar",
        title = "悬浮编辑工具栏",
        apiName = "CouiFloatingEditToolbar",
        suqi8Counterpart = "FloatingEditToolbar",
        category = SampleDemoCategory.NavigationAndBars,
        registryKeys = listOf("coui-floating-edit-toolbar"),
        keywords = listOf("COUIBottomFloatingEditToolbar", "edittoolbar"),
    ) {
        demoPlayground {
            val palette = LocalSamplePalette.current
            val shareIcon = rememberTintedDrawable(R.drawable.ic_coui_share, palette.labelPrimary.toArgb())
            val delIcon = rememberTintedDrawable(R.drawable.ic_coui_delete, palette.labelPrimary.toArgb())
            var allowDelete by rememberSaveable { mutableStateOf(true) }
            var lastAction by rememberSaveable { mutableStateOf("点击编辑操作项") }
            val actions = remember(shareIcon, delIcon, allowDelete) {
                listOf(
                    CouiToolbarAction(10, "发送", icon = shareIcon),
                    CouiToolbarAction(11, "删除", icon = delIcon, enabled = allowDelete),
                )
            }

            DemoPlaygroundPreview(
                caption = lastAction,
                horizontalPadding = 0.dp,
            ) {
                CouiFloatingEditToolbar(
                    actions = actions,
                    onActionClick = { id ->
                        val title = actions.firstOrNull { it.id == id }?.title ?: id.toString()
                        lastAction = "编辑栏动作：$title (id=$id)"
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("启用“删除”", allowDelete, { allowDelete = it })
            }
        }
    },

    SampleDemo(
        id = "tab_row",
        title = "标签栏",
        apiName = "CouiTabRow",
        suqi8Counterpart = "TabRow",
        category = SampleDemoCategory.NavigationAndBars,
        registryKeys = listOf("coui-tab-row"),
        keywords = listOf("COUITabLayout", "tab", "tablayout"),
    ) {
        demoPlayground {
            var fourTabs by rememberSaveable { mutableStateOf(false) }
            val tabs = remember(fourTabs) {
                if (fourTabs) listOf("全部", "未读", "已加星标", "归档") else listOf("全部", "最近", "收藏")
            }
            var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
            val safeIndex = selectedIndex.coerceIn(0, tabs.lastIndex)

            DemoPlaygroundPreview(caption = "当前标签：${tabs[safeIndex]} (index=$safeIndex)") {
                CouiTabRow(
                    tabs = tabs,
                    selectedIndex = safeIndex,
                    onSelectedIndexChange = { selectedIndex = it },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("切换为 4 个标签", fourTabs, {
                    fourTabs = it
                    selectedIndex = 0
                })
            }
        }
    },

    // 9. Preferences
    SampleDemo(
        id = "pref_category_and_basic",
        title = "设置分组与基础项",
        apiName = "CouiPreferenceCategory / CouiPreference",
        suqi8Counterpart = "PreferenceCategory / BasicComponent",
        category = SampleDemoCategory.Preferences,
        registryKeys = listOf("coui-pref-category", "coui-pref"),
        keywords = listOf("COUIPreferenceCategory", "COUIPreference"),
    ) {
        demoPlayground {
            var enabled by rememberSaveable { mutableStateOf(true) }
            var showAssignment by rememberSaveable { mutableStateOf(true) }
            var clicks by rememberSaveable { mutableIntStateOf(0) }

            DemoPlaygroundPreview(caption = "基础设置项点击：$clicks 次", horizontalPadding = 0.dp) {
                CouiPreferenceCategory("系统常规")
                CouiPreference(
                    title = "设备名称",
                    summary = "由 COUIPreference 直接加载原设置条目布局",
                    assignment = if (showAssignment) "ColorOS 17" else null,
                    enabled = enabled,
                    cardPosition = CouiCardPosition.Full,
                    onClick = { clicks++ },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("显示右侧赋值文案 (assignment)", showAssignment, { showAssignment = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("启用状态", enabled, { enabled = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "pref_jump",
        title = "跳转设置项",
        apiName = "CouiJumpPreference",
        suqi8Counterpart = "ArrowPreference",
        category = SampleDemoCategory.Preferences,
        registryKeys = listOf("coui-pref-jump"),
        keywords = listOf("COUIJumpPreference", "arrow", "jump"),
    ) {
        demoPlayground {
            var enabled by rememberSaveable { mutableStateOf(true) }
            var clicks by rememberSaveable { mutableIntStateOf(0) }

            DemoPlaygroundPreview(caption = "跳转点击次数：$clicks", horizontalPadding = 0.dp) {
                CouiJumpPreference(
                    title = "壁纸与个性化",
                    summary = "包含系统原生右箭头与按压水波纹反馈",
                    assignment = "已点击 $clicks 次",
                    enabled = enabled,
                    onClick = { clicks++ },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("启用状态", enabled, { enabled = it })
            }
        }
    },

    SampleDemo(
        id = "pref_switch",
        title = "开关设置项（标准/加载/分割线）",
        apiName = "CouiSwitchPreference 族",
        suqi8Counterpart = "SwitchPreference",
        category = SampleDemoCategory.Preferences,
        registryKeys = listOf("coui-pref-switch", "coui-pref-switch-loading", "coui-pref-switch-divider"),
        keywords = listOf("COUISwitchPreference", "COUISwitchLoadingPreference", "COUISwitchWithDividerPreference"),
    ) {
        demoPlayground {
            var stdChecked by rememberSaveable { mutableStateOf(true) }
            var loadingChecked by rememberSaveable { mutableStateOf(true) }
            var isLoading by rememberSaveable { mutableStateOf(false) }
            var dividerChecked by rememberSaveable { mutableStateOf(false) }
            var mainClicks by rememberSaveable { mutableIntStateOf(0) }
            var enabled by rememberSaveable { mutableStateOf(true) }

            DemoPlaygroundPreview(
                caption = "标准=$stdChecked · 加载开关=$loadingChecked (loading=$isLoading) · 分割线=$dividerChecked (主区点击=$mainClicks)",
                horizontalPadding = 0.dp,
            ) {
                CouiSwitchPreference(
                    title = "标准开关项 (COUISwitchPreference)",
                    summary = "直接绑定原生系统开关偏好条目",
                    checked = stdChecked,
                    onCheckedChange = { stdChecked = it },
                    enabled = enabled,
                    cardPosition = CouiCardPosition.Head,
                )
                CouiSwitchLoadingPreference(
                    title = "加载开关项 (COUISwitchLoadingPreference)",
                    summary = "支持开关内部加载动画",
                    checked = loadingChecked,
                    loading = isLoading,
                    onCheckedChange = { loadingChecked = it },
                    enabled = enabled,
                    cardPosition = CouiCardPosition.Middle,
                )
                CouiSwitchWithDividerPreference(
                    title = "分割线开关项 (COUISwitchWithDividerPreference)",
                    summary = "点击左侧进入详情，点击右侧切换开关",
                    checked = dividerChecked,
                    onCheckedChange = { dividerChecked = it },
                    onMainClick = { mainClicks++ },
                    enabled = enabled,
                    cardPosition = CouiCardPosition.Tail,
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("第二项进入加载态", isLoading, { isLoading = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("全部启用", enabled, { enabled = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "pref_checkbox",
        title = "复选框设置项",
        apiName = "CouiCheckboxPreference",
        suqi8Counterpart = "CheckboxPreference",
        category = SampleDemoCategory.Preferences,
        registryKeys = listOf("coui-pref-checkbox"),
        keywords = listOf("COUICheckBoxPreference", "checkbox"),
    ) {
        demoPlayground {
            var checked by rememberSaveable { mutableStateOf(true) }
            var enabled by rememberSaveable { mutableStateOf(true) }

            DemoPlaygroundPreview(caption = "选中状态：${if (checked) "已选中" else "未选中"}", horizontalPadding = 0.dp) {
                CouiCheckboxPreference(
                    title = "允许诊断日志同步",
                    summary = "COUICheckBoxPreference 原生布局",
                    checked = checked,
                    onCheckedChange = { checked = it },
                    enabled = enabled,
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("选中", checked, { checked = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("启用状态", enabled, { enabled = it }, cardPosition = CouiCardPosition.Tail)
            }
        }
    },

    SampleDemo(
        id = "pref_mark",
        title = "勾选标记设置项",
        apiName = "CouiMarkPreference",
        suqi8Counterpart = "MarkPreference",
        category = SampleDemoCategory.Preferences,
        registryKeys = listOf("coui-pref-mark"),
        keywords = listOf("COUIMarkPreference", "mark", "radio"),
    ) {
        demoPlayground {
            val options = remember { listOf("系统默认字体", "OPPO Sans", "经典黑体") }
            var selectedIndex by rememberSaveable { mutableIntStateOf(1) }

            DemoPlaygroundPreview(caption = "当前选项：${options[selectedIndex]}", horizontalPadding = 0.dp) {
                options.forEachIndexed { index, title ->
                    CouiMarkPreference(
                        title = title,
                        summary = if (index == selectedIndex) "当前启用" else null,
                        checked = selectedIndex == index,
                        cardPosition = CouiCardPosition.forIndex(index, options.size),
                        onCheckedChange = { isChecked ->
                            if (isChecked) selectedIndex = index
                        },
                    )
                }
            }
        }
    },

    SampleDemo(
        id = "pref_stepper",
        title = "步进器设置项",
        apiName = "CouiStepperPreference",
        suqi8Counterpart = "StepperPreference",
        category = SampleDemoCategory.Preferences,
        registryKeys = listOf("coui-pref-stepper"),
        keywords = listOf("COUIStepperPreference", "stepper"),
    ) {
        demoPlayground {
            var value by rememberSaveable { mutableIntStateOf(10) }

            DemoPlaygroundPreview(caption = "当前步进值：$value（范围 0..20，步长 2）", horizontalPadding = 0.dp) {
                CouiStepperPreference(
                    title = "触控采样缓冲",
                    summary = "内嵌原生 COUIStepperView",
                    value = value,
                    onValueChange = { value = it },
                    min = 0,
                    max = 20,
                    step = 2,
                )
            }
        }
    },

    SampleDemo(
        id = "pref_button",
        title = "按钮设置项",
        apiName = "CouiButtonPreference",
        suqi8Counterpart = "ButtonPreference",
        category = SampleDemoCategory.Preferences,
        registryKeys = listOf("coui-pref-button"),
        keywords = listOf("COUIButtonPreference", "button"),
    ) {
        demoPlayground {
            var clicks by rememberSaveable { mutableIntStateOf(0) }

            DemoPlaygroundPreview(caption = "右侧按钮点击次数：$clicks", horizontalPadding = 0.dp) {
                CouiButtonPreference(
                    title = "缓存清理",
                    summary = "右侧为原生按钮触发器",
                    buttonText = "立即清理",
                    onButtonClick = { clicks++ },
                )
            }
        }
    },

    SampleDemo(
        id = "pref_input",
        title = "输入设置项",
        apiName = "CouiInputPreference",
        suqi8Counterpart = "InputPreference",
        category = SampleDemoCategory.Preferences,
        registryKeys = listOf("coui-pref-input"),
        keywords = listOf("COUIInputPreference", "input"),
    ) {
        demoPlayground {
            var value by rememberSaveable { mutableStateOf("OPPO Find") }

            DemoPlaygroundPreview(caption = "当前输入值：$value", horizontalPadding = 0.dp) {
                CouiInputPreference(
                    title = "设备昵称",
                    value = value,
                    onValueChange = { value = it },
                    hint = "输入设备显示名称",
                )
            }
        }
    },

    SampleDemo(
        id = "pref_list",
        title = "单选与多选列表设置项",
        apiName = "CouiListPreference / MultiSelect",
        suqi8Counterpart = "ListPreference / MultiSelectListPreference",
        category = SampleDemoCategory.Preferences,
        registryKeys = listOf("coui-pref-list", "coui-pref-multi-list"),
        keywords = listOf("COUIListPreference", "COUIMultiSelectListPreference", "list"),
    ) {
        demoPlayground {
            val singleEntries = remember { listOf("仅充电时", "随时后台同步", "手动触发") }
            val multiEntries = remember { listOf("WLAN 下自动备份", "备份相册原图", "备份应用列表", "低电量暂停") }
            var singleIndex by rememberSaveable { mutableIntStateOf(0) }
            var multiMask by rememberSaveable { mutableIntStateOf(0b0011) }
            val selectedSet = remember(multiMask) {
                multiEntries.indices.filter { (multiMask and (1 shl it)) != 0 }.toSet()
            }
            val multiSummary = if (selectedSet.isEmpty()) {
                "未选择任何条件"
            } else {
                selectedSet.sorted().joinToString("、") { multiEntries[it] }
            }

            DemoPlaygroundPreview(caption = "单选=${singleEntries[singleIndex]} · 多选=${selectedSet.size} 项", horizontalPadding = 0.dp) {
                CouiListPreference(
                    title = "云端同步策略",
                    summary = "点击弹出系统单选对话框",
                    entries = singleEntries,
                    selectedIndex = singleIndex,
                    cardPosition = CouiCardPosition.Head,
                    onSelected = { singleIndex = it },
                )
                CouiMultiSelectListPreference(
                    title = "自动备份条件",
                    summary = "点击弹出系统多选对话框",
                    assignment = multiSummary,
                    entries = multiEntries,
                    selectedIndices = selectedSet,
                    cardPosition = CouiCardPosition.Tail,
                    onSelectionChange = { set ->
                        multiMask = set.fold(0) { acc, i -> acc or (1 shl i) }
                    },
                )
            }
        }
    },

    SampleDemo(
        id = "pref_menu",
        title = "下拉菜单设置项",
        apiName = "CouiMenuPreference",
        suqi8Counterpart = "MenuPreference (Blur)",
        category = SampleDemoCategory.Preferences,
        registryKeys = listOf("coui-pref-menu"),
        keywords = listOf("COUIMenuPreference", "menu", "blur", "preference"),
    ) {
        demoPlayground {
            val entries = remember { listOf("系统默认", "标准清晰度", "超高清画质", "自适应动态") }
            var selectedIndex by rememberSaveable { mutableIntStateOf(1) }
            var blurBg by rememberSaveable { mutableStateOf(true) }

            DemoPlaygroundPreview(
                caption = "当前选项：${entries[selectedIndex]} · 点击整行直接呼出毛玻璃选择菜单",
                horizontalPadding = 0.dp,
            ) {
                CouiMenuPreference(
                    title = "画面渲染质量",
                    summary = "内置 COUIClickSelectMenu 与背景模糊",
                    entries = entries,
                    selectedIndex = selectedIndex,
                    blurBackground = blurBg,
                    onSelected = { selectedIndex = it },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("毛玻璃模糊背景", blurBg, { blurBg = it })
            }
        }
    },
)
