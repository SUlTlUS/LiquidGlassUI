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
import androidx.compose.ui.geometry.Size
import kotlin.math.min

internal data class PopupContentTransform(val scale: Float, val translation: Offset)

/** Foreground may be smaller than its button. Scale by the button, never fit text to it. */
internal fun popupSourceContentTransform(source: Size, anchor: Size, droplet: Rect): PopupContentTransform {
    val scale = popupContentTransform(anchor, droplet, fitInside = true).scale
    return PopupContentTransform(scale, droplet.center - Offset(source.width, source.height) * (scale / 2f))
}

/** Flutter _contentTransform: keep text aspect ratio and center it in the live platter. */
internal fun popupContentTransform(source: Size, target: Rect, fitInside: Boolean = false): PopupContentTransform {
    if (source.width <= 0f || source.height <= 0f || target.width <= 0f || target.height <= 0f) {
        return PopupContentTransform(0f, target.center)
    }
    val scale = if (fitInside) min(target.width / source.width, target.height / source.height)
        else target.width / source.width
    return PopupContentTransform(scale, target.center - Offset(source.width, source.height) * (scale / 2f))
}
