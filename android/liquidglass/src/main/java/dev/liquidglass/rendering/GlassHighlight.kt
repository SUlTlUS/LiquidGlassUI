package dev.liquidglass.rendering

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import dev.liquidglass.backdrop.ShapeProvider
import dev.liquidglass.backdrop.highlight.Highlight
import dev.liquidglass.backdrop.highlight.HighlightElement

/** Reuse the iOS 26 highlight, including tilt lifecycle, without another material pass. */
fun Modifier.drawGlassHighlight(
    shape: () -> Shape,
    highlight: () -> Highlight? = { Highlight.Default },
): Modifier = then(HighlightElement(ShapeProvider(shape), highlight))
