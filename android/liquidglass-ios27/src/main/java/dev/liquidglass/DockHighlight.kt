package dev.liquidglass

import androidx.annotation.RequiresApi
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*
import com.zeaze.tianyinwallpaper.catalog.components.*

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
    val dockShape = remember { FlClashDockShape() }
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

