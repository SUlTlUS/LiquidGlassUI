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

import kotlin.math.abs

/**
 * Transparent source CONTENT only: never re-use a stale or differently sized
 * foreground when a popup animates its opening button into the menu.
 *
 * No background or glass material is captured by this policy.
 */
internal fun canUseSourceContentFrame(
    frameWidth: Int,
    frameHeight: Int,
    frameStyleKey: Int,
    frameTimestampNanos: Long,
    expectedWidth: Float,
    expectedHeight: Float,
    expectedStyleKey: Int,
    nowNanos: Long,
    maxAgeNanos: Long = 350_000_000L,
): Boolean {
    if (frameWidth <= 0 || frameHeight <= 0 ||
        !expectedWidth.isFinite() || !expectedHeight.isFinite() ||
        expectedWidth <= 0f || expectedHeight <= 0f ||
        frameStyleKey != expectedStyleKey || maxAgeNanos < 0L
    ) return false

    // Monotonic timestamps can roll over. A future or negative age should
    // fail closed, not accidentally resurrect an ancient source bitmap.
    val age = nowNanos - frameTimestampNanos
    return age >= 0L && age <= maxAgeNanos &&
        abs(frameWidth - expectedWidth) <= 2f &&
        abs(frameHeight - expectedHeight) <= 2f
}
