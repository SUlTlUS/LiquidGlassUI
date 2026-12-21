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

    @Test
    fun bottomSheetTopBarDragProgressTracksDownwardMotionAndClampsBounds() {
        assertEquals(0.75f, bottomSheetDragProgress(startProgress = 1f, dragDeltaPx = 250f, travelPx = 1000f), 1e-6f)
        assertEquals(1f, bottomSheetDragProgress(startProgress = 1f, dragDeltaPx = -120f, travelPx = 1000f), 1e-6f)
        assertEquals(0.001f, bottomSheetDragProgress(startProgress = 1f, dragDeltaPx = 1500f, travelPx = 1000f), 1e-6f)
        assertEquals(0.55f, bottomSheetDragProgress(startProgress = 0.8f, dragDeltaPx = 250f, travelPx = 1000f), 1e-6f)
    }

    @Test
    fun bottomSheetDismissEvaluatesDistanceAndVelocityThresholds() {
        assertFalse(shouldDismissBottomSheetDrag(dragOffsetPx = 0f, panelHeightPx = 1000f, velocityYPxPerSec = 5000f, density = 2f))
        assertFalse(shouldDismissBottomSheetDrag(dragOffsetPx = 120f, panelHeightPx = 1000f, velocityYPxPerSec = 400f, density = 2f))
        // 25% of 1000f is 250f, which is below the 140dp * 2 = 280f cap.
        assertTrue(shouldDismissBottomSheetDrag(dragOffsetPx = 250f, panelHeightPx = 1000f, velocityYPxPerSec = 0f, density = 2f))
        // Large sheet uses the 140dp * density cap instead of 25% of a huge height.
        assertTrue(shouldDismissBottomSheetDrag(dragOffsetPx = 280f, panelHeightPx = 2000f, velocityYPxPerSec = 0f, density = 2f))
        // Fast downward fling (>= 900 dp/s) dismisses even on short drag.
        assertTrue(shouldDismissBottomSheetDrag(dragOffsetPx = 40f, panelHeightPx = 2000f, velocityYPxPerSec = 1800f, density = 2f))
        // Strong upward fling (<= -900 dp/s) cancels dismissal even past distance threshold.
        assertFalse(shouldDismissBottomSheetDrag(dragOffsetPx = 320f, panelHeightPx = 2000f, velocityYPxPerSec = -1800f, density = 2f))
    }

    @Test
    fun bottomSheetDragInputLivesBeforeTranslationLayerForBottomSheetOnly() {
        val modal = source("GlassModal.kt")
        val dragGuard = modal.indexOf("val dragToDismiss = if (transition == GlassModalTransition.BottomSheet)")
        val panelIndex = modal.indexOf("Box(panelModifier")
        val dragAttach = modal.indexOf(".then(dragToDismiss)", panelIndex)
        val graphicsIndex = modal.indexOf(".graphicsLayer {", panelIndex)
        assertTrue(dragGuard >= 0)
        assertTrue(panelIndex in 0 until dragAttach)
        assertTrue(dragAttach in (panelIndex + 1) until graphicsIndex)
    }

    @Test
    fun bottomSheetHandleDragUsesWindowCoordinatesAndSynchronousDragState() {
        val modal = source("GlassModal.kt")
        val panelIndex = modal.indexOf("Box(panelModifier")
        val positionedIndex = modal.indexOf(".onGloballyPositioned", panelIndex)
        val dragAttach = modal.indexOf(".then(dragToDismiss)", panelIndex)
        assertTrue(positionedIndex in (panelIndex + 1) until dragAttach)
        assertTrue(modal.contains("coords.positionInWindow()"))
        assertTrue(modal.contains("tracker.addPosition(pointer.uptimeMillis, windowPos)"))
        assertTrue(modal.contains("val deltaY = windowPos.y - prevWindowY"))

        val dragFn = modal.substringAfter("fun dragSheetBy(").substringBefore("fun settleSheet(")
        assertFalse(dragFn.contains("scope.launch"))
        assertFalse(dragFn.contains("heightAnim.snapTo"))
        assertFalse(dragFn.contains("opacity.snapTo"))
        assertTrue(dragFn.contains("beginSheetDrag()"))
        assertTrue(dragFn.contains("stepGlassSheetDrag("))

        val beginFn = modal.substringAfter("fun beginSheetDrag()").substringBefore("fun dragSheetBy(")
        assertTrue(beginFn.contains("settleJob?.cancel()"))
    }
}
