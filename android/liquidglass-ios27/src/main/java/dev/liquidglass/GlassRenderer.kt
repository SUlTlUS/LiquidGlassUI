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

import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import dev.liquidglass.backdrop.Backdrop
import dev.liquidglass.backdrop.backdrops.LayerBackdrop
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.min

/** A continuous platter + source droplet, all dimensions local physical pixels. */
data class GlassMorphShape(
    val platter: Rect,
    val radius: Float,
    val droplet: Rect,
    val blend: Float,
    /** 3.5 while a menu, smoothly converging to 2 at its source control. */
    val cornerPower: Float = 3.5f,
    /** Optional local-space contour shared with the owning route's shadow. */
    val nativePath: android.graphics.Path? = null,
)

/** Draw a changing card silhouette without relaying out its Canvas each frame. */
data class GlassOutlineRect(
    val bounds: Rect,
    val radius: Float,
    // Supplied by the owning menu so glass, rim and content share ONE
    // identical path even while the submenu springs between shapes.
    val nativePath: android.graphics.Path? = null,
    val cornerPower: Float = 3.5f,
)

/** The shader's pane rectangle lives in the bounds of this composable. */
@RequiresApi(33)
@Composable
fun GlassPane(
    modifier: Modifier = Modifier,
    style: GlassStyle,
    cornerDp: Float = 1000f,
    pills: List<GlassPill> = emptyList(),
    blendsDp: List<Float> = emptyList(),
    glow: Offset = Offset.Unspecified,
    glowStrength: Float = 0f,
    morph: GlassMorphShape? = null,
    outline: GlassOutlineRect? = null,
    /** Lets a menu draw its native rim when using the Sketch optical pipeline. */
    onFallbackChanged: ((Boolean) -> Unit)? = null,
    /** Scene + previous menu levels; never includes this pane or later levels. */
    sketchBackdropOverride: Backdrop? = null,
    glowReachDp: Float? = null,
    glowWash: Float = 0f,
    /** Export the processed material only, excluding rim and any foreground controls. */
    exportedBackdrop: LayerBackdrop? = null,
    /** Sketch Goo: optional colors clipped to individual bodies, never the connecting neck. */
    pillTints: List<Color> = emptyList(),
    /** Optional draw-time clip shape (avoids onSizeChanged recomposition during modal/sheet resize). */
    clipShape: Shape? = null,
) {
    val sketchBackdrop = sketchBackdropOverride ?: LocalSketchGlassBackdrop.current
        ?: error("GlassPane must be wrapped in GlassScene or GlassBackdropProvider")
    SideEffect { onFallbackChanged?.invoke(true) }
    SketchGlassPane(
        modifier = modifier,
        backdrop = sketchBackdrop,
        style = style,
        cornerDp = cornerDp,
        pills = pills,
        blendsDp = blendsDp,
        morph = morph,
        outline = outline,
        glow = glow,
        glowStrength = glowStrength,
        glowReachDp = glowReachDp,
        glowWash = glowWash,
        exportedBackdrop = exportedBackdrop,
        pillTints = pillTints,
        clipShape = clipShape,
    )
}

/**
 * Same eight polar stops as FlClash's LiquidGlassRim._turns.
 * The first ray is upward, the last toward the right side. The two axes
 * mirror those stops across all four quadrants in AGSL.
 */
internal fun menuRimTurns(width: Float, height: Float, radius: Float): FloatArray {
    val halfWidth = (width * .5f).coerceAtLeast(.001f)
    val halfHeight = (height * .5f).coerceAtLeast(.001f)
    val round = radius.coerceIn(0f, min(halfWidth, halfHeight))
    val along = floatArrayOf(1.53f, 1f, .3f, 0f, 0f, 0f)
    val down = floatArrayOf(0f, 0f, .3f, 1f, 1.5f, 2f)
    val stops = FloatArray(8)
    stops[0] = 0f
    for (i in 0 until 6) {
        val x = (halfWidth - min(along[i] * round, halfWidth)).coerceAtLeast(0f)
        val y = (halfHeight - min(down[i] * round, halfHeight)).coerceAtLeast(0f)
        stops[i + 1] = maxOf(stops[i], atan2(x, y))
    }
    stops[7] = (PI * .5).toFloat()
    return stops
}

/** Source-level equivalent to FlClash's LiquidGlass widget. */
@RequiresApi(33)
@Composable
fun LiquidGlass(
    modifier: Modifier = Modifier,
    style: GlassStyle,
    cornerDp: Float = 1000f,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier) {
        GlassPane(Modifier.matchParentSize(), style, cornerDp)
        Box(content = content)
    }
}
