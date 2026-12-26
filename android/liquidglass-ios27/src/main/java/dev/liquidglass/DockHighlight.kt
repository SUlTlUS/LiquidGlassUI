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
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*
import dev.liquidglass.catalog.components.*

internal class DockAppearance(
    val shape: Shape,
    val layer: GraphicsLayerScope.(LiquidBottomTabsSurface, Float) -> Unit,
)

internal fun dockHighlightStyle(
    surface: LiquidBottomTabsSurface,
    tone: Float,
    dark: Boolean,
    progress: Float,
): GlassStyle? {
    // The indicator samples Content through CombinedBackdrop. Lighting that
    // full-width reference imports its top/bottom rim into the selected pill.
    if (surface == LiquidBottomTabsSurface.Content) return null
    val base = if (surface == LiquidBottomTabsSurface.Indicator) {
        GlassStyle.interpolate(GlassStyle.lens(false), GlassStyle.lens(true), tone)
    } else {
        GlassStyle.interpolate(GlassStyle.pill(false), GlassStyle.pill(true), tone)
    }
    val materialized = base.materialize(progress)
    // Theme-specific bright-band width; automatic backdrop tone does not select it.
    return if (dark) materialized.copy(rimWidth = materialized.rimWidth * .7f) else materialized
}

/** Reuse 27 lighting with host-owned regular/split-search dock layouts. */
@RequiresApi(33)
@Composable
internal fun rememberDockAppearance(dark: Boolean, tone: () -> Float = { if (dark) 1f else 0f }): DockAppearance {
    val context = LocalContext.current
    val density = LocalDensity.current
    // Visible surfaces own separate shaders. The hidden text reference must have no rim.
    val lights = remember(context) {
        List(LiquidBottomTabsSurface.entries.size) { ControlHighlightRenderer(context, dock = true) }
    }
    val dockShape = remember { GlassDockShape() }
    val layer = remember(lights, density, dark, tone) {
        val block: GraphicsLayerScope.(LiquidBottomTabsSurface, Float) -> Unit = surface@ { surface, progress ->
            val style = dockHighlightStyle(surface, tone(), dark, progress)
            if (style == null) {
                renderEffect = null
                return@surface
            }
            val i = surface.ordinal
            renderEffect = lights[i].effect(ControlHighlightInput(
                style,
                size.minDimension / density.density / 2f, emptyList(), emptyList(),
                // Original dock uses LiquidGlassCorners, never an outlined radial profile.
                null, null, null, Offset.Unspecified, 0f, null, 0f, density.density,
                IntSize(size.width.toInt(), size.height.toInt()),
            ))
        }
        block
    }
    return DockAppearance(dockShape, layer)
}

