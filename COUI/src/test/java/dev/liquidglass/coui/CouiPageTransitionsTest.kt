package dev.liquidglass.coui

import androidx.activity.BackEventCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CouiPageTransitionsTest {
    @Test
    fun resolveTransitionSpecProvidesDefaultsForAllStyles() {
        for (style in CouiPageTransitionStyle.entries) {
            val spec = CouiNativeTransitions.resolveTransitionSpec(session = null, style = style)
            assertEquals(style, spec.style)
            assertEquals(style.defaultEnterDurationMillis, spec.enterDurationMillis)
            assertEquals(style.defaultExitDurationMillis, spec.exitDurationMillis)
            assertTrue(spec.scrimMaxAlpha > 0f)
            if (style == CouiPageTransitionStyle.ModalPushUp) {
                assertEquals(0f, spec.backgroundParallaxFraction, 0.0001f)
            } else {
                assertTrue(spec.backgroundParallaxFraction > 0f)
            }
        }
    }

    @Test
    fun predictiveBackStateClampsProgressAndResetsCleanly() {
        val state = CouiPredictiveBackState()
        assertFalse(state.inProgress)
        assertEquals(0f, state.progress, 0.0001f)

        state.update(progress = 1.4f, swipeEdge = BackEventCompat.EDGE_RIGHT, touchY = 240f)
        assertTrue(state.inProgress)
        assertEquals(1f, state.progress, 0.0001f)
        assertEquals(BackEventCompat.EDGE_RIGHT, state.swipeEdge)
        assertEquals(240f, state.touchY, 0.0001f)

        state.update(progress = -0.3f, swipeEdge = BackEventCompat.EDGE_LEFT, touchY = 120f)
        assertEquals(0f, state.progress, 0.0001f)
        assertEquals(BackEventCompat.EDGE_LEFT, state.swipeEdge)

        state.reset()
        assertFalse(state.inProgress)
        assertEquals(0f, state.progress, 0.0001f)
    }
}
