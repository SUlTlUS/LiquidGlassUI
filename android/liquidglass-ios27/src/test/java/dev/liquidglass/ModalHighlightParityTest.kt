package dev.liquidglass

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regressions for iOS 27 modal/sheet edge highlights:
 * 1. GlassModalSurface (Fullscreen, Inspector, Alert, Color Picker) draws the same
 *    iOS 27 GlassMenuRim as Action Sheet (GlassDialog) when iOS 27 highlight is active.
 * 2. Alert/Action Sheet fade animation applies alpha on the full-viewport layer and
 *    GlassMenuRim draws directly without Picture playback so the highlight does not
 *    flash in after the appear animation finishes.
 */
class ModalHighlightParityTest {
    private fun source(name: String): String {
        val local = File("src/main/java/dev/liquidglass/$name")
        return (if (local.isFile) local else File("liquidglass-ios27/src/main/java/dev/liquidglass/$name")).readText()
    }

    @Test
    fun glassModalSurfaceDrawsIos27AlertRimOnlyForNonSolidIos27Panels() {
        val modalSurface = source("GlassModalSurface.kt")
        assertTrue(modalSurface.contains("GlassStyle.alert(dark)"))
        assertTrue(modalSurface.contains("LocalGlassMenuHighlight.current == GlassMenuHighlight.Ios26"))
        assertTrue(modalSurface.contains("if (!ios26Highlight && (useSketch || nativeRimFallback))"))
        assertTrue(modalSurface.contains("GlassMenuRim("))
        assertTrue(modalSurface.contains("roundRectRadii = roundRectRadii"))
        // Opaque sheets (Fullscreen Stack, Activity View) stay on the solidColor branch without rim.
        val solidBranch = modalSurface.substringAfter("if (solidColor != null) {").substringBefore("} else {")
        assertFalse(solidBranch.contains("GlassMenuRim("))
        // When exportPaintedSurface is false, GlassPane exports only the processed backdrop so the rim
        // does not enter toolbar button lenses.
        assertTrue(modalSurface.contains("exportedBackdrop = if (exportPaintedSurface) null else exportedBackdrop"))
    }

    @Test
    fun alertFadeAlphaLivesOutsidePanelBoundsToPreventRimAndShadowFlash() {
        val modal = source("GlassModal.kt")
        val panelIndex = modal.indexOf("Box(panelModifier")
        val alphaLayerIndex = modal.indexOf("alpha = if (transition == GlassModalTransition.BottomSheet) 1f")
        assertTrue(alphaLayerIndex in 0 until panelIndex)
        val panelSection = modal.substring(panelIndex)
        assertFalse(panelSection.contains("alpha = opacity.value"))
    }

    @Test
    fun menuRimDrawsDirectlyWithCachedPaintsAndAlertBridgeUsesLiveCanvasSize() {
        val rim = source("GlassMenuRim.kt")
        assertFalse(rim.contains("android.graphics.Picture"))
        assertFalse(rim.contains("drawPicture("))
        assertTrue(rim.contains("private var edgePaint: Paint?"))
        assertTrue(rim.contains("private var specularPaint: Paint?"))
        assertTrue(rim.contains("private var bandFilters:"))
        val bridge = source("SketchGlassBridge.kt")
        val alertRim = bridge.substringAfter("if (!ios26 && style.menuRimShine > .001f")
        assertTrue(alertRim.contains("platter = null"))
    }

    @Test
    fun glassCornerRadiiSupportsAsymmetricSheetCornersAndValueEquality() {
        val sheetA = GlassCornerRadii(topLeft = 96f, topRight = 96f, bottomRight = 144f, bottomLeft = 144f)
        val sheetB = GlassCornerRadii(topLeft = 96f, topRight = 96f, bottomRight = 144f, bottomLeft = 144f)
        val squareBottom = GlassCornerRadii(topLeft = 96f, topRight = 96f, bottomRight = 0f, bottomLeft = 0f)
        assertEquals(sheetA, sheetB)
        assertEquals(sheetA.hashCode(), sheetB.hashCode())
        assertNotEquals(sheetA, squareBottom)
    }
}
