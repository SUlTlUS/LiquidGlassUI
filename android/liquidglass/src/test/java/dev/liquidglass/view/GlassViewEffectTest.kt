package dev.liquidglass.view

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassViewEffectTest {
    @Test
    fun capsuleDefaultCornerRadiusUsesHalfMinDimension() {
        val radii = GlassViewEffect.resolveCornerRadiiPx(240f, 80f, 2f, -1f)
        assertArrayEquals(floatArrayOf(40f, 40f, 40f, 40f), radii, 0.001f)
    }

    @Test
    fun explicitCornerRadiusClampsToHalfMinDimension() {
        val radii = GlassViewEffect.resolveCornerRadiiPx(100f, 60f, 2f, 40f)
        assertArrayEquals(floatArrayOf(30f, 30f, 30f, 30f), radii, 0.001f)
    }

    @Test
    fun perCornerExplicitRadiiAreClampedIndividually() {
        val radii = GlassViewEffect.resolveCornerRadiiPx(
            widthPx = 100f,
            heightPx = 60f,
            density = 2f,
            cornerRadiusDp = 12f,
            explicitRadiiPx = floatArrayOf(-5f, 10f, 25f, 50f),
        )
        assertArrayEquals(floatArrayOf(0f, 10f, 25f, 30f), radii, 0.001f)
    }

    @Test
    fun identityColorParametersSkipColorMatrixAllocation() {
        assertNull(GlassViewEffect.buildColorMatrixValues(1f, 1f))
    }

    @Test
    fun presetsProduceValidPositiveOpticalParameters() {
        for (style in listOf(
            GlassViewStyle.ios26(false),
            GlassViewStyle.ios26(true),
            GlassViewStyle.ios27(false),
            GlassViewStyle.ios27(true),
        )) {
            assertTrue(style.blurRadiusDp > 0f)
            assertTrue(style.refractionHeightDp > 0f)
            assertTrue(style.refractionAmountDp > 0f)
            assertTrue(style.saturation >= 1f)
            assertEquals(-1f, style.cornerRadiusDp, 0f)
        }
    }
}
