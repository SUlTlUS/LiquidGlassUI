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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import dev.liquidglass.backdrop.backdrops.LayerBackdrop
import dev.liquidglass.backdrop.backdrops.layerBackdrop

/** Adapt authored modal geometry to the shared glass pane, recording only its material for toolbar buttons. */
@RequiresApi(33)
@Composable
fun GlassModalSurface(
    shape: Shape,
    dark: Boolean = isGlassDarkTheme(),
    modifier: Modifier = Modifier,
    exportedBackdrop: LayerBackdrop? = null,
    solidColor: Color? = null,
    /** Export the final painted surface (including its rim), never the interactive content. */
    exportPaintedSurface: Boolean = false,
) {
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val ios26Highlight = LocalGlassMenuHighlight.current == GlassMenuHighlight.Ios26
    val alertStyle = GlassStyle.alert(dark)
    val topCornerDp = remember(shape, density, direction) {
        val probe = shape.createOutline(
            Size(400f * density.density, 400f * density.density),
            direction,
            density,
        )
        when (probe) {
            is Outline.Rounded -> probe.roundRect.topLeftCornerRadius.x / density.density
            is Outline.Rectangle -> 0f
            is Outline.Generic -> 34f
        }
    }
    Box(modifier) {
        MenuCardShadow(shape, density.density, dark, 1f, Modifier.fillMaxSize())
        val materialModifier = Modifier.fillMaxSize().then(
            if (exportedBackdrop != null) Modifier.layerBackdrop(exportedBackdrop) else Modifier,
        )
        if (solidColor != null) {
            // Opaque sheets export their fill only, without blur, refraction or a glass rim.
            Box(materialModifier.background(solidColor.copy(alpha = 1f), shape))
        } else {
            Box(if (exportPaintedSurface) materialModifier else Modifier.fillMaxSize()) {
                GlassPane(
                    modifier = Modifier.fillMaxSize(),
                    style = alertStyle,
                    cornerDp = topCornerDp,
                    exportedBackdrop = if (exportPaintedSurface) null else exportedBackdrop,
                    clipShape = shape,
                )
                if (!ios26Highlight) {
                    GlassMenuRim(
                        modifier = Modifier.fillMaxSize(),
                        platter = null,
                        radius = topCornerDp * density.density,
                        style = alertStyle,
                        settled = 1f,
                        roundRectRadii = null,
                        shape = shape,
                    )
                }
            }
        }
    }
}
