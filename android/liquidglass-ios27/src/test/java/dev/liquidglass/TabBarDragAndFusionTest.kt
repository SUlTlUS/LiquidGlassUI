package dev.liquidglass

import com.lladlam.melox.ui.TabBarFusionPill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class TabBarDragAndFusionTest {
    @Test fun orderedPairSortsLeftToRightForLtrAndRtl() {
        val nav = TabBarFusionPill(
            centerX = 160f, centerY = 90f,
            halfWidth = 140f, halfHeight = 30f,
            lift = 0.8f, restHalfWidth = 136f, restHalfHeight = 29f,
        )
        val searchRight = TabBarFusionPill(
            centerX = 340f, centerY = 90f,
            halfWidth = 30f, halfHeight = 30f,
            lift = 0f, restHalfWidth = 29f, restHalfHeight = 29f,
        )
        val ltr = tabBarFusionOrderedPair(nav, searchRight)
        assertNotNull(ltr)
        assertEquals(160f, ltr!!.first.centerX, 1e-4f)
        assertEquals(340f, ltr.second.centerX, 1e-4f)
        assertTrue(usesStretchedButtonContour(ltr.first.buttonEffect))
        assertTrue(usesStretchedButtonContour(ltr.second.buttonEffect))
        assertEquals(136f, ltr.first.restHalfWidth, 1e-4f)

        val searchLeft = searchRight.copy(centerX = 40f)
        val rtl = tabBarFusionOrderedPair(nav.copy(centerX = 220f), searchLeft)
        assertNotNull(rtl)
        assertEquals(40f, rtl!!.first.centerX, 1e-4f)
        assertEquals(220f, rtl.second.centerX, 1e-4f)
    }

    @Test fun orderedPairRejectsVerticalSeparationAndInvalidDimensions() {
        val nav = TabBarFusionPill(160f, 90f, 140f, 30f, 1f, 136f, 29f)
        val searchFarUp = TabBarFusionPill(340f, 20f, 30f, 30f, 1f, 29f, 29f)
        assertNull(tabBarFusionOrderedPair(nav, searchFarUp))
        assertNull(tabBarFusionOrderedPair(nav.copy(halfWidth = 0f), searchFarUp.copy(centerY = 90f)))
        assertNull(tabBarFusionOrderedPair(nav.copy(centerX = Float.NaN), searchFarUp.copy(centerY = 90f)))
    }

    @Test fun canConnectRespectsGapAndBlendThreshold() {
        val density = 2f
        val left = tabBarFusionPillToGlassPill(TabBarFusionPill(100f, 50f, 80f, 28f, 0f, 80f, 28f))
        val rightClose = tabBarFusionPillToGlassPill(TabBarFusionPill(220f, 50f, 28f, 28f, 1f, 28f, 28f))
        // Gap is (220 - 28) - (100 + 80) = 12px = 6dp; connects at blend 16dp, does not at blend 4dp.
        assertTrue(tabBarFusionCanConnect(left, rightClose, blendDp = 16f, density = density))
        assertFalse(tabBarFusionCanConnect(left, rightClose, blendDp = 4f, density = density))

        val rightOverlap = tabBarFusionPillToGlassPill(TabBarFusionPill(190f, 50f, 28f, 28f, 1f, 28f, 28f))
        assertTrue(tabBarFusionCanConnect(left, rightOverlap, blendDp = 8f, density = density))
    }

    @Test fun glassTabBarWiresFusionOverlayAndLimitDragWithoutBreakingDockContract() {
        val bar = File("src/main/java/dev/liquidglass/GlassTabBar.kt").readText()
        assertTrue(bar.contains("TabBarFusionNeckOverlay("))
        assertTrue(bar.contains("limitButtonDrag = effects.limitButtonDrag"))
        assertTrue(bar.contains("fusionOverlay = fusionOverlay"))
        assertFalse(bar.contains("FlClashDockMotion("))
        assertFalse(bar.contains("pointerInput("))
    }
}
