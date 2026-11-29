package dev.liquidglass.sample

import dev.liquidglass.*

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.zeaze.tianyinwallpaper.backdrop.Backdrop
import com.zeaze.tianyinwallpaper.backdrop.backdrops.LayerBackdrop
import com.zeaze.tianyinwallpaper.backdrop.backdrops.rememberLayerBackdrop
import dev.liquidglass.ios27.LocalIos27PageColors
import dev.liquidglass.ios27.ios27AndroidPane
import com.lladlam.melox.ui.AppTab
import dev.liquidglass.GlassTabBarPreset
import dev.liquidglass.GlassStandard
import dev.liquidglass.ios27.Ios27Tokens
import dev.liquidglass.GlassTabBarScaffold
import dev.liquidglass.LocalGlassTabBarPreset
import com.lladlam.melox.ui.MeloXNavigationIcon
import com.lladlam.melox.ui.MeloXDefaultTabs
import com.lladlam.melox.ui.MeloXTabBarScrollState
import com.lladlam.melox.ui.rememberMeloXTabBarScrollState
import com.lladlam.melox.ui.nestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import com.lladlam.melox.ui.player.MeloXPlayerScaffold
import com.lladlam.melox.ui.player.MeloXPlaybackUiState
import com.lladlam.melox.ui.player.MeloXQueueEntry
import androidx.compose.material3.MaterialTheme as MeloXMaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

// Keep the original demo font opt-in at the host and load only the requested weights.
private val MeloXDemoTabFont = FontFamily(
    meloXDemoFont(FontWeight.Thin, 150),
    meloXDemoFont(FontWeight.ExtraLight, 200),
    meloXDemoFont(FontWeight.Light, 250),
    meloXDemoFont(FontWeight.Normal, 340),
    meloXDemoFont(FontWeight.Medium, 400),
    meloXDemoFont(FontWeight.SemiBold, 540),
    meloXDemoFont(FontWeight.Bold, 630),
    meloXDemoFont(FontWeight.ExtraBold, 700),
    meloXDemoFont(FontWeight.Black, 700),
)

@OptIn(ExperimentalTextApi::class)
private fun meloXDemoFont(weight: FontWeight, axisWeight: Int): Font = Font(
    R.font.mi_lan_pro_vf,
    weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(axisWeight)),
)

/** Standalone catalog route; never nests the new bar inside its own capture layer. */
@Composable
internal fun MeloXTabBarExamplePage(onBack: () -> Unit) {
    val colors = LocalIos27PageColors.current
    val dark = !MaterialTheme.colors.isLight
    val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
    var selected by rememberSaveable { mutableStateOf(AppTab.Home) }
    val tabBarScrollState = rememberMeloXTabBarScrollState()
    val tabBarMinimizeConnection = tabBarScrollState.nestedScrollConnection()
    var options by rememberSaveable { mutableStateOf(TabBarDemoOptions()) }
    var showMoreFeatures by rememberSaveable { mutableStateOf(false) }
    val preset = when (options.presetChoice) {
        1 -> GlassTabBarPreset.MeloX
        2 -> GlassTabBarPreset.Standard
        else -> LocalGlassTabBarPreset.current
    }
    val standard = when (options.standardChoice) {
        1 -> GlassStandard.Ios26
        2 -> GlassStandard.Ios27
        else -> LocalGlassStandard.current
    }
    val barDark = when (options.themeChoice) { 1 -> false; 2 -> true; else -> dark }
    val accent = when (options.accentChoice) {
        1 -> if (barDark) Ios27Tokens.RedDark else Ios27Tokens.RedLight
        2 -> if (barDark) Ios27Tokens.GreenDark else Ios27Tokens.GreenLight
        3 -> if (barDark) Ios27Tokens.OrangeDark else Ios27Tokens.OrangeLight
        else -> if (barDark) Ios27Tokens.BlueDark else Ios27Tokens.BlueLight
    }
    val visibleTabs = remember(options.tabCount) { MeloXDefaultTabs.take(options.tabCount) }
    val barFont = remember(options.originalFont) {
        if (options.originalFont) MeloXDemoTabFont else FontFamily.Default
    }
    LaunchedEffect(options.tabCount, options.showSearchButton) {
        if ((!options.showSearchButton && selected == AppTab.Search) ||
            (selected != AppTab.Search && selected !in visibleTabs)) selected = visibleTabs.first()
    }
    var playing by rememberSaveable { mutableStateOf(false) }
    var trackIndex by rememberSaveable { mutableIntStateOf(0) }
    var position by rememberSaveable { mutableLongStateOf(0L) }
    var volume by rememberSaveable { mutableFloatStateOf(0.5f) }
    var status by rememberSaveable { mutableStateOf("") }
    val queue = remember {
        val artwork = "android.resource://dev.liquidglass.sample/${com.lladlam.melox.R.drawable.melox_demo_artwork}"
        listOf(
            MeloXQueueEntry(0, "demo-0", "demo-0", "空耳", "ナナツカゼ", artwork),
            MeloXQueueEntry(1, "demo-1", "demo-1", "下一首示例", "MeloX", artwork),
        )
    }
    val playback = remember(queue, trackIndex, playing, position, volume) {
        MeloXPlaybackUiState(
            queue = queue, currentIndex = trackIndex, isPlaying = playing, repeatMode = 2,
            onTogglePlayPause = { playing = !playing; status = if (playing) "播放状态：播放" else "播放状态：暂停" },
            onNext = { trackIndex = (trackIndex + 1) % queue.size },
            onPrevious = { trackIndex = (trackIndex + queue.size - 1) % queue.size },
            positionMs = position, volume = volume,
            onSeek = { position = it }, onVolumeChange = { volume = it },
        )
    }
    // Single capture shared by top blur, back button, and bottom bar without double recording.
    val backBackdrop = rememberLayerBackdrop()
    val listState = rememberLazyListState()
    val tabItems = remember(visibleTabs, options.labels, options.showIcons) {
        visibleTabs.mapIndexed { index, originalTab ->
            GlassTab(options.labels[index]) { modifier, tint, isSelected ->
                if (options.showIcons) MeloXNavigationIcon(originalTab, modifier, tint, isSelected)
            }
        }
    }
    val customItemContent: (@Composable (Int, Color, Boolean) -> Unit)? =
        remember(options.showIcons, options.showLabels, options.labels, barFont, visibleTabs) {
            if (options.showIcons && options.showLabels) null else {
                val block: @Composable (Int, Color, Boolean) -> Unit = { index, tint, active ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (options.showIcons) MeloXNavigationIcon(visibleTabs[index], Modifier.size(24.dp), tint, active)
                        if (options.showLabels) Text(options.labels[index], color = tint, fontFamily = barFont, fontSize = 11.sp)
                    }
                }
                block
            }
        }
    val onSearchSelectedChange: (Boolean) -> Unit = remember(visibleTabs) {
        { selectSearch -> selected = if (selectSearch) AppTab.Search else visibleTabs.first() }
    }
    val onReset: () -> Unit = remember(tabBarScrollState) {
        {
            options = TabBarDemoOptions()
            selected = AppTab.Home
            tabBarScrollState.expand()
            status = "已恢复默认参数"
        }
    }

    Box(Modifier.fillMaxSize().semantics { contentDescription = "底栏收缩、搜索与播放器示例" }
        .ios27AndroidPane("底栏收缩、搜索与播放器示例")) {
        MeloXMaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
            MeloXPlayerScaffold(
                state = playback,
                showVolumeSlider = options.showVolumeSlider,
                onShowActions = { status = "当前曲目：${playback.title}" },
            ) { miniPlayer ->
                Box(Modifier.fillMaxSize()) {
                    TabBarScaffoldHost(
                        backdrop = backBackdrop,
                        items = tabItems,
                        selectedIndex = visibleTabs.indexOf(selected).coerceAtLeast(0),
                        onSelectedIndexChange = { selected = visibleTabs[it]; if (options.expandOnSelect) tabBarScrollState.expand() },
                        darkTheme = barDark,
                        standard = standard,
                        preset = preset,
                        accentColor = accent,
                        searchSelected = selected == AppTab.Search,
                        onSearchClick = { selected = AppTab.Search; if (options.expandOnSelect) tabBarScrollState.expand() },
                        searchEnabled = options.searchEnabled,
                        layout = options.layout(preset),
                        fontFamily = barFont,
                        itemContent = customItemContent,
                        tabBarScrollState = tabBarScrollState,
                        frosted = options.frosted,
                        adaptToBackground = options.automaticTone,
                        player = if (options.media) miniPlayer else null,
                    ) {
                        TabBarDemoList(
                            listState = listState,
                            topInset = topInset,
                            pageBackground = colors.page,
                            labelColor = colors.label,
                            secondaryLabelColor = colors.secondaryLabel,
                            preset = preset,
                            standard = standard,
                            selected = selected,
                            status = status,
                            options = options,
                            onOptionsChange = { options = it },
                            tabBarScrollState = tabBarScrollState,
                            tabBarMinimizeConnection = tabBarMinimizeConnection,
                            onSearchSelectedChange = onSearchSelectedChange,
                            showMoreFeatures = showMoreFeatures,
                            onToggleMoreFeatures = { showMoreFeatures = !showMoreFeatures },
                            onReset = onReset,
                        )
                    }
                    // These overlays sample only non-glass content and stay outside both captures.
                    TabBarTopChrome(
                        listState = listState,
                        backdrop = backBackdrop,
                        isLightTheme = !dark,
                        appBarHeight = topInset + 48.dp,
                    )
                    Ios27BackButton(onBack, backBackdrop,
                        Modifier.align(Alignment.TopStart).padding(start = 16.dp, top = topInset + 4.dp))
                }
            }
        }
    }
}

@Composable
private fun TabBarScaffoldHost(
    backdrop: LayerBackdrop,
    items: List<GlassTab>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    darkTheme: Boolean,
    standard: GlassStandard,
    preset: GlassTabBarPreset,
    accentColor: Color,
    searchSelected: Boolean,
    onSearchClick: () -> Unit,
    searchEnabled: Boolean,
    layout: GlassTabBarLayout,
    fontFamily: FontFamily,
    itemContent: (@Composable (Int, Color, Boolean) -> Unit)?,
    tabBarScrollState: MeloXTabBarScrollState,
    frosted: Boolean,
    adaptToBackground: Boolean,
    player: (@Composable (Float) -> Unit)?,
    content: @Composable BoxScope.() -> Unit,
) {
    GlassTabBarScaffold(
        modifier = Modifier.fillMaxSize(),
        backdrop = backdrop,
        items = items,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = onSelectedIndexChange,
        darkTheme = darkTheme,
        standard = standard,
        preset = preset,
        accentColor = accentColor,
        searchSelected = searchSelected,
        onSearchClick = onSearchClick,
        searchEnabled = searchEnabled,
        layout = layout,
        fontFamily = fontFamily,
        itemContent = itemContent,
        collapsed = tabBarScrollState.minimized,
        frosted = frosted,
        adaptToBackground = adaptToBackground,
        player = player,
        content = content,
    )
}

@Composable
private fun TabBarDemoList(
    listState: LazyListState,
    topInset: Dp,
    pageBackground: Color,
    labelColor: Color,
    secondaryLabelColor: Color,
    preset: GlassTabBarPreset,
    standard: GlassStandard,
    selected: AppTab,
    status: String,
    options: TabBarDemoOptions,
    onOptionsChange: (TabBarDemoOptions) -> Unit,
    tabBarScrollState: MeloXTabBarScrollState,
    tabBarMinimizeConnection: NestedScrollConnection,
    onSearchSelectedChange: (Boolean) -> Unit,
    showMoreFeatures: Boolean,
    onToggleMoreFeatures: () -> Unit,
    onReset: () -> Unit,
) {
    val evenBrush = remember { Brush.horizontalGradient(listOf(Color(0xFF173B61), Color(0xFF601A52))) }
    val oddBrush = remember { Brush.horizontalGradient(listOf(Color(0xFFFFBC72), Color(0xFF83D4FB))) }
    // The display and LayerBackdrop both draw this subtree. Share its display
    // list so scroll frames record the rows and their glass controls once.
    Box(Modifier.fillMaxSize().graphicsLayer().background(pageBackground)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().then(if (options.scrollMinimize)
                Modifier.nestedScroll(tabBarMinimizeConnection) else Modifier),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp,
                top = topInset + 62.dp, bottom = if (options.media) 200.dp else 140.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            item(key = "header", contentType = "header") {
                Column(Modifier.padding(bottom = 12.dp)) {
                    Text("标签栏", style = Ios27Tokens.Type.LargeTitle, color = labelColor)
                    Text("${preset.label} 参数 · ${standard.label}", color = secondaryLabelColor)
                    Text("当前：${selected.name} · 拖动水珠切换标签", color = secondaryLabelColor)
                    if (status.isNotEmpty()) Text(status, color = secondaryLabelColor)
                }
            }
            TabBarParameterPanel(
                options = options,
                onChange = onOptionsChange,
                minimized = { tabBarScrollState.minimized },
                onMinimizedChange = { if (it) tabBarScrollState.minimized = true else tabBarScrollState.expand() },
                searchSelected = selected == AppTab.Search,
                onSearchSelectedChange = onSearchSelectedChange,
                showMoreFeatures = showMoreFeatures,
                onToggleMoreFeatures = onToggleMoreFeatures,
                onReset = onReset,
            )
            items(20, key = { index -> "sample-$index" }, contentType = { "sample-card" }) { zeroIndex ->
                val index = zeroIndex + 1
                val brush = if (index % 2 == 0) evenBrush else oddBrush
                Box(Modifier.fillMaxWidth().padding(bottom = 12.dp).height(110.dp)
                    .background(brush).padding(16.dp)) {
                    Text("${selected.name} · 内容 $index", color = if (index % 2 == 0) Color.White else Color.Black)
                }
            }
        }
    }
}

@Composable
private fun BoxScope.TabBarTopChrome(
    listState: LazyListState,
    backdrop: Backdrop,
    isLightTheme: Boolean,
    appBarHeight: Dp,
) {
    val colors = LocalIos27PageColors.current
    val blurRevealPx = with(LocalDensity.current) { 30.dp.toPx() }
    val topBlurAlpha by remember(listState, blurRevealPx) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / blurRevealPx).coerceIn(0f, 1f)
        }
    }
    if (topBlurAlpha > 0f) {
        ExampleTopChrome(
            backdrop = backdrop,
            isLightTheme = isLightTheme,
            appBarHeight = appBarHeight,
            surfaceColor = colors.page,
            blurAlpha = topBlurAlpha,
            scrollDriven = true,
        )
    }
}
