package dev.liquidglass.rendering

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import com.zeaze.tianyinwallpaper.backdrop.Backdrop
import com.zeaze.tianyinwallpaper.catalog.components.LiquidButtonStyle
import com.zeaze.tianyinwallpaper.catalog.utils.AdaptiveLuminanceGlassState

data class LiquidButtonFusionMaterial(
    val backdrop: Backdrop,
    val style: LiquidButtonStyle,
    val tint: Color,
    val surface: Color,
    val luminance: AdaptiveLuminanceGlassState?,
    val buttonEffect: dev.liquidglass.GlassStandard? = null,
    val tintedHighlight: Boolean = tint.isSpecified,
    val showShadow: Boolean = true,
)

/** Observes the original painted transform. When [ownsGlassSurface] is true, the group draws the unified glass layer behind foreground content. */
class LiquidButtonFusionAttachment(
    val modifier: Modifier,
    val ownsGlassSurface: Boolean = false,
    val onTransform: (scaleX: Float, scaleY: Float, x: Float, y: Float, press: Float) -> Unit,
)

val LocalLiquidButtonFusion = staticCompositionLocalOf<
    (@Composable (LiquidButtonFusionMaterial) -> LiquidButtonFusionAttachment)?
> { null }
