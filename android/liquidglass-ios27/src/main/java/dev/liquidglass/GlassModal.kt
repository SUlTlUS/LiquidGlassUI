/*
 * Copyright (C) 2024-2026 chen08209 and FlClash contributors
 * Copyright (C) 2026 LiquidGlassUI contributors
 *
 * Adapted and modified from FlClash (commit 7fd417fb9a9a277c6a9339a8ac87f907df7c25f7), 2026.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * See LICENSE in the module root for full license text.
 */

@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package dev.liquidglass

import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private class PanelWindowOrigin {
    var x: Float = 0f
    var y: Float = 0f
}

enum class GlassModalTransition { Alert, BottomSheet }

private val BottomSheetTopBarDragHeight = 56.dp
private const val BottomSheetExtraTravelDp = 64f

internal fun bottomSheetDragProgress(startProgress: Float, dragDeltaPx: Float, travelPx: Float): Float {
    val safeTravel = travelPx.coerceAtLeast(1f)
    val startOffset = safeTravel * (1f - startProgress.coerceIn(0f, 1f))
    val nextOffset = (startOffset + dragDeltaPx).coerceIn(0f, safeTravel * 0.999f)
    return (1f - nextOffset / safeTravel).coerceIn(0.001f, 1f)
}

internal fun shouldDismissBottomSheetDrag(
    dragOffsetPx: Float,
    panelHeightPx: Float,
    velocityYPxPerSec: Float,
    density: Float,
): Boolean {
    if (dragOffsetPx <= 0f) return false
    val safeDensity = density.coerceAtLeast(0.5f)
    val distanceThreshold = minOf(panelHeightPx.coerceAtLeast(1f) * 0.25f, 140f * safeDensity)
    val velocityThreshold = 900f * safeDensity
    if (velocityYPxPerSec <= -velocityThreshold) return false
    return dragOffsetPx >= distanceThreshold || velocityYPxPerSec >= velocityThreshold
}

/** Shared iOS 27 modal route: animation, focus containment, IME and outside/back dismissal. */
@RequiresApi(33)
@Composable
fun GlassModal(
    visible: Boolean,
    dark: Boolean = isGlassDarkTheme(),
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    panelModifier: Modifier = Modifier,
    alignment: Alignment = Alignment.Center,
    dismissible: Boolean = true,
    scrimColor: Color = glassColors(dark).scrim.copy(alpha = alertScrimAlpha(dark)),
    highlightStyle: GlassMenuHighlight = LocalGlassMenuHighlight.current,
    onClosed: () -> Unit = {},
    transition: GlassModalTransition = GlassModalTransition.Alert,
    sheetSpec: GlassSheetSpec? = null,
    surface: @Composable BoxScope.() -> Unit = {
        GlassPane(Modifier.matchParentSize(), GlassStyle.alert(dark), cornerDp = 34f)
    },
    content: @Composable BoxScope.() -> Unit,
) {
    val opacity = remember { Animatable(0f) }
    var heldScale by remember { mutableStateOf<Float?>(null) }
    val closed by rememberUpdatedState(onClosed)
    val focus = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val latestOnDismiss = rememberUpdatedState(onDismissRequest)
    val latestDismissible = rememberUpdatedState(dismissible)
    var isDragging by remember { mutableStateOf(false) }
    var isSheetDragActive by remember { mutableStateOf(false) }
    var dragHeightPx by remember { mutableFloatStateOf(0f) }
    var dragOpacity by remember { mutableFloatStateOf(1f) }
    var settleJob by remember { mutableStateOf<Job?>(null) }
    var pendingDismissVelocity by remember { mutableFloatStateOf(0f) }
    val panelWindowOrigin = remember { PanelWindowOrigin() }

    val activeSheetSpec = sheetSpec.takeIf { transition == GlassModalTransition.BottomSheet }
    val normalizedDetents = remember(activeSheetSpec?.detents) {
        normalizeGlassSheetDetents(activeSheetSpec?.detents ?: DefaultGlassSheetDetents)
    }
    val initialDetent = (activeSheetSpec?.initialDetentIndex ?: 0).coerceIn(0, normalizedDetents.lastIndex)
    var restStopIndex by remember(normalizedDetents, initialDetent) { mutableIntStateOf(initialDetent) }
    val heightAnim = remember { Animatable(0f) }
    var isHeightDriven by remember { mutableStateOf(false) }
    var overshootPx by remember { mutableFloatStateOf(0f) }
    var measuredFitHeightPx by remember { mutableFloatStateOf(Float.POSITIVE_INFINITY) }

    LaunchedEffect(visible, transition) {
        settleJob?.cancel()
        settleJob = null
        if (isSheetDragActive) {
            opacity.snapTo(dragOpacity)
            if (activeSheetSpec != null) {
                heightAnim.snapTo(dragHeightPx)
            }
            isSheetDragActive = false
        }
        heldScale = if (visible) null else alertEntryScale(opacity.value)
        val wasShowing = opacity.value > 0f
        if (visible && activeSheetSpec != null && opacity.value <= 0.001f) {
            isHeightDriven = false
            overshootPx = 0f
            measuredFitHeightPx = Float.POSITIVE_INFINITY
            restStopIndex = initialDetent
        }
        val initialVel = if (!visible && transition == GlassModalTransition.BottomSheet) {
            pendingDismissVelocity.also { pendingDismissVelocity = 0f }
        } else 0f
        opacity.animateTo(
            targetValue = if (visible) 1f else 0f,
            animationSpec = if (transition == GlassModalTransition.BottomSheet) {
                if (visible) FlClashMenuSprings.unfold() else FlClashMenuSprings.fold()
            } else tween(FlClashAlertEasing.durationMillis, easing = FlClashAlertEasing),
            initialVelocity = initialVel,
        )
        if (!visible && wasShowing) closed()
    }
    val visibleState = rememberUpdatedState(visible)
    val shouldRender by remember {
        derivedStateOf {
            val currentOpacity = if (isSheetDragActive) dragOpacity else opacity.value
            glassAlertShouldRender(visibleState.value, currentOpacity)
        }
    }
    if (!shouldRender) {
        if (isSheetDragActive || isHeightDriven || overshootPx != 0f || measuredFitHeightPx != Float.POSITIVE_INFINITY || restStopIndex != initialDetent) {
            SideEffect {
                settleJob?.cancel()
                settleJob = null
                isSheetDragActive = false
                isHeightDriven = false
                overshootPx = 0f
                measuredFitHeightPx = Float.POSITIVE_INFINITY
                restStopIndex = initialDetent
            }
        }
        return
    }
    BackHandler { if (dismissible && visible) onDismissRequest() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    val density = LocalDensity.current
    val topInsetPx = WindowInsets.statusBars.getTop(density).toFloat()
    val imeBottomPx = if (activeSheetSpec != null) WindowInsets.ime.getBottom(density).toFloat() else 0f
    val stackedPeekPx = with(density) { GlassSheetStackedPeek.toPx() }
    val rubberExtentPx = with(density) { GlassSheetRubberBandExtent.toPx() }
    val floatInsetPx = with(density) { (activeSheetSpec?.floatInset ?: 0.dp).toPx() }
    val extraTravelPx = with(density) { BottomSheetExtraTravelDp.dp.toPx() }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val availableHeightPx = (constraints.maxHeight.toFloat() - topInsetPx).coerceAtLeast(1f)
        val stops = if (activeSheetSpec != null) {
            resolveGlassSheetStops(
                availableHeightPx = availableHeightPx,
                detents = normalizedDetents,
                fitsContent = activeSheetSpec.fitsContent,
                fitHeightPx = measuredFitHeightPx,
                keyboardHeightPx = imeBottomPx,
                stackedPeekPx = stackedPeekPx,
            )
        } else emptyList()
        val minHeightPx = stops.firstOrNull() ?: 1f
        val maxHeightPx = stops.lastOrNull() ?: 1f
        val stretchExtentPx = if (activeSheetSpec != null) {
            ((availableHeightPx - stackedPeekPx) - imeBottomPx - maxHeightPx).coerceIn(0f, rubberExtentPx)
        } else 0f

        val latestMinHeightPx by rememberUpdatedState(minHeightPx)
        val latestMaxHeightPx by rememberUpdatedState(maxHeightPx)
        val latestStops by rememberUpdatedState(stops)
        val latestImeBottomPx by rememberUpdatedState(imeBottomPx)
        val latestStretchExtentPx by rememberUpdatedState(stretchExtentPx)
        val latestAvailableHeightPx by rememberUpdatedState(availableHeightPx)
        val latestNormalizedDetents by rememberUpdatedState(normalizedDetents)
        val latestFloatInsetPx by rememberUpdatedState(floatInsetPx)

        fun currentSheetOpacity(): Float = if (isSheetDragActive) dragOpacity else opacity.value

        fun currentSheetHeightPx(): Float {
            if (activeSheetSpec == null) return 0f
            val raw = when {
                isSheetDragActive -> dragHeightPx
                isHeightDriven -> heightAnim.value
                else -> {
                    val currentStops = latestStops
                    if (currentStops.isEmpty()) 1f
                    else currentStops[restStopIndex.coerceIn(currentStops.indices)]
                }
            }
            return (raw + glassSheetRubberBand(overshootPx, latestStretchExtentPx)).coerceAtLeast(1f)
        }

        fun currentFloatFactor(): Float {
            if (activeSheetSpec == null) return 1f
            return glassSheetFloatFactor(
                currentHeightPx = currentSheetHeightPx(),
                availableHeightPx = latestAvailableHeightPx,
                detents = latestNormalizedDetents,
                keyboardHeightPx = latestImeBottomPx,
                floatInsetPx = latestFloatInsetPx,
            )
        }

        val floatFactorReader = remember(activeSheetSpec != null) {
            { currentFloatFactor() }
        }

        fun beginSheetDrag() {
            settleJob?.cancel()
            settleJob = null
            if (!isSheetDragActive) {
                val minH = latestMinHeightPx
                val maxH = latestMaxHeightPx
                if (activeSheetSpec != null) {
                    val base = if (isHeightDriven) {
                        heightAnim.value
                    } else {
                        val currentStops = latestStops
                        if (currentStops.isEmpty()) minH
                        else currentStops[restStopIndex.coerceIn(currentStops.indices)]
                    }
                    dragHeightPx = base.coerceIn(minH, maxH)
                    isHeightDriven = true
                }
                dragOpacity = opacity.value.coerceIn(0.001f, 1f)
                isSheetDragActive = true
            }
        }

        fun dragSheetBy(growDeltaPx: Float, stretches: Boolean): Float {
            if (!visibleState.value) return 0f
            beginSheetDrag()
            val step = stepGlassSheetDrag(
                heightPx = dragHeightPx,
                opacity = dragOpacity,
                overshootPx = overshootPx,
                growDeltaPx = growDeltaPx,
                minHeightPx = latestMinHeightPx,
                maxHeightPx = latestMaxHeightPx,
                keyboardHeightPx = latestImeBottomPx,
                stretchExtentPx = latestStretchExtentPx,
                dismissible = latestDismissible.value,
                stretches = stretches,
            )
            dragHeightPx = step.heightPx
            dragOpacity = step.opacity
            overshootPx = step.overshootPx
            return step.consumedPx
        }

        fun settleSheet(velocityUpPxPerSec: Float) {
            val currentStops = latestStops
            val currentHeight = currentSheetHeightPx()
            val currentOpacity = currentSheetOpacity()
            val kb = latestImeBottomPx
            val target = glassSheetSettleTarget(
                currentHeightPx = currentHeight,
                presentation = currentOpacity,
                stops = currentStops,
                keyboardHeightPx = kb,
                velocityUpPxPerSec = velocityUpPxPerSec,
                dismissible = latestDismissible.value,
            )
            settleJob?.cancel()
            if (target < 0) {
                val travelPx = (latestMinHeightPx + kb + extraTravelPx).coerceAtLeast(1f)
                pendingDismissVelocity = (velocityUpPxPerSec / travelPx).coerceAtMost(0f)
                latestOnDismiss.value()
                settleJob = scope.launch {
                    opacity.snapTo(currentOpacity)
                    heightAnim.snapTo(currentHeight)
                    isSheetDragActive = false
                    withFrameNanos { }
                    if (visibleState.value && !isDragging) {
                        pendingDismissVelocity = 0f
                        isHeightDriven = false
                        overshootPx = 0f
                        opacity.animateTo(1f, FlClashMenuSprings.unfold())
                    }
                }
                return
            }
            restStopIndex = target
            val targetHeight = currentStops[target]
            val startHeight = currentHeight
            val startOpacity = currentOpacity
            dragHeightPx = startHeight
            dragOpacity = startOpacity
            overshootPx = 0f
            isHeightDriven = true
            settleJob = scope.launch {
                opacity.snapTo(startOpacity)
                heightAnim.snapTo(startHeight)
                isSheetDragActive = false
                if (startOpacity < 1f) {
                    val extent = (latestMinHeightPx + kb).coerceAtLeast(1f)
                    val opacityVel = (velocityUpPxPerSec / extent).coerceIn(-8f, 8f)
                    launch {
                        opacity.animateTo(
                            1f,
                            spring(dampingRatio = 1f, stiffness = GlassSheetSpringStiffness),
                            initialVelocity = opacityVel,
                        )
                    }
                }
                val dist = targetHeight - startHeight
                val spec = glassSheetSpringSpec(dist, velocityUpPxPerSec, overshoots = true)
                val initVel = glassSheetLaunchVelocity(dist, velocityUpPxPerSec, overshoots = true)
                heightAnim.animateTo(targetHeight, spec, initialVelocity = initVel)
                if (!isDragging && !isSheetDragActive) {
                    isHeightDriven = false
                }
            }
        }

        val dragToDismiss = if (transition == GlassModalTransition.BottomSheet) {
            Modifier.pointerInput(opacity, activeSheetSpec != null) {
                val topBarHeightPx = BottomSheetTopBarDragHeight.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    if (!visibleState.value || (activeSheetSpec == null && !latestDismissible.value) ||
                        down.position.y > topBarHeightPx
                    ) {
                        return@awaitEachGesture
                    }
                    val downWindowPos = Offset(
                        panelWindowOrigin.x + down.position.x,
                        panelWindowOrigin.y + down.position.y,
                    )
                    val slop = viewConfiguration.touchSlop
                    val tracker = VelocityTracker().apply {
                        addPosition(down.uptimeMillis, downWindowPos)
                    }
                    var dragging = false
                    var startProgress = 1f
                    var claimWindowY = downWindowPos.y
                    var prevWindowY = downWindowPos.y
                    var lastDragOffset = 0f
                    try {
                        while (true) {
                            val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                            val pointer = event.changes.firstOrNull { it.id == down.id }
                            if (pointer == null || !pointer.pressed) {
                                if (dragging) {
                                    pointer?.consume()
                                    val velocityY = tracker.calculateVelocity().y
                                    isDragging = false
                                    if (activeSheetSpec != null) {
                                        settleSheet(-velocityY)
                                    } else {
                                        val finalOpacity = dragOpacity
                                        val travelPx = (size.height.toFloat() + extraTravelPx).coerceAtLeast(1f)
                                        val dismiss = shouldDismissBottomSheetDrag(
                                            dragOffsetPx = lastDragOffset,
                                            panelHeightPx = size.height.toFloat(),
                                            velocityYPxPerSec = velocityY,
                                            density = this@pointerInput.density,
                                        )
                                        settleJob?.cancel()
                                        if (dismiss) {
                                            pendingDismissVelocity = (-velocityY / travelPx).coerceAtMost(0f)
                                            latestOnDismiss.value()
                                            settleJob = scope.launch {
                                                opacity.snapTo(finalOpacity)
                                                isSheetDragActive = false
                                                withFrameNanos { }
                                                if (visibleState.value && !isDragging) {
                                                    pendingDismissVelocity = 0f
                                                    opacity.animateTo(1f, FlClashMenuSprings.unfold())
                                                }
                                            }
                                        } else {
                                            val initialVel = (-velocityY / travelPx).coerceIn(-6f, 6f)
                                            settleJob = scope.launch {
                                                opacity.snapTo(finalOpacity)
                                                isSheetDragActive = false
                                                opacity.animateTo(1f, FlClashMenuSprings.unfold(), initialVelocity = initialVel)
                                            }
                                        }
                                    }
                                }
                                break
                            }
                            val windowPos = Offset(
                                panelWindowOrigin.x + pointer.position.x,
                                panelWindowOrigin.y + pointer.position.y,
                            )
                            tracker.addPosition(pointer.uptimeMillis, windowPos)
                            val dx = windowPos.x - downWindowPos.x
                            val dy = windowPos.y - downWindowPos.y
                            if (!dragging) {
                                val abortForDirection = if (activeSheetSpec != null) {
                                    abs(dx) > slop && abs(dx) >= abs(dy)
                                } else {
                                    (abs(dx) > slop && abs(dx) >= abs(dy)) || dy < -slop
                                }
                                if (abortForDirection) {
                                    break
                                }
                                val claimed = if (activeSheetSpec != null) {
                                    abs(dy) > slop && abs(dy) > abs(dx)
                                } else {
                                    dy > slop && dy > abs(dx)
                                }
                                if (claimed) {
                                    dragging = true
                                    isDragging = true
                                    beginSheetDrag()
                                    startProgress = dragOpacity.coerceIn(0f, 1f)
                                    claimWindowY = windowPos.y
                                    prevWindowY = windowPos.y
                                }
                            }
                            if (dragging) {
                                pointer.consume()
                                if (activeSheetSpec != null) {
                                    val deltaY = windowPos.y - prevWindowY
                                    prevWindowY = windowPos.y
                                    dragSheetBy(-deltaY, stretches = true)
                                } else {
                                    val travelPx = (size.height.toFloat() + extraTravelPx).coerceAtLeast(1f)
                                    val nextProgress = bottomSheetDragProgress(
                                        startProgress = startProgress,
                                        dragDeltaPx = windowPos.y - claimWindowY,
                                        travelPx = travelPx,
                                    )
                                    lastDragOffset = travelPx * (1f - nextProgress)
                                    dragOpacity = nextProgress
                                }
                            }
                        }
                    } finally {
                        if (isDragging) {
                            isDragging = false
                            if (visibleState.value) {
                                if (activeSheetSpec != null) {
                                    settleSheet(0f)
                                } else {
                                    val finalOpacity = dragOpacity
                                    settleJob?.cancel()
                                    settleJob = scope.launch {
                                        opacity.snapTo(finalOpacity)
                                        isSheetDragActive = false
                                        opacity.animateTo(1f, FlClashMenuSprings.unfold())
                                    }
                                }
                            } else {
                                isSheetDragActive = false
                            }
                        }
                    }
                }
            }
        } else Modifier

        val sheetNestedScroll = remember(activeSheetSpec != null) {
            if (activeSheetSpec == null) null
            else object : NestedScrollConnection {
                var nestedDragging = false
                var contentConsumedDown = false

                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (source != NestedScrollSource.UserInput || !visibleState.value) return Offset.Zero
                    if (available.y < 0f && (currentSheetHeightPx() < latestMaxHeightPx - 0.5f || currentSheetOpacity() < 0.999f)) {
                        nestedDragging = true
                        isDragging = true
                        val consumedUp = dragSheetBy(-available.y, stretches = false)
                        return Offset(0f, -consumedUp)
                    }
                    if (nestedDragging && available.y > 0f) {
                        val consumedDown = -dragSheetBy(-available.y, stretches = false)
                        return Offset(0f, consumedDown)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (source != NestedScrollSource.UserInput || !visibleState.value) return Offset.Zero
                    if (consumed.y > 0.5f) {
                        contentConsumedDown = true
                        return Offset.Zero
                    }
                    if (!contentConsumedDown && available.y > 0f) {
                        nestedDragging = true
                        isDragging = true
                        val consumedDown = -dragSheetBy(-available.y, stretches = false)
                        return Offset(0f, consumedDown)
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    contentConsumedDown = false
                    if (!nestedDragging) return Velocity.Zero
                    nestedDragging = false
                    isDragging = false
                    settleSheet(-available.y)
                    return available
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    contentConsumedDown = false
                    if (nestedDragging) {
                        nestedDragging = false
                        isDragging = false
                        settleSheet(-available.y)
                    }
                    return Velocity.Zero
                }
            }
        }

        val sheetStateProvider: () -> GlassSheetState? = remember(activeSheetSpec != null) {
            {
                if (activeSheetSpec != null) {
                    val h = currentSheetHeightPx()
                    val stopsNow = latestStops
                    GlassSheetState(
                        floatFactor = currentFloatFactor(),
                        heightPx = h,
                        minHeightPx = latestMinHeightPx,
                        maxHeightPx = latestMaxHeightPx,
                        isExpanded = h >= latestMaxHeightPx - 1f && stopsNow.size > 1,
                    )
                } else null
            }
        }

        CompositionLocalProvider(
            LocalGlassMenuHighlight provides highlightStyle,
            LocalGlassSheetFloatFactor provides if (activeSheetSpec != null) floatFactorReader else null,
        ) {
            GlassSheetStateProvider(sheetStateProvider) {
            Box(Modifier.fillMaxSize().semantics { isTraversalGroup = true }
                .drawBehind {
                    val a = scrimColor.alpha * currentSheetOpacity().coerceIn(0f, 1f)
                    if (a > 0f) drawRect(scrimColor.copy(alpha = a))
                }
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    if (dismissible && visible) onDismissRequest()
                }) {
                // Apply Alert fade on the full-viewport layer (outside panel bounds) so HWUI's
                // alpha saveLayer never clips GlassMenuRim's outer hairline or MenuCardShadow
                // and flashes them in once opacity reaches 1f.
                Box(Modifier.fillMaxSize().graphicsLayer {
                    alpha = if (transition == GlassModalTransition.BottomSheet) 1f
                        else currentSheetOpacity().coerceIn(0f, 1f)
                }.then(if (activeSheetSpec != null) Modifier else Modifier.imePadding()).then(modifier),
                    contentAlignment = alignment) {
                    val panelBox: @Composable () -> Unit = {
                        Box(panelModifier.semantics { paneTitle = title; isTraversalGroup = true }
                            .focusProperties { onExit = { cancelFocusChange() } }.focusGroup()
                            .focusRequester(focus).focusable()
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                            .onGloballyPositioned { coords ->
                                if (coords.isAttached) {
                                    val pos = coords.positionInWindow()
                                    panelWindowOrigin.x = pos.x
                                    panelWindowOrigin.y = pos.y
                                }
                            }
                            .then(dragToDismiss)
                            .then(if (sheetNestedScroll != null) Modifier.nestedScroll(sheetNestedScroll) else Modifier)
                            .graphicsLayer {
                                val currentOpacity = currentSheetOpacity()
                                if (transition == GlassModalTransition.BottomSheet) {
                                    // Keep spring overshoot; the extra reach hides shadow/stack peek below the viewport.
                                    val bottomInsetNow = latestFloatInsetPx * currentFloatFactor()
                                    translationY = (size.height + extraTravelPx + bottomInsetNow) * (1f - currentOpacity)
                                    scaleX = 1f; scaleY = 1f
                                } else {
                                    val a = currentOpacity.coerceIn(0f, 1f)
                                    translationY = 0f
                                    scaleX = heldScale ?: alertEntryScale(a); scaleY = scaleX
                                }
                            }) {
                            surface()
                            content()
                        }
                    }
                    if (activeSheetSpec != null) {
                        Layout(content = panelBox) { measurables, rootConstraints ->
                            val renderedHeightNow = currentSheetHeightPx()
                            val floatFactorNow = currentFloatFactor()
                            val horizontalInsetNow = floatInsetPx * floatFactorNow
                            val bottomInsetNow = floatInsetPx * floatFactorNow
                            val panelWidth = (rootConstraints.maxWidth - 2 * horizontalInsetNow.roundToInt()).coerceAtLeast(1)
                            val childConstraints = if (activeSheetSpec.fitsContent) {
                                val maxH = if (!isHeightDriven && restStopIndex == 0) {
                                    (normalizedDetents.first() * availableHeightPx)
                                        .coerceAtMost((availableHeightPx - stackedPeekPx - imeBottomPx).coerceAtLeast(1f))
                                        .roundToInt()
                                        .coerceAtLeast(1)
                                } else {
                                    renderedHeightNow.roundToInt().coerceAtLeast(1)
                                }
                                Constraints(minWidth = panelWidth, maxWidth = panelWidth, minHeight = 0, maxHeight = maxH)
                            } else {
                                Constraints.fixed(panelWidth, renderedHeightNow.roundToInt().coerceAtLeast(1))
                            }
                            val placeable = measurables.first().measure(childConstraints)
                            if (activeSheetSpec.fitsContent && !isHeightDriven && restStopIndex == 0) {
                                val cap = childConstraints.maxHeight
                                val nextFit = if (placeable.height < cap - 1) placeable.height.toFloat() else Float.POSITIVE_INFINITY
                                val changed = if (nextFit.isFinite() && measuredFitHeightPx.isFinite()) {
                                    abs(measuredFitHeightPx - nextFit) > 1f
                                } else {
                                    nextFit != measuredFitHeightPx
                                }
                                if (changed) {
                                    measuredFitHeightPx = nextFit
                                }
                            }
                            layout(rootConstraints.maxWidth, rootConstraints.maxHeight) {
                                val x = (rootConstraints.maxWidth - placeable.width) / 2
                                val y = (rootConstraints.maxHeight - placeable.height - imeBottomPx.roundToInt() - bottomInsetNow.roundToInt())
                                    .coerceAtLeast(topInsetPx.roundToInt())
                                placeable.placeRelative(x, y)
                            }
                        }
                    } else {
                        panelBox()
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun GlassSheetStateProvider(
    stateProvider: () -> GlassSheetState?,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalGlassSheetState provides stateProvider(), content = content)
}

/** The same lighting policy also applies to anchored popups and nested panes. */
@Composable
fun GlassHighlightScope(style: GlassMenuHighlight, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalGlassMenuHighlight provides style, content = content)
}
