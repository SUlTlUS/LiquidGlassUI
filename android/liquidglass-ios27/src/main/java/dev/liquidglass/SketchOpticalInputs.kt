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

import kotlin.math.log2

/** FlClash's base blur is independent of the optional Haze branch. */
internal fun sketchBaseBlurDp(style: GlassStyle): Float =
    style.blur.coerceAtLeast(0f)

internal fun sketchBaseSaturation(style: GlassStyle): Float =
    style.saturation.coerceAtLeast(0f)

/** Sketch's exposureAdjustment(ev) scales RGB by 2^(ev/2.2).
 * Convert FlClash's multiplicative brightness exactly into that scale.
 */
internal fun sketchBrightnessExposureEv(style: GlassStyle): Float =
    2.2f * log2(style.brightness.coerceAtLeast(.001f))
