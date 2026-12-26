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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import dev.liquidglass.catalog.components.LiquidButtonStyle
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.tanh

internal fun buttonDragTransform(
    standard: GlassStandard, bounds: Rect, press: Float, drag: Offset, density: Float,
    hover: Float = 0f, maxGrowthPx: Float = 16f * density,
    pressedExpansionPx: Float = LiquidButtonStyle.Default.pressedExpansion.value * density,
    dragInitialDerivative: Float = LiquidButtonStyle.Default.dragInitialDerivative,
    limitDrag: Boolean = true,
): MenuElasticTransform {
    val base = menuElasticTransform(bounds, (1f - press) * hover, Offset.Zero, maxGrowthPx)
    if (bounds.width <= 0f || bounds.height <= 0f) return base
    val shortest = minOf(bounds.width, bounds.height)
    val longest = maxOf(bounds.width, bounds.height)
    val amount = pressedExpansionPx / bounds.height
    val angle = atan2(drag.y, drag.x)
    // Translation and distortion are one motion: both consume this same vector.
    // Apply resistance before either calculation, preserving the drag direction.
    val responseDistance = longest * if (standard == GlassStandard.Ios26) 2.7f else 3f
    val distance = hypot(drag.x / responseDistance, drag.y / responseDistance)
    val response = if (limitDrag && distance > 0f) tanh(distance) / distance else 1f
    val resistedDrag = drag * response
    val pullX = shortest * tanh(dragInitialDerivative * resistedDrag.x / shortest)
    val pullY = shortest * tanh(dragInitialDerivative * resistedDrag.y / shortest)
    val stretchX = amount * abs(cos(angle) * resistedDrag.x / longest) *
        (bounds.width / bounds.height).coerceAtMost(1f)
    val stretchY = amount * abs(sin(angle) * resistedDrag.y / longest) *
        (bounds.height / bounds.width).coerceAtMost(1f)
    val restX = base.scaleX + amount * press
    val restY = base.scaleY + amount * press
    // Only 27 additionally budgets translation and stretch against the paint margin.
    fun resistance(pull: Float, stretch: Float, side: Float, restScale: Float): Float {
        if (!limitDrag || standard == GlassStandard.Ios26) return 1f
        val remaining = (maxGrowthPx - ((restScale - 1f) * side * .5f).coerceAtLeast(0f))
            .coerceAtLeast(0f)
        val extent = abs(pull) + stretch * side * .5f
        if (extent <= 0f) return 1f
        if (remaining <= 0f || !extent.isFinite()) return 0f
        val knee = remaining * .65f
        if (extent <= knee) return 1f
        val tail = remaining - knee
        return (knee + tail * tanh((extent - knee) / tail)) / extent
    }
    val resistanceX = resistance(pullX, stretchX, bounds.width, restX)
    val resistanceY = resistance(pullY, stretchY, bounds.height, restY)
    return base.copy(
        pull = Offset(pullX * resistanceX, pullY * resistanceY),
        scaleX = restX + stretchX * resistanceX,
        scaleY = restY + stretchY * resistanceY,
    )
}
