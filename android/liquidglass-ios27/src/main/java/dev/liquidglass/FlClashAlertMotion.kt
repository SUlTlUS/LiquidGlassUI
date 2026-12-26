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

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FloatSpringSpec
import kotlin.math.PI

/** dialog.dart's 275ms critically damped spring sampled over a 404ms route. */
internal object FlClashAlertEasing : Easing {
    const val durationMillis = 404
    private const val durationNanos = 404_000_000L
    private val spring = FloatSpringSpec(
        dampingRatio = 1f,
        stiffness = (4.0 * PI * PI / (.275 * .275)).toFloat(),
        visibilityThreshold = .0000001f,
    )
    private val residual = 1f - spring.getValueFromNanos(durationNanos, 0f, 1f, 0f)
    override fun transform(fraction: Float): Float =
        spring.getValueFromNanos((fraction * durationNanos).toLong(), 0f, 1f, 0f) + residual * fraction
}

internal fun alertEntryScale(opacity: Float): Float = 1.2f - .2f * opacity
internal fun alertScrimAlpha(dark: Boolean): Float = if (dark) .48f else .2f
