package com.lladlam.melox.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.zeaze.tianyinwallpaper.catalog.components.LiquidBottomTabsSurface
import dev.liquidglass.GlassTabBarPreset

/** Pixel-space live geometry for a bottom-bar pill participating in Goo fusion. */
@Immutable
data class TabBarFusionPill(
    val centerX: Float,
    val centerY: Float,
    val halfWidth: Float,
    val halfHeight: Float,
    val lift: Float = 0f,
    val restHalfWidth: Float = halfWidth,
    val restHalfHeight: Float = halfHeight,
)

typealias TabBarFusionOverlay = @Composable (
    navPill: TabBarFusionPill,
    searchPill: TabBarFusionPill,
    blendDp: Float,
    surfaceColor: Color,
    blurDp: Dp,
    dark: Boolean,
    tone: Float,
) -> Unit

internal val LocalNavigationPreset = staticCompositionLocalOf { GlassTabBarPreset.MeloX }
internal val LocalNavigationShape = staticCompositionLocalOf<Shape?> { null }
internal val LocalNavigationLight = staticCompositionLocalOf<(GraphicsLayerScope.(LiquidBottomTabsSurface, Float) -> Unit)?> { null }
internal val LocalNavigationAccent = staticCompositionLocalOf<Color?> { null }
internal val LocalNavigationFusion = staticCompositionLocalOf<TabBarFusionOverlay?> { null }
internal val LocalNavigationLimitDrag = staticCompositionLocalOf { true }
internal val LocalNavigationOuterShadow = staticCompositionLocalOf { true }
