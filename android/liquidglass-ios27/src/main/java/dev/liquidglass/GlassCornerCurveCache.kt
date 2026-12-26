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

/** One pane and its six Goo pills. Position, tint and glow do not affect a fit. */
internal class GlassCornerCurveCache {
    private class Entry(
        val width: Float,
        val height: Float,
        val radius: Float,
        val curve: FloatArray,
    )

    private val entries = arrayOfNulls<Entry>(7)

    fun curve(slot: Int, width: Float, height: Float, radius: Float): FloatArray {
        val previous = entries[slot]
        if (previous != null && previous.width == width &&
            previous.height == height && previous.radius == radius) return previous.curve
        val curve = flutterUniformCornerCurves(width, height, radius)
        entries[slot] = Entry(width, height, radius, curve)
        return curve
    }
}
