package dev.liquidglass.coui

import android.view.View
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Interactive gallery showcasing all declarative [dev.liquidglass.coui] components.
 * Renders real ColorOS 17 Settings system components when available, and surfaces explicit
 * unavailable status without emulating COUI widgets in Compose.
 */
@Composable
fun CouiCatalogGallery(
    modifier: Modifier = Modifier,
    dark: Boolean = isSystemInDarkTheme(),
    onBack: (() -> Unit)? = null,
) {
    CouiNativeTheme(dark = dark) {
        val pageBg = if (dark) Color.Black else Color(0xFFF2F2F7)
        val cardBg = if (dark) Color(0xFF1C1C1E) else Color.White
        val label = if (dark) Color.White else Color.Black
        val secondary = if (dark) Color(0x99EBEBF5) else Color(0x993C3C43)
        val sessionState = CouiNativeTheme.sessionState
        var selectedCategory by remember { mutableStateOf(CouiComponentCategory.ButtonsAndText) }
        var lastEvent by remember { mutableStateOf("等待交互事件") }
        val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(pageBg)
                .verticalScroll(rememberScrollState())
                .padding(top = topInset + 12.dp, bottom = 32.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onBack != null) {
                    TextButton(onClick = onBack) { Text("返回", color = label) }
                }
                Text("COUI 系统组件库", color = label, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            }

            when (sessionState) {
                is CouiSessionState.Loading -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator()
                    Text("正在探测 ColorOS 17 设置包…", color = secondary)
                }
                is CouiSessionState.Ready -> Text(
                    "已连接系统设置 ${sessionState.session.settingsVersion} · " +
                        "共 ${CouiNativeComponentRegistry.entries.size} 个声明式组件",
                    color = secondary,
                    fontSize = 13.sp,
                )
                is CouiSessionState.Unavailable -> Text(
                    "无法调用原组件（仅展示不可用状态，不做仿制绘制）：\n${sessionState.message}",
                    color = MaterialTheme.colors.error,
                    fontSize = 13.sp,
                )
            }

            Text("最近回调：$lastEvent", color = label, fontSize = 13.sp)

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CouiComponentCategory.entries.forEach { category ->
                    val active = category == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) Color(0xFF0A84FF) else cardBg)
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = category.title,
                            color = if (active) Color.White else label,
                            fontSize = 13.sp,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(cardBg)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                CategoryDemoContent(selectedCategory) { lastEvent = it }
            }
        }
    }
}

@Composable
private fun CategoryDemoContent(
    category: CouiComponentCategory,
    onEvent: (String) -> Unit,
) {
    val hostContext = LocalContext.current
    val hostView = LocalView.current
    val session = CouiNativeTheme.session
    val sampleIcon = remember(hostContext) {
        hostContext.getDrawable(android.R.drawable.ic_menu_compass)
    }

    when (category) {
        CouiComponentCategory.ButtonsAndText -> {
            var loading by remember { mutableStateOf(false) }
            CouiText("COUITextView 标题文本")
            CouiMarqueeText("COUIMarqueeTextView 跑马灯长文本示例 —— 直接调用系统组件")
            CouiButton(text = "COUIButton 点击", onClick = { onEvent("COUIButton clicked") })
            CouiLoadingButton(
                text = "加载状态切换",
                loading = loading,
                loadingText = "加载中",
                onClick = {
                    loading = !loading
                    onEvent("COUILoadingButton loading=$loading")
                },
            )
            if (sampleIcon != null) {
                CouiFloatingActionButton(
                    contentDescription = "FAB",
                    icon = sampleIcon,
                    onClick = { onEvent("COUIFloatingButton clicked") },
                )
            }
        }

        CouiComponentCategory.TogglesAndSelection -> {
            var swChecked by remember { mutableStateOf(true) }
            var checkState by remember { mutableStateOf(CouiCheckState.Unchecked) }
            var chipChecked by remember { mutableStateOf(true) }
            var groupSelected by remember { mutableStateOf(setOf(1)) }
            var segIndex by remember { mutableIntStateOf(0) }
            CouiSwitch(checked = swChecked, onCheckedChange = {
                swChecked = it
                onEvent("COUISwitch=$it")
            })
            CouiCheckbox(state = checkState, onStateChange = {
                checkState = it
                onEvent("COUICheckBox=$it")
            })
            CouiChip(text = "单个 Chip", checked = chipChecked, onCheckedChange = {
                chipChecked = it
                onEvent("COUIChip=$it")
            })
            CouiChipGroup(
                items = listOf(
                    CouiChipItem(1, "全部"),
                    CouiChipItem(2, "已开启"),
                    CouiChipItem(3, "未开启"),
                ),
                selectedIds = groupSelected,
                onSelectionChange = {
                    groupSelected = it
                    onEvent("COUIChipGroup=$it")
                },
            )
            CouiSegmentButton(
                segments = listOf("首页", "发现", "设置"),
                selectedIndex = segIndex,
                onSelectedIndexChange = {
                    segIndex = it
                    onEvent("COUISegmentButtonLayout=$it")
                },
            )
        }

        CouiComponentCategory.SlidersAndStepper -> {
            var slider by remember { mutableIntStateOf(40) }
            var section by remember { mutableIntStateOf(2) }
            var intent by remember { mutableIntStateOf(55) }
            var step by remember { mutableIntStateOf(5) }
            CouiSlider(value = slider, onValueChange = { slider = it }, onValueChangeFinished = {
                onEvent("COUISeekBar=$slider")
            })
            CouiSectionSlider(value = section, sections = 5, onValueChange = { section = it }, onValueChangeFinished = {
                onEvent("COUISectionSeekBar=$section")
            })
            CouiIntentSlider(value = intent, onValueChange = { intent = it }, onValueChangeFinished = {
                onEvent("COUIIntentSeekBar=$intent")
            })
            CouiStepper(value = step, min = 0, max = 10, onValueChange = {
                step = it
                onEvent("COUIStepperView=$it")
            })
        }

        CouiComponentCategory.InputsAndSearch -> {
            var text by remember { mutableStateOf("") }
            var input by remember { mutableStateOf("") }
            var query by remember { mutableStateOf("") }
            var editMode by remember { mutableStateOf(false) }
            CouiTextField(value = text, onValueChange = {
                text = it
                onEvent("COUIEditText=$it")
            }, placeholder = "快捷清除输入框")
            CouiInputView(
                value = input,
                onValueChange = {
                    input = it
                    onEvent("COUIInputView=$it")
                },
                title = "标题",
                placeholder = "带容器输入框",
                maxCount = 40,
            )
            CouiCodeInput(onComplete = { onEvent("COUICodeInputView=$it") })
            CouiSearchBar(
                query = query,
                onQueryChange = {
                    query = it
                    onEvent("COUISearchBar=$it")
                },
                placeholder = "搜索系统组件",
                editState = editMode,
                onStateChange = { editMode = it },
            )
        }

        CouiComponentCategory.NavigationAndBars -> {
            var navId by remember { mutableIntStateOf(1) }
            var tabIdx by remember { mutableIntStateOf(0) }
            val navItems = remember(sampleIcon) {
                listOf(
                    CouiNavItem(1, "首页", sampleIcon),
                    CouiNavItem(2, "发现", sampleIcon, redDotMode = 1),
                    CouiNavItem(3, "设置", sampleIcon),
                )
            }
            val actions = remember(sampleIcon) {
                listOf(
                    CouiToolbarAction(1, "复制", sampleIcon),
                    CouiToolbarAction(2, "分享", sampleIcon),
                )
            }
            CouiToolbar(
                title = "COUIToolbar",
                subtitle = "副标题",
                actions = actions,
                onActionClick = { onEvent("Toolbar action=$it") },
            )
            CouiTabRow(tabs = listOf("标签一", "标签二", "标签三"), selectedIndex = tabIdx, onSelectedIndexChange = {
                tabIdx = it
                onEvent("COUITabLayout=$it")
            })
            CouiFloatingNavigationBar(items = navItems, selectedId = navId, onSelected = {
                navId = it
                onEvent("COUIBottomFloatingNavigationBar=$it")
            })
            CouiFloatingToolbar(actions = actions, onActionClick = {
                onEvent("COUIBottomFloatingToolbar=$it")
            })
        }

        CouiComponentCategory.Pickers -> {
            var num by remember { mutableIntStateOf(24) }
            var date by remember { mutableStateOf(Triple(2026, 11, 2)) }
            CouiNumberPicker(value = num, minValue = 0, maxValue = 59, onValueChange = {
                num = it
                onEvent("COUINumberPicker=$it")
            })
            CouiDatePicker(year = date.first, month = date.second, dayOfMonth = date.third, onDateChanged = { y, m, d ->
                date = Triple(y, m, d)
                onEvent("COUIDatePicker=$y/${m + 1}/$d")
            })
        }

        CouiComponentCategory.ProgressAndFeedback -> {
            var installProgress by remember { mutableIntStateOf(45) }
            CouiHorizontalProgressBar(progress = 65)
            CouiCircularProgressBar(progress = 72)
            CouiLoadingView(size = CouiLoadingSize.Medium)
            CouiCompProgressIndicator(tips = "正在处理")
            CouiInstallLoadProgress(
                text = "下载 $installProgress%",
                progress = installProgress,
                state = CouiInstallProgressState.Downloading,
                onClick = {
                    installProgress = (installProgress + 15) % 105
                    onEvent("COUIInstallLoadProgress=$installProgress")
                },
            )
            CouiHintRedDot(mode = CouiRedDotMode.WithNumber, count = 8)
            CouiButton(text = "弹出 COUISnackBar", onClick = {
                session?.let { s ->
                    CouiNativeFeedback.showSnackbar(s, hostView, "来自系统 COUISnackBar 的提示")
                        .onSuccess { onEvent("COUISnackBar shown") }
                        .onFailure { onEvent(it.message ?: "error") }
                }
            })
        }

        CouiComponentCategory.DialogsSheetsAndMenus -> {
            var showAlert by remember { mutableStateOf(false) }
            var showSingle by remember { mutableStateOf(false) }
            var showSheet by remember { mutableStateOf(false) }
            var showListSheet by remember { mutableStateOf(false) }
            var selectedIdx by remember { mutableIntStateOf(0) }
            var showPopup by remember { mutableStateOf(false) }
            var anchorView by remember { mutableStateOf<View?>(null) }

            CouiButton(text = "打开确认弹窗 (COUIAlertDialogBuilder)", onClick = { showAlert = true })
            CouiButton(text = "打开单选弹窗", onClick = { showSingle = true })
            CouiButton(text = "打开底部面板 (COUIBottomSheetDialog)", onClick = { showSheet = true })
            CouiButton(text = "打开列表底部面板 (COUIListBottomSheetDialog)", onClick = { showListSheet = true })
            CouiNativeViewHost(
                componentName = "MenuAnchor",
                factory = { s ->
                    s.runOnUi {
                        (s.constructView("com.coui.appcompat.button.COUIButton") as TextView).apply {
                            text = "打开系统锚点菜单 (COUIPopupMenu)"
                            post { anchorView = this }
                            setOnClickListener { showPopup = true }
                        }
                    }
                },
            )

            CouiAlertDialog(
                visible = showAlert,
                title = "ColorOS 17",
                message = "直接调用系统设置包的 COUIAlertDialogBuilder。",
                positiveText = "确认",
                onPositiveClick = { onEvent("Alert positive") },
                negativeText = "取消",
                onNegativeClick = { onEvent("Alert negative") },
                onDismissRequest = { showAlert = false },
            )
            CouiSingleChoiceDialog(
                visible = showSingle,
                title = "选择模式",
                items = listOf("标准", "高性能", "省电"),
                selectedIndex = selectedIdx,
                onSelected = {
                    selectedIdx = it
                    onEvent("SingleChoice=$it")
                },
                onDismissRequest = { showSingle = false },
            )
            CouiBottomSheet(
                visible = showSheet,
                onDismissRequest = { showSheet = false },
                contentViewFactory = { s ->
                    s.runOnUi {
                        s.constructView("com.coui.appcompat.edittext.COUIInputView").also {
                            s.invokeMethod(it, "setHint", "系统底部面板输入" as CharSequence)
                        }
                    }
                },
            )
            CouiListBottomSheet(
                visible = showListSheet,
                title = "列表底部面板",
                items = listOf("选项 A", "选项 B", "选项 C"),
                selectedIndex = selectedIdx,
                onSelected = {
                    selectedIdx = it
                    onEvent("ListBottomSheet=$it")
                },
                onDismissRequest = { showListSheet = false },
            )
            CouiPopupMenu(
                expanded = showPopup,
                anchorView = anchorView,
                items = listOf(
                    CouiMenuItem(1, "复制"),
                    CouiMenuItem(2, "分享"),
                    CouiMenuItem(3, "删除"),
                ),
                onItemClick = { onEvent("PopupMenu item=$it") },
                onDismissRequest = { showPopup = false },
            )
        }

        CouiComponentCategory.Preferences -> {
            var swPref by remember { mutableStateOf(true) }
            var cbPref by remember { mutableStateOf(false) }
            var markPref by remember { mutableStateOf(true) }
            var stepPref by remember { mutableIntStateOf(3) }
            var listIdx by remember { mutableIntStateOf(0) }
            CouiPreferenceCategory("系统偏好设置分组")
            CouiJumpPreference(
                title = "跳转项 COUIJumpPreference",
                summary = "副标题",
                assignment = "状态",
                onClick = { onEvent("COUIJumpPreference clicked") },
            )
            CouiSwitchPreference(
                title = "开关项 COUISwitchPreference",
                summary = "仅演示，不持久化写入系统设置",
                checked = swPref,
                onCheckedChange = {
                    swPref = it
                    onEvent("COUISwitchPreference=$it")
                },
            )
            CouiCheckboxPreference(
                title = "复选项 COUICheckBoxPreference",
                checked = cbPref,
                onCheckedChange = {
                    cbPref = it
                    onEvent("COUICheckBoxPreference=$it")
                },
            )
            CouiMarkPreference(
                title = "标记项 COUIMarkPreference",
                checked = markPref,
                onCheckedChange = {
                    markPref = it
                    onEvent("COUIMarkPreference=$it")
                },
            )
            CouiStepperPreference(
                title = "步进器项 COUIStepperPreference",
                value = stepPref,
                onValueChange = {
                    stepPref = it
                    onEvent("COUIStepperPreference=$it")
                },
            )
            CouiListPreference(
                title = "列表项 COUIListPreference",
                entries = listOf("自动", "浅色", "深色"),
                selectedIndex = listIdx,
                onSelected = {
                    listIdx = it
                    onEvent("COUIListPreference=$it")
                },
            )
        }
    }
}
