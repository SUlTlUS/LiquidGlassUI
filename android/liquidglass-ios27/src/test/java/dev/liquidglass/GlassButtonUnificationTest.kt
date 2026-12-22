package dev.liquidglass

import androidx.compose.ui.graphics.Color
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassButtonUnificationTest {
    private fun source(name: String): String {
        val local = File("src/main/java/dev/liquidglass/$name")
        return (if (local.isFile) local else File("android/liquidglass-ios27/src/main/java/dev/liquidglass/$name")).readText()
    }

    @Test
    fun ios26ButtonParamsPreserveOriginalTintSurfaceAndShadow() {
        val accent = Color(0xFF007AFF)
        val surface = Color(0x66FFFFFF)

        val plain = resolveGlassButtonParams(GlassStandard.Ios26, dark = false, Color.Unspecified, Color.Unspecified)
        assertEquals(Color.Unspecified, plain.tint)
        assertEquals(Color.Unspecified, plain.surfaceColor)
        assertTrue(plain.showShadow)
        assertFalse(plain.tintedHighlight)

        val tinted = resolveGlassButtonParams(GlassStandard.Ios26, dark = true, accent, surface)
        assertEquals(accent, tinted.tint)
        assertEquals(surface, tinted.surfaceColor)
        assertTrue(tinted.showShadow)
        assertTrue(tinted.tintedHighlight)
    }

    @Test
    fun ios27ButtonParamsMapRegularTintedAndCustomSurfaceWithoutOuterShadow() {
        val accent = Color(0xFF007AFF)
        val customSurface = Color(0x88223344)

        val lightRegular = resolveGlassButtonParams(GlassStandard.Ios27, dark = false, Color.Unspecified, Color.Unspecified)
        assertEquals(Color.Unspecified, lightRegular.tint)
        assertEquals(GlassStyle.regular(false).tint, lightRegular.surfaceColor)
        assertFalse(lightRegular.showShadow)
        assertFalse(lightRegular.tintedHighlight)

        val darkRegular = resolveGlassButtonParams(GlassStandard.Ios27, dark = true, Color.Unspecified, Color.Unspecified)
        assertEquals(Color.Unspecified, darkRegular.tint)
        assertEquals(GlassStyle.regular(true).tint, darkRegular.surfaceColor)
        assertFalse(darkRegular.showShadow)
        assertFalse(darkRegular.tintedHighlight)

        val tintedLight = resolveGlassButtonParams(GlassStandard.Ios27, dark = false, accent, Color.Unspecified)
        assertEquals(Color.Unspecified, tintedLight.tint)
        assertEquals(GlassStyle.tinted(accent, false).tint, tintedLight.surfaceColor)
        assertFalse(tintedLight.showShadow)
        assertTrue(tintedLight.tintedHighlight)

        val overriddenSurface = resolveGlassButtonParams(GlassStandard.Ios27, dark = true, accent, customSurface)
        assertEquals(Color.Unspecified, overriddenSurface.tint)
        assertEquals(customSurface, overriddenSurface.surfaceColor)
        assertFalse(overriddenSurface.showShadow)
        assertTrue(overriddenSurface.tintedHighlight)
    }

    @Test
    fun glassButtonAndGroupReuseIos26MechanismWithoutSeparateIos27Stack() {
        val components = source("GlassComponents.kt")
        assertTrue(components.contains("LiquidButton("))
        assertTrue(components.contains("Ios26FusionGroup("))
        assertFalse(components.contains("ElasticGlassButton("))
        assertFalse(components.contains("GlassPane("))
        assertFalse(components.contains("GooGlassGroup("))
        assertFalse(components.contains("24.dp.roundToPx()"))
    }

    @Test
    fun fusionGroupRendersUnifiedSinglePassGlassBehindContentWithOriginal27Optics() {
        val fusion = source("Ios26FusionGroup.kt")
        assertTrue(fusion.contains("val button = remember(registry) { FusionButton(material) }"))
        assertTrue(fusion.contains("SideEffect { button.material = material }"))
        assertTrue(fusion.contains("tintedHighlight = false"))
        assertTrue(fusion.contains("ownsGlassSurface = ownsSurface"))
        assertTrue(fusion.contains("GlassStyle.tinted(Color.Transparent, dark)"))
        assertFalse(fusion.contains("ios26_fusion_feather.agsl"))

        // Unified glass layer paints behind content() so foreground text/icons are never covered.
        val batchIndex = fusion.indexOf("FusionBatchLayer(")
        val contentIndex = fusion.indexOf("}) { content() }")
        assertTrue(batchIndex in 0 until contentIndex)

        // Both 26 and 27 fusion groups match original 27 applyGoo: blur -> gooAwareSketchLens(12dp, 24dp) -> vibrancy.
        val effects = fusion.substringAfter("effects = {").substringBefore("},")
        val blurIndex = effects.indexOf("blur(primary.style.blurRadius.toPx())")
        val lensIndex = effects.indexOf("gooAwareSketchLens(")
        val vibrancyIndex = effects.indexOf("vibrancy()")
        assertTrue(blurIndex in 0 until lensIndex)
        assertTrue(lensIndex in 0 until vibrancyIndex)
        assertTrue(effects.contains("refractionDp = primary.style.lensRadiusX.value"))
        assertTrue(effects.contains("bevelDp = primary.style.lensRadiusY.value"))

        val clear = Color.Unspecified to Color.White.copy(alpha = .5f)
        val blue = Color.Unspecified to Color.Blue.copy(alpha = .82f)
        assertEquals(listOf(0..1, 2..2), fusionColorRuns(listOf(clear, clear, blue)))
        assertEquals(listOf(0..0, 1..2), fusionColorRuns(listOf(blue, clear, clear)))
    }
}
