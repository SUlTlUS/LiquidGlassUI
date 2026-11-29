package dev.liquidglass

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class Ios27DockBodyTest {
    @Test fun surfaceEffectIsInsideShadowsAndOutsideTheMaterialOnly() {
        val source = File("../liquidglass/src/main/java/com/zeaze/tianyinwallpaper/backdrop/DrawBackdropModifier.kt").readText()
            .substringAfter("fun Modifier.drawBackdrop(")
        val shadow = source.indexOf("ShadowElement(")
        val effect = source.indexOf("Modifier.graphicsLayer(surfaceLayerBlock)")
        val material = source.indexOf("DrawBackdropElement(")
        assertTrue(shadow >= 0 && effect > shadow && material > effect)
        // The hook must not be forwarded to inverse backdrop-coordinate calculation.
        val drawNode = source.substringAfter("DrawBackdropElement(")
        assertFalse(drawNode.contains("layerBlock = surfaceLayerBlock"))
        val optics = File("../melox-tabbar/src/main/kotlin/com/lladlam/melox/ui/glass/MeloXBackdropComponents.kt").readText()
        assertEquals(3, Regex("surfaceLayerBlock =").findAll(optics).count())
        assertFalse(optics.contains("layerBlock = decoration"))
    }
    @Test fun indicatorCaptureIncludesTrackHighlightOnlyDuringInteraction() {
        val optics = File("../melox-tabbar/src/main/kotlin/com/lladlam/melox/ui/glass/MeloXBackdropComponents.kt").readText()
        val capture = optics.substringAfter("fun Modifier.meloXLiquidCaptureLayer(")
            .substringBefore("fun Modifier.meloXLiquidTabSelection(")
        assertTrue(capture.contains("decorate(this, LiquidBottomTabsSurface.Track, p)"))
        assertTrue(capture.contains("surfaceLayerBlock = if (p > 0.001f) decoration?.let"))
        assertTrue(capture.substringAfter("surfaceLayerBlock =").contains("} else null,"))
        assertFalse(capture.contains("LiquidBottomTabsSurface.Indicator"))
        assertFalse(capture.contains("layerBlock ="))
        val outer = optics.substringAfter("fun Modifier.meloXLiquidBottomBar(")
            .substringBefore("fun Modifier.meloXLiquidCaptureLayer(")
        assertTrue(outer.contains("surfaceLayerBlock = decoration?.let"))
        val highlight26 = outer.substringAfter("highlight = if (decoration != null) null else {")
            .substringBefore("surfaceLayerBlock =")
        assertTrue(highlight26.contains("alpha = 1f"))
        assertTrue(highlight26.contains("HighlightStyle.Default(useCapsuleNormal = true, includeFixedLighting = false)"))
        assertEquals(3, Regex("includeFixedLighting = false").findAll(optics).count())
        val player = File("../melox-tabbar/src/main/kotlin/com/lladlam/melox/ui/player/MeloXIOSMiniPlayer.kt").readText()
        assertTrue(player.contains(".meloXLiquidBottomBar("))
        assertFalse(highlight26.contains("if (standard)"))
        assertFalse(capture.contains("useCapsuleNormal = true"))
        assertFalse(optics.substringAfter("fun Modifier.meloXLiquidTabSelection(")
            .contains("useCapsuleNormal = true"))
        val shader = File("../liquidglass/src/main/java/dev/liquidglass/rendering/GyroscopeHighlight.kt").readText()
        assertFalse(shader.contains("highlightSegmentMask"))
        assertFalse(shader.contains("CapsuleHighlightSegmentRange"))
    }
    @Test fun publicBarUsesSingleRendererWithoutLegacyDockAliases() {
        val bar = File("src/main/java/dev/liquidglass/GlassTabBar.kt").readText()
        assertTrue(bar.contains("MeloXTabBar("))
        assertFalse(File("src/main/java/dev/liquidglass/Ios27NavigationDock.kt").exists())
        assertFalse(File("src/main/java/dev/liquidglass/GlassDock.kt").exists())
        assertFalse(bar.contains("FlClashDockMotion("))
        assertFalse(bar.contains("pointerInput("))
        val legacy = File("../liquidglass/src/main/java/com/zeaze/tianyinwallpaper/catalog/components/LiquidBottomTabs.kt").readText()
        assertTrue(legacy.contains("enum class LiquidBottomTabsSurface"))
        assertFalse(legacy.contains("fun LiquidBottomTabs"))
    }

    @Test fun eachOfTheThreeSurfaceLayersOwnsItsHighlightShader() {
        val adapter = File("src/main/java/dev/liquidglass/DockHighlight.kt").readText()
        assertTrue(adapter.contains("List(LiquidBottomTabsSurface.entries.size) { ControlHighlightRenderer(context, dock = true) }"))
        assertTrue(adapter.contains("renderEffect = lights[i].effect("))
        assertTrue(adapter.contains("return DockAppearance(dockShape, layer)"))
        assertFalse(adapter.contains("profileSamples"))
        assertFalse(adapter.contains("asAndroidPath"))
    }
}
