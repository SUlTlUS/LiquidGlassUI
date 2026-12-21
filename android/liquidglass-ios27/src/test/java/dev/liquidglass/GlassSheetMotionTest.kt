package dev.liquidglass

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassSheetMotionTest {
    @Test
    fun normalizeDetentsSortsClampsDeduplicatesAndFallsBackWhenEmpty() {
        assertEquals(DefaultGlassSheetDetents, normalizeGlassSheetDetents(emptyList()))
        assertEquals(DefaultGlassSheetDetents, normalizeGlassSheetDetents(listOf(Float.NaN, Float.POSITIVE_INFINITY)))
        assertEquals(
            listOf(0.1f, 0.5625f, 0.9f, 1f),
            normalizeGlassSheetDetents(listOf(1.4f, 0.9f, 0.9001f, 0.02f, 0.5625f)),
        )
    }

    @Test
    fun resolveStopsFitsShortContentCapsOverflowAndRespectsKeyboard() {
        val available = 1600f
        // Short content wraps its natural height on the lower stop and still fits within upper detent.
        val shortStops = resolveGlassSheetStops(
            availableHeightPx = available,
            detents = DefaultGlassSheetDetents,
            fitsContent = true,
            fitHeightPx = 420f,
        )
        assertEquals(listOf(420f), shortStops)

        // Content taller than 9/16 stops at 9/16 on initial open and expands to 0.9.
        val overflowStops = resolveGlassSheetStops(
            availableHeightPx = available,
            detents = DefaultGlassSheetDetents,
            fitsContent = true,
            fitHeightPx = Float.POSITIVE_INFINITY,
        )
        assertEquals(listOf(900f, 1440f), overflowStops)

        // Content between 9/16 and 0.9 opens at 9/16 and caps expansion at natural content height.
        val mediumStops = resolveGlassSheetStops(
            availableHeightPx = available,
            detents = DefaultGlassSheetDetents,
            fitsContent = true,
            fitHeightPx = 1150f,
        )
        assertEquals(listOf(900f, 1150f), mediumStops)

        // fitsContent = false ignores fitHeightPx and uses detent fractions directly.
        val fixedStops = resolveGlassSheetStops(
            availableHeightPx = available,
            detents = DefaultGlassSheetDetents,
            fitsContent = false,
            fitHeightPx = 420f,
        )
        assertEquals(listOf(900f, 1440f), fixedStops)

        // Keyboard reduces available room below peak.
        val kbStops = resolveGlassSheetStops(
            availableHeightPx = available,
            detents = DefaultGlassSheetDetents,
            fitsContent = false,
            fitHeightPx = Float.POSITIVE_INFINITY,
            keyboardHeightPx = 600f,
            stackedPeekPx = 28f,
        )
        assertEquals(listOf(900f, 1600f - 28f - 600f), kbStops)
    }

    @Test
    fun floatFactorInterpolatesPaddingAndCornersBetweenDetentsAndKeyboard() {
        val available = 1600f
        val low = available * (9f / 16f)
        val high = available * 0.9f
        val mid = (low + high) * 0.5f

        assertEquals(1f, glassSheetFloatFactor(low, available), 1e-6f)
        assertEquals(1f, glassSheetFloatFactor(400f, available), 1e-6f)
        assertEquals(0.5f, glassSheetFloatFactor(mid, available), 1e-6f)
        assertEquals(0f, glassSheetFloatFactor(high, available), 1e-6f)
        assertEquals(0f, glassSheetFloatFactor(high + 40f, available), 1e-6f)

        // Single tall detent starts non-floating without side/bottom padding.
        assertEquals(0f, glassSheetFloatFactor(high, available, detents = listOf(0.9f)), 1e-6f)

        // IME keyboard attenuates float factor smoothly to zero.
        val halfKb = glassSheetFloatFactor(low, available, keyboardHeightPx = 16f, floatInsetPx = 8f)
        assertEquals(0.5f, halfKb, 1e-6f)
        assertEquals(0f, glassSheetFloatFactor(low, available, keyboardHeightPx = 32f, floatInsetPx = 8f), 1e-6f)
    }

    @Test
    fun rubberBandAndSettleTargetMatchFlClashDetentBehavior() {
        assertEquals(0f, glassSheetRubberBand(0f, 200f), 0f)
        assertEquals(0f, glassSheetRubberBand(-10f, 200f), 0f)
        val band = glassSheetRubberBand(100f, 200f)
        assertTrue(band > 0f && band < 100f)

        val stops = listOf(900f, 1440f)
        // Below half of shortest detent dismisses when dismissible.
        assertEquals(-1, glassSheetSettleTarget(400f, presentation = 400f / 900f, stops = stops, keyboardHeightPx = 0f, velocityUpPxPerSec = 0f, dismissible = true))
        // Non-dismissible stays at shortest detent.
        assertEquals(0, glassSheetSettleTarget(400f, presentation = 400f / 900f, stops = stops, keyboardHeightPx = 0f, velocityUpPxPerSec = 0f, dismissible = false))
        // Fast downward flick from floating detent dismisses.
        assertEquals(-1, glassSheetSettleTarget(860f, presentation = 860f / 900f, stops = stops, keyboardHeightPx = 0f, velocityUpPxPerSec = -6000f, dismissible = true))
        // Upward drag/fling expands to tallest detent.
        assertEquals(1, glassSheetSettleTarget(1050f, presentation = 1f, stops = stops, keyboardHeightPx = 0f, velocityUpPxPerSec = 2500f, dismissible = true))
        // Downward flick from expanded returns to shortest detent.
        assertEquals(0, glassSheetSettleTarget(1320f, presentation = 1f, stops = stops, keyboardHeightPx = 0f, velocityUpPxPerSec = -3500f, dismissible = true))
    }

    @Test
    fun springLaunchRespectsDirectionAndDampingRatio() {
        assertEquals(0f, glassSheetLaunchVelocity(distancePx = 200f, velocityPxPerSec = -500f, overshoots = true), 0f)
        val launch = glassSheetLaunchVelocity(distancePx = 200f, velocityPxPerSec = 800f, overshoots = true)
        assertTrue(launch > 0f && launch <= 800f)

        val damped = glassSheetSpringSpec(distancePx = 200f, velocityPxPerSec = -500f, overshoots = true)
        assertEquals(1f, damped.dampingRatio, 1e-6f)
        assertEquals(GlassSheetSpringStiffness, damped.stiffness, 1e-4f)

        val thrown = glassSheetSpringSpec(distancePx = 200f, velocityPxPerSec = 5000f, overshoots = true)
        assertFalse(thrown.dampingRatio >= 1f)
        assertEquals(GlassSheetThrownRatio, thrown.dampingRatio, 1e-5f)
    }

    @Test
    fun stepGlassSheetDragAccumulatesConsecutiveDeltasSynchronouslyAcrossAllPhases() {
        val minH = 900f
        val maxH = 1440f
        val stretchExtent = 160f

        // 10 consecutive upward drags of +60px each (total +600px): 540px grows height to maxH, 60px enters overshoot.
        var step = GlassSheetDragStep(heightPx = minH, opacity = 1f, overshootPx = 0f, consumedPx = 0f)
        repeat(10) {
            step = stepGlassSheetDrag(
                heightPx = step.heightPx,
                opacity = step.opacity,
                overshootPx = step.overshootPx,
                growDeltaPx = 60f,
                minHeightPx = minH,
                maxHeightPx = maxH,
                keyboardHeightPx = 0f,
                stretchExtentPx = stretchExtent,
                dismissible = true,
                stretches = true,
            )
            assertEquals(60f, step.consumedPx, 1e-4f)
        }
        assertEquals(maxH, step.heightPx, 1e-4f)
        assertEquals(1f, step.opacity, 1e-6f)
        assertEquals(60f, step.overshootPx, 1e-4f)

        // Dragging down by -780px relaxes 60px overshoot, shrinks 540px to minH, and fades opacity by 180/900 = 0.2.
        step = stepGlassSheetDrag(
            heightPx = step.heightPx,
            opacity = step.opacity,
            overshootPx = step.overshootPx,
            growDeltaPx = -780f,
            minHeightPx = minH,
            maxHeightPx = maxH,
            keyboardHeightPx = 0f,
            stretchExtentPx = stretchExtent,
            dismissible = true,
            stretches = true,
        )
        assertEquals(minH, step.heightPx, 1e-4f)
        assertEquals(0f, step.overshootPx, 1e-4f)
        assertEquals(0.8f, step.opacity, 1e-5f)
        assertEquals(-780f, step.consumedPx, 1e-4f)

        // Dragging back up by +270px restores 180px of opacity to 1.0 and grows height by 90px.
        step = stepGlassSheetDrag(
            heightPx = step.heightPx,
            opacity = step.opacity,
            overshootPx = step.overshootPx,
            growDeltaPx = 270f,
            minHeightPx = minH,
            maxHeightPx = maxH,
            keyboardHeightPx = 0f,
            stretchExtentPx = stretchExtent,
            dismissible = true,
            stretches = true,
        )
        assertEquals(1f, step.opacity, 1e-6f)
        assertEquals(minH + 90f, step.heightPx, 1e-4f)
        assertEquals(270f, step.consumedPx, 1e-4f)

        // Non-dismissible sheet stops at minH without reducing opacity and reports only consumed delta.
        val clamped = stepGlassSheetDrag(
            heightPx = minH + 40f,
            opacity = 1f,
            overshootPx = 0f,
            growDeltaPx = -100f,
            minHeightPx = minH,
            maxHeightPx = maxH,
            keyboardHeightPx = 0f,
            stretchExtentPx = stretchExtent,
            dismissible = false,
            stretches = false,
        )
        assertEquals(minH, clamped.heightPx, 1e-4f)
        assertEquals(1f, clamped.opacity, 1e-6f)
        assertEquals(-40f, clamped.consumedPx, 1e-4f)
    }
}
