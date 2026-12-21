package com.lladlam.melox.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.lladlam.melox.ui.glass.bottomBarOuterShadow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class MeloXTabBarTest {
    @Test fun indexedHostTabsKeepSeparateActionAndArbitrarySlotCount() {
        val tabs = List(9) { AppTab.custom(it.toString()) }
        validateMeloXTabs(tabs, tabs.last())
        validateMeloXTabs(tabs, AppTab.Search)
    }
    @Test(expected = IllegalArgumentException::class)
    fun repeatedHostSlotKeysAreRejected() {
        val slot = AppTab.custom("publish")
        validateMeloXTabs(listOf(slot, AppTab.custom("publish")), slot)
    }
    @Test fun originalTabsAndSeparateSearchAreValid() {
        validateMeloXTabs(MeloXDefaultTabs, AppTab.Home)
        validateMeloXTabs(MeloXDefaultTabs, AppTab.Search)
        validateMeloXTabs(listOf(AppTab.Cloud), AppTab.Cloud)
    }
    @Test(expected = IllegalArgumentException::class)
    fun emptyTabsFailBeforeGeometryDividesByZero() = validateMeloXTabs(emptyList(), AppTab.Home)
    @Test(expected = IllegalArgumentException::class)
    fun duplicateTabsFail() = validateMeloXTabs(listOf(AppTab.Home, AppTab.Home), AppTab.Home)
    @Test(expected = IllegalArgumentException::class)
    fun searchIsNotAPrimaryTab() = validateMeloXTabs(listOf(AppTab.Home, AppTab.Search), AppTab.Home)
    @Test(expected = IllegalArgumentException::class)
    fun absentSelectionFails() = validateMeloXTabs(listOf(AppTab.Home), AppTab.Library)

    @Test fun rubberBandIsAsymptoticAndSymmetric() {
        assertEquals(0f, tabBarRubberBand(0f, 10f), 1e-5f)
        val pos = tabBarRubberBand(1000f, 10f)
        assertTrue(pos > 9f && pos < 10f)
        assertEquals(-pos, tabBarRubberBand(-1000f, 10f), 1e-5f)
        assertEquals(0f, tabBarRubberBand(Float.NaN, 10f), 1e-5f)
    }

    @Test fun positionAtMapsInteriorAndAsymptoticallyOverdragsEndsForLtrAndRtl() {
        val navWidth = 320f
        val pad = 10f
        val tabW = 75f
        assertEquals(0f, tabBarPositionAt(pad + tabW * 0.5f, navWidth, pad, tabW, 4, isRtl = false), 1e-4f)
        assertEquals(3f, tabBarPositionAt(pad + tabW * 3.5f, navWidth, pad, tabW, 4, isRtl = false), 1e-4f)
        val leftOver = tabBarPositionAt(-200f, navWidth, pad, tabW, 4, isRtl = false)
        assertTrue(leftOver < 0f && leftOver > -0.35f)
        val rightOver = tabBarPositionAt(navWidth + 200f, navWidth, pad, tabW, 4, isRtl = false)
        assertTrue(rightOver > 3f && rightOver < 3.35f)
        assertEquals(0f, tabBarPositionAt(navWidth - (pad + tabW * 0.5f), navWidth, pad, tabW, 4, isRtl = true), 1e-4f)
    }

    @Test fun dropletTranslationXAlignsWithScaledNavInLtrAndRtl() {
        val navW = 280f
        val pad = 10f
        val tabW = 65f
        val dropletW = 76f
        val navOffsetX = 12f
        val chromeW = 360f
        val navHalfW = navW / 2f

        // LTR rest on tab 3: center = navOffsetX + pad + 3.5 * tabW = 249.5
        val ltrRestTx = tabBarDropletTranslationX(
            lensPos = 3f, tabCount = 4, isRtl = false,
            edgePaddingPx = pad, tabWidthPx = tabW,
            navRestHalfW = navHalfW, navRestCenterX = navOffsetX + navHalfW,
            navOffsetXPx = navOffsetX, chromeMaxWidthPx = chromeW,
            dropletBoxWidthPx = dropletW, navScaleX = 1f, navTranslationX = 0f,
        )
        val ltrRestCenter = navOffsetX + dropletW / 2f + ltrRestTx
        assertEquals(navOffsetX + pad + 3.5f * tabW, ltrRestCenter, 1e-4f)

        // LTR scaled + translated + overdragged past tab 3
        val ltrScaledTx = tabBarDropletTranslationX(
            lensPos = 3.25f, tabCount = 4, isRtl = false,
            edgePaddingPx = pad, tabWidthPx = tabW,
            navRestHalfW = navHalfW, navRestCenterX = navOffsetX + navHalfW,
            navOffsetXPx = navOffsetX, chromeMaxWidthPx = chromeW,
            dropletBoxWidthPx = dropletW, navScaleX = 1.04f, navTranslationX = 8f,
        )
        val expectedLtrScaledCenter = (navOffsetX + navHalfW) + (pad + 3.75f * tabW - navHalfW) * 1.04f + 8f
        assertEquals(expectedLtrScaledCenter, navOffsetX + dropletW / 2f + ltrScaledTx, 1e-4f)

        // RTL rest on tab 0 (physical right): restBoxLeft = chromeW - navOffsetX - dropletW
        val rtlNavCenter = chromeW - navOffsetX - navHalfW
        val rtlTx = tabBarDropletTranslationX(
            lensPos = 0f, tabCount = 4, isRtl = true,
            edgePaddingPx = pad, tabWidthPx = tabW,
            navRestHalfW = navHalfW, navRestCenterX = rtlNavCenter,
            navOffsetXPx = navOffsetX, chromeMaxWidthPx = chromeW,
            dropletBoxWidthPx = dropletW, navScaleX = 1f, navTranslationX = 0f,
        )
        val rtlBoxCenter = (chromeW - navOffsetX - dropletW) + dropletW / 2f + rtlTx
        assertEquals(chromeW - navOffsetX - pad - 0.5f * tabW, rtlBoxCenter, 1e-4f)
    }

    @Test fun flingIndexClampsToSingleStepNeighborAndRespectsRtl() {
        assertEquals(2, tabBarFlingIndex(1.1f, pressed = 1, velocityPxPerSec = 1000f, tabWidthPx = 80f, count = 4, isRtl = false))
        assertEquals(2, tabBarFlingIndex(1.1f, pressed = 1, velocityPxPerSec = 5000f, tabWidthPx = 80f, count = 4, isRtl = false))
        assertEquals(0, tabBarFlingIndex(1.0f, pressed = 1, velocityPxPerSec = -1000f, tabWidthPx = 80f, count = 4, isRtl = false))
        assertEquals(0, tabBarFlingIndex(1.0f, pressed = 1, velocityPxPerSec = 1000f, tabWidthPx = 80f, count = 4, isRtl = true))
    }

    @Test fun capsuleAndSearchTransformsMatchFlutterGrowthAndStretch() {
        val density = 3f
        val nav = tabBarCapsuleTransform(navWidthPx = 800f, navHeightPx = 180f, lift = 1f, pullPx = 20f, density = density)
        val expectedSwell = 1f + 8f * density / 800f
        assertEquals(expectedSwell, nav.scaleY, 1e-4f)
        assertEquals(expectedSwell * (1f + 20f / 800f * 0.12f), nav.scaleX, 1e-4f)
        assertEquals(20f, nav.translationX, 1e-4f)

        val search = tabBarSearchTransform(searchSizePx = 180f, lift = 1f, pullX = -18f, pullY = 9f, density = density)
        val expectedSearchSwell = 1f + minOf(0.25f, 16f * density / 180f)
        assertEquals(expectedSearchSwell * (1f + 18f / 180f * 0.5f), search.scaleX, 1e-4f)
        assertEquals(expectedSearchSwell * (1f + 9f / 180f * 0.5f), search.scaleY, 1e-4f)
        assertEquals(-18f, search.translationX, 1e-4f)
        assertEquals(9f, search.translationY, 1e-4f)
    }

    @Test fun dropletScaleUsesNativePressedScaleAndVelocityStretch() {
        val (restSx, restSy) = tabBarDropletScale(baseScaleX = 1f, baseScaleY = 1f, velocity = 0f)
        assertEquals(1f, restSx, 1e-5f)
        assertEquals(1f, restSy, 1e-5f)

        val (movingSx, movingSy) = tabBarDropletScale(
            baseScaleX = TAB_BAR_DROPLET_PRESSED_SCALE,
            baseScaleY = TAB_BAR_DROPLET_PRESSED_SCALE,
            velocity = 2f,
        )
        assertEquals(TAB_BAR_DROPLET_PRESSED_SCALE / (1f - 0.15f), movingSx, 1e-4f)
        assertEquals(TAB_BAR_DROPLET_PRESSED_SCALE * (1f - 0.05f), movingSy, 1e-4f)
    }

    @Test fun fusionBlendMatchesFlutterFormula() {
        assertEquals(8f, tabBarFusionBlendDp(0f, 0f), 1e-5f)
        assertEquals(16f, tabBarFusionBlendDp(1f, 0f), 1e-5f)
        assertEquals(16f, tabBarFusionBlendDp(0.2f, 1f), 1e-5f)
        assertEquals(12f, tabBarFusionBlendDp(0.5f, 0.25f), 1e-5f)
    }

    @Test fun dockMotionUsesOriginalDampedDragSpringsAndCommitsOnDrag() {
        val tabs = listOf(AppTab.Home, AppTab.Explore, AppTab.Library, AppTab.Settings)
        val motion = TabBarDockMotion(initialIndex = 0, count = tabs.size)
        motion.press(localX = 40f, position = 0f, hasSelection = true)
        assertEquals(0, motion.pressedIndex)
        assertEquals(TAB_BAR_DROPLET_PRESSED_SCALE, motion.scaleX.target, 1e-5f)
        assertEquals(TAB_BAR_DROPLET_PRESSED_SCALE, motion.scaleY.target, 1e-5f)

        // Quick tap on the already-selected tab drops lift and scale back to rest immediately on release.
        repeat(2) { motion.advance(1f / 60f) }
        val quickTap = motion.release(
            commit = true,
            velocityX = 0f,
            tabWidthPx = 75f,
            isRtl = false,
            actionTabs = emptySet(),
            tabs = tabs,
            selectedIndex = 0,
            hasSelection = true,
        )
        assertEquals(0, quickTap.commitIndex)
        assertEquals(0f, motion.lift.target, 1e-5f)
        assertEquals(1f, motion.scaleX.target, 1e-5f)
        assertEquals(1f, motion.scaleY.target, 1e-5f)
        repeat(60) { motion.advance(1f / 60f) }
        assertEquals(0f, motion.lift.value, 1e-3f)
        assertEquals(1f, motion.scaleX.value, 1e-2f)
        assertEquals(1f, motion.scaleY.value, 1e-2f)

        // Press and drag across tabs.
        motion.press(localX = 40f, position = 0f, hasSelection = true)
        assertFalse(motion.drag(localX = 44f, position = 0.1f, navWidthPx = 320f, navHeightPx = 64f, touchSlopPx = 8f, density = 2f))
        assertFalse(motion.dragging)

        val crossed = motion.drag(localX = 360f, position = 2.1f, navWidthPx = 320f, navHeightPx = 64f, touchSlopPx = 8f, density = 2f)
        assertTrue(crossed)
        assertTrue(motion.dragging)
        assertEquals(2, motion.pressedIndex)
        assertTrue(motion.stretch.target > 0f)

        repeat(4) { motion.advance(1f / 60f) }
        assertTrue(abs(motion.velocity.value) > 0.01f)
        assertTrue(motion.scaleX.value > 1f)
        assertTrue(motion.scaleY.value > 1f)

        val release = motion.release(
            commit = true,
            velocityX = 0f,
            tabWidthPx = 75f,
            isRtl = false,
            actionTabs = emptySet(),
            tabs = tabs,
            selectedIndex = 0,
            hasSelection = true,
        )
        assertEquals(2, release.commitIndex)
        assertFalse(release.flingChanged)
        assertNull(motion.pressedIndex)

        repeat(90) { motion.advance(1f / 60f) }
        assertEquals(0f, motion.lift.value, 1e-3f)
        assertEquals(1f, motion.scaleX.value, 1e-2f)
        assertEquals(1f, motion.scaleY.value, 1e-2f)
        assertEquals(0f, motion.velocity.value, 1e-2f)
        assertEquals(2f, motion.lens.value, 1e-2f)
        assertEquals(0f, motion.stretch.value, 1e-2f)
    }

    @Test fun rapidTabSwitchesInterruptAndLandOnLastClickedTab() {
        val tabs = listOf(AppTab.Home, AppTab.Explore, AppTab.Library, AppTab.Settings)
        val motion = TabBarDockMotion(initialIndex = 0, count = tabs.size)

        // Rapid 0 -> 1 -> 0 before Compose recomposes selectedIndex (still 0): last tap (0) must still commit.
        motion.press(localX = 110f, position = 1f, hasSelection = true)
        val first = motion.release(true, 0f, 75f, false, emptySet(), tabs, selectedIndex = 0)
        assertEquals(1, first.commitIndex)

        motion.press(localX = 35f, position = 0f, hasSelection = true)
        val backToZero = motion.release(true, 0f, 75f, false, emptySet(), tabs, selectedIndex = 0)
        assertEquals(0, backToZero.commitIndex)
        // Stale LaunchedEffect from first tap (1) must not yank lens back to 1.
        motion.select(1)
        assertEquals(0f, motion.lens.target, 1e-5f)
        motion.select(0)
        assertEquals(0f, motion.lens.target, 1e-5f)

        // Rapid 0 -> 1 -> 3 (including overlapping press handoff): last tap (3) wins.
        motion.press(localX = 110f, position = 1f, hasSelection = true)
        motion.advance(1f / 60f)
        motion.press(localX = 260f, position = 3f, hasSelection = true)
        val last = motion.release(true, 0f, 75f, false, emptySet(), tabs, selectedIndex = 0)
        assertEquals(3, last.commitIndex)
        assertEquals(3f, motion.lens.target, 1e-5f)
        repeat(60) { motion.advance(1f / 60f) }
        assertEquals(3f, motion.lens.value, 1e-2f)
    }

    @Test fun pingPongRapidTapsPreserveOrderedCommitQueue() {
        val tabs = listOf(AppTab.Home, AppTab.Explore, AppTab.Library, AppTab.Settings)
        val motion = TabBarDockMotion(initialIndex = 0, count = tabs.size)

        // Rapid 0 -> 1 -> 2 -> 1 before host updates (selectedIndex = 0).
        motion.press(localX = 110f, position = 1f, hasSelection = true)
        assertEquals(1, motion.release(true, 0f, 75f, false, emptySet(), tabs, selectedIndex = 0).commitIndex)

        motion.press(localX = 185f, position = 2f, hasSelection = true)
        assertEquals(2, motion.release(true, 0f, 75f, false, emptySet(), tabs, selectedIndex = 0).commitIndex)

        motion.press(localX = 110f, position = 1f, hasSelection = true)
        assertEquals(1, motion.release(true, 0f, 75f, false, emptySet(), tabs, selectedIndex = 0).commitIndex)
        assertEquals(1f, motion.lens.target, 1e-5f)
        assertTrue(motion.hasPendingCommits)

        // Uncoalesced host updates arrive in order: 1, then superseded 2, then final 1.
        motion.select(1)
        assertEquals(1f, motion.lens.target, 1e-5f)
        motion.select(2)
        assertEquals(1f, motion.lens.target, 1e-5f)
        motion.select(1)
        assertEquals(1f, motion.lens.target, 1e-5f)
        assertFalse(motion.hasPendingCommits)
    }

    @Test fun rejectedCommitReconcilesBackToHostSelection() {
        val tabs = listOf(AppTab.Home, AppTab.Explore, AppTab.Library, AppTab.Settings)
        val motion = TabBarDockMotion(initialIndex = 0, count = tabs.size)

        motion.press(localX = 185f, position = 2f, hasSelection = true)
        assertEquals(2, motion.release(true, 0f, 75f, false, emptySet(), tabs, selectedIndex = 0).commitIndex)
        assertTrue(motion.hasPendingCommits)
        repeat(4) { motion.advance(1f / 60f) }
        assertEquals(2f, motion.lens.target, 1e-5f)

        motion.reconcileWithHost(0)
        assertFalse(motion.hasPendingCommits)
        assertEquals(0f, motion.lens.target, 1e-5f)
        repeat(60) { motion.advance(1f / 60f) }
        assertEquals(0f, motion.lens.value, 1e-2f)
    }

    @Test fun overlappingPressDuringOverdragResetsStretch() {
        val motion = TabBarDockMotion(initialIndex = 0, count = 4)
        motion.press(localX = 40f, position = 0f, hasSelection = true)
        motion.drag(
            localX = 420f,
            position = 3.2f,
            navWidthPx = 300f,
            navHeightPx = 64f,
            touchSlopPx = 8f,
            density = 2f,
        )
        assertTrue(motion.stretch.target > 0f)

        motion.press(localX = 185f, position = 2f, hasSelection = true)
        assertEquals(0f, motion.stretch.target, 1e-5f)
    }

    @Test fun searchMotionRespectsLimitDragAndReleasesImmediately() {
        val limited = TabBarSearchMotion()
        val unlimited = TabBarSearchMotion()
        limited.press()
        unlimited.press()
        limited.drag(Offset(-200f, 0f), widthPx = 120f, heightPx = 120f, density = 2f, limitDrag = true)
        unlimited.drag(Offset(-200f, 0f), widthPx = 120f, heightPx = 120f, density = 2f, limitDrag = false)
        assertTrue(abs(unlimited.pullX.target) > abs(limited.pullX.target))

        limited.release()
        assertEquals(0f, limited.lift.target, 1e-5f)
        repeat(60) { limited.advance(1f / 60f) }
        assertEquals(0f, limited.lift.value, 1e-2f)
        assertEquals(0f, limited.pullX.value, 1e-2f)
    }

    @Test fun bottomBarOuterShadowUsesFullAlphaAndScalesWithTone() {
        val light = bottomBarOuterShadow(0f)
        val dark = bottomBarOuterShadow(1f)
        val mid = bottomBarOuterShadow(0.5f)
        assertEquals(24.dp, light.radius)
        assertEquals(4.dp, light.offset.y)
        assertEquals(1f, light.alpha, 0f)
        assertEquals(0.16f, light.color.alpha, 0.002f)
        assertEquals(1f, dark.alpha, 0f)
        assertEquals(0.30f, dark.color.alpha, 0.002f)
        assertEquals(0.23f, mid.color.alpha, 0.002f)
        assertEquals(light, bottomBarOuterShadow(-0.5f))
        assertEquals(dark, bottomBarOuterShadow(1.5f))
    }
}

