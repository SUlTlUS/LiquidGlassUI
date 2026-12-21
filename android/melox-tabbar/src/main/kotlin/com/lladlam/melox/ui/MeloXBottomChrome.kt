package com.lladlam.melox.ui

import dev.liquidglass.*

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import com.zeaze.tianyinwallpaper.backdrop.backdrops.*
import com.zeaze.tianyinwallpaper.catalog.utils.InteractiveHighlight
import com.kyant.shapes.Capsule
import com.lladlam.melox.R
import com.lladlam.melox.ui.animation.*
import com.lladlam.melox.ui.glass.*
import com.lladlam.melox.ui.settings.MeloXSettingsRuntime
import com.lladlam.melox.ui.theme.isMeloXDarkTheme
import kotlinx.coroutines.flow.first
import kotlin.math.*

data class AppTab(val name: String, @StringRes val titleRes: Int = 0) : java.io.Serializable {
    companion object {
        val Home = AppTab("Home", R.string.tab_home)
        val Explore = AppTab("Explore", R.string.tab_explore)
        val Library = AppTab("Library", R.string.tab_library)
        val Podcasts = AppTab("Podcasts", R.string.tab_podcasts)
        val Downloads = AppTab("Downloads", R.string.tab_downloads)
        val Cloud = AppTab("Cloud", R.string.tab_cloud)
        val Settings = AppTab("Settings", R.string.tab_settings)
        val Search = AppTab("Search", R.string.tab_search)
        val entries = listOf(Home, Explore, Library, Podcasts, Downloads, Cloud, Settings, Search)
        fun valueOf(name: String) = entries.first { it.name == name }
        fun custom(key: String) = AppTab("custom:$key")
    }
}

/**
 * 展开态下底栏 nav 胶囊的高度与搜索键边长 —— 同一个设计基准（360dp 屏）。
 * 收缩态对应 [ChromeCompactSize]。两处必须同源，否则展开态会出现
 * 「胶囊比邻居高一截」的错位。
 */
private val ChromeExpandedSize = 57.dp

/** 收缩态下底栏 nav 胶囊的高度与搜索键边长。 */
private val ChromeCompactSize = 46.dp

/** 收缩态胶囊宽度。和 [MeloXBottomChrome] 里的 compact 宽度必须同源。 */
private val ChromeCompactWidth = 48.dp

private val ChromeHorizontalMargin = 12.dp

private val ChromeSearchGap = 7.dp

/**
 * ⚠ **2026-09-25 一笔勾销**：本常量（及其自研「实心着色胶囊」Layer 2 方案）已随
 *   一比一复刻 BiliNext `LiquidGlassTabsBar.kt` 全部删除 —— Layer 2 现在是一块
 *   **真玻璃**（`meloXLiquidCaptureLayer`），不再是本项目自创的着色胶囊。
 *   保留此墓碑仅为阻止后来者重新发明它。
 */

@Composable
internal fun MeloXBottomChrome(
    selectedTab: AppTab,
    onSelect: (AppTab) -> Unit,
    hasMedia: Boolean,
    minimized: Boolean,
    visibleRootTabs: List<AppTab>,
    searchEnabled: Boolean = true,
    modifier: Modifier = Modifier,
    layout: GlassTabBarLayout = GlassTabBarLayout(),
    animateSearchVisibility: Boolean = false,
    miniPlayer: @Composable (compactProgress: Float) -> Unit,
) {
    val navigationSurface = bottomGlassSurfaceColor()
    val dockScope = rememberCoroutineScope()
    val searchReveal = remember {
        Animatable(if (animateSearchVisibility) 0f else if (layout.showSearchButton) 1f else 0f)
    }
    LaunchedEffect(layout.showSearchButton, animateSearchVisibility) {
        val target = if (layout.showSearchButton) 1f else 0f
        if (animateSearchVisibility) searchReveal.animateTo(target,
            androidx.compose.animation.core.tween(260, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        else searchReveal.snapTo(target)
    }
    val searchPresence = if (animateSearchVisibility) searchReveal.value.coerceIn(0f, 1f)
        else if (layout.showSearchButton) 1f else 0f
    val rawProgress by animateFloatAsState(
        targetValue = if (minimized) 1f else 0f,
        // 展开 / 收缩各用**一条完整弹簧**（方向不同、手感不同）：
        //   · 展开 bounce 0.245 → ζ=0.755，过冲 2.68% → 外扩 6.02dp（左 2.01 / 右 4.01dp，
        //     与搜索键的 7dp 缝留 3.00dp 视觉余量）—— 空间受限，所以收着弹、且**偏右**落；
        //   · 收缩 bounce 0.300 → ζ=0.700，过冲 4.60% → 10.30dp —— 四周空出来了，放开弹。
        // ⚠ 别让两个方向共用 spec：共用时保护邻居只剩「对展开方向事后压缩」一条路，
        //   而压缩后的曲线不再是弹簧（阻尼包络仍是 0.30 的），手感与收缩方向不对等。
        //   target 与 spec 在同一帧一起算 —— 方向就是 targetValue 本身。
        animationSpec = if (minimized) BottomBarCollapseSpec else BottomBarExpandSpec,
        label = "melox-tab-minimize-progress",
    )
    // 语义值（alpha / 图层门控 / 选中态判定）必须夹在 [0,1]，否则负 alpha 会炸。
    val progress = rawProgress.coerceIn(0f, 1f)

    // 几何值 = 弹簧本身（带符号限幅）。两侧对称、不过任何窗口 —— 详见 sprungFrac 注释：
    // 旧的 [0.20, 1.00] 窗口在展开方向把几何钉死在弹簧峰值速度处，随后空转 246ms。
    val bounceFrac = sprungFrac(rawProgress)

    val labelStage = smoothStep(progress, 0.00f, 0.32f)   // alpha 用，保持夹住
    val dropStage = smoothStep(progress, 0.78f, 1.00f)    // 容器高度，不参与过冲

    val navHeight = lerpDpBouncy(layout.height, ChromeCompactSize, bounceFrac)
    // ⚠ f 的**负方向**才是「展开外扩」（f=0 是展开稳态、f=1 是收缩稳态）。
    // 这里只夹下界：搜索键右对齐，若跟着外扩会吃掉与 nav 之间的固有间隙，
    // 而它自身的外扩量只有 0.9dp、肉眼不可见 —— 整段间隙留给 nav 的过冲更划算。
    val searchSize = lerpDpBouncy(layout.height, ChromeCompactSize, bounceFrac.coerceAtLeast(0f))
    val mediaReveal by animateFloatAsState(
        targetValue = if (hasMedia) 1f else 0f,
        // 下方是 miniLift × mediaReveal 的纯乘子，不经过 lerpDp 的夹取，
        // 所以过冲天然可见 —— 播放栏出现时会先"弹过"再落位。
        animationSpec = spring(
            dampingRatio = MeloXSprings.dampingRatio(MeloXSprings.MiniPlayerRevealBounce),
            stiffness = MeloXSprings.MiniPlayerRevealStiffness,
        ),
        label = "melox-mini-player-reveal",
    )
    val expandedChromeHeight by animateDpAsState(
        targetValue = if (hasMedia) 124.dp else 64.dp,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 360f),
        label = "melox-chrome-height",
    )
    val chromeHeight = lerpDp(expandedChromeHeight, 56.dp, dropStage)
    val labelAlpha = 1f - labelStage
    val expandedLayerAlpha = 1f - smoothStep(progress, 0.43f, 0.72f)
    val compactLayerAlpha = smoothStep(progress, 0.52f, 0.82f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (layout.avoidNavigationBar) Modifier.navigationBarsPadding() else Modifier)
            // Mei keeps the 64dp navigation capsule 8dp above the gesture
            // inset, giving the dock the same breathing room as iOS.
            .padding(bottom = layout.bottomMargin),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(chromeHeight),
        ) {
            val horizontalMargin = layout.horizontalMargin
            val compactSize = ChromeCompactWidth
            // nav 胶囊右缘 ↔ 搜索键左缘的固有间隙（展开态）。
            // 官方截图实测 = **10px = 7.12dp**（rim 峰法：nav 右缘 472 → 搜索键左缘 483，
            // 阈值 140~205 全区间稳定），取 7dp。
            // ⚠ 这个缝同时是展开方向弹簧的约束：它定出右缘可用外扩 = 7 − 3（视觉余量）= 4dp，
            //   再按 NavExpandLeftShare(左1:右2) 反推出总外扩 6dp 与
            //   MeloXSprings.BottomBarExpandBounce 0.245。改这个值必须回头重算那个常数。
            val searchSpacing = layout.searchSpacing * searchPresence
            val compactGap = 8.dp
            val expandedNavWidth =
                (maxWidth - horizontalMargin * 2 - searchSpacing -
                    layout.height * searchPresence).coerceAtLeast(48.dp)
            // 宽度就是弹簧本身：lerpDpBouncy 不夹取，展开方向 f<0 会让胶囊长到
            // 272 + 6.02 = 278.02dp —— **不需要按预算压缩、也不需要限幅**，因为展开那条
            // 弹簧（MeloXSprings.BottomBarExpandBounce）本来就是照着这点余地定出来的。
            val navWidth = lerpDpBouncy(expandedNavWidth, compactSize, bounceFrac)
            val chromeMaxWidthPx = constraints.maxWidth
            // 外扩 = 胶囊变大，多出来的宽度往哪边落由 NavExpandLeftShare 决定：
            // 现取 **左 1 : 右 2（偏右）** —— 右侧固有缝只有 7dp，那点余量必须花在
            // 「朝搜索键弹过去」这个方向上；左侧是 12dp 屏幕边距、没有邻居，让出 2dp 很安全。
            // 代价：nav 中心在峰值轻微右漂 1dp（148 → 149），这是「右边弹得更多」的必然结果，
            // 不是 bug —— 想消除就只能回到 1/2 等分，而那正是被否掉的「对称」。
            // 收缩方向 f>0 宽度不超稳态，coerceAtLeast(0.dp) 让越界量归零 → 退回纯边距，
            // 也就是收缩天然是**左锚定**（左缘恒 12dp、右缘 284 → 60dp）。
            // 旧的「先喂右边、余量给左边」+「等比压缩」两层都被这一行替掉了。
            val navOffsetX = horizontalMargin -
                (navWidth - expandedNavWidth).coerceAtLeast(0.dp) * NavExpandLeftShare
            val navShape = LocalNavigationShape.current ?: Capsule()
            val primaryTabs = visibleRootTabs.map { it to it.rootGlyph() }

            val desiredCompactMiniVisibleWidth =
                (maxWidth - horizontalMargin * 2 - compactSize - compactGap -
                    (compactSize + compactGap) * searchPresence)
                    .coerceAtLeast(80.dp)
            val compactMiniWrapperWidth = desiredCompactMiniVisibleWidth
            val compactMiniWrapperX = horizontalMargin + compactSize + compactGap
            val miniWrapperWidth = lerpDpBouncy(maxWidth - horizontalMargin * 2, compactMiniWrapperWidth, bounceFrac)
            val miniWrapperX = lerpDpBouncy(horizontalMargin, compactMiniWrapperX, bounceFrac)
            val miniLift = lerpDpBouncy(66.dp, 0.dp, bounceFrac) * mediaReveal
            // 收缩态下播放栏需与两侧底栏按钮/搜索键共中心线。
            // 实测播放栏整体比按钮高 1dp（top/bottom 各差 4px），
            // 这里随收缩进度补一个 1dp 下移，把两者垂直中心压平。
            val miniCenterAlignNudge = lerpDpBouncy(0.dp, 1.dp, bounceFrac) * mediaReveal

            if (hasMedia) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(
                            x = miniWrapperX,
                            y = -miniLift + miniCenterAlignNudge,
                        )
                        .width(miniWrapperWidth),
                ) {
                    miniPlayer(progress)
                }
            }

            // ════════════════════════════════════════════════════════════════════════
            //  一比一复刻 BiliNext `LiquidGlassTabsBar.kt`（2026-09-25 用户指令）
            //
            //  权威源：D:/bilinext/app/src/main/java/com/android/bilinext/ui/
            //          components/LiquidGlassTabsBar.kt   （Apache-2.0 → GPL-3.0 允许）
            //
            //  BiliNext 三层结构（原值，**不再自创**）：
            //    L1 可见面板   : height = maxHeight(= navHeight)
            //                    + padding(horizontal = 10dp)
            //                    + vibrancy + blur(8dp) + lens(24dp·aspectScale, 24dp)
            //                    + layerBlock { scaleX = 1; scaleY = 1 }   ← 不随按压缩放
            //                    + Highlight(0.55·2·rim) / InnerShadow / Shadow
            //                    + onDrawSurface = drawRect(containerColor)
            //    L2 隐形捕获层 : height = DropletHeight = **navHeight − 8dp**
            //                    + padding(horizontal = 10dp)
            //                    + 同一套 vibrancy/blur/lens 但 **H、A 都 ×p**
            //                    + highlight ×p；**无 shadow / innerShadow**
            //                    + onDrawSurface = drawRect(containerColor)
            //                    + 内含**同一份 tab 内容**（图标用 accent 色染）
            //    L3 水珠       : height = DropletHeight（**与 L2 等高**）
            //                    width  = tabWidth × 1.15 + 2dp
            //                    + lens(8.4dp·p, 11.8dp·p, chromatic)   // 10/14 × 47/56
            //                    + Highlight/Shadow/InnerShadow(8dp·p) 全部 ×p
            //                    + layerBlock { scaleX = damped.scaleX; … 速度修正 }
            //                      ← **挂 dampedDragAnimation.modifier ⇒ 缩放真的生效**
            //                    + onDrawSurface = 0.22 黑/白 ×(1−p) + 0.03 黑 ×p
            //    ⇒ 源码 L101-102 的恒等式：
            //       「水珠 = Layer 2 高度，且都小于 Layer 1，让水珠边缘恰好触及 Layer 2 边界」
            //
            //  ⚠ 本项目的两处**保留差异**（用户口径优先，不跟 BiliNext 改）：
            //    ① 指示器颜色 = 黑/白（MeloX 用户拍板「指示器是黑白，不是蓝色」），
            //       BiliNext 的 accent 蓝只染 L2 的 tab 图标。
            //    ② 选中 tab 图标用红色（MeloX 既有主题口径），非 BiliNext 的 accent 蓝。
            // ════════════════════════════════════════════════════════════════════════
            // ⚠ 这里**不能再读 `isMeloXDarkTheme()`** —— 必须接同一个 `LocalBottomBarTone`，
            //   否则在 d 处于中间态时，容器色 / 指示器色会与别层的进度脱节。
            val tone = bottomBarTone()
            val frostedGlass = MeloXSettingsRuntime.frostedGlassEnabled
            val density = LocalDensity.current
            val haptic = LocalHapticFeedback.current
            val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            val panelDecoration = LocalMeloXPanelDecoration.current
            val fusionOverlay = LocalNavigationFusion.current
            val limitButtonDrag = LocalNavigationLimitDrag.current
            val currentActionTabs by rememberUpdatedState(LocalMeloXActionTabs.current)
            val currentLimitDrag by rememberUpdatedState(limitButtonDrag)
            val tabCount = primaryTabs.size.coerceAtLeast(1)

            // BiliNext L152-156：tabWidth = (maxWidth − 20dp) / n（= 两侧 10dp padding）
            val meloxParameters = LocalNavigationPreset.current == GlassTabBarPreset.MeloX
            val edgePadding = if (meloxParameters) 10.dp else 4.dp
            val edgePaddingPx = with(density) { edgePadding.toPx() }
            // Match Modifier.width's pixel rounding and parent clamp without
            // subcomposing the tab content on every animated width change.
            val measuredNavWidthPx = with(density) { navWidth.roundToPx().coerceIn(0, chromeMaxWidthPx) }
            val measuredNavWidth = with(density) { measuredNavWidthPx.toDp() }
            val navHeightPx = with(density) { navHeight.toPx().coerceAtLeast(1f) }
            val chromeHeightPx = with(density) { chromeHeight.toPx().coerceAtLeast(1f) }
            val tabWidth = ((measuredNavWidth - edgePadding * 2) / tabCount).coerceAtLeast(1.dp)
            val tabWidthPx = with(density) { tabWidth.toPx() }

            // ★ 核心恒等式：水珠与 Layer 2 **等高**，两者都比 Layer 1 矮 8dp
            val dropletHeight = (navHeight - 8.dp).coerceAtLeast(1.dp)
            val capsuleEdgeInset = 4.dp
            val dropletWidth = (if (meloxParameters) tabWidth * 1.15f + 2.dp else tabWidth)
                .coerceAtMost(tabWidth + (edgePadding - capsuleEdgeInset) * 2f)
                .coerceAtLeast(1.dp)

            // 指示器本体涂层（官方口径，黑白）
            val selectionTint = lerp(
                Color.Black.copy(0.1f),
                Color.White.copy(0.1f),
                tone,
            )

            val selectedIndex = primaryTabs.indexOfFirst { it.first == selectedTab }
            val dockExpanded = progress < 0.56f
            val currentProgress by rememberUpdatedState(progress)
            val currentSelectedTab by rememberUpdatedState(selectedTab)
            val currentPrimaryTabs by rememberUpdatedState(primaryTabs)
            val currentTabWidthPx by rememberUpdatedState(tabWidthPx)
            val currentEdgePaddingPx by rememberUpdatedState(edgePaddingPx)
            val currentNavWidthPx by rememberUpdatedState(measuredNavWidthPx.coerceAtLeast(1))
            val currentNavHeightPx by rememberUpdatedState(navHeightPx)
            val currentOnSelect by rememberUpdatedState(onSelect)
            val currentSelectedIndex by rememberUpdatedState(selectedIndex)
            val currentIsRtl by rememberUpdatedState(isRtl)
            val currentSearchEnabled by rememberUpdatedState(searchEnabled)
            val currentShowSearchButton by rememberUpdatedState(layout.showSearchButton)
            val currentSearchPresence by rememberUpdatedState(searchPresence)

            // Flutter FloatingNavigationBar / GlassTabBar spring driver:
            // continuous retargeting for lens follow, overdrag rubber-band,
            // bar press swell/pull, velocity-driven jelly, and lift hold.
            val dockMotion = remember(tabCount) {
                TabBarDockMotion(selectedIndex.coerceAtLeast(0), tabCount)
            }
            LaunchedEffect(dockMotion) { dockMotion.run() }

            val searchMotion = remember { TabBarSearchMotion() }
            LaunchedEffect(searchMotion) { searchMotion.run() }

            var lastSyncedSelectedTab by remember { mutableStateOf(selectedTab) }
            var lastSyncedSelectedIndex by remember { mutableIntStateOf(selectedIndex) }
            var lastSyncedExpanded by remember { mutableStateOf(dockExpanded) }
            SideEffect {
                if (dockExpanded && selectedIndex >= 0) {
                    if (selectedIndex != lastSyncedSelectedIndex ||
                        selectedTab != lastSyncedSelectedTab ||
                        !lastSyncedExpanded
                    ) {
                        dockMotion.select(
                            index = selectedIndex,
                            bouncy = lastSyncedSelectedTab == AppTab.Search && selectedTab != AppTab.Search,
                        )
                    }
                }
                lastSyncedSelectedTab = selectedTab
                lastSyncedSelectedIndex = selectedIndex
                lastSyncedExpanded = dockExpanded
            }
            LaunchedEffect(dockMotion, dockMotion.pendingCommitVersion) {
                if (dockMotion.hasPendingCommits) {
                    kotlinx.coroutines.delay(TAB_BAR_PENDING_COMMIT_TIMEOUT_MS)
                    if (dockExpanded && currentSelectedIndex >= 0) {
                        dockMotion.reconcileWithHost(currentSelectedIndex)
                    }
                }
            }

            val navLift = dockMotion.swell.value.coerceAtLeast(0f)
            val navPullPx = dockMotion.stretch.value.finiteOrZero()
            val navTransform = tabBarCapsuleTransform(
                navWidthPx = measuredNavWidthPx.coerceAtLeast(1).toFloat(),
                navHeightPx = navHeightPx,
                lift = navLift,
                pullPx = navPullPx,
                density = density.density,
            )

            val searchSizePx = with(density) { searchSize.toPx().coerceAtLeast(1f) }
            val searchLift = searchMotion.lift.value.coerceAtLeast(0f)
            val searchTransform = tabBarSearchTransform(
                searchSizePx = searchSizePx,
                lift = searchLift,
                pullX = searchMotion.pullX.value.finiteOrZero(),
                pullY = searchMotion.pullY.value.finiteOrZero(),
                density = density.density,
            )
            val searchRevealScale = 0.72f + 0.28f * searchPresence
            val searchTotalScaleX = (searchRevealScale * searchTransform.scaleX).finiteOrZero()
            val searchTotalScaleY = (searchRevealScale * searchTransform.scaleY).finiteOrZero()
            val searchTotalTx = (with(density) { 20.dp.toPx() } * (1f - searchPresence) +
                searchTransform.translationX).finiteOrZero()
            val searchTotalTy = searchTransform.translationY.finiteOrZero()

            val dockHighlight = remember(dockScope, dockMotion) {
                InteractiveHighlight(
                    animationScope = dockScope,
                    cancelOnConsumed = false,
                    position = { size, _ ->
                        Offset(
                            currentEdgePaddingPx + (dockMotion.lens.value + 0.5f) * currentTabWidthPx,
                            size.height / 2f,
                        )
                    },
                )
            }

            // ── Layer A: Navigation Capsule Glass Background ──
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = navOffsetX, y = 0.dp)
                    .width(navWidth)
                    .height(navHeight)
                    .graphicsLayer {
                        scaleX = navTransform.scaleX
                        scaleY = navTransform.scaleY
                        translationX = navTransform.translationX
                    }
                    .meloXLiquidBottomBar(
                        shape = navShape,
                        tint = bottomLiquidGlassTint(),
                        surfaceColor = navigationSurface,
                        pressProgress = 0f,
                        panelDecoration = panelDecoration,
                    )
                    .then(if (LocalNavigationLight.current == null) dockHighlight.modifier else Modifier),
            )

            // ── Layer B: Search Button Glass Background ──
            val showSearch = layout.showSearchButton || searchPresence > 0f
            if (showSearch) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = -horizontalMargin, y = 0.dp)
                        .size(searchSize)
                        .graphicsLayer {
                            alpha = searchPresence
                            scaleX = searchTotalScaleX
                            scaleY = searchTotalScaleY
                            translationX = searchTotalTx
                            translationY = searchTotalTy
                        }
                        .meloXLiquidBottomBar(
                            shape = navShape,
                            tint = bottomLiquidGlassTint(),
                            surfaceColor = navigationSurface,
                            pressProgress = 0f,
                            refractionHeight = lerpDp(10.dp, 8.dp, bounceFrac),
                        ),
                )
            }

            val navOffsetXPx = with(density) { navOffsetX.toPx() }
            val horizontalMarginPx = with(density) { horizontalMargin.toPx() }
            val navRestHalfW = measuredNavWidthPx.coerceAtLeast(1) / 2f
            val navRestHalfH = navHeightPx / 2f
            val navRestCenterX = if (isRtl) chromeMaxWidthPx - navOffsetXPx - navRestHalfW else navOffsetXPx + navRestHalfW
            val navRestCenterY = chromeHeightPx - navRestHalfH
            val navPill = TabBarFusionPill(
                centerX = navRestCenterX + navTransform.translationX,
                centerY = navRestCenterY,
                halfWidth = navRestHalfW * navTransform.scaleX,
                halfHeight = navRestHalfH * navTransform.scaleY,
                lift = navLift.coerceIn(0f, 1f),
                restHalfWidth = navRestHalfW,
                restHalfHeight = navRestHalfH,
            )

            val searchRestHalf = searchSizePx / 2f
            val searchRestCenterX = if (isRtl) horizontalMarginPx + searchRestHalf else chromeMaxWidthPx - horizontalMarginPx - searchRestHalf
            val searchRestCenterY = chromeHeightPx - searchRestHalf
            val searchPill = TabBarFusionPill(
                centerX = searchRestCenterX + searchTotalTx,
                centerY = searchRestCenterY + searchTotalTy,
                halfWidth = searchRestHalf * searchTotalScaleX,
                halfHeight = searchRestHalf * searchTotalScaleY,
                lift = searchLift.coerceIn(0f, 1f),
                restHalfWidth = searchRestHalf,
                restHalfHeight = searchRestHalf,
            )

            val blendDp = tabBarFusionBlendDp(navPill.lift, searchPill.lift)
            val blurDp = if (LocalNavigationPreset.current == GlassTabBarPreset.Standard) 8.dp else 2.dp
            val darkThemeNow = isMeloXDarkTheme()
            val canFuse = fusionOverlay != null && !frostedGlass && showSearch && searchPresence > 0.5f && meloXGlassAvailable()

            // ── Layer C: Shared Goo Fusion Bridge (behind foreground icons & droplet) ──
            if (canFuse) {
                Box(Modifier.matchParentSize()) {
                    fusionOverlay(
                        navPill,
                        searchPill,
                        blendDp,
                        navigationSurface,
                        blurDp,
                        darkThemeNow,
                        tone,
                    )
                }
            }

            val tabsBackdrop = rememberLayerBackdrop()
            val lensLift = safeProgress(dockMotion.lift.value)
            val tabScale: () -> Float = { lerp(1f, 1.2f, lensLift) }
            val accentColor = LocalNavigationAccent.current ?: MeloXSystemColors.Red
            val indicatorAlpha by animateFloatAsState(
                targetValue = if (dockExpanded && (selectedTab != AppTab.Search || lensLift > 0.001f)) 1f else 0f,
                animationSpec = spring(stiffness = 180f, dampingRatio = 0.7f),
                label = "melox-indicator-alpha",
            )
            val showIndicator = indicatorAlpha > 0.001f && !frostedGlass

            // ── Layer D: Navigation Capsule Foreground & Whole-Bar Drag Input ──
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = navOffsetX, y = 0.dp)
                    .width(navWidth)
                    .height(navHeight)
                    .then(
                        if (LocalNavigationLight.current == null && !frostedGlass && dockExpanded) {
                            dockHighlight.gestureModifier
                        } else {
                            Modifier
                        },
                    )
                    .pointerInput(dockMotion, dockExpanded, frostedGlass, tabCount) {
                        if (!dockExpanded || frostedGlass) return@pointerInput
                        awaitPointerEventScope {
                            var activeId: PointerId? = null
                            var tracker = VelocityTracker()
                            try {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val newDown = event.changes.lastOrNull { change ->
                                        change.changedToDownIgnoreConsumed() && !change.isConsumed
                                    }
                                    if (newDown != null) {
                                        activeId = newDown.id
                                        tracker = VelocityTracker().apply {
                                            addPosition(newDown.uptimeMillis, newDown.position)
                                        }
                                        val startPos = tabBarPositionAt(
                                            localX = newDown.position.x,
                                            navWidthPx = currentNavWidthPx.toFloat(),
                                            edgePaddingPx = currentEdgePaddingPx,
                                            tabWidthPx = currentTabWidthPx,
                                            count = tabCount,
                                            isRtl = currentIsRtl,
                                        )
                                        dockMotion.press(
                                            localX = newDown.position.x,
                                            position = startPos,
                                            hasSelection = currentSelectedTab != AppTab.Search,
                                        )
                                        continue
                                    }

                                    val currentId = activeId ?: continue
                                    val pointer = event.changes.firstOrNull { it.id == currentId }
                                    if (pointer == null || !pointer.pressed) {
                                        activeId = null
                                        val velocityX = runCatching { tracker.calculateVelocity().x }
                                            .getOrDefault(0f)
                                            .finiteOrZero()
                                        val commit = pointer != null && !pointer.isConsumed
                                        val result = dockMotion.release(
                                            commit = commit,
                                            velocityX = velocityX,
                                            tabWidthPx = currentTabWidthPx,
                                            isRtl = currentIsRtl,
                                            actionTabs = currentActionTabs,
                                            tabs = currentPrimaryTabs.map { it.first },
                                            selectedIndex = currentSelectedIndex,
                                            hasSelection = currentSelectedTab != AppTab.Search,
                                        )
                                        if (result.flingChanged) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        val commitIndex = result.commitIndex
                                        if (commitIndex != null) {
                                            if (currentProgress < 0.56f) {
                                                currentOnSelect(currentPrimaryTabs[commitIndex].first)
                                            } else if (currentProgress >= 0.68f) {
                                                currentOnSelect(currentSelectedTab)
                                            }
                                        }
                                        continue
                                    }

                                    tracker.addPosition(pointer.uptimeMillis, pointer.position)
                                    val movePos = tabBarPositionAt(
                                        localX = pointer.position.x,
                                        navWidthPx = currentNavWidthPx.toFloat(),
                                        edgePaddingPx = currentEdgePaddingPx,
                                        tabWidthPx = currentTabWidthPx,
                                        count = tabCount,
                                        isRtl = currentIsRtl,
                                    )
                                    val crossed = dockMotion.drag(
                                        localX = pointer.position.x,
                                        position = movePos,
                                        navWidthPx = currentNavWidthPx.toFloat(),
                                        navHeightPx = currentNavHeightPx,
                                        touchSlopPx = viewConfiguration.touchSlop,
                                        density = density.density,
                                        limitDrag = currentLimitDrag,
                                    )
                                    if (crossed) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    if (dockMotion.dragging) {
                                        pointer.consume()
                                    }
                                }
                            } finally {
                                if (activeId != null && dockMotion.pressedIndex != null) {
                                    dockMotion.cancel(currentSelectedIndex.coerceAtLeast(0))
                                }
                            }
                        }
                    }
                    .graphicsLayer {
                        scaleX = navTransform.scaleX
                        scaleY = navTransform.scaleY
                        translationX = navTransform.translationX
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                // ══ Layer 1：可见面板内容（随收缩进度淡出，不含面板材质）════════════
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = expandedLayerAlpha }
                        .padding(horizontal = edgePadding),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    primaryTabs.forEach { (tab, glyph) ->
                        RootTabButton(
                            tab = tab,
                            title = tab.titleFor(),
                            glyph = glyph,
                            selected = false,
                            semanticSelected = tab == selectedTab,
                            selectedTint = frostedGlass && tab == selectedTab,
                            labelAlpha = labelAlpha,
                            interactive = dockExpanded,
                            pointerClickable = frostedGlass,
                            onClick = { onSelect(tab) },
                        )
                    }
                }

                // ══ 收缩态圆心标 ════════════════════════════════════════════════
                if (compactLayerAlpha > 0.001f) {
                    val compactTitle = selectedTab.titleFor()
                    val compactGlyph =
                        if (selectedTab == AppTab.Search) RootGlyph.Home else selectedTab.rootGlyph()
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = compactLayerAlpha }
                            .zIndex(2f)
                            .then(
                                if (compactLayerAlpha > 0.5f) {
                                    Modifier.clickable(role = Role.Tab) { onSelect(selectedTab) }
                                        .semantics {
                                            contentDescription = compactTitle
                                            selected = selectedTab != AppTab.Search
                                        }
                                } else {
                                    Modifier
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        RootGlyphIcon(
                            tab = if (selectedTab == AppTab.Search) visibleRootTabs.first() else selectedTab,
                            glyph = compactGlyph,
                            modifier = Modifier.size(25.dp),
                            color = if (selectedTab == AppTab.Search) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                LocalNavigationAccent.current ?: MeloXSystemColors.Red
                            },
                            selected = selectedTab != AppTab.Search,
                        )
                    }
                }
            }

            // ── Layer E: Search Button Foreground & Elastic Press/Drag ──
            val searchIconSize = lerpDp(28.dp, 27.dp, bounceFrac)
            val searchIconColor = if (selectedTab == AppTab.Search) {
                LocalNavigationAccent.current ?: MeloXSystemColors.Red
            } else {
                MaterialTheme.colorScheme.onSurface
            }
            if (showSearch) {
                val searchContentDescription = AppTab.Search.titleFor()
                val searchInteractive = searchEnabled && layout.showSearchButton && searchPresence > 0.5f
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = -horizontalMargin, y = 0.dp)
                        .size(searchSize)
                        .semantics {
                            contentDescription = searchContentDescription
                            role = Role.Button
                            if (!searchInteractive) disabled()
                            onClick {
                                if (currentSearchEnabled && currentShowSearchButton && currentSearchPresence > 0.5f) {
                                    currentOnSelect(AppTab.Search)
                                    true
                                } else false
                            }
                        }
                        .pointerInput(searchMotion, searchInteractive) {
                            if (!searchInteractive) return@pointerInput
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                if (down.isConsumed) return@awaitEachGesture
                                searchMotion.press()
                                var wasCancelled = false
                                try {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        if (event.changes.any { it.id != down.id && it.pressed }) {
                                            wasCancelled = true
                                            break
                                        }
                                        val pointer = event.changes.firstOrNull { it.id == down.id }
                                        if (pointer == null || !pointer.pressed) {
                                            if (pointer == null || pointer.isConsumed ||
                                                pointer.position.x !in 0f..size.width.toFloat() ||
                                                pointer.position.y !in 0f..size.height.toFloat()
                                            ) {
                                                wasCancelled = true
                                            }
                                            break
                                        }
                                        val delta = pointer.position - down.position
                                        searchMotion.drag(
                                            delta = delta,
                                            widthPx = size.width.toFloat().coerceAtLeast(1f),
                                            heightPx = size.height.toFloat().coerceAtLeast(1f),
                                            density = density.density,
                                            limitDrag = currentLimitDrag,
                                        )
                                        if (delta.getDistance() > viewConfiguration.touchSlop) {
                                            pointer.consume()
                                        }
                                    }
                                } finally {
                                    searchMotion.release()
                                }
                                if (!wasCancelled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    currentOnSelect(AppTab.Search)
                                }
                            }
                        }
                        .graphicsLayer {
                            alpha = searchPresence
                            scaleX = searchTotalScaleX
                            scaleY = searchTotalScaleY
                            translationX = searchTotalTx
                            translationY = searchTotalTy
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    RootGlyphIcon(
                        glyph = RootGlyph.Search,
                        modifier = Modifier.size(searchIconSize),
                        color = searchIconColor,
                        selected = selectedTab == AppTab.Search,
                    )
                }
            }

            // ── Layer 2: Full-Row Invisible Capture Sibling (Nav + Search + Fusion) ──
            // Recorded into `tabsBackdrop` as a pure sibling so the upper droplet
            // (Layer 3) can refract the adjacent search button and goo fusion neck
            // without any backdrop recursion.
            if (showIndicator) {
                val captureAdjacent = lensLift > 0.001f && showSearch && searchPresence > 0.01f
                val dropletHalfHPx = with(density) { dropletHeight.toPx().coerceAtLeast(1f) } / 2f
                val captureNavPill = navPill.copy(
                    halfHeight = dropletHalfHPx * navTransform.scaleY,
                    restHalfHeight = dropletHalfHPx,
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clearAndSetSemantics { }
                        .alpha(0f)
                        .layerBackdrop(tabsBackdrop)
                        .drawBehind {
                            dockMotion.lift.value
                            dockHighlight.pressProgress
                        },
                ) {
                    // 2a. Nav capture glass surface
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = navOffsetX, y = 0.dp)
                            .width(navWidth)
                            .height(navHeight)
                            .graphicsLayer {
                                scaleX = navTransform.scaleX
                                scaleY = navTransform.scaleY
                                translationX = navTransform.translationX
                            },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Box(
                            modifier = Modifier
                                .meloXLiquidCaptureLayer(
                                    shape = navShape,
                                    surfaceColor = navigationSurface,
                                    pressProgress = lensLift,
                                )
                                .meloXPanelDecoration(navShape, panelDecoration, navHeight)
                                .then(if (LocalNavigationLight.current == null) dockHighlight.modifier else Modifier)
                                .height(dropletHeight)
                                .fillMaxWidth(),
                        )
                    }

                    // 2b. Adjacent search button capture glass (only while lifted)
                    if (captureAdjacent) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = -horizontalMargin, y = 0.dp)
                                .size(searchSize)
                                .graphicsLayer {
                                    alpha = searchPresence
                                    scaleX = searchTotalScaleX
                                    scaleY = searchTotalScaleY
                                    translationX = searchTotalTx
                                    translationY = searchTotalTy
                                }
                                .meloXLiquidCaptureLayer(
                                    shape = navShape,
                                    surfaceColor = navigationSurface,
                                    pressProgress = 1f,
                                ),
                        )
                    }

                    // 2c. Goo fusion bridge capture (drawn above 2a/2b so feather melts facing rims)
                    if (captureAdjacent && canFuse) {
                        Box(Modifier.matchParentSize()) {
                            fusionOverlay(
                                captureNavPill,
                                searchPill,
                                blendDp,
                                navigationSurface,
                                blurDp,
                                darkThemeNow,
                                tone,
                            )
                        }
                    }

                    // 2d. Nav accent-tinted icons above the fused glass surface
                    CompositionLocalProvider(LocalGlassTabScale provides tabScale) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = navOffsetX, y = 0.dp)
                                .width(navWidth)
                                .height(navHeight)
                                .graphicsLayer {
                                    scaleX = navTransform.scaleX
                                    scaleY = navTransform.scaleY
                                    translationX = navTransform.translationX
                                },
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Row(
                                modifier = Modifier
                                    .height(dropletHeight)
                                    .fillMaxWidth()
                                    .padding(horizontal = edgePadding),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                primaryTabs.forEach { (tab, glyph) ->
                                    RootTabButton(
                                        tab = tab,
                                        title = tab.titleFor(),
                                        glyph = glyph,
                                        selected = false,
                                        labelAlpha = labelAlpha,
                                        interactive = false,
                                        colorFilterTint = accentColor,
                                        onClick = {},
                                    )
                                }
                            }
                        }
                    }

                    // 2e. Search button icon above the fused glass surface
                    if (captureAdjacent) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = -horizontalMargin, y = 0.dp)
                                .size(searchSize)
                                .graphicsLayer {
                                    alpha = searchPresence
                                    scaleX = searchTotalScaleX
                                    scaleY = searchTotalScaleY
                                    translationX = searchTotalTx
                                    translationY = searchTotalTy
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            RootGlyphIcon(
                                glyph = RootGlyph.Search,
                                modifier = Modifier.size(searchIconSize),
                                color = searchIconColor,
                                selected = selectedTab == AppTab.Search,
                            )
                        }
                    }
                }
            }

            // ── Layer 3: Upper Droplet Lens (sibling above Layer E & Layer 2) ──
            if (showIndicator) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = navOffsetX, y = -(navHeight - dropletHeight) / 2)
                        .graphicsLayer {
                            translationX = tabBarDropletTranslationX(
                                lensPos = dockMotion.lens.value,
                                tabCount = tabCount,
                                isRtl = isRtl,
                                edgePaddingPx = edgePaddingPx,
                                tabWidthPx = tabWidthPx,
                                navRestHalfW = navRestHalfW,
                                navRestCenterX = navRestCenterX,
                                navOffsetXPx = navOffsetXPx,
                                chromeMaxWidthPx = chromeMaxWidthPx.toFloat(),
                                dropletBoxWidthPx = size.width,
                                navScaleX = navTransform.scaleX,
                                navTranslationX = navTransform.translationX,
                            )
                            alpha = indicatorAlpha
                        }
                        .meloXLiquidTabSelection(
                            shape = navShape,
                            selected = true,
                            tint = selectionTint,
                            panelBackdrop = tabsBackdrop,
                            pressProgress = lensLift,
                            layerBlock = {
                                val (sx, sy) = tabBarDropletScale(
                                    baseScaleX = dockMotion.scaleX.value,
                                    baseScaleY = dockMotion.scaleY.value,
                                    velocity = dockMotion.velocity.value,
                                )
                                scaleX = sx
                                scaleY = sy
                            },
                        )
                        .height(dropletHeight)
                        .width(dropletWidth),
                    contentAlignment = Alignment.Center,
                ) {
                }
            }
        }
    }
}

@Composable
private fun RowScope.RootTabButton(
    tab: AppTab,
    title: String,
    glyph: RootGlyph,
    selected: Boolean,
    semanticSelected: Boolean = selected,
    // ⚠ **只上强调色，不动字形/语义** —— 专给「毛玻璃模式下没有水珠指示器」用。
    //   为什么不直接复用 `selected`：`selected` 是**三件事捆在一起**的开关 ——
    //     ① `desiredForeground` 的强调红；② `RootGlyphIcon` 的 Fill/Regular 字形；
    //     ③ 语义 `selected`。
    //   而液态模式透过水珠看到的那张图来自 **L2 捕获层**，那里是恒 `selected = false`
    //   ⇒ 折射出来的是 **Regular 轮廓 + 强调红 + SemiBold 标签**。
    //   若毛玻璃模式直接传 `selected = true`，字形会跳成 Fill ⇒ 同一个 tab 在两种
    //   模式下的**图标形状**都对不上（「毛玻璃模式的房子是实心的，玻璃模式是空心的」）。
    //   ⇒ 拆出这个参数，让毛玻璃模式与液态模式的观感逐项相等。
    selectedTint: Boolean = false,
    labelAlpha: Float,
    // 原先这里有个 `dark: Boolean` 且完全没人用。改成「整棵子树插值配色」后，
    // 前景直接读 `colorScheme.onSurface` 就会跟着动 ⇒ 该参数连调用点一并删掉。
    interactive: Boolean = true,
    pointerClickable: Boolean = true,
    // ⚠ **「指示器划过才变色」的全部机关就在这一个参数**（BiliNext `GlassTabItem.colorFilterTint`）：
    //   非 null ⇒ 该 tab 无条件用这个颜色（`selected` 被无视），用于 **L2 隐形捕获层**，
    //   把整层 tab 都染成强调色；层本身 `alpha(0f)` 看不见，**只有水珠采样到的那一格会被"照"出来**
    //   ⇒ 水珠移到哪，哪格就亮成强调色 —— 不需要任何逐 tab 动画。
    //   L1 可见面板传 null ⇒ `selected` 生效（MeloX 保留红色口径）。
    colorFilterTint: Color? = null,
    onClick: () -> Unit,
) {
    val desiredForeground = when {
        colorFilterTint != null -> colorFilterTint
        // `selectedTint`（毛玻璃模式的强调色）与 `selected` 同色、同动画路径。
        selected || selectedTint -> LocalNavigationAccent.current ?: MeloXSystemColors.Red
        // 回到 `colorScheme.onSurface` —— 外层 `BottomBarToneTheme` 已经把整套配色
        // 插值过，这个读值自己就会跟着动，**不需要**再在这里写端点。
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
    }
    val foreground by animateColorAsState(
        targetValue = desiredForeground,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 480f),
        label = "melox-tab-foreground",
    )
    // BiliNext `GlassTabItem(scaleOverride = tabScale)` 的等价物：
    // Layer 2 捕获层里的 tab 内容随按压放大（1 → 1.2×），只影响**被水珠折射的那张图**。
    // 可见面板（Layer 1）不提供 LocalGlassTabScale ⇒ 默认恒 1f，不受影响。
    val tabScale = LocalGlassTabScale.current()
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .graphicsLayer {
                scaleX = tabScale
                scaleY = tabScale
            }
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .then(
                if (interactive) {
                    val clickableModifier = if (pointerClickable) {
                        Modifier.clickable(
                            interactionSource = null,
                            indication = null,
                            role = Role.Tab,
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    }
                    clickableModifier.semantics {
                        contentDescription = title
                        role = Role.Tab
                        this.selected = semanticSelected
                        if (!pointerClickable) {
                            onClick {
                                onClick()
                                true
                            }
                        }
                    }
                } else Modifier.clearAndSetSemantics { },
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val customContent = LocalMeloXTabContents.current[tab]
        if (customContent != null) {
            customContent(foreground, semanticSelected)
            return@Column
        }
        RootGlyphIcon(
            tab = tab,
            glyph = glyph,
            modifier = Modifier.size(24.dp),
            color = foreground,
            selected = selected,
        )
        if (LocalMeloXShowLabels.current) Text(
            text = title,
            modifier = Modifier.graphicsLayer { alpha = labelAlpha },
            fontSize = 11.sp,
            lineHeight = 13.sp,
            // BiliNext L704：`colorFilterTint != null` 也算「强调」→ SemiBold
            // ⚠ `selectedTint` 也算：液态模式下透过水珠看到的标签就是 SemiBold
            //   （L2 恒 `colorFilterTint != null`）⇒ 毛玻璃模式必须同字重，否则
            //   「切到毛玻璃标签变细」。
            fontWeight = if (selected || selectedTint || colorFilterTint != null) {
                FontWeight.SemiBold
            } else {
                FontWeight.Medium
            },
            color = foreground,
        )
    }
}

/** Native artwork participates in the same clipped refraction capture as tab content. */
private fun Modifier.meloXPanelDecoration(
    shape: Shape, decoration: MeloXPanelDecoration?, panelHeight: Dp,
): Modifier = if (decoration == null) this else drawWithCache {
    val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
    val overflow = (panelHeight.toPx() - size.height) / 2f
    onDrawWithContent {
        clipPath(path) { inset(vertical = -overflow) { decoration() } }
        drawContent()
    }
}

private enum class RootGlyph { Home, Explore, Library, Podcasts, Downloads, Cloud, Settings, Search }

@Composable
@Suppress("UNUSED_PARAMETER")
private fun AppTab.titleFor(): String = LocalMeloXTabLabels.current[this]
    ?: if (titleRes != 0) stringResource(titleRes) else name.removePrefix("custom:")

private fun AppTab.rootGlyph(): RootGlyph = when (this) {
    AppTab.Home -> RootGlyph.Home
    AppTab.Explore -> RootGlyph.Explore
    AppTab.Library -> RootGlyph.Library
    AppTab.Podcasts -> RootGlyph.Podcasts
    AppTab.Downloads -> RootGlyph.Downloads
    AppTab.Cloud -> RootGlyph.Cloud
    AppTab.Settings -> RootGlyph.Settings
    AppTab.Search -> RootGlyph.Search
    else -> RootGlyph.Home
}

@Composable
fun MeloXNavigationIcon(tab: AppTab, modifier: Modifier, color: Color, selected: Boolean = false) {
    RootGlyphIcon(tab = tab, glyph = tab.rootGlyph(), modifier = modifier, color = color, selected = selected)
}

@Composable
private fun RootGlyphIcon(
    tab: AppTab? = null,
    glyph: RootGlyph,
    modifier: Modifier,
    color: Color,
    selected: Boolean = false,
) {
    LocalMeloXTabIcons.current[tab ?: AppTab.valueOf(glyph.name)]?.let { customIcon ->
        customIcon(modifier, color, selected)
        return
    }
    if (tab != null && tab.titleRes == 0) {
        Text(tab.titleFor().take(1), modifier = modifier, color = color)
        return
    }
    // The home tab uses the custom house vector (traced from the user's image)
    // instead of the tinted symbol glyph, so tint applies to it like the others.
    if (glyph == RootGlyph.Home) {
        Icon(
            painter = painterResource(R.drawable.melox_home_tab),
            contentDescription = null,
            modifier = modifier,
            tint = color,
        )
        return
    }
    MeloXSymbolIcon(
        symbol = when (glyph) {
            RootGlyph.Home -> MeloXSymbol.Home
            RootGlyph.Explore -> MeloXSymbol.Explore
            RootGlyph.Library -> MeloXSymbol.Library
            RootGlyph.Podcasts -> MeloXSymbol.RadioWaves
            RootGlyph.Downloads -> MeloXSymbol.Download
            RootGlyph.Cloud -> MeloXSymbol.Storage
            RootGlyph.Settings -> MeloXSymbol.Settings
            RootGlyph.Search -> MeloXSymbol.Search
        },
        modifier = modifier,
        color = color,
        variant = if (selected) MeloXSymbolVariant.Fill else MeloXSymbolVariant.Regular,
    )
}

private fun smoothStep(value: Float, start: Float, end: Float): Float {
    if (end <= start) return if (value >= end) 1f else 0f
    val t = ((value - start) / (end - start)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun lerpDp(start: Dp, end: Dp, progress: Float): Dp =
    (start.value + (end.value - start.value) * progress.coerceIn(0f, 1f)).dp

/**
 * 与 [lerpDp] 相同，但**不夹** fraction —— 专供带过冲的几何。
 *
 * ⚠ 必须用这个版本，否则弹簧的过冲会在最后一步被 [lerpDp] 吃掉，Q 弹永远看不见。
 * fraction 由 [sprungFrac] 产出，已限幅，不会把布局撑爆；但**外扩方向**是否安全
 * 取决于该几何周围有没有邻居 —— 现在这件事交给**弹簧参数自己**，不再做事后压缩：
 * nav 展开方向的越界量由 `MeloXSprings.BottomBarExpandBounce` 定死在 6.02dp
 * （右预算 4dp + 左侧让出 2dp），再按 `NavExpandLeftShare` 落到两端；
 * 收缩方向由 0.30 那条管着（10.30dp，四周没有邻居）。
 */
private fun lerpDpBouncy(start: Dp, end: Dp, fraction: Float): Dp =
    (start.value + (end.value - start.value) * fraction).dp

/**
 * BiliNext `LiquidGlassTabsBar.kt` L99 的等价物：让 Layer 2（隐形捕获层）里的
 * tab 内容在按压时整体放大（`lerp(1f, 1.2f, pressProgress)`）。
 *
 * ⚠ 它**只影响捕获层的背板内容**（= 被水珠折射的那张图），不影响可见面板 ——
 * 所以「按压时图标放大」这件事在本项目只表现为折射内容的呼吸感，1:1 复刻 BiliNext。
 */
private val LocalGlassTabScale: ProvidableCompositionLocal<() -> Float> =
    staticCompositionLocalOf { { 1f } }

// ════════════════════════════════════════════════════════════════════════════
//  Flutter GlassTabBar / FloatingNavigationBar / ElasticPress Motion Parity
// ════════════════════════════════════════════════════════════════════════════

internal data class TabBarTransform(
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val translationX: Float = 0f,
    val translationY: Float = 0f,
)

internal data class TabBarReleaseResult(
    val commitIndex: Int?,
    val flingChanged: Boolean,
)

internal fun tabBarRubberBand(overshoot: Float, limit: Float): Float {
    if (!overshoot.isFinite() || !limit.isFinite() || limit <= 0f) return 0f
    val growth = abs(overshoot) * 0.55f / limit
    return limit * (1f - 1f / (growth + 1f)) * sign(overshoot)
}

internal fun tabBarPositionAt(
    localX: Float,
    navWidthPx: Float,
    edgePaddingPx: Float,
    tabWidthPx: Float,
    count: Int,
    isRtl: Boolean = false,
): Float {
    val lastIndex = (count - 1).coerceAtLeast(0).toFloat()
    val dx = if (isRtl) navWidthPx - localX else localX
    val raw = (dx - edgePaddingPx) / tabWidthPx.coerceAtLeast(1f) - 0.5f
    return when {
        raw < 0f -> tabBarRubberBand(raw, 0.35f)
        raw > lastIndex -> lastIndex + tabBarRubberBand(raw - lastIndex, 0.35f)
        else -> raw
    }
}

internal fun tabBarDropletTranslationX(
    lensPos: Float,
    tabCount: Int,
    isRtl: Boolean,
    edgePaddingPx: Float,
    tabWidthPx: Float,
    navRestHalfW: Float,
    navRestCenterX: Float,
    navOffsetXPx: Float,
    chromeMaxWidthPx: Float,
    dropletBoxWidthPx: Float,
    navScaleX: Float,
    navTranslationX: Float,
): Float {
    val visualPos = if (isRtl) (tabCount - 1) - lensPos else lensPos
    val localCenterX = edgePaddingPx + (visualPos + 0.5f) * tabWidthPx
    val targetCenterX = navRestCenterX + (localCenterX - navRestHalfW) * navScaleX + navTranslationX
    val restBoxLeftX = if (isRtl) chromeMaxWidthPx - navOffsetXPx - dropletBoxWidthPx else navOffsetXPx
    val restBoxCenterX = restBoxLeftX + dropletBoxWidthPx / 2f
    return (targetCenterX - restBoxCenterX).finiteOrZero()
}

internal fun tabBarFlingIndex(
    target: Float,
    pressed: Int,
    velocityPxPerSec: Float,
    tabWidthPx: Float,
    count: Int,
    isRtl: Boolean = false,
): Int {
    val lastIndex = (count - 1).coerceAtLeast(0)
    val dir = if (isRtl) -1f else 1f
    val lead = velocityPxPerSec * dir / tabWidthPx.coerceAtLeast(1f) * 0.1f
    return (target + lead).roundToInt()
        .coerceIn(pressed - 1, pressed + 1)
        .coerceIn(0, lastIndex)
}

internal fun tabBarCapsuleTransform(
    navWidthPx: Float,
    navHeightPx: Float,
    lift: Float,
    pullPx: Float,
    density: Float,
): TabBarTransform {
    val clampedLift = lift.coerceAtLeast(0f).finiteOrZero()
    val safePull = pullPx.finiteOrZero()
    if (clampedLift == 0f && safePull == 0f) return TabBarTransform()
    val w = navWidthPx.coerceAtLeast(1f)
    val h = navHeightPx.coerceAtLeast(1f)
    val longest = maxOf(w, h)
    val swell = 1f + clampedLift * minOf(0.25f, 8f * density / longest)
    val sx = (swell * (1f + abs(safePull) / w * 0.12f)).finiteOrZero()
    return TabBarTransform(
        scaleX = if (sx > 0f) sx else 1f,
        scaleY = if (swell > 0f) swell else 1f,
        translationX = safePull,
        translationY = 0f,
    )
}

internal fun tabBarSearchTransform(
    searchSizePx: Float,
    lift: Float,
    pullX: Float,
    pullY: Float,
    density: Float,
): TabBarTransform {
    val clampedLift = lift.coerceAtLeast(0f).finiteOrZero()
    val safeX = pullX.finiteOrZero()
    val safeY = pullY.finiteOrZero()
    if (clampedLift == 0f && safeX == 0f && safeY == 0f) return TabBarTransform()
    val side = searchSizePx.coerceAtLeast(1f)
    val swell = 1f + clampedLift * minOf(0.25f, 16f * density / side)
    val sx = (swell * (1f + abs(safeX) / side * 0.5f)).finiteOrZero()
    val sy = (swell * (1f + abs(safeY) / side * 0.5f)).finiteOrZero()
    return TabBarTransform(
        scaleX = if (sx > 0f) sx else 1f,
        scaleY = if (sy > 0f) sy else 1f,
        translationX = safeX,
        translationY = safeY,
    )
}

internal const val TAB_BAR_DROPLET_PRESSED_SCALE = 78f / 56f
internal const val TAB_BAR_PENDING_COMMIT_TIMEOUT_MS = 250L

internal fun tabBarDropletScale(
    baseScaleX: Float,
    baseScaleY: Float,
    velocity: Float,
): Pair<Float, Float> {
    val v = velocity.finiteOrZero() / 10f
    val sx = (baseScaleX.finiteOrZero() / (1f - (v * 0.75f).coerceIn(-0.2f, 0.2f))).coerceAtLeast(0.5f)
    val sy = (baseScaleY.finiteOrZero() * (1f - (v * 0.25f).coerceIn(-0.2f, 0.2f))).coerceAtLeast(0.5f)
    return sx to sy
}

internal fun tabBarFusionBlendDp(navLift: Float, searchLift: Float): Float =
    8f + 8f * maxOf(safeProgress(navLift), safeProgress(searchLift))

internal class TabBarRetargetSpring(initial: Float = 0f, private val rest: Float = 0.001f) {
    var value by mutableFloatStateOf(initial)
        private set
    var velocity by mutableFloatStateOf(0f)
        private set
    var moving by mutableStateOf(false)
        private set
    var target by mutableFloatStateOf(initial)
        private set
    private var stiffness = 1000f
    private var dampingRatio = 1f

    val acceleration: Float
        get() = -stiffness * (value - target) - 2f * dampingRatio * sqrt(stiffness) * velocity

    fun jumpTo(next: Float) {
        if (!next.isFinite()) return
        value = next
        target = next
        velocity = 0f
        moving = false
    }

    fun springTo(nextTarget: Float, spec: SpringSpec<Float>) {
        if (!nextTarget.isFinite()) return
        target = nextTarget
        stiffness = spec.stiffness
        dampingRatio = spec.dampingRatio
        val velThreshold = rest * maxOf(sqrt(stiffness.coerceAtLeast(0.001f)), 62.5f)
        moving = abs(value - target) > rest || abs(velocity) > velThreshold
        if (!moving) {
            value = target
            velocity = 0f
        }
    }

    fun advance(seconds: Float): Boolean {
        if (!moving) return false
        if (!seconds.isFinite() || seconds <= 0f) return moving
        val dt = seconds.toDouble()
        val omega = sqrt(stiffness.toDouble())
        val z = dampingRatio.toDouble()
        val start = (value - target).toDouble()
        val v = velocity.toDouble()
        val end: Double
        val endVelocity: Double
        when {
            z < 1.0 - 1e-7 -> {
                val wd = omega * sqrt(1.0 - z * z)
                val a = start
                val b = (v + z * omega * start) / wd
                val e = exp(-z * omega * dt)
                val c = cos(wd * dt)
                val s = sin(wd * dt)
                end = e * (a * c + b * s)
                endVelocity = e * (-z * omega * (a * c + b * s) + wd * (-a * s + b * c))
            }
            z > 1.0 + 1e-7 -> {
                val root = sqrt(z * z - 1.0)
                val slow = -omega * (z - root)
                val fast = -omega * (z + root)
                val a = (v - fast * start) / (slow - fast)
                val b = start - a
                val slowVal = a * exp(slow * dt)
                val fastVal = b * exp(fast * dt)
                end = slowVal + fastVal
                endVelocity = slow * slowVal + fast * fastVal
            }
            else -> {
                val c = v + omega * start
                val e = exp(-omega * dt)
                end = e * (start + c * dt)
                endVelocity = e * (v - omega * c * dt)
            }
        }
        value = (target.toDouble() + end).toFloat()
        velocity = endVelocity.toFloat()
        val velThreshold = rest * maxOf(omega.toFloat(), 62.5f)
        if (abs(value - target) < rest && abs(velocity) < velThreshold) {
            value = target
            velocity = 0f
            moving = false
        }
        return moving
    }
}

internal class TabBarDockMotion(initialIndex: Int, val count: Int) {
    val lens = TabBarRetargetSpring(initialIndex.coerceIn(0, (count - 1).coerceAtLeast(0)).toFloat())
    val lift = TabBarRetargetSpring()
    val scaleX = TabBarRetargetSpring(initial = 1f)
    val scaleY = TabBarRetargetSpring(initial = 1f)
    val velocity = TabBarRetargetSpring(rest = 0.01f)
    val swell = TabBarRetargetSpring()
    val stretch = TabBarRetargetSpring()

    private val channels = listOf(lens, lift, scaleX, scaleY, velocity, swell, stretch)
    var pressedIndex: Int? by mutableStateOf(null)
        private set
    var dragging: Boolean = false
        private set
    private var selected = initialIndex.coerceIn(0, (count - 1).coerceAtLeast(0))
    private val pendingCommits = ArrayDeque<Int>()
    var pendingCommitVersion by mutableIntStateOf(0)
        private set
    val hasPendingCommits: Boolean
        get() = pendingCommits.isNotEmpty()
    private var pressX = 0f
    private var dropping = false

    // Original Android native DampedDragState & InteractiveHighlight spring specs.
    private val travelSpec = spring<Float>(dampingRatio = 1f, stiffness = 1000f, visibilityThreshold = 0.001f)
    private val bouncyReturnSpec = spring<Float>(dampingRatio = 0.6f, stiffness = 380f, visibilityThreshold = 0.001f)
    private val liftSpec = spring<Float>(dampingRatio = 1f, stiffness = 1000f, visibilityThreshold = 0.001f)
    private val scaleXSpec = spring<Float>(dampingRatio = 0.6f, stiffness = 250f, visibilityThreshold = 0.001f)
    private val scaleYSpec = spring<Float>(dampingRatio = 0.7f, stiffness = 250f, visibilityThreshold = 0.001f)
    private val velocitySpec = spring<Float>(dampingRatio = 0.5f, stiffness = 300f, visibilityThreshold = 0.01f)
    private val followSpec = spring<Float>(dampingRatio = 1f, stiffness = 1000f, visibilityThreshold = 0.001f)
    private val pressSpec = spring<Float>(dampingRatio = 0.5f, stiffness = 300f, visibilityThreshold = 0.001f)
    private val trackSpec = spring<Float>(dampingRatio = 1f, stiffness = 1000f, visibilityThreshold = 0.001f)

    private fun indexAt(position: Float): Int =
        position.roundToInt().coerceIn(0, (count - 1).coerceAtLeast(0))

    fun select(index: Int, bouncy: Boolean = false) {
        val clamped = index.coerceIn(0, (count - 1).coerceAtLeast(0))
        val matchPos = pendingCommits.indexOfFirst { it == clamped }
        if (matchPos >= 0) {
            repeat(matchPos + 1) { pendingCommits.removeFirst() }
            selected = clamped
            if (pendingCommits.isEmpty() && bouncy && pressedIndex == null) {
                lens.springTo(clamped.toFloat(), bouncyReturnSpec)
                velocity.springTo(0f, velocitySpec)
            }
            return
        }
        pendingCommits.clear()
        if (selected == clamped && !bouncy) return
        selected = clamped
        if (pressedIndex == null) {
            if (bouncy) {
                lens.springTo(clamped.toFloat(), bouncyReturnSpec)
                velocity.springTo(0f, velocitySpec)
            } else {
                val alreadyMovingThere = dropping && abs(lens.target - clamped.toFloat()) <= 0.001f
                if (!alreadyMovingThere) {
                    dropping = true
                    lift.springTo(1f, liftSpec)
                    scaleX.springTo(TAB_BAR_DROPLET_PRESSED_SCALE, scaleXSpec)
                    scaleY.springTo(TAB_BAR_DROPLET_PRESSED_SCALE, scaleYSpec)
                    lens.springTo(clamped.toFloat(), travelSpec)
                    velocity.springTo(0f, velocitySpec)
                    dropLift()
                }
            }
        }
    }

    fun reconcileWithHost(hostIndex: Int) {
        if (pressedIndex != null || pendingCommits.isEmpty()) return
        val clamped = hostIndex.coerceIn(0, (count - 1).coerceAtLeast(0))
        pendingCommits.clear()
        selected = clamped
        if (abs(lens.target - clamped.toFloat()) > 0.001f || abs(lens.value - clamped.toFloat()) > 0.001f) {
            dropping = true
            lens.springTo(clamped.toFloat(), travelSpec)
            velocity.springTo(0f, velocitySpec)
            dropLift()
        }
    }

    fun press(localX: Float, position: Float, hasSelection: Boolean = true) {
        pressX = localX
        dragging = false
        dropping = false
        val index = indexAt(position)
        pressedIndex = index
        if (!hasSelection && lift.value <= 0.001f) {
            lens.jumpTo(index.toFloat())
        }
        stretch.springTo(0f, pressSpec)
        swell.springTo(1f, pressSpec)
        lift.springTo(1f, liftSpec)
        scaleX.springTo(TAB_BAR_DROPLET_PRESSED_SCALE, scaleXSpec)
        scaleY.springTo(TAB_BAR_DROPLET_PRESSED_SCALE, scaleYSpec)
        lens.springTo(index.toFloat(), travelSpec)
    }

    fun drag(
        localX: Float,
        position: Float,
        navWidthPx: Float,
        navHeightPx: Float,
        touchSlopPx: Float,
        density: Float,
        limitDrag: Boolean = true,
    ): Boolean {
        val old = pressedIndex ?: return false
        if (!dragging && abs(localX - pressX) < touchSlopPx) return false
        dragging = true
        val overshoot = localX - localX.coerceIn(0f, navWidthPx)
        val baseLimit = minOf(navWidthPx, navHeightPx) * (7f / 32f)
        val pullLimit = if (limitDrag) baseLimit else maxOf(baseLimit, 64f * density)
        stretch.springTo(tabBarRubberBand(overshoot, pullLimit), trackSpec)
        lens.springTo(position, followSpec)
        val next = indexAt(position)
        pressedIndex = next
        return next != old
    }

    fun release(
        commit: Boolean,
        velocityX: Float,
        tabWidthPx: Float,
        isRtl: Boolean,
        actionTabs: Set<AppTab>,
        tabs: List<AppTab>,
        selectedIndex: Int,
        hasSelection: Boolean = true,
    ): TabBarReleaseResult {
        val pressed = pressedIndex ?: return TabBarReleaseResult(null, false)
        val flingTarget = if (commit && dragging) {
            tabBarFlingIndex(lens.target, pressed, velocityX, tabWidthPx, count, isRtl)
        } else {
            pressed
        }
        val flingChanged = commit && dragging && flingTarget != pressed
        pressedIndex = null
        dragging = false
        dropping = true
        val isAction = tabs.getOrNull(flingTarget) in actionTabs
        val safeSelected = (pendingCommits.lastOrNull() ?: selectedIndex)
            .coerceIn(0, (count - 1).coerceAtLeast(0))
        val restIndex = if (commit && !isAction) flingTarget else safeSelected
        if (commit && !isAction) {
            val hostIndex = selectedIndex.coerceIn(0, (count - 1).coerceAtLeast(0))
            if (restIndex == hostIndex && pendingCommits.isEmpty()) {
                selected = restIndex
            } else {
                pendingCommits.addLast(restIndex)
                pendingCommitVersion++
            }
        }
        lens.springTo(restIndex.toFloat(), travelSpec)
        velocity.springTo(0f, velocitySpec)
        stretch.springTo(0f, pressSpec)
        swell.springTo(0f, pressSpec)
        dropLift()
        return TabBarReleaseResult(
            commitIndex = if (commit) flingTarget else null,
            flingChanged = flingChanged,
        )
    }

    fun cancel(selectedIndex: Int) {
        if (pressedIndex == null) return
        pressedIndex = null
        dragging = false
        dropping = true
        val safeSelected = (pendingCommits.lastOrNull() ?: selectedIndex)
            .coerceIn(0, (count - 1).coerceAtLeast(0))
        lens.springTo(safeSelected.toFloat(), travelSpec)
        velocity.springTo(0f, velocitySpec)
        stretch.springTo(0f, pressSpec)
        swell.springTo(0f, pressSpec)
        dropLift()
    }

    private fun dropLift() {
        val threshold = (count - 1).coerceAtLeast(1) * 0.025f
        if (dropping && pressedIndex == null && abs(lens.target - lens.value) <= threshold) {
            dropping = false
            lift.springTo(0f, liftSpec)
            scaleX.springTo(1f, scaleXSpec)
            scaleY.springTo(1f, scaleYSpec)
        }
    }

    fun advance(seconds: Float) {
        lens.advance(seconds)
        val span = (count - 1).coerceAtLeast(1).toFloat()
        val velocityTarget = if (dragging) (lens.velocity / span).finiteOrZero() else 0f
        if (velocityTarget != velocity.target) velocity.springTo(velocityTarget, velocitySpec)
        for (channel in channels) if (channel !== lens) channel.advance(seconds)
        dropLift()
    }

    suspend fun run() {
        while (true) {
            snapshotFlow { channels.any { it.moving } }.first { it }
            var last = withFrameNanos { it }
            while (channels.any { it.moving }) {
                val now = withFrameNanos { it }
                advance(((now - last) / 1_000_000_000.0).coerceAtLeast(0.0).toFloat())
                last = now
            }
        }
    }
}

internal class TabBarSearchMotion {
    val lift = TabBarRetargetSpring()
    val pullX = TabBarRetargetSpring()
    val pullY = TabBarRetargetSpring()
    private val channels = listOf(lift, pullX, pullY)

    private val pressSpec = spring<Float>(dampingRatio = 0.5f, stiffness = 300f, visibilityThreshold = 0.001f)
    private val trackSpec = spring<Float>(dampingRatio = 1f, stiffness = 1000f, visibilityThreshold = 0.001f)

    fun press() {
        lift.springTo(1f, pressSpec)
    }

    fun drag(delta: Offset, widthPx: Float, heightPx: Float, density: Float, limitDrag: Boolean = true) {
        val baseLimit = maxOf(1f, minOf(widthPx, heightPx) * (7f / 32f))
        val limit = if (limitDrag) baseLimit else maxOf(baseLimit, 64f * density)
        pullX.springTo(tabBarRubberBand(delta.x, limit), trackSpec)
        pullY.springTo(tabBarRubberBand(delta.y, limit), trackSpec)
    }

    fun release() {
        lift.springTo(0f, pressSpec)
        pullX.springTo(0f, pressSpec)
        pullY.springTo(0f, pressSpec)
    }

    fun advance(seconds: Float) {
        lift.advance(seconds)
        pullX.advance(seconds)
        pullY.advance(seconds)
    }

    suspend fun run() {
        while (true) {
            snapshotFlow { channels.any { it.moving } }.first { it }
            var last = withFrameNanos { it }
            while (channels.any { it.moving }) {
                val now = withFrameNanos { it }
                advance(((now - last) / 1_000_000_000.0).coerceAtLeast(0.0).toFloat())
                last = now
            }
        }
    }
}
