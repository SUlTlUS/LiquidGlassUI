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
import com.zeaze.tianyinwallpaper.backdrop.backdrops.LayerBackdrop
import com.zeaze.tianyinwallpaper.backdrop.backdrops.layerBackdrop

/** Adapt authored modal geometry to the shared glass pane, recording only its material for toolbar buttons. */
@RequiresApi(33)
@Composable
fun GlassModalSurface(
    shape: Shape,
    dark: Boolean,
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
