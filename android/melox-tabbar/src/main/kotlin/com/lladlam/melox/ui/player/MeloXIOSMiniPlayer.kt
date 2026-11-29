package com.lladlam.melox.ui.player

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import com.lladlam.melox.R
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Capsule
import com.lladlam.melox.ui.glass.bottomGlassSurfaceColor
import com.lladlam.melox.ui.glass.bottomLiquidGlassTint
import com.lladlam.melox.ui.glass.meloXLiquidBottomBar
import com.lladlam.melox.ui.glass.meloXLiquidContentTransform
import com.lladlam.melox.ui.glass.MeloXSymbol
import com.lladlam.melox.ui.glass.MeloXSymbolIcon
import com.lladlam.melox.ui.glass.MeloXSymbolVariant
import com.lladlam.melox.ui.glass.rememberMeloXLiquidInteraction
import com.lladlam.melox.playback.MeloXAudioReactiveSample
import com.lladlam.melox.ui.settings.MeloXSettingsRuntime
import kotlin.math.abs
import kotlin.math.exp

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MeloXIOSMiniPlayer(
    state: MeloXPlaybackUiState,
    onExpand: () -> Unit,
    compactProgress: Float = 0f,
    dynamicGlassEnabled: Boolean = true,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    applyPlayerArtworkScale: Boolean = true,
    audioSample: (String?) -> MeloXAudioReactiveSample = { MeloXAudioReactiveSample.Idle },
) {
    MeloXIOSMiniPlayer(
        state, onExpand, compactProgress, dynamicGlassEnabled, sharedTransitionScope,
        animatedVisibilityScope, applyPlayerArtworkScale, audioSample, showArtist = true,
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MeloXIOSMiniPlayer(
    state: MeloXPlaybackUiState,
    onExpand: () -> Unit,
    compactProgress: Float = 0f,
    dynamicGlassEnabled: Boolean = true,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    applyPlayerArtworkScale: Boolean = true,
    audioSample: (String?) -> MeloXAudioReactiveSample = { MeloXAudioReactiveSample.Idle },
    showArtist: Boolean,
    leadingControl: (@Composable () -> Unit)? = null,
    trailingControl: (@Composable () -> Unit)? = null,
) {
    if (!state.hasMedia) return

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeWidth = with(density) { LocalConfiguration.current.screenWidthDp.dp.toPx() }
    val contentOffset = remember { Animatable(0f) }
    val liquidInteraction = rememberMeloXLiquidInteraction()
    val latestState by rememberUpdatedState(state)
    var dragOffset by remember { mutableStateOf<Float?>(null) }
    var dragPlayback by remember { mutableStateOf<MeloXPlaybackUiState?>(null) }
    var settleJob by remember { mutableStateOf<Job?>(null) }
    var trackSlide by remember { mutableStateOf<MiniTrackSlide?>(null) }
    val trackSwipes = remember { Channel<MiniTrackSwipe>(Channel.UNLIMITED) }

    fun animateTrackOffset(offset: Float, slide: MiniTrackSlide?) {
        settleJob?.cancel()
        trackSlide = slide
        settleJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            contentOffset.snapTo(offset)
            if (slide == null) {
                contentOffset.animateTo(0f, spring(dampingRatio = .72f, stiffness = 430f))
            } else {
                contentOffset.animateTo(slide.direction * swipeWidth, spring(dampingRatio = .68f, stiffness = 360f))
                contentOffset.snapTo(0f)
            }
            trackSlide = null
        }
    }

    val animateLatestTrackOffset by rememberUpdatedState(::animateTrackOffset)
    fun finishTrackDrag(direction: Int) {
        val offset = dragOffset ?: return
        dragOffset = null
        dragPlayback = null
        if (direction == 0) animateTrackOffset(offset, null)
        else trackSwipes.trySend(MiniTrackSwipe(direction, offset))
    }

    LaunchedEffect(trackSwipes) {
        // A new swipe may replace the visual animation, but it must never
        // cancel an accepted playback request or resolve against a stale queue index.
        for (swipe in trackSwipes) {
            val outgoing = latestState
            if (!outgoing.hasMedia) continue
            if (swipe.offset == null && !outgoing.hasNext && outgoing.repeatMode == 0) continue
            val incoming = outgoing.adjacentMiniTrack(swipe.direction)
            if (swipe.offset != null && dragOffset == null) {
                animateLatestTrackOffset(
                    swipe.offset,
                    incoming?.let { MiniTrackSlide(outgoing, it, swipe.direction) },
                )
            }
            when {
                swipe.offset == null -> outgoing.next()
                swipe.direction < 0 -> outgoing.nextFromMiniPlayer()
                else -> outgoing.previousFromMiniPlayer()
            }
            if (outgoing.queue.size > 1) {
                withTimeoutOrNull(1_500L) {
                    snapshotFlow { latestState.currentIndex to latestState.mediaId }
                        .first { (index, mediaId) -> index != outgoing.currentIndex || mediaId != outgoing.mediaId }
                }
            }
        }
    }

    val expansionProgress = if (animatedVisibilityScope != null) {
        val value by animatedVisibilityScope.transition.animateFloat(
            transitionSpec = { meloXPlayerLinearFloatSpec() },
            label = "mini-player-expansion-progress",
        ) { visibility ->
            if (visibility == EnterExitState.Visible) 0f else 1f
        }
        value
    } else {
        0f
    }

    // All source chrome is driven by the same reversible expansion progress as
    // the full-player destination. The source fades as real composited content,
    // rather than only lowering text/icon colors, so the reverse transition is
    // equally visible when returning to the mini player.
    val miniChromeAlpha = 1f - smoothStep(expansionProgress, 0.10f, 0.58f)
    val miniSurfaceAlpha = 1f - smoothStep(expansionProgress, 0.02f, 0.48f)
    val playerArtworkScale = if (
        !applyPlayerArtworkScale || MeloXSettingsRuntime.reduceMotion || !MeloXSettingsRuntime.artworkMotionEnabled || state.isPlaying
    ) 1f else 0.74f
    val sharedArtworkScale = 1f +
        (playerArtworkScale - 1f) * smoothStep(expansionProgress, 0.30f, 0.88f)
    val sharedShellModifier =
        if (sharedTransitionScope != null && animatedVisibilityScope != null) {
            with(sharedTransitionScope) {
                Modifier.sharedBounds(
                    sharedContentState = rememberSharedContentState(key = sharedPlayerShellKey()),
                    animatedVisibilityScope = animatedVisibilityScope,
                    enter = EnterTransition.None,
                    exit = ExitTransition.None,
                    boundsTransform = MeloXPlayerShellBoundsTransform,
                    resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                )
            }
        } else {
            Modifier
        }

    val compact = compactProgress.coerceIn(0f, 1f)
    val artworkSize = lerpDp(40.dp, 30.dp, compact)
    val artworkRadius = 6.dp
    val compactNextAlpha = 1f - smoothStep(compact, 0.04f, 0.50f)
    val titleAlignment = if (showArtist) TextAlign.Start else TextAlign.Center
    val titleModifier = if (showArtist) Modifier else Modifier.fillMaxWidth()
    // 收缩态内容区(36dp) 比展开态(30dp) 更高 ⇒ 控件随内容区放大（用户口径）。
    // 用同一根 compact 曲线（与内边距同源），保证「栏高变化 ↔ 控件大小」同步、不会错拍。
    val controlMetric = smoothStep(compact, 0.20f, 0.80f)
    val controlSize = lerpDp(MiniControlSizeExpanded, MiniControlSizeCollapsed, controlMetric)
    val controlIconSize = lerpDp(MiniControlIconSizeExpanded, MiniControlIconSizeCollapsed, controlMetric)
    // 两圆之间的**圆缘**间距。图标间距 = 本值 + 2×圆内边距((size−icon)/2)。
    // 展开 (30−18)/2 = 6 ⇒ 图标间距 = gap + 12。
    val controlGap = lerpDp(MiniControlGapExpanded, MiniControlGapCollapsed, controlMetric)
    // 收缩后仍显示歌手，不再把这一行收成 0。
    val artistHeight = 15.dp
    // ── 排版必须**锁 dp、不锁 sp**（2026-09-25 跨机型修「作者名下沉被裁切」）────────
    //   故障现象：其他机型上「歌曲作者名下沉、下半截被切平」（真机截图实测作者名只画出
    //     约六成高度，切边正好落在 15dp 作者行盒的底沿）。
    //   根因：栏高恒 48dp、内容区恒 30dp（= 48 − 3·2 − 6·2），**而行盒是 dp、字身是 sp**。
    //     `sp` 随系统「字体大小」`fontScale` 等比放大（HyperOS / ColorOS / MIUI 常见
    //     1.15，用户还可能再调到 1.3+），而 dp 的行盒一分不涨 ⇒ 12sp 的作者名在
    //     fontScale=1.15 的机器上字身大 15%，descent 落到 15dp 行盒之外被裁掉。
    //     同一台基准机（fontScale=1.0）只差 1~2px，肉眼看不出来 —— 这正是「只有其他机型
    //     才复现」的原因，**不是玻璃/折射问题，别再往 backdrop 方向查**。
    //   ⚠ **必须是 `Dp.toSp()`，接收者要 `Dp` 而不是 `Float`**（2026-09-25 踩坑实录）：
    //     `Density` 上有两个同名的 `toSp` 重载，语义完全不同 ——
    //       · `Dp.toSp()`        = dp / fontScale  ⇒ 本栏要的「锁 dp」换算；
    //       · `Density.toSp(Float)` = **把入参当作 px**（字节码是 `toDp(value).toSp()`，
    //         即 value / density / fontScale）⇒ 写 `14f.toSp()` 会得到 3.5sp，
    //         在 density=4 的机器上字号直接**缩到 1/4**（真机实测：旧包标题宽 504px，
    //         误用后 126px，正好 ÷4 = ÷density；用户反馈「变得太小了」即此）。
    //     ⇒ 一律用 `with(density) { X.dp.toSp() }`，**不要**用 `Float.toSp()`。
    //   换算结果 = dp / fontScale，再乘回去 ⇒ 任何 fontScale 下本栏排版几何与基准机
    //   逐像素一致。**字号只由下面的 dp 常量决定，不要再写裸 `sp`、也不要用 Float.toSp。**
    val titleFontSize = with(density) { MiniTitleFontDp.dp.toSp() }
    val titleLineHeight = with(density) { MiniLineHeightDp.dp.toSp() }
    val artistFontSize = with(density) { MiniArtistFontDp.dp.toSp() }
    val artistLineHeight = with(density) { MiniLineHeightDp.dp.toSp() }
    // Keep both rows stable even when playback updates before the spring ends.
    val slide = trackSlide
    val shownPlayback = slide?.outgoing ?: dragPlayback ?: state
    val shownTitle = shownPlayback.title
    val shownArtist = shownPlayback.artist
    val shownArtwork = shownPlayback.artworkUrl
    val shownMediaId = shownPlayback.mediaId
    val visualOffset = dragOffset ?: contentOffset.value
    val dragDirection = slide?.direction ?: when {
        visualOffset < 0f -> -1
        visualOffset > 0f -> 1
        else -> 0
    }
    val adjacentEntry = slide?.incoming ?: shownPlayback.adjacentMiniTrack(dragDirection)
    val dragProgress = (kotlin.math.abs(visualOffset) / swipeWidth.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val adjacentAlpha = smoothStep(dragProgress, 0.15f, 0.85f)

    // 播放栏高度固定 48dp，与底栏收缩态的两侧按钮/搜索键完全等高。
    // 之前用 lerpDp(45,48) 且外层 Box 未定高，会随 compact 与 sharedBounds
    // 测量出更高/更矮的玻璃壳；这里统一钉死 48dp。
    val miniHeight = 48.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(miniHeight)
            .then(sharedShellModifier),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(miniHeight),
        ) {
            // Keep the glass surface out of the shared-bounds node itself.
            // When a capsule-shaped draw modifier is resized to the full
            // player, its fallback/lens can briefly become a dark giant pill.
            // The shared node remains a transparent geometry shell while the
            // actual MiniPlay glass fades before the full-screen scene owns the
            // surface.
            MiniPlayerSurface(
                alpha = miniSurfaceAlpha,
                pressProgress = liquidInteraction.highlight.pressProgress,
            )
        }

        // The glass draws underneath this layer, but both now consume the same
        // press/drag transform. Keeping MiniPlay chrome in the shared layer
        // prevents text, artwork and controls from floating over a moving pill.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(miniHeight)
                .padding(vertical = 3.dp)
                .meloXLiquidContentTransform(liquidInteraction),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(miniHeight)
                    .clip(Capsule())
                    .padding(
                        horizontal = lerpDp(12.dp, 8.dp, compact),
                        // Expanded content was exactly 30dp (title 15 + artist 15)
                        // with no slack, so the last line's descenders were clipped.
                        // Keep 4dp instead of 6dp to leave room for both lines.
                        vertical = lerpDp(4.dp, 3.dp, compact),
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(swipeWidth) {
                            awaitEachGesture {
                                val down = awaitFirstDown(pass = PointerEventPass.Initial)
                                val slop = viewConfiguration.touchSlop
                                var touchSlopOffset = 0f
                                var travel = 0f
                                // Inspect the up event too: a quick swipe can cross touch
                                // slop in the last input batch, before the child handles its tap.
                                while (true) {
                                    val change = awaitPointerEvent(PointerEventPass.Initial).changes
                                        .firstOrNull { it.id == down.id }
                                    if (change == null || change.isConsumed) {
                                        finishTrackDrag(0)
                                        break
                                    }
                                    val delta = change.position - down.position
                                    if (dragOffset == null && kotlin.math.abs(delta.x) > slop &&
                                        kotlin.math.abs(delta.x) > kotlin.math.abs(delta.y)
                                    ) {
                                        val current = latestState
                                        val slideInProgress = trackSlide
                                        val offset = contentOffset.value
                                        settleJob?.cancel()
                                        trackSlide = null
                                        dragPlayback = current
                                        dragOffset = if (slideInProgress != null &&
                                            slideInProgress.incoming.mediaId == current.mediaId &&
                                            (slideInProgress.outgoing.currentIndex != current.currentIndex ||
                                                slideInProgress.outgoing.mediaId != current.mediaId)
                                        ) offset - slideInProgress.direction * swipeWidth else offset
                                        touchSlopOffset = if (delta.x > 0f) slop else -slop
                                    }
                                    dragOffset?.let { offset ->
                                        val newTravel = delta.x - touchSlopOffset
                                        dragOffset = (offset + newTravel - travel).coerceIn(
                                            minOf(offset, -swipeWidth * .86f),
                                            maxOf(offset, swipeWidth * .86f),
                                        )
                                        travel = newTravel
                                        change.consume()
                                    }
                                    if (!change.pressed) {
                                        finishTrackDrag(when {
                                            travel <= -28f -> -1
                                            travel >= 28f -> 1
                                            else -> 0
                                        })
                                        break
                                    }
                                }
                            }
                        }
                        .clickable(interactionSource = null, indication = null, onClick = onExpand),
                ) {
                Row(
                    modifier = Modifier.fillMaxSize().graphicsLayer { translationX = visualOffset },
                    verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(lerpDp(10.dp, 8.dp, compact)),
                ) {
                val sharedArtworkModifier =
                    if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                        with(sharedTransitionScope) {
                            Modifier.sharedElement(
                                sharedContentState = rememberSharedContentState(
                                    key = sharedPlayerArtworkKey(shownMediaId),
                                ),
                                animatedVisibilityScope = animatedVisibilityScope,
                                boundsTransform = MeloXArtworkBoundsTransform,
                                renderInOverlayDuringTransition = true,
                                zIndexInOverlay = 100f,
                            )
                        }
                    } else {
                        Modifier
                    }
                Artwork(
                    url = shownArtwork,
                    modifier = Modifier
                        // `size` / `aspectRatio` 都会服从父级最大高度，封面被压扁后再被 Crop 裁成
                        // 长方形。`requiredSize` 忽略那条高度上限，封面保持正方形，行本身垂直居中。
                        .requiredSize(artworkSize)
                        .then(sharedArtworkModifier)
                        .graphicsLayer {
                            scaleX = sharedArtworkScale
                            scaleY = sharedArtworkScale
                        }
                        .clip(RoundedCornerShape(artworkRadius)),
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .wrapContentHeight(Alignment.CenterVertically)
                        .graphicsLayer { alpha = miniChromeAlpha },
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = shownTitle.ifBlank { stringResource(R.string.player_now_playing) },
                        modifier = titleModifier,
                        textAlign = titleAlignment,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = titleFontSize,
                        // ⚠ `lineHeight` 必须与播放栏的高度预算对齐（2026-09-25 修作者名裁切）：
                        //   内容区只有 30dp，title + artist 两行必须 ≤ 30dp，否则底部被裁。
                        //   两行各 15dp（= `MiniLineHeightDp`），14dp 字配 15dp 行距 = 1.07×，不挤。
                        //   ⚠ 这里**只能**用 `titleLineHeight`（dp→sp 换算），不能写裸 `15.sp`：
                        //     裸 sp 会随 fontScale 放大、撑破 30dp 预算 —— 跨机型裁切的成因，
                        //     见上面 `titleFontSize` 处的长注释。
                        lineHeight = titleLineHeight,
                        softWrap = false,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        // ⚠ `includeFontPadding = false` 是**必须的**（2026-09-25 修作者名裁切）：
                        //   Android 默认 `includeFontPadding = true` 会在行高之外额外加
                        //   ascent/descent 空白，标题+作者两行的**实际布局高 > 行高之和**，
                        //   而播放栏内容区只有 30dp（48 − 3·2 − 6·2），于是底部的作者名被裁。
                        //   BiliNext `GlassTabItem` 也是显式关掉它（`PlatformTextStyle(includeFontPadding = false)`）。
                        style = LocalTextStyle.current.merge(
                            TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                        ),
                    )
                    if (showArtist) Text(
                        text = shownArtist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = artistFontSize,
                        lineHeight = artistLineHeight,
                        softWrap = false,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.64f),
                        modifier = Modifier.height(artistHeight),
                        style = LocalTextStyle.current.merge(
                            TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                        ),
                    )
                }
                }
                adjacentEntry?.let { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = adjacentAlpha
                                translationX = visualOffset - dragDirection * swipeWidth
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(lerpDp(10.dp, 8.dp, compact)),
                    ) {
                        Artwork(
                            entry.artworkUrl,
                            Modifier
                                .requiredSize(artworkSize)
                                .clip(RoundedCornerShape(artworkRadius)),
                        )
                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .wrapContentHeight(Alignment.CenterVertically),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            // ⚠ 与主条目同样的 `includeFontPadding = false`（见主条目长注释）：
                            //   否则横滑切入的这一份也会在 30dp 内容区里把作者名裁掉，
                            //   而它恰好是**滑动过程中用户正在看的那一份**。
                            val noFontPadding = LocalTextStyle.current.merge(
                                TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                            )
                            Text(
                                entry.title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = titleModifier, textAlign = titleAlignment,
                                fontSize = titleFontSize, lineHeight = titleLineHeight, softWrap = false,
                                fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface,
                                style = noFontPadding,
                            )
                            if (showArtist) Text(
                                entry.artist, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                fontSize = artistFontSize, lineHeight = artistLineHeight, softWrap = false,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = .64f),
                                modifier = Modifier.height(artistHeight),
                                style = noFontPadding,
                            )
                        }
                    }
                }
            }

            if (leadingControl != null) {
                leadingControl()
            } else {
                val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
                // Stop requesting visualizer frames while the shared player expands.
                MiniDancingBars(
                    active = lifecycle.isAtLeast(Lifecycle.State.STARTED) && expansionProgress <= 0.01f,
                    isPlaying = state.isPlaying,
                    sample = { audioSample(state.mediaId) },
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                    modifier = Modifier.width(15.dp).height(18.dp)
                        .graphicsLayer { alpha = miniChromeAlpha },
                )
            }

            // ── 控件舞台（内容驱动宽度）──────────────────────────────────────
            // ⚠ 关键教训（2026-09-25 v0.9.7→0.9.9）：舞台**不能**写成固定宽度。
            //   父 Row 里 title 是 weight(1f)，会吞掉所有剩余空间 ⇒ 舞台宽一改，
            //   title 宽度反向变化，**整块舞台被推着往右滑**，把「下一首」顶到玻璃右缘
            //   （v0.9.9 实测 stage 右移 ~11dp、play 右移 ~22dp）。
            //   正解：舞台宽度由内容决定（两个圆 + 显式 gap），Row 尺寸**恒定**，
            //        这样调间距就只是调间距，不会牵动任何别的元素。
            Row(
                modifier = Modifier
                    .height(controlSize)
                    .zIndex(8f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(controlGap),
            ) {
                MiniVectorButton(
                    kind = if (state.isPlaying) MiniGlyph.Pause else MiniGlyph.Play,
                    enabled = true,
                    onClick = state::togglePlayPause,
                    size = controlSize,
                    iconSize = controlIconSize,
                    modifier = Modifier
                        .offset(x = MiniControlStartPull)
                        .zIndex(10f),
                    visualAlpha = miniChromeAlpha,
                )
                if (trailingControl != null) {
                    trailingControl()
                } else if (compactNextAlpha > 0.05f) {
                    MiniVectorButton(
                        kind = MiniGlyph.Forward,
                        enabled = state.hasNext || state.repeatMode != 0,
                        onClick = { trackSwipes.trySend(MiniTrackSwipe(-1, offset = null)) },
                        size = controlSize,
                        iconSize = controlIconSize,
                        modifier = Modifier.zIndex(9f),
                        visualAlpha = miniChromeAlpha * compactNextAlpha,
                    )
                }
            }
        }
    }
}
}

@Composable
private fun MiniPlayerSurface(alpha: Float, pressProgress: Float) {
    if (alpha <= 0f) return
    // Avoid an extra enclosing layer at rest. During the transition it fades the
    // complete surface, including the shadow and highlight.
    val fade = if (alpha < 1f) Modifier.graphicsLayer { this.alpha = alpha } else Modifier
    Box(
        modifier = Modifier.fillMaxSize().then(fade).meloXLiquidBottomBar(
            shape = remember { Capsule() },
            tint = bottomLiquidGlassTint(),
            surfaceColor = bottomGlassSurfaceColor(),
            pressProgress = pressProgress,
            refractionHeight = 8.dp,
        ),
    )
}

private data class MiniTrackSwipe(val direction: Int, val offset: Float?)

private data class MiniTrackSlide(
    val outgoing: MeloXPlaybackUiState,
    val incoming: MeloXQueueEntry,
    val direction: Int,
)

private fun MeloXPlaybackUiState.adjacentMiniTrack(direction: Int): MeloXQueueEntry? = when (direction) {
    -1 -> queue.getOrNull(if (hasNext) currentIndex + 1 else 0)
    1 -> queue.getOrNull(if (hasPrevious) currentIndex - 1 else queue.lastIndex)
    else -> null
}

@Composable
private fun MiniDancingBars(
    active: Boolean,
    isPlaying: Boolean,
    sample: () -> MeloXAudioReactiveSample,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val restHeight = 0.12f
    val bars = remember { FloatArray(4) { restHeight } }
    val targets = remember { FloatArray(4) }
    val redraw = remember { mutableIntStateOf(0) }
    val latestSample by rememberUpdatedState(sample)

    LaunchedEffect(active, isPlaying) {
        if (!active) {
            if (bars.any { it != restHeight }) {
                bars.fill(restHeight)
                redraw.intValue++
            }
            return@LaunchedEffect
        }
        val startedAt = System.nanoTime()
        var lastUpdate = startedAt - 16_666_667L
        var lastSampleAt = startedAt - 50_000_000L
        if (!isPlaying) targets.fill(restHeight)

        while (isPlaying || bars.any { it != restHeight }) {
            val now = System.nanoTime()
            val seconds = ((now - lastUpdate) / 1_000_000_000f).coerceIn(0f, 0.1f)
            lastUpdate = now
            if (isPlaying && now - lastSampleAt >= 50_000_000L) {
                lastSampleAt = now
                val current = latestSample()
                val energy = current.energy.coerceIn(0.08f, 1f)
                targets[0] = energy * (0.58f + current.downbeat * 0.30f)
                targets[1] = energy * (0.86f + current.beat * 0.22f)
                targets[2] = energy * (0.46f + current.downbeat * 0.42f)
                targets[3] = energy * (0.72f + current.beat * 0.28f)
            }
            val rise = 1f - exp(-seconds * 28f)
            val fall = 1f - exp(-seconds * 12f)
            val finishDecay = !isPlaying && now - startedAt >= 700_000_000L
            var changed = false
            var moving = false
            for (index in bars.indices) {
                val target = targets[index].coerceIn(restHeight, 1f)
                val current = bars[index]
                val next = current + (target - current) * if (target > current) rise else fall
                val height = if (finishDecay || abs(target - next) <= 0.004f) target else next
                changed = changed || height != current
                moving = moving || height != target
                bars[index] = height
            }
            if (changed) redraw.intValue++
            if (!isPlaying && !moving) break
            // A steady input needs sampling only. It does not need a frame callback
            // or a redraw of the player and its glass backdrop.
            delay(if (moving) 16L else 50L)
        }
    }

    Canvas(modifier) {
        @Suppress("UNUSED_EXPRESSION")
        redraw.intValue
        val gap = size.width * .12f
        val barWidth = (size.width - gap * 3f) / 4f
        bars.forEachIndexed { index, heightFraction ->
            val barHeight = size.height * heightFraction.coerceIn(.12f, 1f)
            drawRoundRect(
                color = color,
                topLeft = Offset(index * (barWidth + gap), (size.height - barHeight) / 2f),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f),
            )
        }
    }
}

private enum class MiniGlyph { Play, Pause, Forward }

@Composable
private fun MiniVectorButton(
    kind: MiniGlyph,
    enabled: Boolean,
    onClick: () -> Unit,
    size: Dp,
    iconSize: Dp,
    modifier: Modifier = Modifier,
    visualAlpha: Float = 1f,
) {
    val baseAlpha = if (enabled) 0.94f else 0.26f
    val drawAlpha = visualAlpha.coerceIn(0f, 1f)
    val color = MaterialTheme.colorScheme.onSurface.copy(alpha = baseAlpha)
    // ⚠ 图标字号也必须**锁 dp**（2026-09-25 跨机型修，同作者名裁切）：
    //   `iconSize` 是 dp（随内容区 30/36dp 收敛），但写 `iconSize.value.sp` 会随
    //   `fontScale` 放大 ⇒ 大字体机型上 22dp 图标画成 25dp+，被外圈
    //   `clip(CircleShape)` 切掉边缘。经 dp→sp 换算后图标恒 = iconSize dp。
    //   ⚠ `iconSize` **本身就是 `Dp`**，直接 `iconSize.toSp()` 即可；
    //     `iconSize.value.toSp()` 会命中把入参当 **px** 的 `Density.toSp(Float)`，
    //     图标会同样缩到 1/density（详见 `titleFontSize` 处的踩坑说明）。
    val iconFontSize = with(LocalDensity.current) { iconSize.toSp() }
    Box(
        modifier = modifier
            .graphicsLayer { alpha = drawAlpha }
            .size(size)
            .clip(CircleShape)
            .clickable(
                enabled = enabled && drawAlpha > 0.05f,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        MeloXSymbolIcon(
            symbol = when (kind) {
                MiniGlyph.Play -> MeloXSymbol.Play
                MiniGlyph.Pause -> MeloXSymbol.Pause
                MiniGlyph.Forward -> MeloXSymbol.Next
            },
            // 圆缩小 ⇒ 图标必须同比例缩，否则图标会顶满圆/溢出
            modifier = Modifier.size(iconSize),
            color = color,
            variant = if (kind == MiniGlyph.Play || kind == MiniGlyph.Pause) MeloXSymbolVariant.Fill else MeloXSymbolVariant.Regular,
            iconSize = iconFontSize,
        )
    }
}

// ── 播放栏右侧控件尺寸（2026-09-25 收敛为「随内容区高度」）──────────────────
// 播放栏玻璃壳恒 48dp，但内边距随 compact 变化 ⇒ **内容区高度不同**：
//   · 展开态：48 − 3·2(外) − 6·2(内) = **30dp**
//   · 收缩态：48 − 3·2(外) − 3·2(内) = **36dp**   ⇒ 收缩态内容区**更高**
// 因此控件不能写死一个尺寸，必须跟内容区一起变（用户：收缩态要更大一点）。
// 展开 30dp 圆 / 18dp 图标；收缩 36dp 圆 / 22dp 图标（= v0.9.6 之前的原始尺寸）。
private val MiniControlSizeExpanded = 30.dp
private val MiniControlSizeCollapsed = 36.dp
private val MiniControlIconSizeExpanded = 18.dp
private val MiniControlIconSizeCollapsed = 22.dp
// 两圆之间的圆缘 gap（舞台已改为内容驱动宽度）。
//   图标间距 = gap + 2×圆内边距((size−icon)/2)。展开 (30−18)/2 = 6 ⇒ gap 0dp → 图标间距 12dp。
//   收缩 (36−22)/2 = 7 ⇒ gap 0dp → 图标间距 14dp（收缩态 next 淡出，此值仅过渡期可见）。
//   「三点 ↔ 暂停」= 父 Row spacedBy(10dp) + 圆内边距(6dp) + StartPull(4dp) = 12dp（= 对称）。
private val MiniControlGapExpanded = 0.dp
private val MiniControlGapCollapsed = 0.dp
// 暂停键向左微拉 4dp：把「三点→暂停」从 16dp 收到 12dp，与「暂停→下一首」对齐。
//   ⚠ 只用它压「三点↔暂停」这一侧；**绝不能**用它当「暂停↔下一首」的杠杆（v0.9.7 翻车原因）。
private val MiniControlStartPull = (-4).dp

// ── 播放栏排版（**dp 口径**，单一真相源；2026-09-25 跨机型修作者名裁切）────────
// ⚠ 这三个值是「希望文字**渲染成多少 dp**」，不是 sp。调用点一律用
//   `with(density) { MiniTitleFontDp.dp.toSp() }` 换算（**接收者必须是 `Dp`**，
//   写成 `Float.toSp()` 会命中「把入参当 px」的 `Density.toSp(Float)`，字号缩到
//   1/density —— 详见 `titleFontSize` 处的踩坑说明）—— 直接写 `14.sp` 会随系统
//   fontScale 放大而撑破 30dp 内容预算，导致作者名 descent 被裁（跨机型故障根因，
//   详见 `MeloXIOSMiniPlayer` 里 `titleFontSize` 处的长注释）。
// 预算核对（展开态）：内容区 30dp = 标题行 15dp + 作者行 15dp，两行各 15dp 行高。
private const val MiniTitleFontDp = 14f
private const val MiniArtistFontDp = 12f
private const val MiniLineHeightDp = 15f

private fun smoothStep(value: Float, start: Float, end: Float): Float {
    if (end <= start) return if (value >= end) 1f else 0f
    val t = ((value - start) / (end - start)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun lerpDp(start: Dp, end: Dp, progress: Float): Dp =
    (start.value + (end.value - start.value) * progress.coerceIn(0f, 1f)).dp
