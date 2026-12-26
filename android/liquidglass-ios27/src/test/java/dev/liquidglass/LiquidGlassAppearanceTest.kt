package dev.liquidglass

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiquidGlassAppearanceTest {
    @Test
    fun magneticDragSnapsOnlyNearCenterAndClamps() {
        assertEquals(0f, LiquidGlassAppearance.magneticDragTintLevel(-0.2f), 1e-5f)
        assertEquals(1f, LiquidGlassAppearance.magneticDragTintLevel(1.4f), 1e-5f)
        assertEquals(0.5f, LiquidGlassAppearance.magneticDragTintLevel(0.48f), 1e-5f)
        assertEquals(0.5f, LiquidGlassAppearance.magneticDragTintLevel(0.52f), 1e-5f)
        assertEquals(0.2f, LiquidGlassAppearance.magneticDragTintLevel(0.2f), 1e-5f)
        assertEquals(0.95f, LiquidGlassAppearance.magneticDragTintLevel(0.95f), 1e-5f)
    }

    @Test
    fun releaseSnapSnapsEdgesAndCenter() {
        assertEquals(0f, LiquidGlassAppearance.releaseSnapTintLevel(0.05f), 1e-5f)
        assertEquals(0f, LiquidGlassAppearance.releaseSnapTintLevel(LiquidGlassAppearance.LEFT_EDGE_DOT), 1e-5f)
        assertEquals(1f, LiquidGlassAppearance.releaseSnapTintLevel(0.95f), 1e-5f)
        assertEquals(1f, LiquidGlassAppearance.releaseSnapTintLevel(LiquidGlassAppearance.RIGHT_EDGE_DOT), 1e-5f)
        assertEquals(0.5f, LiquidGlassAppearance.releaseSnapTintLevel(0.53f), 1e-5f)
        assertEquals(0.25f, LiquidGlassAppearance.releaseSnapTintLevel(0.25f), 1e-5f)
    }

    @Test
    fun blurScaleAndPreviewBlurDpAreMonotonic() {
        assertEquals(LiquidGlassAppearance.BASE_BLUR_SCALE, LiquidGlassAppearance.ios27BlurScale(0f), 1e-5f)
        assertEquals(LiquidGlassAppearance.BASE_BLUR_SCALE, LiquidGlassAppearance.ios27BlurScale(0.7f), 1e-5f)
        assertEquals(1f, LiquidGlassAppearance.ios27BlurScale(LiquidGlassAppearance.RIGHT_EDGE_DOT), 1e-5f)
        assertEquals(1f, LiquidGlassAppearance.ios27BlurScale(1f), 1e-5f)

        val clearBlur = LiquidGlassAppearance.previewBlurDp(LiquidGlassAppearance.BASE_BLUR_SCALE)
        val tintedBlur = LiquidGlassAppearance.previewBlurDp(1f)
        val maxBlur = LiquidGlassAppearance.previewBlurDp(1.75f)
        assertTrue(clearBlur < tintedBlur)
        assertTrue(tintedBlur < maxBlur)
        assertEquals(4.5f, tintedBlur, 1e-4f)
    }

    @Test
    fun buttonTintProfileProducesValidAlphaRange() {
        for (dark in listOf(false, true)) {
            for (level in listOf(0f, 0.5f, 1f)) {
                val profile = LiquidGlassAppearance.ios27ButtonTintProfile(level, dark)
                assertTrue(profile.veilAlpha in 0f..1f)
                assertTrue(profile.alphaForBackdrop(0f) in 0f..1f)
                assertTrue(profile.alphaForBackdrop(1f) in 0f..1f)
            }
        }
    }

    @Test
    fun moofPrefixAndParkStretchBehaveAsExpected() {
        assertEquals("", moofPrefix(0f))
        assertEquals("M", moofPrefix(0.2f))
        assertEquals("Moof!", moofPrefix(1f))
        assertEquals(0f, parkStretch(-100f, 0), 1e-5f)
        assertTrue(parkStretch(-100f, 400) < 0f)
        assertTrue(parkStretch(-100f, 400) > -100f)
    }

    @Test
    fun tabBarSurfaceColorPreservesDarkGrayVeilAndUsesNeutralWhiteInLightMode() {
        val darkPreview = LiquidGlassAppearance.resolvePreviewSurfaceColor(
            standard = GlassStandard.Ios27,
            tintLevel = LiquidGlassAppearance.DEFAULT_TINT_LEVEL,
            dark = true,
        )
        val darkTabBar = LiquidGlassAppearance.resolveTabBarSurfaceColor(
            standard = GlassStandard.Ios27,
            tintLevel = LiquidGlassAppearance.DEFAULT_TINT_LEVEL,
            dark = true,
        )
        assertEquals(darkPreview, darkTabBar)
        // Must stay brighter than #121212 (18/255 ≈ 0.0706f)
        assertTrue(darkTabBar.red > 0x12 / 255f)
        assertTrue(darkTabBar.green > 0x12 / 255f)
        assertTrue(darkTabBar.blue > 0x12 / 255f)

        val lightPreview = LiquidGlassAppearance.resolvePreviewSurfaceColor(
            standard = GlassStandard.Ios27,
            tintLevel = LiquidGlassAppearance.DEFAULT_TINT_LEVEL,
            dark = false,
        )
        val lightTabBar = LiquidGlassAppearance.resolveTabBarSurfaceColor(
            standard = GlassStandard.Ios27,
            tintLevel = LiquidGlassAppearance.DEFAULT_TINT_LEVEL,
            dark = false,
        )
        assertEquals(1f, lightTabBar.red, 1e-5f)
        assertEquals(1f, lightTabBar.green, 1e-5f)
        assertEquals(1f, lightTabBar.blue, 1e-5f)
        assertEquals(lightPreview.alpha, lightTabBar.alpha, 1e-5f)
    }
}
