package dev.liquidglass.coui

import android.app.Activity
import android.os.Build
import android.view.animation.AnimationUtils
import android.view.animation.Interpolator
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import dev.liquidglass.coloros17.ColorOs17SettingsComponents
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt

/** Native ColorOS 17 page enter/exit transition presets backed by Settings 17.0.0 anim resources. */
enum class CouiPageTransitionStyle(
    internal val enterAnimName: String,
    internal val exitAnimName: String,
    internal val enterInterpolatorName: String,
    internal val exitInterpolatorName: String,
    internal val defaultEnterDurationMillis: Int,
    internal val defaultExitDurationMillis: Int,
) {
    Slide(
        enterAnimName = "coui_open_slide_enter",
        exitAnimName = "coui_close_slide_exit",
        enterInterpolatorName = "coui_open_slide_enter_translate_interpolator",
        exitInterpolatorName = "coui_close_slide_exit_translate_interpolator",
        defaultEnterDurationMillis = 380,
        defaultExitDurationMillis = 340,
    ),
    SlideNoAlpha(
        enterAnimName = "coui_open_slide_exit_noalpha",
        exitAnimName = "coui_close_slide_enter_noalpha",
        enterInterpolatorName = "coui_open_slide_enter_translate_interpolator",
        exitInterpolatorName = "coui_close_slide_exit_translate_interpolator",
        defaultEnterDurationMillis = 380,
        defaultExitDurationMillis = 340,
    ),
    TaskSlide(
        enterAnimName = "coui_task_open_slide_enter",
        exitAnimName = "coui_task_close_slide_enter",
        enterInterpolatorName = "coui_open_slide_translate_interpolator",
        exitInterpolatorName = "coui_slide_interpolator",
        defaultEnterDurationMillis = 400,
        defaultExitDurationMillis = 360,
    ),
    ModalPushUp(
        enterAnimName = "coui_push_up_enter_activitydialog",
        exitAnimName = "coui_push_down_exit_activitydialog",
        enterInterpolatorName = "coui_push_up_interpolator",
        exitInterpolatorName = "coui_push_down_interpolator",
        defaultEnterDurationMillis = 360,
        defaultExitDurationMillis = 320,
    ),
}

/** Resolved timing, easing, and parallax configuration for ColorOS 17 page transitions. */
@Immutable
data class CouiPageTransitionSpec(
    val enterDurationMillis: Int = 380,
    val exitDurationMillis: Int = 340,
    val enterEasing: Easing = DefaultCouiSlideEasing,
    val exitEasing: Easing = DefaultCouiSlideEasing,
    val backgroundParallaxFraction: Float = 0.25f,
    val scrimMaxAlpha: Float = 0.22f,
    val style: CouiPageTransitionStyle = CouiPageTransitionStyle.Slide,
)

private val DefaultCouiSlideEasing: Easing = CubicBezierEasing(0.3f, 0f, 0.1f, 1f)
private val DefaultCouiSlideInterpolator: Interpolator = Interpolator { fraction ->
    DefaultCouiSlideEasing.transform(fraction)
}

/** Accesses real ColorOS 17 transition interpolators/durations from `com.android.settings`. */
object CouiNativeTransitions {
    fun loadInterpolator(
        session: ColorOs17SettingsComponents?,
        animResName: String,
        fallback: Interpolator = DefaultCouiSlideInterpolator,
    ): Interpolator {
        val ctx = session?.context ?: return fallback
        val id = ctx.resources.getIdentifier(
            animResName,
            "anim",
            ColorOs17SettingsComponents.SETTINGS_PACKAGE,
        )
        if (id == 0) return fallback
        return runCatching { AnimationUtils.loadInterpolator(ctx, id) }.getOrDefault(fallback)
    }

    fun loadDurationMillis(
        session: ColorOs17SettingsComponents?,
        animResName: String,
        fallbackMillis: Int,
    ): Int {
        val ctx = session?.context ?: return fallbackMillis
        val id = ctx.resources.getIdentifier(
            animResName,
            "anim",
            ColorOs17SettingsComponents.SETTINGS_PACKAGE,
        )
        if (id == 0) return fallbackMillis
        return runCatching {
            AnimationUtils.loadAnimation(ctx, id).duration.toInt().takeIf { it > 0 } ?: fallbackMillis
        }.getOrDefault(fallbackMillis)
    }

    fun resolveTransitionSpec(
        session: ColorOs17SettingsComponents?,
        style: CouiPageTransitionStyle = CouiPageTransitionStyle.Slide,
    ): CouiPageTransitionSpec {
        val enterInterpolator = loadInterpolator(session, style.enterInterpolatorName)
        val exitInterpolator = loadInterpolator(session, style.exitInterpolatorName)
        val enterDuration = loadDurationMillis(
            session,
            style.enterAnimName,
            style.defaultEnterDurationMillis,
        )
        val exitDuration = loadDurationMillis(
            session,
            style.exitAnimName,
            style.defaultExitDurationMillis,
        )
        val parallax = if (style == CouiPageTransitionStyle.ModalPushUp) 0f else 0.25f
        return CouiPageTransitionSpec(
            enterDurationMillis = enterDuration,
            exitDurationMillis = exitDuration,
            enterEasing = Easing { f -> enterInterpolator.getInterpolation(f) },
            exitEasing = Easing { f -> exitInterpolator.getInterpolation(f) },
            backgroundParallaxFraction = parallax,
            scrimMaxAlpha = 0.22f,
            style = style,
        )
    }

    fun applyActivityOpenTransition(
        activity: Activity,
        style: CouiPageTransitionStyle = CouiPageTransitionStyle.Slide,
    ) {
        val (enterRes, exitRes) = resolveHostActivityAnimPair(activity, style, opening = true)
        applyActivityTransitionCompat(activity, opening = true, enterRes = enterRes, exitRes = exitRes)
    }

    fun applyActivityCloseTransition(
        activity: Activity,
        style: CouiPageTransitionStyle = CouiPageTransitionStyle.Slide,
    ) {
        val (enterRes, exitRes) = resolveHostActivityAnimPair(activity, style, opening = false)
        applyActivityTransitionCompat(activity, opening = false, enterRes = enterRes, exitRes = exitRes)
    }

    private fun resolveHostActivityAnimPair(
        activity: Activity,
        style: CouiPageTransitionStyle,
        opening: Boolean,
    ): Pair<Int, Int> {
        val pkg = activity.packageName
        val (enterName, exitName) = when (style) {
            CouiPageTransitionStyle.ModalPushUp -> if (opening) {
                "coui_push_up_enter_activitydialog" to "coui_push_down_exit_activitydialog"
            } else {
                "coui_close_slide_enter" to "coui_push_down_exit_activitydialog"
            }
            CouiPageTransitionStyle.TaskSlide -> if (opening) {
                "coui_task_open_slide_enter" to "coui_task_open_slide_exit"
            } else {
                "coui_task_close_slide_enter" to "coui_task_close_slide_exit"
            }
            CouiPageTransitionStyle.Slide, CouiPageTransitionStyle.SlideNoAlpha -> if (opening) {
                "coui_open_slide_enter" to "coui_open_slide_exit"
            } else {
                "coui_close_slide_enter" to "coui_close_slide_exit"
            }
        }
        val enterId = activity.resources.getIdentifier(enterName, "anim", pkg)
        val exitId = activity.resources.getIdentifier(exitName, "anim", pkg)
        return if (enterId != 0 && exitId != 0) {
            enterId to exitId
        } else {
            if (opening) {
                android.R.anim.slide_in_left to android.R.anim.slide_out_right
            } else {
                android.R.anim.slide_in_left to android.R.anim.slide_out_right
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun applyActivityTransitionCompat(
        activity: Activity,
        opening: Boolean,
        enterRes: Int,
        exitRes: Int,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val type = if (opening) {
                Activity.OVERRIDE_TRANSITION_OPEN
            } else {
                Activity.OVERRIDE_TRANSITION_CLOSE
            }
            activity.overrideActivityTransition(type, enterRes, exitRes)
        } else {
            activity.overridePendingTransition(enterRes, exitRes)
        }
    }
}

@Composable
fun rememberCouiPageTransitionSpec(
    style: CouiPageTransitionStyle = CouiPageTransitionStyle.Slide,
): CouiPageTransitionSpec {
    val session = CouiNativeTheme.session
    return remember(session, style) {
        CouiNativeTransitions.resolveTransitionSpec(session, style)
    }
}

/** Live state for Android Predictive Back edge-swipe follow-hand gestures. */
@Stable
class CouiPredictiveBackState {
    var inProgress: Boolean by mutableStateOf(false)
        internal set
    var progress: Float by mutableFloatStateOf(0f)
        internal set
    var swipeEdge: Int by mutableIntStateOf(BackEventCompat.EDGE_LEFT)
        internal set
    var touchY: Float by mutableFloatStateOf(0f)
        internal set

    internal fun update(progress: Float, swipeEdge: Int, touchY: Float) {
        inProgress = true
        this.progress = progress.coerceIn(0f, 1f)
        this.swipeEdge = swipeEdge
        this.touchY = touchY
    }

    internal fun reset() {
        inProgress = false
        progress = 0f
    }
}

@Composable
fun rememberCouiPredictiveBackState(): CouiPredictiveBackState = remember { CouiPredictiveBackState() }

/**
 * Registers a system Predictive Back callback that continuously streams swipe progress into [state]
 * so pages can follow the user's finger before committing [onBack] or cancelling via [onCancel].
 */
@Composable
fun CouiPredictiveBackHandler(
    enabled: Boolean,
    state: CouiPredictiveBackState = rememberCouiPredictiveBackState(),
    onCancel: (() -> Unit)? = null,
    onBack: () -> Unit,
) {
    val latestOnBack by rememberUpdatedState(onBack)
    val latestOnCancel by rememberUpdatedState(onCancel)

    PredictiveBackHandler(enabled = enabled) { progressFlow ->
        try {
            progressFlow.collect { backEvent ->
                state.update(
                    progress = backEvent.progress,
                    swipeEdge = backEvent.swipeEdge,
                    touchY = backEvent.touchY,
                )
            }
            latestOnBack()
        } catch (cancel: CancellationException) {
            latestOnCancel?.invoke()
            state.reset()
            throw cancel
        } finally {
            state.reset()
        }
    }
}

private enum class PageTransitionMode {
    Idle,
    Push,
    Pop,
}

/**
 * Navigation stack container providing ColorOS 17 page enter/return slide animations and live
 * Android Predictive Back edge-swipe follow-hand gestures.
 */
@Composable
fun <T : Any> CouiPageTransitionHost(
    backStack: List<T>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    key: (T) -> Any = { it },
    style: CouiPageTransitionStyle = CouiPageTransitionStyle.Slide,
    predictiveBackEnabled: Boolean = true,
    scrimColor: Color = Color.Black,
    content: @Composable (T) -> Unit,
) {
    if (backStack.isEmpty()) {
        Box(modifier)
        return
    }

    val spec = rememberCouiPageTransitionSpec(style)
    val predictiveState = rememberCouiPredictiveBackState()
    val layoutDirection = LocalLayoutDirection.current
    val dir = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
    val density = LocalDensity.current

    var lastStack by remember { mutableStateOf(backStack) }
    var departingEntry by remember { mutableStateOf<T?>(null) }
    var transitionMode by remember { mutableStateOf(PageTransitionMode.Idle) }
    var committedBackProgress by remember { mutableFloatStateOf(0f) }
    val transitionProgress = remember { Animatable(1f) }
    var cancelRevertTarget by remember { mutableFloatStateOf(0f) }
    val cancelRevertAnim = remember { Animatable(0f) }
    var activeCancelOverlay by remember { mutableStateOf(false) }

    val currentKeys = backStack.map(key)
    LaunchedEffect(currentKeys, spec) {
        val oldStack = lastStack
        lastStack = backStack
        if (oldStack.isEmpty()) {
            departingEntry = null
            transitionMode = PageTransitionMode.Idle
            transitionProgress.snapTo(1f)
            return@LaunchedEffect
        }
        val oldTop = oldStack.last()
        val newTop = backStack.last()
        if (key(oldTop) == key(newTop)) {
            departingEntry = null
            transitionMode = PageTransitionMode.Idle
            transitionProgress.snapTo(1f)
            return@LaunchedEffect
        }
        activeCancelOverlay = false
        if (backStack.size >= oldStack.size) {
            committedBackProgress = 0f
            departingEntry = oldTop
            transitionMode = PageTransitionMode.Push
            transitionProgress.snapTo(0f)
            transitionProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = spec.enterDurationMillis,
                    easing = spec.enterEasing,
                ),
            )
            departingEntry = null
            transitionMode = PageTransitionMode.Idle
        } else {
            val start = committedBackProgress.coerceIn(0f, 0.99f)
            committedBackProgress = 0f
            val remainingMillis = (spec.exitDurationMillis * (1f - start)).roundToInt().coerceAtLeast(100)
            departingEntry = oldTop
            transitionMode = PageTransitionMode.Pop
            transitionProgress.snapTo(start)
            transitionProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = remainingMillis,
                    easing = spec.exitEasing,
                ),
            )
            departingEntry = null
            transitionMode = PageTransitionMode.Idle
        }
    }

    LaunchedEffect(activeCancelOverlay, cancelRevertTarget, spec) {
        if (!activeCancelOverlay) return@LaunchedEffect
        val start = cancelRevertTarget.coerceIn(0f, 1f)
        val duration = (spec.exitDurationMillis * start).roundToInt().coerceAtLeast(100)
        cancelRevertAnim.snapTo(start)
        cancelRevertAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(
                durationMillis = duration,
                easing = spec.exitEasing,
            ),
        )
        activeCancelOverlay = false
    }

    CouiPredictiveBackHandler(
        enabled = predictiveBackEnabled && backStack.size > 1,
        state = predictiveState,
        onCancel = {
            if (predictiveState.progress > 0.001f) {
                cancelRevertTarget = predictiveState.progress
                activeCancelOverlay = true
            }
        },
        onBack = {
            committedBackProgress = predictiveState.progress
            onBack()
        },
    )

    val currentEntry = backStack.last()
    val previousEntry = backStack.getOrNull(backStack.lastIndex - 1)
    val isLivePredictive = predictiveState.inProgress && previousEntry != null && transitionMode == PageTransitionMode.Idle
    val isCancelReverting = activeCancelOverlay && previousEntry != null && transitionMode == PageTransitionMode.Idle

    BoxWithConstraints(modifier = modifier.fillMaxSize().clipToBounds()) {
        val widthPx = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
        val heightPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }

        when {
            isLivePredictive -> {
                val p = predictiveState.progress.coerceIn(0f, 1f)
                val under = previousEntry!!
                RenderPageLayer(
                    entry = under,
                    entryKey = key(under),
                    translationX = -widthPx * spec.backgroundParallaxFraction * (1f - p) * dir,
                    scrimColor = scrimColor,
                    scrimAlpha = spec.scrimMaxAlpha * (1f - p),
                    content = content,
                )
                RenderPageLayer(
                    entry = currentEntry,
                    entryKey = key(currentEntry),
                    translationX = widthPx * p * dir,
                    content = content,
                )
            }

            isCancelReverting -> {
                val p = cancelRevertAnim.value.coerceIn(0f, 1f)
                val under = previousEntry!!
                RenderPageLayer(
                    entry = under,
                    entryKey = key(under),
                    translationX = -widthPx * spec.backgroundParallaxFraction * (1f - p) * dir,
                    scrimColor = scrimColor,
                    scrimAlpha = spec.scrimMaxAlpha * (1f - p),
                    content = content,
                )
                RenderPageLayer(
                    entry = currentEntry,
                    entryKey = key(currentEntry),
                    translationX = widthPx * p * dir,
                    content = content,
                )
            }

            transitionMode == PageTransitionMode.Push && departingEntry != null -> {
                val p = transitionProgress.value.coerceIn(0f, 1f)
                val under = departingEntry!!
                RenderPageLayer(
                    entry = under,
                    entryKey = key(under),
                    translationX = if (style == CouiPageTransitionStyle.ModalPushUp) {
                        0f
                    } else {
                        -widthPx * spec.backgroundParallaxFraction * p * dir
                    },
                    scrimColor = scrimColor,
                    scrimAlpha = spec.scrimMaxAlpha * p,
                    blockInput = true,
                    content = content,
                )
                RenderPageLayer(
                    entry = currentEntry,
                    entryKey = key(currentEntry),
                    translationX = if (style == CouiPageTransitionStyle.ModalPushUp) 0f else widthPx * (1f - p) * dir,
                    translationY = if (style == CouiPageTransitionStyle.ModalPushUp) heightPx * (1f - p) else 0f,
                    content = content,
                )
            }

            transitionMode == PageTransitionMode.Pop && departingEntry != null -> {
                val p = transitionProgress.value.coerceIn(0f, 1f)
                val leaving = departingEntry!!
                RenderPageLayer(
                    entry = currentEntry,
                    entryKey = key(currentEntry),
                    translationX = if (style == CouiPageTransitionStyle.ModalPushUp) {
                        0f
                    } else {
                        -widthPx * spec.backgroundParallaxFraction * (1f - p) * dir
                    },
                    scrimColor = scrimColor,
                    scrimAlpha = spec.scrimMaxAlpha * (1f - p),
                    content = content,
                )
                RenderPageLayer(
                    entry = leaving,
                    entryKey = key(leaving),
                    translationX = if (style == CouiPageTransitionStyle.ModalPushUp) 0f else widthPx * p * dir,
                    translationY = if (style == CouiPageTransitionStyle.ModalPushUp) heightPx * p else 0f,
                    blockInput = true,
                    content = content,
                )
            }

            else -> {
                RenderPageLayer(
                    entry = currentEntry,
                    entryKey = key(currentEntry),
                    content = content,
                )
            }
        }
    }
}

@Composable
private fun <T : Any> RenderPageLayer(
    entry: T,
    entryKey: Any,
    translationX: Float = 0f,
    translationY: Float = 0f,
    scrimColor: Color = Color.Black,
    scrimAlpha: Float = 0f,
    blockInput: Boolean = false,
    content: @Composable (T) -> Unit,
) {
    key(entryKey) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    this.translationX = translationX
                    this.translationY = translationY
                },
        ) {
            content(entry)
            if (scrimAlpha > 0.001f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(scrimColor.copy(alpha = scrimAlpha)),
                )
            }
            if (blockInput) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    awaitPointerEvent()
                                }
                            }
                        },
                )
            }
        }
    }
}
