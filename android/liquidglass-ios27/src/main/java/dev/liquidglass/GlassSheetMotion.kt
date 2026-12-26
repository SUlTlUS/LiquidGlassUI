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

package dev.liquidglass

import android.annotation.SuppressLint
import android.content.Context
import android.view.RoundedCorner
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.liquidglass.backdrop.backdrops.LayerBackdrop
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sqrt

val DefaultGlassSheetDetents: List<Float> = listOf(9f / 16f, 0.9f)
val DefaultGlassSheetFloatInset: Dp = 8.dp
val DefaultGlassSheetCornerRadius: Dp = 38.dp

internal val GlassSheetStackedPeek = 14.dp
internal const val GlassSheetSpringStiffness = 1000f / 3f
internal const val GlassSheetProjectionTimeSec = 0.99f / (1f - 0.99f) / 1000f
internal const val GlassSheetThrownRatio = 0.8f
internal const val GlassSheetFullThrow = 0.3f
internal const val GlassSheetHardestThrow = 0.75f
internal val GlassSheetRubberBandExtent = 100.dp
internal const val GlassSheetRubberBandCoefficient = 0.55f

@Immutable
data class GlassSheetSpec(
    val detents: List<Float> = DefaultGlassSheetDetents,
    val fitsContent: Boolean = true,
    val floatInset: Dp = DefaultGlassSheetFloatInset,
    val topCornerRadius: Dp = DefaultGlassSheetCornerRadius,
    val bottomCornerRadius: Dp? = null,
    val initialDetentIndex: Int = 0,
)

@Immutable
data class GlassSheetState(
    val floatFactor: Float = 1f,
    val heightPx: Float = 0f,
    val minHeightPx: Float = 0f,
    val maxHeightPx: Float = 0f,
    val isExpanded: Boolean = false,
)

val LocalGlassSheetState = compositionLocalOf<GlassSheetState?> { null }

/** Stable draw/layout-time floatFactor reader to avoid per-frame recomposition during sheet resize. */
internal val LocalGlassSheetFloatFactor = staticCompositionLocalOf<(() -> Float)?> { null }

internal class GlassSheetDynamicShape(
    private val topCornerRadius: Dp,
    private val bottomCornerRadius: Dp,
    private val floatFactor: () -> Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val factor = floatFactor().coerceIn(0f, 1f)
        val maxR = min(size.width, size.height) * 0.5f
        val topPx = with(density) { topCornerRadius.toPx() }.coerceIn(0f, maxR)
        val bottomPx = (with(density) { bottomCornerRadius.toPx() } * factor).coerceIn(0f, maxR)
        if (topPx <= 0f && bottomPx <= 0f) {
            return Outline.Rectangle(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
        }
        val topCorner = CornerRadius(topPx, topPx)
        val bottomCorner = CornerRadius(bottomPx, bottomPx)
        return Outline.Rounded(
            RoundRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                topLeftCornerRadius = topCorner,
                topRightCornerRadius = topCorner,
                bottomRightCornerRadius = bottomCorner,
                bottomLeftCornerRadius = bottomCorner,
            )
        )
    }
}

internal fun normalizeGlassSheetDetents(detents: List<Float>): List<Float> {
    val sorted = detents.asSequence()
        .filter { it.isFinite() }
        .map { it.coerceIn(0.1f, 1f) }
        .sorted()
        .toList()
    if (sorted.isEmpty()) return DefaultGlassSheetDetents
    val deduped = ArrayList<Float>(sorted.size)
    for (value in sorted) {
        if (deduped.isEmpty() || abs(value - deduped.last()) > 0.001f) {
            deduped.add(value)
        }
    }
    return if (deduped.isEmpty()) DefaultGlassSheetDetents else deduped
}

internal fun resolveGlassSheetStops(
    availableHeightPx: Float,
    detents: List<Float>,
    fitsContent: Boolean,
    fitHeightPx: Float,
    keyboardHeightPx: Float = 0f,
    stackedPeekPx: Float = 0f,
): List<Float> {
    val safeAvailable = availableHeightPx.coerceAtLeast(1f)
    val peak = (safeAvailable - stackedPeekPx.coerceAtLeast(0f)).coerceAtLeast(1f)
    val kb = keyboardHeightPx.coerceAtLeast(0f)
    val usableRoom = (peak - kb).coerceAtLeast(1f)
    val norm = normalizeGlassSheetDetents(detents)
    val stops = ArrayList<Float>(norm.size)
    for (fraction in norm) {
        val detentPx = (fraction * safeAvailable).coerceAtMost(peak)
        val raw = if (fitsContent && fitHeightPx.isFinite() && fitHeightPx > 0f) {
            min(fitHeightPx, detentPx)
        } else {
            detentPx
        }
        val clamped = raw.coerceIn(1f, usableRoom)
        if (stops.isEmpty() || abs(clamped - stops.last()) > 1f) {
            stops.add(clamped)
        }
    }
    return if (stops.isEmpty()) listOf(usableRoom) else stops
}

internal fun glassSheetFloatFactor(
    currentHeightPx: Float,
    availableHeightPx: Float,
    detents: List<Float> = DefaultGlassSheetDetents,
    keyboardHeightPx: Float = 0f,
    floatInsetPx: Float = 0f,
): Float {
    val safeAvailable = availableHeightPx.coerceAtLeast(1f)
    val norm = normalizeGlassSheetDetents(detents)
    val lowFraction = if (norm.size >= 2) norm.first() else DefaultGlassSheetDetents.first()
    val highFraction = if (norm.size >= 2) norm.last() else DefaultGlassSheetDetents.last()
    val lowPx = lowFraction * safeAvailable
    val highPx = highFraction * safeAvailable
    val heightFloat = when {
        highPx - lowPx <= 1f -> if (currentHeightPx >= highPx - 1f) 0f else 1f
        currentHeightPx <= lowPx -> 1f
        currentHeightPx >= highPx -> 0f
        else -> ((highPx - currentHeightPx) / (highPx - lowPx)).coerceIn(0f, 1f)
    }
    if (keyboardHeightPx <= 0f) return heightFloat
    val kbAttenuation = (1f - keyboardHeightPx / (floatInsetPx * 4f).coerceAtLeast(1f)).coerceIn(0f, 1f)
    return heightFloat * kbAttenuation
}

internal fun glassSheetRubberBand(overshootPx: Float, extentPx: Float): Float {
    if (overshootPx <= 0f || extentPx <= 0f) return 0f
    return (1f - 1f / (overshootPx * GlassSheetRubberBandCoefficient / extentPx + 1f)) * extentPx
}

internal data class GlassSheetDragStep(
    val heightPx: Float,
    val opacity: Float,
    val overshootPx: Float,
    val consumedPx: Float,
)

internal fun stepGlassSheetDrag(
    heightPx: Float,
    opacity: Float,
    overshootPx: Float,
    growDeltaPx: Float,
    minHeightPx: Float,
    maxHeightPx: Float,
    keyboardHeightPx: Float,
    stretchExtentPx: Float,
    dismissible: Boolean,
    stretches: Boolean,
): GlassSheetDragStep {
    var currentH = heightPx.coerceIn(minHeightPx, maxHeightPx)
    var currentOpacity = opacity.coerceIn(0.001f, 1f)
    var currentOvershoot = overshootPx.coerceAtLeast(0f)
    var rest = growDeltaPx
    val extent = (minHeightPx + keyboardHeightPx.coerceAtLeast(0f)).coerceAtLeast(1f)
    if (rest < 0f) {
        val relax = maxOf(rest, -currentOvershoot)
        currentOvershoot += relax
        rest -= relax
        val shrink = maxOf(rest, minOf(minHeightPx - currentH, 0f))
        currentH += shrink
        rest -= shrink
        if (rest < 0f && dismissible) {
            currentOpacity = (currentOpacity + rest / extent).coerceIn(0.001f, 1f)
            rest = 0f
        }
    } else if (rest > 0f) {
        if (currentOpacity < 1f) {
            val restored = minOf(rest / extent, 1f - currentOpacity)
            currentOpacity = (currentOpacity + restored).coerceIn(0.001f, 1f)
            rest -= restored * extent
        }
        val grow = minOf(rest, maxOf(maxHeightPx - currentH, 0f))
        currentH += grow
        rest -= grow
        if (stretches && rest > 0f && stretchExtentPx > 0f) {
            currentOvershoot += rest
            rest = 0f
        }
    }
    return GlassSheetDragStep(
        heightPx = currentH,
        opacity = currentOpacity,
        overshootPx = currentOvershoot,
        consumedPx = growDeltaPx - rest,
    )
}

internal fun glassSheetSettleTarget(
    currentHeightPx: Float,
    presentation: Float,
    stops: List<Float>,
    keyboardHeightPx: Float,
    velocityUpPxPerSec: Float,
    dismissible: Boolean,
): Int {
    if (stops.isEmpty()) return if (dismissible) -1 else 0
    val kb = keyboardHeightPx.coerceAtLeast(0f)
    val minHeight = stops.first().coerceAtLeast(1f)
    val extent = minHeight + kb
    val position = if (presentation < 1f) {
        extent * presentation.coerceIn(0f, 1f)
    } else {
        kb + currentHeightPx
    }
    val projected = position + velocityUpPxPerSec * GlassSheetProjectionTimeSec
    var target = if (dismissible) -1 else 0
    var bestDistance = if (dismissible) abs(projected) else Float.POSITIVE_INFINITY
    for (i in stops.indices) {
        val dist = abs(stops[i] + kb - projected)
        if (dist < bestDistance) {
            bestDistance = dist
            target = i
        }
    }
    return target
}

internal fun glassSheetLaunchVelocity(
    distancePx: Float,
    velocityPxPerSec: Float,
    overshoots: Boolean,
): Float {
    if (distancePx == 0f || velocityPxPerSec == 0f || sign(distancePx) != sign(velocityPxPerSec)) {
        return 0f
    }
    val omega = sqrt(GlassSheetSpringStiffness)
    val maxScale = if (overshoots) GlassSheetHardestThrow else 1f
    val cap = omega * abs(distancePx) * maxScale
    val magnitude = min(abs(velocityPxPerSec), cap)
    return sign(velocityPxPerSec) * magnitude
}

internal fun glassSheetSpringSpec(
    distancePx: Float,
    velocityPxPerSec: Float,
    overshoots: Boolean,
): SpringSpec<Float> {
    if (!overshoots || distancePx == 0f || velocityPxPerSec == 0f || sign(distancePx) != sign(velocityPxPerSec)) {
        return spring(dampingRatio = 1f, stiffness = GlassSheetSpringStiffness)
    }
    val omega = sqrt(GlassSheetSpringStiffness)
    val reach = omega * abs(distancePx)
    val strength = if (reach > 0f) abs(velocityPxPerSec) / reach else 0f
    val ratio = 1f - (1f - GlassSheetThrownRatio) * min(strength / GlassSheetFullThrow, 1f)
    return spring(dampingRatio = ratio.coerceIn(GlassSheetThrownRatio, 1f), stiffness = GlassSheetSpringStiffness)
}

@Composable
internal fun rememberGlassSheetBottomCornerRadius(fallback: Dp): Dp {
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val view = LocalView.current
    val insets = view.rootWindowInsets
    val radiusPx = remember(context, view, insets) {
        val left = insets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)?.radius ?: 0
        val right = insets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT)?.radius ?: 0
        val cornerPx = maxOf(left, right)
        if (cornerPx > 0) cornerPx else systemBottomCornerRadiusPx(context)
    }
    return if (radiusPx > 0) (radiusPx / density).dp else fallback
}

@SuppressLint("DiscouragedApi")
private fun systemBottomCornerRadiusPx(context: Context): Int {
    val id = context.resources.getIdentifier("rounded_corner_radius_bottom", "dimen", "android")
    return if (id > 0) context.resources.getDimensionPixelSize(id) else 0
}

@RequiresApi(33)
@Composable
fun GlassBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dark: Boolean = isGlassDarkTheme(),
    title: String = "底部面板",
    dismissible: Boolean = true,
    scrimColor: Color = glassColors(dark).scrim.copy(alpha = if (dark) 0.30f else 0.20f),
    highlightStyle: GlassMenuHighlight = LocalGlassMenuHighlight.current,
    onClosed: () -> Unit = {},
    sheetSpec: GlassSheetSpec = GlassSheetSpec(),
    exportedBackdrop: LayerBackdrop? = null,
    solidColor: Color? = null,
    exportPaintedSurface: Boolean = false,
    behindSurface: (@Composable BoxScope.() -> Unit)? = null,
    panelModifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val defaultBottomCorner = sheetSpec.bottomCornerRadius
        ?: rememberGlassSheetBottomCornerRadius(fallback = sheetSpec.topCornerRadius)
    GlassModal(
        visible = visible,
        dark = dark,
        title = title,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        panelModifier = panelModifier,
        alignment = Alignment.BottomCenter,
        dismissible = dismissible,
        scrimColor = scrimColor,
        highlightStyle = highlightStyle,
        onClosed = onClosed,
        transition = GlassModalTransition.BottomSheet,
        sheetSpec = sheetSpec,
        surface = {
            val floatFactorProvider = LocalGlassSheetFloatFactor.current
            val shape = remember(sheetSpec.topCornerRadius, defaultBottomCorner, floatFactorProvider) {
                GlassSheetDynamicShape(
                    topCornerRadius = sheetSpec.topCornerRadius,
                    bottomCornerRadius = defaultBottomCorner,
                    floatFactor = { floatFactorProvider?.invoke() ?: 1f },
                )
            }
            behindSurface?.invoke(this)
            GlassModalSurface(
                shape = shape,
                dark = dark,
                modifier = Modifier.matchParentSize(),
                exportedBackdrop = exportedBackdrop,
                solidColor = solidColor,
                exportPaintedSurface = exportPaintedSurface,
            )
        },
    ) {
        val floatFactorProvider = LocalGlassSheetFloatFactor.current
        val shape = remember(sheetSpec.topCornerRadius, defaultBottomCorner, floatFactorProvider) {
            GlassSheetDynamicShape(
                topCornerRadius = sheetSpec.topCornerRadius,
                bottomCornerRadius = defaultBottomCorner,
                floatFactor = { floatFactorProvider?.invoke() ?: 1f },
            )
        }
        val contentContainerModifier = if (sheetSpec.fitsContent) {
            Modifier.fillMaxWidth().clip(shape)
        } else {
            Modifier.fillMaxSize().clip(shape)
        }
        Box(modifier = contentContainerModifier, content = content)
    }
}
