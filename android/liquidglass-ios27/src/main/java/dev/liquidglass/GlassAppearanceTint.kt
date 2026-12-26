/*
 * Copyright (C) 2024-2026 chen08209 and FlClash contributors
 * Copyright (C) 2026 LiquidGlassUI contributors
 *
 * Adapted and modified from FlClash (commit 7fd417fb9a9a277c6a9339a8ac87f907df7c25f7), 2026.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * See LICENSE in the module root for full license text.
 */

package dev.liquidglass

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.liquidglass.catalog.components.LiquidButtonStyle
import kotlin.math.abs
import kotlin.math.roundToInt

/** Color response only. Lens geometry and blur are evaluated independently. */
data class GlassTintTierProfile(
    val veilR: Float,
    val veilG: Float,
    val veilB: Float,
    val veilAlpha: Float,
    val saturationScale: Float,
    val blackVeilAlpha: Float? = null,
) {
    /**
     * Matches the shader's broad backdrop response. A dark glyph on paper retains
     * the paper's veil instead of triggering the black-field response.
     */
    fun alphaForBackdrop(luma: Float): Float {
        val black = blackVeilAlpha ?: return veilAlpha
        val t = (luma / 0.65f).coerceIn(0f, 1f)
        return black + (veilAlpha - black) * t * t * (3f - 2f * t)
    }
}

/** Shared detent, blur, and tint curves for the Liquid Glass appearance page. */
object LiquidGlassAppearance {
    const val LEFT_EDGE_DOT = 0.08f
    const val RIGHT_EDGE_DOT = 0.92f
    const val BASE_BLUR_SCALE = 0.20f
    const val DEFAULT_TINT_LEVEL = 0.5f

    /** During drag, magnetically snaps only around the center detent (0.5). */
    fun magneticDragTintLevel(value: Float, centerSnapRadius: Float = 0.035f): Float {
        val clamped = value.coerceIn(0f, 1f)
        return if (abs(clamped - 0.5f) <= centerSnapRadius) 0.5f else clamped
    }

    /**
     * On finger release, snaps to 0.0 or 1.0 past the left/right dots, snaps to 0.5
     * near the center dot, and keeps any other continuous value as-is.
     */
    fun releaseSnapTintLevel(value: Float, centerSnapRadius: Float = 0.035f): Float {
        val clamped = value.coerceIn(0f, 1f)
        return when {
            clamped <= LEFT_EDGE_DOT -> 0f
            clamped >= RIGHT_EDGE_DOT -> 1f
            abs(clamped - 0.5f) <= centerSnapRadius -> 0.5f
            else -> clamped
        }
    }

    /** Interpolates the iOS 27 blur multiplier from the tint slider position. */
    fun ios27BlurScale(level: Float): Float {
        val start = 0.70f
        val t = ((level - start) / (RIGHT_EDGE_DOT - start)).coerceIn(0f, 1f)
        return lerpFloat(BASE_BLUR_SCALE, 1f, t * t * (3f - 2f * t))
    }

    fun previewBlurDp(multiplier: Float): Float = when {
        multiplier <= 0.55f -> 1.5f * multiplier / 0.55f
        multiplier <= 1f -> lerpFloat(1.5f, 4.5f, (multiplier - 0.55f) / 0.45f)
        else -> lerpFloat(4.5f, 11f, (multiplier - 1f) / 0.75f)
    }

    fun ios27ButtonTintProfile(tintLevel: Float, dark: Boolean): GlassTintTierProfile {
        val t = tintLevel.coerceIn(0f, 1f)
        fun triLerp(v0: Float, vMid: Float, v1: Float): Float = if (t <= 0.5f) {
            lerpFloat(v0, vMid, t * 2f)
        } else {
            lerpFloat(vMid, v1, (t - 0.5f) * 2f)
        }
        val lightButton = !dark
        val veilAlpha = when {
            lightButton -> triLerp(0.36f, 0.84f, 0.90f)
            dark -> triLerp(0.10f, 0.28f, 0.56f)
            else -> triLerp(0.16f, 0.44f, 0.74f)
        }
        val veilLuma = when {
            dark -> triLerp(0.26f, 0.22f, 0.16f)
            lightButton -> (211f + 16f / veilAlpha).roundToInt().coerceAtMost(255) / 255f
            else -> triLerp(0.985f, 0.955f, 0.865f)
        }
        val veilB = if (lightButton) veilLuma else (veilLuma + if (dark) 0.015f else 0.004f).coerceIn(0f, 1f)
        return GlassTintTierProfile(
            veilR = veilLuma,
            veilG = veilLuma,
            veilB = veilB,
            veilAlpha = veilAlpha,
            saturationScale = triLerp(1.08f, 1.00f, 0.86f),
            blackVeilAlpha = if (lightButton) triLerp(94f, 122f, 164f) / (255f * veilLuma) else null,
        )
    }

    fun resolvePreviewSurfaceColor(
        standard: GlassStandard,
        tintLevel: Float,
        dark: Boolean,
        backdropLuma: Float = 1f,
        whiteVeil: Boolean = true,
    ): Color {
        if (!whiteVeil) return Color.Transparent
        return if (standard == GlassStandard.Ios27) {
            val tier = ios27ButtonTintProfile(tintLevel, dark)
            val alpha = tier.alphaForBackdrop(backdropLuma).coerceIn(0f, 0.95f)
            Color(tier.veilR, tier.veilG, tier.veilB, alpha)
        } else {
            val baseAlpha = if (dark) 0.14f else 0.22f
            val alpha = (baseAlpha * (2f * tintLevel.coerceIn(0f, 1f))).coerceIn(0f, 0.95f)
            if (dark) Color(0.24f, 0.26f, 0.30f, alpha) else Color(1f, 1f, 1f, alpha)
        }
    }

    fun resolveTabBarSurfaceColor(
        standard: GlassStandard,
        tintLevel: Float,
        dark: Boolean,
        whiteVeil: Boolean = true,
    ): Color {
        val surface = resolvePreviewSurfaceColor(standard, tintLevel, dark, whiteVeil = whiteVeil)
        if (standard != GlassStandard.Ios27 || !whiteVeil || dark) return surface
        // The preview's gray veil is calibrated for a beige card. Keep the light bar
        // neutral on the grouped page, while dark mode preserves the calibrated gray veil.
        return Color.White.copy(alpha = surface.alpha)
    }

    fun resolvePreviewButtonStyle(
        standard: GlassStandard,
        tintLevel: Float,
    ): LiquidButtonStyle = if (standard == GlassStandard.Ios27) {
        // LiquidGlass 3.0.0's fusion shader reads X as refraction and Y as bevel.
        LiquidButtonStyle.Default.copy(
            blurRadius = previewBlurDp(ios27BlurScale(tintLevel.coerceIn(0f, 1f))).dp,
            lensRadiusX = 19.2.dp,
            lensRadiusY = 12.dp,
        )
    } else {
        LiquidButtonStyle.Default.copy(
            blurRadius = previewBlurDp(1f).dp,
            lensRadiusX = (LiquidButtonStyle.Default.lensRadiusX.value * 1.6f).coerceIn(2f, 32f).dp,
            lensRadiusY = LiquidButtonStyle.Default.lensRadiusY,
        )
    }

    private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
        start + (stop - start) * fraction
}
