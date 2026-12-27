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

import android.graphics.RenderEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.LayoutDirection
import dev.liquidglass.backdrop.BackdropEffectScope
import dev.liquidglass.backdrop.effects.blur
import dev.liquidglass.backdrop.effects.colorControls
import dev.liquidglass.backdrop.effects.lens
import dev.liquidglass.backdrop.effects.vibrancy

internal val LocalSketchMaterialCache = staticCompositionLocalOf<SketchMaterialCache?> { null }

/** Shared immutable filters; backdrop pixels still come from Sketch each draw. */
internal class SketchMaterialCache {
    private data class Key(
        val size: Size,
        val radius: Float,
        val density: Float,
        val fontScale: Float,
        val direction: LayoutDirection,
        val menu: Boolean,
        val optical: GlassMenuOpticalParams = GlassMenuOpticalParams(),
        val saturationOverride: Float?,
    )
    private data class Value(val effect: RenderEffect?, val padding: Float)
    private val filters = object : LinkedHashMap<Key, Value>(32, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Key, Value>?): Boolean = size > 32
    }

    fun apply(
        scope: BackdropEffectScope,
        menu: Boolean,
        radius: Float,
        optical: GlassMenuOpticalParams = GlassMenuOpticalParams(),
    ) = with(scope) {
        val key = Key(size, radius, density, fontScale, layoutDirection, menu, optical, saturationOverride)
        val cached = filters[key]
        if (cached != null) {
            renderEffect = cached.effect
            padding = cached.padding
        } else {
            val blurPx = optical.blurRadiusPx
                ?: (((if (menu) 12f else 2f) * optical.blurScale).coerceIn(0f, 36f) * density)
            if (blurPx > 0.05f) blur(blurPx)
            val lensH = ((if (menu) 24f else 12f) * optical.bevelScale).coerceIn(0f, 48f)
            val lensA = ((if (menu) 48f else 24f) * optical.refractionScale).coerceIn(0f, 80f)
            if (lensH > 0.5f && lensA > 0.05f) {
                lens(lensH * density, lensA * density)
            }
            if (menu) colorControls(saturation = 1.15f) else vibrancy()
            filters[key] = Value(renderEffect, padding)
        }
    }

    /** Goo cannot use the whole paint rectangle's Lens distance field.
     *  Use the same single Sketch blur/color stages with a geometry-aware
     *  lens; otherwise fused buttons only refract at the group's outer edge.
     *  Unlike the ordinary pane, geometry changes on every drag frame, so
     *  this RenderEffect must not be cached under size alone. */
    fun applyGoo(scope: BackdropEffectScope, shaderText: String,
        pills: List<GlassPill>, blendsDp: List<Float>) = with(scope) {
        blur(2f * density)
        gooAwareSketchLens(
            shaderText, null, null, pills, blendsDp, density,
            cornerPower = 2f, radiusPx = 0f,
            refractionDp = 12f, bevelDp = 24f,
            dispersionDp = 0f, endShade = 0f,
        )
        vibrancy()
    }
}
