package dev.liquidglass.coui.sample

import android.view.Gravity
import android.view.View
import android.widget.TextView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import dev.liquidglass.coui.CouiAlertDialog
import dev.liquidglass.coui.CouiBottomActionSheet
import dev.liquidglass.coui.CouiBottomSheet
import dev.liquidglass.coui.CouiButton
import dev.liquidglass.coui.CouiCardPosition
import dev.liquidglass.coui.CouiCardView
import dev.liquidglass.coui.CouiCircularProgressBar
import dev.liquidglass.coui.CouiClickSelectMenu
import dev.liquidglass.coui.CouiCompProgressIndicator
import dev.liquidglass.coui.CouiContextMenu
import dev.liquidglass.coui.CouiGuideDialog
import dev.liquidglass.coui.CouiGuidePage
import dev.liquidglass.coui.CouiHintRedDot
import dev.liquidglass.coui.CouiHorizontalProgressBar
import dev.liquidglass.coui.CouiInstallLoadProgress
import dev.liquidglass.coui.CouiInstallProgressState
import dev.liquidglass.coui.CouiIsolatedPopupListWindow
import dev.liquidglass.coui.CouiListBottomSheet
import dev.liquidglass.coui.CouiLoadingSize
import dev.liquidglass.coui.CouiLoadingView
import dev.liquidglass.coui.CouiMenuItem
import dev.liquidglass.coui.CouiMultiChoiceDialog
import dev.liquidglass.coui.CouiNativeFeedback
import dev.liquidglass.coui.CouiNativeTheme
import dev.liquidglass.coui.CouiPopupListWindow
import dev.liquidglass.coui.CouiPopupMenu
import dev.liquidglass.coui.CouiRedDotMode
import dev.liquidglass.coui.CouiRotatingDialog
import dev.liquidglass.coui.CouiRotatingPopupListWindow
import dev.liquidglass.coui.CouiSecurityDialog
import dev.liquidglass.coui.CouiSingleChoiceDialog
import dev.liquidglass.coui.CouiSlider

val OverlayDemos: List<SampleDemo> = listOf(
    // 6. Dialogs, Sheets & Menus
    SampleDemo(
        id = "alert_dialog",
        title = "警告与选择弹窗",
        apiName = "CouiAlertDialog / ChoiceDialog",
        suqi8Counterpart = "OverlayDialog / WindowDialog",
        category = SampleDemoCategory.DialogsSheetsAndMenus,
        registryKeys = listOf("coui-alert-dialog"),
        keywords = listOf("COUIAlertDialogBuilder", "dialog", "single", "multi"),
    ) {
        demoPlayground {
            val session = CouiNativeTheme.session
            var showTwoBtn by remember { mutableStateOf(false) }
            var showThreeBtn by remember { mutableStateOf(false) }
            var showSingle by remember { mutableStateOf(false) }
            var showMulti by remember { mutableStateOf(false) }
            var showBottomAction by remember { mutableStateOf(false) }
            var blurBg by rememberSaveable { mutableStateOf(true) }
            var singleSelected by rememberSaveable { mutableIntStateOf(0) }
            var multiMask by rememberSaveable { mutableIntStateOf(1) }
            var resultCaption by rememberSaveable { mutableStateOf("点击下方原生按钮打开对应系统弹窗") }

            val choices = remember { listOf("极速模式", "均衡模式", "省电模式", "超级省电") }
            val actionTypes = remember { listOf("数字密码", "混合密码", "图案密码") }
            val multiSelectedSet = remember(multiMask) {
                choices.indices.filter { (multiMask and (1 shl it)) != 0 }.toSet()
            }

            DemoPlaygroundPreview(caption = resultCaption) {
                CouiButton(
                    text = "打开双按钮确认弹窗",
                    onClick = {
                        if (session != null) showTwoBtn = true else resultCaption = "非 ColorOS 17，无法弹出原组件"
                    },
                )
                CouiButton(
                    text = "打开三按钮操作弹窗",
                    onClick = {
                        if (session != null) showThreeBtn = true else resultCaption = "非 ColorOS 17，无法弹出原组件"
                    },
                )
                CouiButton(
                    text = "打开单选弹窗（当前：${choices[singleSelected]}）",
                    onClick = {
                        if (session != null) showSingle = true else resultCaption = "非 ColorOS 17，无法弹出原组件"
                    },
                )
                CouiButton(
                    text = "打开多选弹窗（已选 ${multiSelectedSet.size} 项）",
                    onClick = {
                        if (session != null) showMulti = true else resultCaption = "非 ColorOS 17，无法弹出原组件"
                    },
                )
                CouiButton(
                    text = "打开毛玻璃底部操作面板（选择密码类型）",
                    onClick = {
                        if (session != null) showBottomAction = true else resultCaption = "非 ColorOS 17，无法弹出原组件"
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("毛玻璃模糊材质 (setBlurBackgroundDrawable)", blurBg, { blurBg = it })
            }

            CouiAlertDialog(
                visible = showTwoBtn,
                title = "系统弹窗确认",
                message = "该窗口由 com.android.settings 的 COUIAlertDialogBuilder 直接创建。",
                positiveText = "确认",
                onPositiveClick = { resultCaption = "双按钮弹窗：点击确认" },
                negativeText = "取消",
                onNegativeClick = { resultCaption = "双按钮弹窗：点击取消" },
                blurBackground = blurBg,
                onDismissRequest = { showTwoBtn = false },
                onError = { resultCaption = it.message ?: "弹窗创建失败" },
            )
            CouiAlertDialog(
                visible = showThreeBtn,
                title = "备份清理策略",
                message = "包含正/负/中性三个按钮，用于展示 COUIAlertDialogBuilder 三操作布局。",
                positiveText = "立即备份",
                onPositiveClick = { resultCaption = "三按钮弹窗：立即备份" },
                negativeText = "暂不",
                onNegativeClick = { resultCaption = "三按钮弹窗：暂不" },
                neutralText = "了解更多",
                onNeutralClick = { resultCaption = "三按钮弹窗：了解更多" },
                blurBackground = blurBg,
                onDismissRequest = { showThreeBtn = false },
                onError = { resultCaption = it.message ?: "弹窗创建失败" },
            )
            CouiSingleChoiceDialog(
                visible = showSingle,
                title = "性能模式",
                items = choices,
                selectedIndex = singleSelected,
                blurBackground = blurBg,
                onSelected = {
                    singleSelected = it
                    resultCaption = "单选结果：${choices[it]}"
                },
                onDismissRequest = { showSingle = false },
                onError = { resultCaption = it.message ?: "单选弹窗失败" },
            )
            CouiMultiChoiceDialog(
                visible = showMulti,
                title = "启用特性",
                items = choices,
                selectedIndices = multiSelectedSet,
                onSelectionChange = { set ->
                    multiMask = set.fold(0) { acc, i -> acc or (1 shl i) }
                },
                onConfirm = { set ->
                    multiMask = set.fold(0) { acc, i -> acc or (1 shl i) }
                    resultCaption = "多选确定：${set.sorted().map { choices[it] }.joinToString().ifEmpty { "无" }}"
                },
                blurBackground = blurBg,
                onDismissRequest = { showMulti = false },
                onError = { resultCaption = it.message ?: "多选弹窗失败" },
            )
            CouiBottomActionSheet(
                visible = showBottomAction,
                title = "选择密码类型",
                items = actionTypes,
                cancelText = "取消",
                recommendCancel = true,
                blurBackground = blurBg,
                onSelected = { idx ->
                    resultCaption = "底部操作选择：${actionTypes[idx]}"
                },
                onCancelClick = { resultCaption = "底部操作：已取消" },
                onDismissRequest = { showBottomAction = false },
                onError = { resultCaption = it.message ?: "底部操作面板打开失败" },
            )
        }
    },

    SampleDemo(
        id = "security_dialog",
        title = "安全提示弹窗",
        apiName = "CouiSecurityDialog",
        suqi8Counterpart = "OverlaySecurityDialog",
        category = SampleDemoCategory.DialogsSheetsAndMenus,
        registryKeys = listOf("coui-security-dialog"),
        keywords = listOf("COUISecurityAlertDialogBuilder", "security"),
    ) {
        demoPlayground {
            val session = CouiNativeTheme.session
            var show by remember { mutableStateOf(false) }
            var defaultChecked by rememberSaveable { mutableStateOf(false) }
            var blurBg by rememberSaveable { mutableStateOf(true) }
            var lastResult by rememberSaveable { mutableStateOf("等待触发安全弹窗") }

            DemoPlaygroundPreview(caption = lastResult) {
                CouiButton(
                    text = "打开系统安全提示弹窗",
                    onClick = {
                        if (session != null) show = true else lastResult = "非 ColorOS 17，无法弹出原组件"
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("默认勾选“不再提示”", defaultChecked, { defaultChecked = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("毛玻璃模糊材质", blurBg, { blurBg = it }, cardPosition = CouiCardPosition.Tail)
            }

            CouiSecurityDialog(
                visible = show,
                title = "系统权限说明",
                message = "此弹窗直接调用 COUISecurityAlertDialogBuilder，带内置勾选框与双操作栏。",
                checkBoxText = "不再提示",
                checked = defaultChecked,
                positiveText = "继续",
                negativeText = "拒绝",
                blurBackground = blurBg,
                onResult = { which, checked ->
                    defaultChecked = checked
                    lastResult = "按钮 which=$which · 勾选=$checked"
                },
                onDismissRequest = { show = false },
                onError = { lastResult = it.message ?: "安全弹窗失败" },
            )
        }
    },

    SampleDemo(
        id = "guide_dialog",
        title = "引导提示弹窗",
        apiName = "CouiGuideDialog",
        suqi8Counterpart = "GuideDialog (Blur)",
        category = SampleDemoCategory.DialogsSheetsAndMenus,
        registryKeys = listOf("coui-guide-dialog"),
        keywords = listOf("COUIGuideDialogBuilder", "guide", "onboarding"),
    ) {
        demoPlayground {
            val session = CouiNativeTheme.session
            var show by remember { mutableStateOf(false) }
            var blurBg by rememberSaveable { mutableStateOf(true) }
            var status by rememberSaveable { mutableStateOf("点击打开 ColorOS 17 多页引导弹窗") }
            val pages = remember {
                listOf(
                    CouiGuidePage(
                        title = "全新流光毛玻璃材质",
                        description = "直接调用 Settings 包中的 COUIGuideDialogBuilder，并支持实时模糊背景与多页滑动切换。",
                    ),
                    CouiGuidePage(
                        title = "原生动效与平滑圆角",
                        description = "分页指示器、按钮材质联动与底层交互完全复用系统实现。",
                    ),
                )
            }

            DemoPlaygroundPreview(caption = status) {
                CouiButton(
                    text = "打开 COUIGuideDialog",
                    onClick = {
                        if (session != null) show = true else status = "非 ColorOS 17，无法弹出原组件"
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("毛玻璃模糊材质", blurBg, { blurBg = it })
            }

            CouiGuideDialog(
                visible = show,
                pages = pages,
                blurBackground = blurBg,
                onComplete = { status = "引导弹窗：点击开始使用" },
                onSkip = { status = "引导弹窗：已跳过" },
                onDismissRequest = { show = false },
                onError = { status = it.message ?: "引导弹窗打开失败" },
            )
        }
    },

    SampleDemo(
        id = "rotating_dialog",
        title = "旋转加载弹窗",
        apiName = "CouiRotatingDialog",
        suqi8Counterpart = "LoadingDialog (Blur)",
        category = SampleDemoCategory.DialogsSheetsAndMenus,
        registryKeys = listOf("coui-rotating-dialog"),
        keywords = listOf("COUIRotatingDialogBuilder", "loading", "rotating"),
    ) {
        demoPlayground {
            val session = CouiNativeTheme.session
            var show by remember { mutableStateOf(false) }
            var cancelable by rememberSaveable { mutableStateOf(true) }
            var blurBg by rememberSaveable { mutableStateOf(true) }
            var status by rememberSaveable { mutableStateOf("点击打开 COUIRotatingDialogBuilder 加载弹窗") }

            DemoPlaygroundPreview(caption = status) {
                CouiButton(
                    text = "打开 COUIRotatingDialog",
                    onClick = {
                        if (session != null) show = true else status = "非 ColorOS 17，无法弹出原组件"
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("显示取消按钮", cancelable, { cancelable = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("毛玻璃模糊材质", blurBg, { blurBg = it }, cardPosition = CouiCardPosition.Tail)
            }

            CouiRotatingDialog(
                visible = show,
                title = "系统加载",
                message = "正在处理系统配置…",
                cancelText = if (cancelable) "取消" else null,
                blurBackground = blurBg,
                onCancelClick = { status = "旋转加载弹窗：已取消" },
                onDismissRequest = { show = false },
                onError = { status = it.message ?: "旋转加载弹窗打开失败" },
            )
        }
    },

    SampleDemo(
        id = "bottom_sheet",
        title = "底部面板",
        apiName = "CouiBottomSheet",
        suqi8Counterpart = "OverlayBottomSheet / WindowBottomSheet",
        category = SampleDemoCategory.DialogsSheetsAndMenus,
        registryKeys = listOf("coui-bottom-sheet"),
        keywords = listOf("COUIBottomSheetDialog", "sheet", "panel"),
    ) {
        demoPlayground {
            val session = CouiNativeTheme.session
            val palette = LocalSamplePalette.current
            var show by remember { mutableStateOf(false) }
            var showActionSheet by remember { mutableStateOf(false) }
            var blurBg by rememberSaveable { mutableStateOf(true) }
            var showInMaxHeight by rememberSaveable { mutableStateOf(false) }
            var status by rememberSaveable { mutableStateOf("点击打开原生 COUIBottomSheetDialog 或毛玻璃底部操作面板") }
            val actionItems = remember { listOf("数字密码", "混合密码", "图案密码") }

            DemoPlaygroundPreview(caption = status) {
                CouiButton(
                    text = "弹出 COUIBottomSheetDialog",
                    onClick = {
                        if (session != null) show = true else status = "非 ColorOS 17，无法弹出原组件"
                    },
                )
                CouiButton(
                    text = "弹出毛玻璃底部操作面板（选择密码类型）",
                    onClick = {
                        if (session != null) showActionSheet = true else status = "非 ColorOS 17，无法弹出原组件"
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("毛玻璃模糊材质", blurBg, { blurBg = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("最大高度展开 (isShowInMaxHeight)", showInMaxHeight, { showInMaxHeight = it }, cardPosition = CouiCardPosition.Tail)
            }

            CouiBottomSheet(
                visible = show,
                blurBackground = blurBg,
                isShowInMaxHeight = showInMaxHeight,
                onDismissRequest = {
                    show = false
                    status = "面板已关闭"
                },
                contentViewFactory = { s ->
                    Result.success(
                        TextView(s.context).apply {
                            text = "ColorOS 17 COUIBottomSheetDialog 内容视图\n由 Settings 包上下文安全构建。"
                            setPadding(64, 72, 64, 96)
                            textSize = 15f
                            gravity = Gravity.START
                            setTextColor(palette.labelPrimary.toArgb())
                        },
                    )
                },
                onError = { status = it.message ?: "底部面板打开失败" },
            )
            CouiBottomActionSheet(
                visible = showActionSheet,
                title = "选择密码类型",
                items = actionItems,
                cancelText = "取消",
                recommendCancel = true,
                blurBackground = blurBg,
                onSelected = { idx -> status = "选择了：${actionItems[idx]}" },
                onCancelClick = { status = "已取消操作面板" },
                onDismissRequest = { showActionSheet = false },
                onError = { status = it.message ?: "毛玻璃底部操作面板打开失败" },
            )
        }
    },

    SampleDemo(
        id = "list_bottom_sheet",
        title = "列表底部面板",
        apiName = "CouiListBottomSheet",
        suqi8Counterpart = "OverlayBottomSheet + List",
        category = SampleDemoCategory.DialogsSheetsAndMenus,
        registryKeys = listOf("coui-list-bottom-sheet"),
        keywords = listOf("COUIListBottomSheetDialog", "listsheet"),
    ) {
        demoPlayground {
            val session = CouiNativeTheme.session
            var show by remember { mutableStateOf(false) }
            var withSummaries by rememberSaveable { mutableStateOf(true) }
            var blurBg by rememberSaveable { mutableStateOf(true) }
            var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
            var status by rememberSaveable { mutableStateOf("当前选中：智能刷新率") }
            val items = remember { listOf("智能刷新率", "120Hz 高刷新率", "60Hz 标准刷新率") }
            val summaries = remember {
                listOf("根据画面内容自动调整帧率", "始终优先流畅度体验", "降低功耗延长续航")
            }

            DemoPlaygroundPreview(caption = status) {
                CouiButton(
                    text = "弹出 COUIListBottomSheetDialog",
                    onClick = {
                        if (session != null) show = true else status = "非 ColorOS 17，无法弹出原组件"
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("显示副标题说明", withSummaries, { withSummaries = it }, cardPosition = CouiCardPosition.Head)
                SampleSwitchRow("毛玻璃模糊材质", blurBg, { blurBg = it }, cardPosition = CouiCardPosition.Tail)
            }

            CouiListBottomSheet(
                visible = show,
                title = "屏幕刷新率",
                items = items,
                selectedIndex = selectedIndex,
                summaries = if (withSummaries) summaries else null,
                blurBackground = blurBg,
                onSelected = { idx ->
                    selectedIndex = idx
                    status = "当前选中：${items[idx]}"
                },
                onDismissRequest = { show = false },
                onError = { status = it.message ?: "列表面板打开失败" },
            )
        }
    },

    SampleDemo(
        id = "popup_menu",
        title = "下拉弹出菜单",
        apiName = "CouiPopupMenu",
        suqi8Counterpart = "OverlayDropdownMenu / WindowDropdownMenu",
        category = SampleDemoCategory.DialogsSheetsAndMenus,
        registryKeys = listOf("coui-popup-menu"),
        keywords = listOf("COUIPopupMenu", "menu", "dropdown"),
    ) {
        demoPlayground {
            val session = CouiNativeTheme.session
            var anchorView by remember { mutableStateOf<View?>(null) }
            val palette = LocalSamplePalette.current
            val shareIcon = rememberTintedDrawable(R.drawable.ic_coui_share, palette.labelPrimary.toArgb())
            val editIcon = rememberTintedDrawable(R.drawable.ic_coui_edit, palette.labelPrimary.toArgb())
            var expanded by remember { mutableStateOf(false) }
            var pinned by rememberSaveable { mutableStateOf(true) }
            var blurBg by rememberSaveable { mutableStateOf(true) }
            var lastAction by rememberSaveable { mutableStateOf("点击下方按钮挂载 COUIPopupMenu") }
            val menuItems = remember(shareIcon, editIcon, pinned) {
                listOf(
                    CouiMenuItem(1, "编辑条目", icon = editIcon),
                    CouiMenuItem(2, "分享配置", icon = shareIcon),
                    CouiMenuItem(3, "置顶显示", checkable = true, checked = pinned),
                    CouiMenuItem(4, "禁用项", enabled = false),
                )
            }

            DemoPlaygroundPreview(caption = lastAction) {
                CouiButton(
                    text = "打开 COUIPopupMenu",
                    onViewCreated = { anchorView = it },
                    onClick = {
                        if (session != null && anchorView != null) {
                            expanded = true
                        } else {
                            lastAction = "非 ColorOS 17，无法弹出原组件"
                        }
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("毛玻璃模糊背景", blurBg, { blurBg = it })
            }

            CouiPopupMenu(
                expanded = expanded,
                anchorView = anchorView,
                items = menuItems,
                blurBackground = blurBg,
                onItemClick = { id ->
                    if (id == 3) pinned = !pinned
                    val title = menuItems.firstOrNull { it.id == id }?.title ?: id.toString()
                    lastAction = "菜单点击：$title (id=$id)"
                    expanded = false
                },
                onDismissRequest = { expanded = false },
                onError = { lastAction = it.message ?: "PopupMenu 失败" },
            )
        }
    },

    SampleDemo(
        id = "popup_list_window",
        title = "列表弹出浮窗",
        apiName = "CouiPopupListWindow",
        suqi8Counterpart = "OverlayListPopup / WindowListPopup",
        category = SampleDemoCategory.DialogsSheetsAndMenus,
        registryKeys = listOf("coui-popup-list-window"),
        keywords = listOf("COUIPopupListWindow", "listpopup"),
    ) {
        demoPlayground {
            val session = CouiNativeTheme.session
            var anchorView by remember { mutableStateOf<View?>(null) }
            val palette = LocalSamplePalette.current
            val addIcon = rememberTintedDrawable(R.drawable.ic_coui_add, palette.labelPrimary.toArgb())
            val delIcon = rememberTintedDrawable(R.drawable.ic_coui_delete, palette.labelPrimary.toArgb())
            var expanded by remember { mutableStateOf(false) }
            var selectedId by rememberSaveable { mutableIntStateOf(1) }
            var blurBg by rememberSaveable { mutableStateOf(true) }
            var lastAction by rememberSaveable { mutableStateOf("支持描述副标题、勾选状态与红点") }
            val listItems = remember(addIcon, delIcon, selectedId) {
                listOf(
                    CouiMenuItem(1, "按名称排序", description = "A -> Z", checkable = true, checked = selectedId == 1),
                    CouiMenuItem(2, "新建分组", description = "带原生图标与红点", icon = addIcon, redDotCount = 2),
                    CouiMenuItem(3, "批量删除", icon = delIcon),
                )
            }

            DemoPlaygroundPreview(caption = lastAction) {
                CouiButton(
                    text = "打开 COUIPopupListWindow",
                    onViewCreated = { anchorView = it },
                    onClick = {
                        if (session != null && anchorView != null) {
                            expanded = true
                        } else {
                            lastAction = "非 ColorOS 17，无法弹出原组件"
                        }
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("毛玻璃模糊背景", blurBg, { blurBg = it })
            }

            CouiPopupListWindow(
                expanded = expanded,
                anchorView = anchorView,
                items = listItems,
                blurBackground = blurBg,
                onItemClick = { id ->
                    selectedId = id
                    val title = listItems.firstOrNull { it.id == id }?.title ?: id.toString()
                    lastAction = "浮窗选择：$title"
                    expanded = false
                },
                onDismissRequest = { expanded = false },
                onError = { lastAction = it.message ?: "PopupListWindow 失败" },
            )
        }
    },

    SampleDemo(
        id = "context_click_menu",
        title = "上下文与点选菜单",
        apiName = "CouiContextMenu / ClickSelectMenu",
        suqi8Counterpart = "ContextMenu / ClickSelectMenu (Blur)",
        category = SampleDemoCategory.DialogsSheetsAndMenus,
        registryKeys = listOf("coui-context-menu", "coui-click-select-menu"),
        keywords = listOf("COUIContextMenu", "COUIClickSelectMenu", "context", "clickselect"),
    ) {
        demoPlayground {
            val session = CouiNativeTheme.session
            val palette = LocalSamplePalette.current
            val copyIcon = rememberTintedDrawable(R.drawable.ic_coui_edit, palette.labelPrimary.toArgb())
            val shareIcon = rememberTintedDrawable(R.drawable.ic_coui_share, palette.labelPrimary.toArgb())
            var contextAnchor by remember { mutableStateOf<View?>(null) }
            var clickAnchor by remember { mutableStateOf<View?>(null) }
            var contextExpanded by remember { mutableStateOf(false) }
            var clickExpanded by remember { mutableStateOf(false) }
            var blurBg by rememberSaveable { mutableStateOf(true) }
            var lastAction by rememberSaveable { mutableStateOf("点击下方按钮分别呼出 COUIContextMenu 与 COUIClickSelectMenu") }
            val items = remember(copyIcon, shareIcon) {
                listOf(
                    CouiMenuItem(1, "复制链接", icon = copyIcon),
                    CouiMenuItem(2, "系统分享", icon = shareIcon),
                    CouiMenuItem(3, "添加收藏", description = "带毛玻璃模糊背景"),
                )
            }

            DemoPlaygroundPreview(caption = lastAction) {
                CouiButton(
                    text = "打开 COUIContextMenu",
                    onViewCreated = { contextAnchor = it },
                    onClick = {
                        if (session != null && contextAnchor != null) {
                            contextExpanded = true
                        } else {
                            lastAction = "非 ColorOS 17，无法弹出原组件"
                        }
                    },
                )
                CouiButton(
                    text = "打开 COUIClickSelectMenu",
                    onViewCreated = { clickAnchor = it },
                    onClick = {
                        if (session != null && clickAnchor != null) {
                            clickExpanded = true
                        } else {
                            lastAction = "非 ColorOS 17，无法弹出原组件"
                        }
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("毛玻璃模糊背景", blurBg, { blurBg = it })
            }

            CouiContextMenu(
                expanded = contextExpanded,
                anchorView = contextAnchor,
                items = items,
                blurBackground = blurBg,
                onItemClick = { id ->
                    lastAction = "ContextMenu 选择：${items.firstOrNull { it.id == id }?.title ?: id}"
                    contextExpanded = false
                },
                onDismissRequest = { contextExpanded = false },
                onError = { lastAction = it.message ?: "ContextMenu 失败" },
            )
            CouiClickSelectMenu(
                expanded = clickExpanded,
                anchorView = clickAnchor,
                items = items,
                blurBackground = blurBg,
                onItemClick = { id ->
                    lastAction = "ClickSelectMenu 选择：${items.firstOrNull { it.id == id }?.title ?: id}"
                    clickExpanded = false
                },
                onDismissRequest = { clickExpanded = false },
                onError = { lastAction = it.message ?: "ClickSelectMenu 失败" },
            )
        }
    },

    SampleDemo(
        id = "advanced_popup_list",
        title = "独立与旋转弹出浮窗",
        apiName = "CouiIsolated / RotatingPopupListWindow",
        suqi8Counterpart = "Isolated / RotatingListPopup (Blur)",
        category = SampleDemoCategory.DialogsSheetsAndMenus,
        registryKeys = listOf("coui-isolated-popup-list", "coui-rotating-popup-list"),
        keywords = listOf("COUIIsolatedPopupListWindow", "COUIRotatingPopupListWindow", "isolated", "rotating"),
    ) {
        demoPlayground {
            val session = CouiNativeTheme.session
            var isolatedAnchor by remember { mutableStateOf<View?>(null) }
            var rotatingAnchor by remember { mutableStateOf<View?>(null) }
            var isolatedExpanded by remember { mutableStateOf(false) }
            var rotatingExpanded by remember { mutableStateOf(false) }
            var blurBg by rememberSaveable { mutableStateOf(true) }
            var lastAction by rememberSaveable { mutableStateOf("支持独立浮窗与横竖屏旋转适配浮窗") }
            val items = remember {
                listOf(
                    CouiMenuItem(1, "标准布局", description = "自适应屏幕可用边界"),
                    CouiMenuItem(2, "高清模糊材质", redDotCount = 1),
                    CouiMenuItem(3, "导出配置"),
                )
            }

            DemoPlaygroundPreview(caption = lastAction) {
                CouiButton(
                    text = "打开 COUIIsolatedPopupListWindow",
                    onViewCreated = { isolatedAnchor = it },
                    onClick = {
                        if (session != null && isolatedAnchor != null) {
                            isolatedExpanded = true
                        } else {
                            lastAction = "非 ColorOS 17，无法弹出原组件"
                        }
                    },
                )
                CouiButton(
                    text = "打开 COUIRotatingPopupListWindow",
                    onViewCreated = { rotatingAnchor = it },
                    onClick = {
                        if (session != null && rotatingAnchor != null) {
                            rotatingExpanded = true
                        } else {
                            lastAction = "非 ColorOS 17，无法弹出原组件"
                        }
                    },
                )
            }
            DemoPlaygroundControls {
                SampleSwitchRow("毛玻璃模糊背景", blurBg, { blurBg = it })
            }

            CouiIsolatedPopupListWindow(
                expanded = isolatedExpanded,
                anchorView = isolatedAnchor,
                items = items,
                blurBackground = blurBg,
                onItemClick = { id ->
                    lastAction = "IsolatedPopup 选择：${items.firstOrNull { it.id == id }?.title ?: id}"
                    isolatedExpanded = false
                },
                onDismissRequest = { isolatedExpanded = false },
                onError = { lastAction = it.message ?: "IsolatedPopupListWindow 失败" },
            )
            CouiRotatingPopupListWindow(
                expanded = rotatingExpanded,
                anchorView = rotatingAnchor,
                items = items,
                blurBackground = blurBg,
                onItemClick = { id ->
                    lastAction = "RotatingPopup 选择：${items.firstOrNull { it.id == id }?.title ?: id}"
                    rotatingExpanded = false
                },
                onDismissRequest = { rotatingExpanded = false },
                onError = { lastAction = it.message ?: "RotatingPopupListWindow 失败" },
            )
        }
    },

    // 7. Progress & Feedback
    SampleDemo(
        id = "horizontal_progress",
        title = "水平进度条",
        apiName = "CouiHorizontalProgressBar",
        suqi8Counterpart = "LinearProgressIndicator",
        category = SampleDemoCategory.ProgressAndFeedback,
        registryKeys = listOf("coui-horizontal-progress"),
        keywords = listOf("COUIHorizontalProgressBar", "progress"),
    ) {
        demoPlayground {
            var progress by rememberSaveable { mutableIntStateOf(62) }

            DemoPlaygroundPreview(caption = "当前进度：$progress%") {
                CouiHorizontalProgressBar(progress = progress, max = 100)
                CouiSlider(value = progress, max = 100, onValueChange = { progress = it })
            }
        }
    },

    SampleDemo(
        id = "circular_progress",
        title = "环形进度条",
        apiName = "CouiCircularProgressBar",
        suqi8Counterpart = "CircularProgressIndicator",
        category = SampleDemoCategory.ProgressAndFeedback,
        registryKeys = listOf("coui-circular-progress"),
        keywords = listOf("COUICircularProgressBar", "circular"),
    ) {
        demoPlayground {
            var progress by rememberSaveable { mutableIntStateOf(48) }

            DemoPlaygroundPreview(caption = "环形进度：$progress%") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CouiCircularProgressBar(progress = progress, max = 100)
                }
                CouiSlider(value = progress, max = 100, onValueChange = { progress = it })
            }
        }
    },

    SampleDemo(
        id = "loading_view",
        title = "加载指示器",
        apiName = "CouiLoadingView",
        suqi8Counterpart = "InfiniteProgressIndicator",
        category = SampleDemoCategory.ProgressAndFeedback,
        registryKeys = listOf("coui-loading-view"),
        keywords = listOf("COUILoadingView", "spinner", "loading"),
    ) {
        demoPlayground {
            var sizeIndex by rememberSaveable { mutableIntStateOf(1) }
            val currentSize = CouiLoadingSize.entries[sizeIndex]

            DemoPlaygroundPreview(caption = "当前尺寸：${currentSize.name}") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CouiLoadingView(size = currentSize)
                }
            }
            DemoPlaygroundControls {
                SampleListRow(
                    title = "指示器尺寸",
                    entries = listOf("小 (Small)", "中 (Medium)", "大 (Large)"),
                    selectedIndex = sizeIndex,
                    onSelected = { sizeIndex = it },
                )
            }
        }
        demoVariant(key = "loading_all_sizes", title = "三档尺寸同屏对比") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CouiLoadingView(size = CouiLoadingSize.Small)
                CouiLoadingView(size = CouiLoadingSize.Medium)
                CouiLoadingView(size = CouiLoadingSize.Large)
            }
        }
    },

    SampleDemo(
        id = "comp_progress",
        title = "复合加载提示",
        apiName = "CouiCompProgressIndicator",
        suqi8Counterpart = "CompProgressIndicator",
        category = SampleDemoCategory.ProgressAndFeedback,
        registryKeys = listOf("coui-comp-progress"),
        keywords = listOf("COUICompProgressIndicator", "loading"),
    ) {
        demoPlayground {
            var showTips by rememberSaveable { mutableStateOf(true) }
            var layoutMode by rememberSaveable { mutableIntStateOf(0) }
            val modeLabels = remember { listOf("大图垂直文字", "小图水平文字") }
            val resolvedType = when {
                !showTips && layoutMode == 0 -> 0
                !showTips -> 1
                layoutMode == 0 -> 3
                else -> 2
            }

            DemoPlaygroundPreview {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CouiCompProgressIndicator(
                        tips = if (showTips) "正在同步系统数据…" else null,
                        loadingType = resolvedType,
                    )
                }
            }
            DemoPlaygroundControls {
                SampleSwitchRow("显示提示语 (tips)", showTips, { showTips = it }, cardPosition = CouiCardPosition.Head)
                SampleListRow(
                    title = "布局模式",
                    entries = modeLabels,
                    selectedIndex = layoutMode,
                    onSelected = { layoutMode = it },
                    cardPosition = CouiCardPosition.Tail,
                )
            }
        }
    },

    SampleDemo(
        id = "install_load_progress",
        title = "安装进度按钮",
        apiName = "CouiInstallLoadProgress",
        suqi8Counterpart = "InstallLoadProgress",
        category = SampleDemoCategory.ProgressAndFeedback,
        registryKeys = listOf("coui-install-load-progress"),
        keywords = listOf("COUIInstallLoadProgress", "download", "install"),
    ) {
        demoPlayground {
            var stateIndex by rememberSaveable { mutableIntStateOf(1) }
            var progress by rememberSaveable { mutableIntStateOf(55) }
            val state = CouiInstallProgressState.entries[stateIndex]

            DemoPlaygroundPreview(caption = "状态：${state.name} · 进度：$progress%") {
                CouiInstallLoadProgress(
                    text = when (state) {
                        CouiInstallProgressState.Default -> "安装"
                        CouiInstallProgressState.Downloading -> "下载中 $progress%"
                        CouiInstallProgressState.Paused -> "已暂停"
                        CouiInstallProgressState.Failed -> "重试"
                        CouiInstallProgressState.Gift -> "领取"
                    },
                    progress = progress,
                    max = 100,
                    state = state,
                    onClick = {
                        stateIndex = if (state == CouiInstallProgressState.Downloading) 2 else 1
                    },
                )
                CouiSlider(value = progress, max = 100, onValueChange = { progress = it })
            }
            DemoPlaygroundControls {
                SampleListRow(
                    title = "安装状态",
                    entries = listOf("默认", "下载中", "已暂停", "失败重试", "礼包态"),
                    selectedIndex = stateIndex,
                    onSelected = { stateIndex = it },
                )
            }
        }
    },

    SampleDemo(
        id = "hint_red_dot",
        title = "红点徽标",
        apiName = "CouiHintRedDot",
        suqi8Counterpart = "Badge",
        category = SampleDemoCategory.ProgressAndFeedback,
        registryKeys = listOf("coui-hint-red-dot"),
        keywords = listOf("COUIHintRedDot", "badge", "reddot"),
    ) {
        demoPlayground {
            var modeIndex by rememberSaveable { mutableIntStateOf(2) }
            var count by rememberSaveable { mutableIntStateOf(9) }
            val mode = CouiRedDotMode.entries[modeIndex]

            DemoPlaygroundPreview(caption = "模式：${mode.name} · 数值：$count") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CouiHintRedDot(mode = mode, count = count)
                }
                CouiSlider(value = count, max = 99, onValueChange = { count = it })
            }
            DemoPlaygroundControls {
                SampleListRow(
                    title = "红点样式 (CouiRedDotMode)",
                    entries = listOf("隐藏", "纯红点", "数字红点", "导航数字红点", "描边红点", "描边数字红点"),
                    selectedIndex = modeIndex,
                    onSelected = { modeIndex = it },
                )
            }
        }
        demoVariant(key = "reddot_gallery", title = "全模式一览") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CouiHintRedDot(mode = CouiRedDotMode.DotOnly)
                CouiHintRedDot(mode = CouiRedDotMode.WithNumber, count = 5)
                CouiHintRedDot(mode = CouiRedDotMode.NavigationNumber, count = 99)
                CouiHintRedDot(mode = CouiRedDotMode.WithNumberStroke, count = 12)
            }
        }
    },

    SampleDemo(
        id = "card_view",
        title = "系统卡片容器",
        apiName = "CouiCardView",
        suqi8Counterpart = "Card",
        category = SampleDemoCategory.ProgressAndFeedback,
        registryKeys = listOf("coui-card-view"),
        keywords = listOf("COUICardView", "card"),
    ) {
        demoPlayground {
            var radiusPx by rememberSaveable { mutableIntStateOf(36) }
            var elevationPx by rememberSaveable { mutableIntStateOf(6) }

            DemoPlaygroundPreview(caption = "圆角=${radiusPx}px · 阴影高度=${elevationPx}px") {
                CouiCardView(
                    cornerRadiusPx = radiusPx.toFloat(),
                    elevationPx = elevationPx.toFloat(),
                ) { ctx ->
                    TextView(ctx).apply {
                        text = "由 Settings 包上下文构建的 COUICardView 容器。\n内部承载原生 View 内容，圆角与阴影按系统主题绘制。"
                        setPadding(48, 42, 48, 42)
                        textSize = 14f
                    }
                }
                CouiSlider(value = radiusPx, max = 72, onValueChange = { radiusPx = it })
            }
            DemoPlaygroundControls {
                SampleListRow(
                    title = "阴影高度 (elevationPx)",
                    entries = listOf("0 px", "6 px", "16 px"),
                    selectedIndex = when (elevationPx) {
                        0 -> 0
                        6 -> 1
                        else -> 2
                    },
                    onSelected = { elevationPx = listOf(0, 6, 16)[it] },
                )
            }
        }
    },

    SampleDemo(
        id = "native_feedback",
        title = "提示条与气泡",
        apiName = "CouiNativeFeedback",
        suqi8Counterpart = "Snackbar / NotificationSnackbar / Tooltip",
        category = SampleDemoCategory.ProgressAndFeedback,
        registryKeys = listOf("coui-snackbar", "coui-notification-snackbar", "coui-tooltips"),
        keywords = listOf("COUISnackBar", "COUINotificationSnackBar", "COUIToolTips", "snackbar", "tooltip"),
    ) {
        demoPlayground {
            val session = CouiNativeTheme.session
            val anchorView = LocalView.current
            var status by rememberSaveable { mutableStateOf("点击下方原生按钮触发系统 Snackbar / Tooltip") }

            DemoPlaygroundPreview(caption = status) {
                CouiButton(
                    text = "显示 COUISnackBar",
                    onClick = {
                        if (session == null) {
                            status = "非 ColorOS 17，无法弹出原组件"
                        } else {
                            CouiNativeFeedback.showSnackbar(
                                session = session,
                                anchorView = anchorView,
                                message = "ColorOS 17 原生 COUISnackBar",
                                actionText = "撤销",
                                onAction = { status = "Snackbar：点击了“撤销”" },
                            ).onSuccess { status = "已显示 COUISnackBar" }
                                .onFailure { status = it.message ?: "Snackbar 失败" }
                        }
                    },
                )
                CouiButton(
                    text = "显示 COUINotificationSnackBar",
                    onClick = {
                        if (session == null) {
                            status = "非 ColorOS 17，无法弹出原组件"
                        } else {
                            CouiNativeFeedback.showNotificationSnackbar(
                                session = session,
                                anchorView = anchorView,
                                title = "系统通知提示",
                                subtitle = "来自 COUINotificationSnackBar 的实时横幅",
                                onButtonClick = { status = "NotificationSnackBar：点击了操作按钮" },
                            ).onSuccess { status = "已显示 COUINotificationSnackBar" }
                                .onFailure { status = it.message ?: "NotificationSnackBar 失败" }
                        }
                    },
                )
                CouiButton(
                    text = "显示 COUIToolTips",
                    onClick = {
                        if (session == null) {
                            status = "非 ColorOS 17，无法弹出原组件"
                        } else {
                            CouiNativeFeedback.showTooltip(
                                session = session,
                                anchorView = anchorView,
                                content = "这是系统 COUIToolTips 引导气泡",
                            ).onSuccess { status = "已显示 COUIToolTips" }
                                .onFailure { status = it.message ?: "ToolTips 失败" }
                        }
                    },
                )
            }
        }
    },
)
