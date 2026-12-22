package dev.liquidglass

import com.zeaze.tianyinwallpaper.catalog.components.LiquidBottomTabsSurface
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
        assertTrue(capture.contains("surfaceLayerBlock = decoration?.let { decorate -> ({ decorate(this, LiquidBottomTabsSurface.Track, p) }) },"))
        assertFalse(capture.substringAfter("surfaceLayerBlock =").substringBefore("shadow =").contains("0.001f"))
        assertFalse(capture.contains("LiquidBottomTabsSurface.Indicator"))
        assertFalse(capture.contains("layerBlock ="))
        val outer = optics.substringAfter("fun Modifier.meloXLiquidBottomBar(")
            .substringBefore("fun Modifier.meloXLiquidCaptureLayer(")
        assertTrue(outer.contains("surfaceLayerBlock = decoration?.let"))
        assertTrue(outer.contains("decorate(this, LiquidBottomTabsSurface.Track, 1f)"))
        val highlight26 = outer.substringAfter("highlight = if (decoration != null)")
            .substringBefore("surfaceLayerBlock =")
        assertTrue(highlight26.contains("null else ({ Highlight.Default }),"))
        assertTrue(capture.contains("highlight = if (decoration != null) null else ({ Highlight.Default.copy(alpha = p) }),"))
        assertTrue(capture.contains("shadow = if (showOuterShadow) ({ Shadow.Default }) else null,"))
        assertTrue(capture.contains("innerShadow = null,"))
        val selection = optics.substringAfter("fun Modifier.meloXLiquidTabSelection(")
        assertTrue(selection.contains("highlight = if (decoration != null) null else ({ Highlight.Default.copy(alpha = p) }),"))
        assertFalse(optics.contains("useCapsuleNormal"))
        assertFalse(optics.contains("includeFixedLighting"))
        val player = File("../melox-tabbar/src/main/kotlin/com/lladlam/melox/ui/player/MeloXIOSMiniPlayer.kt").readText()
        assertTrue(player.contains(".meloXLiquidBottomBar("))
        assertFalse(highlight26.contains("if (standard)"))
        val modifier26 = File("../liquidglass/src/main/java/com/zeaze/tianyinwallpaper/backdrop/highlight/HighlightModifier.kt").readText()
        assertTrue(modifier26.contains("shape = shapeProvider.innerShape,"))
        assertTrue(modifier26.contains("GyroscopeHighlight.angleDegrees("))
        assertFalse(modifier26.contains("GyroscopeBloom"))
        assertFalse(modifier26.contains("GyroscopeHighlightShader"))
        val style26 = File("../liquidglass/src/main/java/com/zeaze/tianyinwallpaper/backdrop/highlight/HighlightStyle.kt").readText()
        assertTrue(style26.contains("val followDeviceTilt: Boolean = true"))
        assertFalse(style26.contains("sensorRotation"))
        assertFalse(style26.contains("useCapsuleNormal"))
        assertFalse(style26.contains("includeFixedLighting"))
        val sensorHelper = File("../liquidglass/src/main/java/dev/liquidglass/rendering/GyroscopeHighlight.kt").readText()
        assertFalse(sensorHelper.contains("GyroscopeHighlightShader"))
        assertFalse(sensorHelper.contains("BLOOM_STROKE_DUAL_SHADER"))
    }
    @Test fun trackHighlightAttenuatesSmoothlyWithProgress() {
        val lightFull = dockHighlightStyle(LiquidBottomTabsSurface.Track, tone = 0f, dark = false, progress = 1f)!!
        assertEquals(0.6f, lightFull.rim, 1e-6f)
        assertEquals(0.35f, lightFull.hairline, 1e-6f)
        assertEquals(0.35f, lightFull.hairlineSide, 1e-6f)
        assertEquals(1.3f, lightFull.rimWidth, 1e-6f)

        val darkFull = dockHighlightStyle(LiquidBottomTabsSurface.Track, tone = 1f, dark = true, progress = 1f)!!
        assertEquals(0.35f, darkFull.rim, 1e-6f)
        assertEquals(0f, darkFull.hairline, 1e-6f)
        assertEquals(0f, darkFull.hairlineSide, 1e-6f)
        assertEquals(1.3f * 0.7f, darkFull.rimWidth, 1e-6f)

        val lightHalf = dockHighlightStyle(LiquidBottomTabsSurface.Track, tone = 0f, dark = false, progress = 0.5f)!!
        assertEquals(0.6f * 0.5f, lightHalf.rim, 1e-6f)
        assertEquals(0.35f * 0.5f, lightHalf.hairline, 1e-6f)
        assertEquals(0.35f * 0.5f, lightHalf.hairlineSide, 1e-6f)
        assertEquals(1.3f, lightHalf.rimWidth, 1e-6f)

        val lightThreshold = dockHighlightStyle(LiquidBottomTabsSurface.Track, tone = 0f, dark = false, progress = 0.001f)!!
        assertEquals(0.6f * 0.001f, lightThreshold.rim, 1e-6f)
        assertEquals(0.35f * 0.001f, lightThreshold.hairline, 1e-6f)
        assertEquals(0.35f * 0.001f, lightThreshold.hairlineSide, 1e-6f)

        val lightRest = dockHighlightStyle(LiquidBottomTabsSurface.Track, tone = 0f, dark = false, progress = 0f)!!
        assertEquals(0f, lightRest.rim, 0f)
        assertEquals(0f, lightRest.hairline, 0f)
        assertEquals(0f, lightRest.hairlineSide, 0f)

        val indicatorHalf = dockHighlightStyle(LiquidBottomTabsSurface.Indicator, tone = 0f, dark = false, progress = 0.5f)!!
        assertEquals(0.6f * 0.5f, indicatorHalf.rim, 1e-6f)
        assertEquals(0.42f * 0.5f, indicatorHalf.hairline, 1e-6f)
        assertEquals(0.42f * 0.5f, indicatorHalf.hairlineSide, 1e-6f)

        val indicatorRest = dockHighlightStyle(LiquidBottomTabsSurface.Indicator, tone = 0f, dark = false, progress = 0f)!!
        assertEquals(0f, indicatorRest.rim, 0f)
        assertEquals(0f, indicatorRest.hairline, 0f)
        assertEquals(0f, indicatorRest.hairlineSide, 0f)

        assertNull(dockHighlightStyle(LiquidBottomTabsSurface.Content, tone = 0f, dark = false, progress = 1f))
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

    @Test fun ios27DockDisablesOuterShadowIndependentOfHighlight() {
        val bar = File("src/main/java/dev/liquidglass/GlassTabBar.kt").readText()
        assertTrue(bar.contains("outerShadow = !material27,"))
        assertFalse(bar.contains("outerShadow = !highlight27"))
        assertTrue(bar.contains("GlassDockShape()"))
        assertTrue(bar.contains("surfaceShape = appearance?.shape ?: dockShape,"))
        assertFalse(bar.contains("FlClashDockShape"))
        assertFalse(File("src/main/java/dev/liquidglass/FlClashDockShape.kt").exists())

        val optics = File("../melox-tabbar/src/main/kotlin/com/lladlam/melox/ui/glass/MeloXBackdropComponents.kt").readText()
        val outer = optics.substringAfter("fun Modifier.meloXLiquidBottomBar(")
            .substringBefore("fun Modifier.meloXLiquidCaptureLayer(")
        assertTrue(outer.contains("val showOuterShadow = LocalNavigationOuterShadow.current"))
        assertTrue(outer.contains("shadow = if (showOuterShadow) ({ bottomBarOuterShadow(tone) }) else null,"))
        assertTrue(outer.contains("innerShadow = null,"))
        assertFalse(outer.substringAfter("shadow = if (showOuterShadow)").substringBefore("layerBlock =").contains("decoration"))
    }
}
