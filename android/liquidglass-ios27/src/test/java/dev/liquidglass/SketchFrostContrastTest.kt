package dev.liquidglass

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Prevents accidental reintroduction of an independently composited glass. */
class SketchFrostContrastTest {
    private fun code(relative: String): String {
        val file = File(relative)
        return (if (file.isFile) file else File("liquidglass-ios27", relative)).readText()
    }

    @Test
    fun backdropIsStillSourcedFromTheSketchModule() {
        val pane = code("src/main/java/dev/liquidglass/SketchGlassBridge.kt")
        assertTrue(pane.contains("dev.liquidglass.backdrop.drawBackdrop"))
        assertTrue(pane.contains(".drawBackdrop("))
        assertTrue(pane.contains("backdrop = backdrop"))
        assertTrue(pane.contains("shadow = null"))
        assertTrue(pane.contains("highlight = null"))
    }

    @Test
    fun gooUsesOneGeometryLensWithoutExtraFrostOrTintPasses() {
        val pane = code("src/main/java/dev/liquidglass/SketchGlassBridge.kt")
        val effects = code("src/main/java/dev/liquidglass/SketchMaterialCache.kt")
        assertFalse(pane.contains("shaders/sketch_contrast_tint.agsl"))
        assertTrue(pane.contains("shaders/sketch_goo_lens.agsl"))
        assertTrue(pane.contains("materialCache.applyGoo(this, gooLens, pills, blendsDp)"))
        assertTrue(effects.contains("gooAwareSketchLens("))
        assertFalse(pane.contains("flClashFrost("))
        assertFalse(pane.contains("flClashContrastTint("))
        assertFalse(pane.contains("gooAwareSketchLens("))
    }

    @Test
    fun sourceStyleTintIsAppliedOnceNotTwice() {
        val pane = code("src/main/java/dev/liquidglass/SketchGlassBridge.kt")
        assertTrue(pane.contains("if (scaledAlpha > 0f) drawRect(style.tint.copy(alpha = scaledAlpha))"))
        assertFalse(pane.contains("BlendMode.Hue"))
    }
}
