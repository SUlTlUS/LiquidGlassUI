package dev.liquidglass

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contract regression: Sketch owns the single blur and color pass. Goo
 * replaces its rectangle-only lens with a contour-aware refracting lens;
 * FlClash still owns shape clipping and highlight, not another material.
 */
class GooRefractionAlignmentTest {
    private fun code(relative: String): String {
        val a = File(relative)
        return (if (a.isFile) a else File("liquidglass-ios27", relative)).readText()
    }

    @Test
    fun paneUsesSketchNativeEffectsOnly() {
        val bridge = code("src/main/java/dev/liquidglass/SketchGlassBridge.kt")
        val surface = code("src/main/java/dev/liquidglass/SketchMenuRootSurface.kt")
        val effects = code("src/main/java/dev/liquidglass/SketchMaterialCache.kt")
        assertTrue(bridge.contains("materialCache.apply(this, menu, actualRadiusPx, menuOptical)"))
        assertTrue(bridge.contains("materialCache.applyGoo(this, gooLens, pills, blendsDp)"))
        assertTrue(surface.contains("materials.apply(this, g.menu, g.radius, menuOptical)"))
        assertTrue(effects.contains("blur("))
        assertTrue(effects.contains("lens("))
        assertTrue(effects.contains("vibrancy()"))
        assertTrue(effects.contains("colorControls("))
        assertTrue(effects.contains("gooAwareSketchLens("))
        assertTrue(effects.contains("blur(2f * density)"))
        assertFalse(bridge.contains("gooAwareSketchLens("))
        assertFalse(effects.contains("flClashFrost("))
        assertFalse(effects.contains("flClashContrastTint("))
        assertFalse(effects.contains("exposureAdjustment("))
    }

    @Test
    fun gooShapeAndFlClashRimRemainIndependent() {
        val bridge = code("src/main/java/dev/liquidglass/SketchGlassBridge.kt")
        val outline = code("src/main/java/dev/liquidglass/GooRowOutline.kt")
        assertTrue(bridge.contains("gooPairOutline("))
        assertTrue(bridge.contains("gooRowOutline("))
        assertTrue(bridge.contains("rememberFlClashControlHighlight("))
        assertTrue(bridge.contains("highlight = null"))
        assertTrue(bridge.contains("pills.isNotEmpty() && gooLens != null && !menu"))
        assertTrue(outline.contains("Path.Op.UNION"))
    }
}
