package dev.liquidglass

import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.zeaze.tianyinwallpaper.backdrop.backdrops.layerBackdrop
import com.zeaze.tianyinwallpaper.backdrop.backdrops.rememberLayerBackdrop

/** Records only [background] into a sibling Sketch LayerBackdrop for glass overlays in [content]. */
@RequiresApi(33)
@Composable
internal fun RenderGlassScene(
    modifier: Modifier = Modifier,
    background: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val sketchBackdrop = rememberLayerBackdrop()
    val sketchMaterials = remember { SketchMaterialCache() }
    Box(modifier) {
        Box(
            Modifier.fillMaxSize().layerBackdrop(sketchBackdrop),
            content = background,
        )
        CompositionLocalProvider(
            LocalSketchGlassBackdrop provides sketchBackdrop,
            LocalSketchMaterialCache provides sketchMaterials,
        ) {
            content()
        }
    }
}
