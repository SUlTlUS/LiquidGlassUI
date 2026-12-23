package dev.liquidglass.catalog.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiquidSliderPositionTest {
    @Test fun fullTrackOptInCoversThePressedThumbAtMaximumWithoutMovingIt() {
        fun fill(p: Float) = sliderActiveTrackWidth(782f, 140f, p, fillToEnd = true)
        assertEquals(0f, fill(0f), 0f)
        assertEquals(391f, fill(0.5f), 0f)
        assertEquals(679.9f, fill(0.95f), 0.001f)
        assertEquals(782f, fill(1f), 0f)
        assertEquals(782f, fill(1.1f), 0f)
        assertEquals(712f, sliderActiveTrackWidth(782f, 140f, 1f), 0f)
        assertEquals(642f, sliderThumbTranslation(782f, 140f, 1f, true), 0f)
        for (step in 1..1000) {
            val p = step / 1000f
            assertTrue(fill(p) >= fill((step - 1) / 1000f))
            assertEquals(782f, fill(p) + fill(1f - p), 0.001f)
        }
    }

    @Test fun endpointsAlignWithTrack() {
        assertEquals(0f, sliderThumbTranslation(300f, 40f, 0f, true), 0f)
        assertEquals(260f, sliderThumbTranslation(300f, 40f, 1f, true), 0f)
        assertEquals(130f, sliderThumbTranslation(300f, 40f, 0.5f, true), 0f)
    }

    @Test fun rtlMirrorsFromStartEdge() {
        assertEquals(0f, sliderThumbTranslation(300f, 40f, 0f, false), 0f)
        assertEquals(-260f, sliderThumbTranslation(300f, 40f, 1f, false), 0f)
        assertEquals(-130f, sliderThumbTranslation(300f, 40f, 0.5f, false), 0f)
    }

    @Test fun springOvershootAndResizingStayInsideTrack() {
        for (width in listOf(40f, 120f, 300f, 800f)) {
            for (progress in listOf(-0.2f, 0f, 0.1f, 0.5f, 0.9f, 1f, 1.2f)) {
                val x = sliderThumbTranslation(width, 40f, progress, true)
                assertTrue(x >= 0f && x + 40f <= width)
            }
        }
        assertEquals(0f, sliderThumbTranslation(0f, 40f, 0.5f, true), 0f)
    }

    @Test fun thumbAndActiveTrackStayCoupledNearEndpoints() {
        // Thumb must move immediately off both endpoints without dead zones.
        assertEquals(13f, sliderThumbTranslation(300f, 40f, 0.05f, true), 0.001f)
        assertEquals(247f, sliderThumbTranslation(300f, 40f, 0.95f, true), 0.001f)

        // Active track starts at 0, tracks exact thumb center from 0.05..1.0, and never pokes past the right end.
        assertEquals(0f, sliderActiveTrackWidth(300f, 40f, 0f), 0.001f)
        assertEquals(33f, sliderActiveTrackWidth(300f, 40f, 0.05f), 0.001f)
        assertEquals(150f, sliderActiveTrackWidth(300f, 40f, 0.5f), 0.001f)
        assertEquals(267f, sliderActiveTrackWidth(300f, 40f, 0.95f), 0.001f)
        assertEquals(280f, sliderActiveTrackWidth(300f, 40f, 1f), 0.001f)
    }
}
