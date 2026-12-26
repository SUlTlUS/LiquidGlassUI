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

import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas

/**
 * Keep a single native Paint for the full animation. Android's
 * setShadowLayer creates costly native effect state; on the active top
 * card the blur radius/offset/color are identical for nearly every frame.
 * Never clear and recreate that effect after each draw.
 */
internal class MenuShadowPaintState {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(1, 0, 0, 0)
    }
    private var lastDensity = Float.NaN
    private var lastShadeColor = Int.MIN_VALUE
    private val shadowBounds = RectF()
    private val exteriorClip = Path()

    /** popup.dart::_paintShadows excludes the interior before drawing blur. */
    fun exteriorClipOf(outline: Path, density: Float): Path {
        outline.computeBounds(shadowBounds, true)
        // Flutter's shadow spread: blurSigma * 3 + offset.distance.
        val reach = (29f * .57735f + .5f) * 3f * density + 8f * density
        shadowBounds.inset(-reach, -reach)
        exteriorClip.rewind()
        exteriorClip.fillType = Path.FillType.EVEN_ODD
        exteriorClip.addRect(shadowBounds, Path.Direction.CW)
        exteriorClip.addPath(outline)
        return exteriorClip
    }

    fun configure(density: Float, shadeColor: Int) {
        if (lastDensity == density && lastShadeColor == shadeColor) return
        paint.setShadowLayer(
            29f * .57735f * density + .5f,
            0f,
            8f * density,
            shadeColor,
        )
        lastDensity = density
        lastShadeColor = shadeColor
    }
}

/**
 * FlClash menuShadows: one 29dp blur-radius, 8dp down shadow with
 * .118 light / .177 dark alpha, multiplied by _buildLevel's distance fade.
 *
 * This is a separate Canvas decoration BEHIND the Sketch material.
 * No Sketch sampling, lens, shader, or FlClash rim parameters change.
 */
@Composable
internal fun MenuCardShadow(
    path: Path,
    density: Float,
    dark: Boolean,
    strength: Float,
    modifier: Modifier = Modifier,
    clipInterior: Boolean = false,
) {
    val shadowPaint = remember { MenuShadowPaintState() }
    Canvas(modifier) {
        val shade = (.118f * (if (dark) 1.5f else 1f) * strength)
            .coerceIn(0f, 1f)
        if (shade <= 0f) return@Canvas
        // Android setShadowLayer accepts sigma-like blur radius; Flutter
        // converts BoxShadow.blurRadius 29 into sigma ~17.25.
        shadowPaint.configure(
            density, android.graphics.Color.argb((255f * shade).toInt(), 0, 0, 0),
        )
        drawIntoCanvas {
            val native = it.nativeCanvas
            if (clipInterior) {
                val save = native.save()
                native.clipPath(shadowPaint.exteriorClipOf(path, density))
                native.drawPath(path, shadowPaint.paint)
                native.restoreToCount(save)
            } else {
                native.drawPath(path, shadowPaint.paint)
            }
        }
    }
}

/**
 * Draw-time shape overload for resizing modals/sheets: avoids `onSizeChanged`
 * recomposition and uses Skia's hardware-accelerated `drawRoundRect` shadow
 * fast path for rounded rectangles instead of a full-bounds `Path` blur mask.
 */
@Composable
internal fun MenuCardShadow(
    shape: Shape,
    density: Float,
    dark: Boolean,
    strength: Float,
    modifier: Modifier = Modifier,
) {
    val shadowPaint = remember { MenuShadowPaintState() }
    val scratchRect = remember { RectF() }
    val scratchPath = remember { Path() }
    Canvas(modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val shade = (.118f * (if (dark) 1.5f else 1f) * strength)
            .coerceIn(0f, 1f)
        if (shade <= 0f) return@Canvas
        shadowPaint.configure(
            density, android.graphics.Color.argb((255f * shade).toInt(), 0, 0, 0),
        )
        val outline = shape.createOutline(size, layoutDirection, this)
        drawIntoCanvas {
            val native = it.nativeCanvas
            when (outline) {
                is Outline.Rounded -> {
                    val rr = outline.roundRect
                    scratchRect.set(rr.left, rr.top, rr.right, rr.bottom)
                    val rx = rr.topLeftCornerRadius.x
                    val ry = rr.topLeftCornerRadius.y
                    native.drawRoundRect(scratchRect, rx, ry, shadowPaint.paint)
                }
                is Outline.Rectangle -> {
                    val r = outline.rect
                    scratchRect.set(r.left, r.top, r.right, r.bottom)
                    native.drawRect(scratchRect, shadowPaint.paint)
                }
                is Outline.Generic -> {
                    scratchPath.rewind()
                    scratchPath.addPath(outline.path.asAndroidPath())
                    native.drawPath(scratchPath, shadowPaint.paint)
                }
            }
        }
    }
}
