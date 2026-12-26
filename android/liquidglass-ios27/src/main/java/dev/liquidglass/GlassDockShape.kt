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

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.LayoutDirection

/** Continuous superellipse dock capsule with Sketch-readable optical corner radii. */
internal class GlassDockShape(
    topStart: CornerSize = CornerSize(50),
    topEnd: CornerSize = topStart,
    bottomEnd: CornerSize = topStart,
    bottomStart: CornerSize = topStart,
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {
    override fun createOutline(
        size: Size, topStart: Float, topEnd: Float,
        bottomEnd: Float, bottomStart: Float, layoutDirection: LayoutDirection,
    ): Outline = Outline.Generic(gooPlatterOutline(
        Rect(0f, 0f, size.width, size.height), size.minDimension * .5f, cornerPower = 2f,
    ).asComposePath())

    override fun copy(topStart: CornerSize, topEnd: CornerSize,
        bottomEnd: CornerSize, bottomStart: CornerSize): CornerBasedShape =
        GlassDockShape(topStart, topEnd, bottomEnd, bottomStart)
}
