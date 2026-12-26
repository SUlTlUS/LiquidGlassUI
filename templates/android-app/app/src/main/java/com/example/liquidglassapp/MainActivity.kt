package com.example.liquidglassapp

import android.os.Build
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.liquidglass.GlassBackdropProvider
import dev.liquidglass.GlassMenuAction
import dev.liquidglass.GlassMenuMaterialScope
import dev.liquidglass.GlassMorphMenu
import dev.liquidglass.currentGlassHighlight
import dev.liquidglass.ios27.Ios27ListRow
import dev.liquidglass.ios27.Ios27ListSection
import dev.liquidglass.ios27.Ios27PageContent
import dev.liquidglass.ios27.Ios27PageHeader
import dev.liquidglass.ios27.Ios27Tokens
import dev.liquidglass.ios27.LocalIos27ListTypography
import dev.liquidglass.ios27.LocalIos27PageColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.isForceDarkAllowed = false
        setContent {
            AppAppearanceHost(this) {
                CompositionLocalProvider(LocalIos27ListTypography provides AppListTypography) {
                    TemplateMainScreen(this)
                }
            }
        }
    }
}

@Composable
private fun TemplateMainScreen(activity: MainActivity) {
    val dark = isSystemInDarkTheme()
    val appearance = LocalAppAppearance.current

    var settings by remember { mutableStateOf(AppPreferences.load(activity)) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val activeTab = tab.coerceIn(0, TemplateTab.entries.lastIndex)

    var materialMenuOpen by remember { mutableStateOf(false) }
    var materialMenuMounted by remember { mutableStateOf(false) }
    var anchorRect by remember { mutableStateOf(Rect.Zero) }
    var anchorView by remember { mutableStateOf<View?>(null) }
    var modalOrigin by remember { mutableStateOf(Offset.Zero) }

    var inspectorVisible by rememberSaveable { mutableStateOf(false) }
    var resetDialogVisible by remember { mutableStateOf(false) }
    var quickDialogVisible by remember { mutableStateOf(false) }

    val homeScroll = rememberScrollState()
    val featuresScroll = rememberScrollState()
    val settingsScroll = rememberScrollState()

    val selectTab = rememberUpdatedState<(Int) -> Unit> { index ->
        materialMenuOpen = false
        materialMenuMounted = false
        if (index != tab) {
            tab = index
            activity.window.decorView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
    }
    val onTabSelected = remember { { index: Int -> selectTab.value(index) } }

    fun saveSettings(value: TemplateSettings) {
        settings = value
        AppPreferences.save(activity, value)
    }

    DisposableEffect(Unit) {
        val listener: () -> Unit = { settings = AppPreferences.load(activity) }
        AppPreferences.addSettingsListener(listener)
        onDispose { AppPreferences.removeSettingsListener(listener) }
    }

    LaunchedEffect(appearance.native) {
        if (appearance.native != null) materialMenuMounted = false
    }

    AppPageTheme(dark) {
        ConfigureSystemBars(activity, dark)
        TemplatePageScaffold(
            scrollState = when (activeTab) {
                0 -> homeScroll
                1 -> featuresScroll
                else -> settingsScroll
            },
            dark = dark,
            selectedTabIndex = activeTab,
            onTabSelected = onTabSelected,
            onQuickAction = { quickDialogVisible = true },
            modalContent = { backdrop ->
                TemplateInspectorSheet(
                    title = stringResource(R.string.inspector_title),
                    visible = inspectorVisible,
                    dark = dark,
                    backdrop = backdrop,
                    onDismiss = { inspectorVisible = false },
                ) {
                    val colors = LocalIos27PageColors.current
                    val selectedLabel = stringResource(R.string.cd_selected)
                    Ios27ListSection {
                        TemplateListRows(PresetOption.entries) { option ->
                            val checked = PresetOption.fromIndex(settings.optionIndex) == option
                            Ios27ListRow(
                                title = stringResource(option.labelRes),
                                modifier = Modifier.semantics { selected = checked },
                                disclosure = false,
                                onClick = { saveSettings(settings.copy(optionIndex = option.index)) },
                                trailing = {
                                    if (checked) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = selectedLabel,
                                            tint = colors.accent,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                },
                            )
                        }
                    }
                }

                TemplateConfirmDialog(
                    visible = resetDialogVisible,
                    title = stringResource(R.string.dialog_reset_title),
                    message = stringResource(R.string.dialog_reset_message),
                    confirmText = stringResource(R.string.dialog_reset_confirm),
                    destructive = true,
                    dark = dark,
                    backdrop = backdrop,
                    onDismiss = { resetDialogVisible = false },
                    onConfirm = {
                        settings = AppPreferences.reset(activity)
                        Toast.makeText(activity, R.string.toast_reset_done, Toast.LENGTH_SHORT).show()
                    },
                )

                TemplateConfirmDialog(
                    visible = quickDialogVisible,
                    title = stringResource(R.string.dialog_action_title),
                    message = stringResource(R.string.dialog_action_message),
                    confirmText = stringResource(R.string.dialog_action_confirm),
                    showCancel = false,
                    dark = dark,
                    backdrop = backdrop,
                    onDismiss = { quickDialogVisible = false },
                    onConfirm = {
                        Toast.makeText(activity, R.string.toast_quick_done, Toast.LENGTH_SHORT).show()
                    },
                )

                Box(Modifier.fillMaxSize().onGloballyPositioned { modalOrigin = it.positionInWindow() }) {
                    val currentMaterial = appearance.material
                    val onSelectMaterial: (MaterialStyle) -> Unit = { style ->
                        appearance.onMaterialChange(style)
                    }
                    if (appearance.native != null) {
                        NativeOptionPopupMenu(
                            expanded = materialMenuOpen,
                            anchorView = anchorView,
                            options = MaterialStyle.entries.map { it.title },
                            selectedIndex = MaterialStyle.entries.indexOf(currentMaterial),
                            onSelect = { id -> MaterialStyle.entries.getOrNull(id)?.let(onSelectMaterial) },
                            onDismissRequest = { materialMenuOpen = false },
                        )
                    } else {
                        val colors = LocalIos27PageColors.current
                        val actions = MaterialStyle.entries.map { candidate ->
                            GlassMenuAction(
                                text = candidate.title,
                                selected = candidate == currentMaterial,
                                onClick = {
                                    onSelectMaterial(candidate)
                                    materialMenuOpen = false
                                },
                            )
                        }
                        GlassBackdropProvider(backdrop) {
                            GlassMenuMaterialScope {
                                GlassMorphMenu(
                                    expanded = materialMenuOpen && anchorRect != Rect.Zero,
                                    anchor = anchorRect.translate(-modalOrigin),
                                    actions = actions,
                                    dark = dark,
                                    onDismiss = { materialMenuOpen = false },
                                    onReturnComplete = { if (!materialMenuOpen) materialMenuMounted = false },
                                    highlightStyle = currentGlassHighlight(),
                                    sourceSurface = { OptionPopupValue(currentMaterial.title, colors.secondaryLabel) },
                                    sourceContent = { OptionPopupValue(currentMaterial.title, colors.secondaryLabel) },
                                )
                            }
                        }
                    }
                }
            },
        ) { topPadding ->
            TemplateTabPageTransition(activeTab, Modifier.fillMaxSize()) { page ->
                Ios27PageContent(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(
                            when (page) {
                                0 -> homeScroll
                                1 -> featuresScroll
                                else -> settingsScroll
                            },
                        )
                        .padding(top = topPadding, bottom = 108.dp),
                ) {
                    Ios27PageHeader(stringResource(TemplateTab.entries[page].titleRes), compact = false)
                    when (page) {
                        0 -> HomeTabContent(
                            settings = settings,
                            material = appearance.material,
                            onOpenDetail = { activity.startActivity(DetailActivity.createIntent(activity)) },
                        )
                        1 -> FeaturesTabContent(
                            settings = settings,
                            onChange = ::saveSettings,
                            onOpenDetail = { activity.startActivity(DetailActivity.createIntent(activity)) },
                        )
                        else -> SettingsTabContent(
                            settings = settings,
                            material = appearance.material,
                            hideMaterialValue = appearance.native == null && materialMenuMounted,
                            onAnchorRect = { anchorRect = it },
                            onAnchorView = { anchorView = it },
                            onAnchorViewRelease = { if (anchorView === it) anchorView = null },
                            onOpenMaterialMenu = {
                                if (appearance.native == null && anchorRect != Rect.Zero) {
                                    materialMenuMounted = true
                                }
                                materialMenuOpen = true
                            },
                            onOpenInspector = { inspectorVisible = true },
                            onRequestReset = { resetDialogVisible = true },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTabContent(
    settings: TemplateSettings,
    material: MaterialStyle,
    onOpenDetail: () -> Unit,
) {
    val colors = LocalIos27PageColors.current
    val statusText = stringResource(if (settings.enabled) R.string.status_ready else R.string.status_disabled)
    Ios27ListSection(title = stringResource(R.string.section_overview)) {
        TemplateListRows(listOf(0, 1)) { row ->
            when (row) {
                0 -> Ios27ListRow(
                    title = stringResource(R.string.row_template_status),
                    detail = statusText,
                    disclosure = false,
                    trailing = {
                        Text(
                            text = statusText,
                            style = Ios27Tokens.Type.Body,
                            color = if (settings.enabled) colors.accent else colors.secondaryLabel,
                        )
                    },
                )
                else -> Ios27ListRow(
                    title = stringResource(R.string.row_current_material),
                    detail = material.title,
                    disclosure = false,
                )
            }
        }
    }
    Ios27ListSection(title = stringResource(R.string.section_navigation)) {
        Ios27ListRow(
            title = stringResource(R.string.row_open_detail),
            onClick = onOpenDetail,
        )
    }
}

@Composable
private fun FeaturesTabContent(
    settings: TemplateSettings,
    onChange: (TemplateSettings) -> Unit,
    onOpenDetail: () -> Unit,
) {
    var intensity by remember(settings.intensity) { mutableFloatStateOf(settings.intensity) }
    var cornerScale by remember(settings.cornerScale) { mutableFloatStateOf(settings.cornerScale) }

    Ios27ListSection(title = stringResource(R.string.section_switches)) {
        TemplateListRows(listOf(0, 1, 2)) { row ->
            when (row) {
                0 -> TemplateSwitchRow(
                    title = stringResource(R.string.row_enable_feature),
                    checked = settings.enabled,
                    onCheckedChange = { onChange(settings.copy(enabled = it)) },
                )
                1 -> TemplateSwitchRow(
                    title = stringResource(R.string.row_compact_mode),
                    checked = settings.compactMode,
                    onCheckedChange = { onChange(settings.copy(compactMode = it)) },
                )
                else -> TemplateSwitchDetailRow(
                    title = stringResource(R.string.row_accent_detail),
                    checked = settings.accentBoost,
                    onCheckedChange = { onChange(settings.copy(accentBoost = it)) },
                    onClick = onOpenDetail,
                )
            }
        }
    }

    Ios27ListSection(title = stringResource(R.string.section_sliders)) {
        TemplateListRows(listOf(0, 1)) { row ->
            when (row) {
                0 -> TemplateSlider(
                    title = stringResource(R.string.slider_intensity),
                    value = intensity,
                    defaultValue = 0.5f,
                    onValueChange = { intensity = it },
                    onValueChangeFinished = { onChange(settings.copy(intensity = intensity)) },
                    onReset = {
                        intensity = 0.5f
                        onChange(settings.copy(intensity = 0.5f))
                    },
                )
                else -> TemplateSlider(
                    title = stringResource(R.string.slider_corner_scale),
                    value = cornerScale,
                    defaultValue = 1f,
                    onValueChange = { cornerScale = it },
                    onValueChangeFinished = { onChange(settings.copy(cornerScale = cornerScale)) },
                    onReset = {
                        cornerScale = 1f
                        onChange(settings.copy(cornerScale = 1f))
                    },
                )
            }
        }
    }
}

@Composable
private fun SettingsTabContent(
    settings: TemplateSettings,
    material: MaterialStyle,
    hideMaterialValue: Boolean,
    onAnchorRect: (Rect) -> Unit,
    onAnchorView: (View) -> Unit,
    onAnchorViewRelease: (View) -> Unit,
    onOpenMaterialMenu: () -> Unit,
    onOpenInspector: () -> Unit,
    onRequestReset: () -> Unit,
) {
    val colors = LocalIos27PageColors.current
    val currentPreset = stringResource(PresetOption.fromIndex(settings.optionIndex).labelRes)

    Ios27ListSection(title = stringResource(R.string.section_interface)) {
        OptionPopupRow(
            title = stringResource(R.string.row_material),
            valueText = material.title,
            hideValue = hideMaterialValue,
            onAnchorRect = onAnchorRect,
            onAnchorView = onAnchorView,
            onAnchorViewRelease = onAnchorViewRelease,
            onClick = onOpenMaterialMenu,
        )
    }

    Ios27ListSection(title = stringResource(R.string.section_modal_demos)) {
        TemplateListRows(listOf(0, 1)) { row ->
            when (row) {
                0 -> Ios27ListRow(
                    title = stringResource(R.string.row_option_inspector),
                    detail = currentPreset,
                    onClick = onOpenInspector,
                )
                else -> Ios27ListRow(
                    title = stringResource(R.string.row_reset_all),
                    disclosure = false,
                    onClick = onRequestReset,
                )
            }
        }
    }

    Ios27ListSection(title = stringResource(R.string.section_about)) {
        val aboutRows = listOf(
            stringResource(R.string.about_app_version) to BuildConfig.VERSION_NAME,
            stringResource(R.string.about_android_version) to Build.VERSION.RELEASE,
            stringResource(R.string.about_device_model) to Build.MODEL,
        )
        TemplateListRows(aboutRows) { (label, value) ->
            Ios27ListRow(
                title = label,
                disclosure = false,
                trailing = {
                    Text(
                        text = value,
                        style = Ios27Tokens.Type.Body,
                        color = colors.secondaryLabel,
                        textAlign = TextAlign.End,
                    )
                },
            )
        }
    }
}
