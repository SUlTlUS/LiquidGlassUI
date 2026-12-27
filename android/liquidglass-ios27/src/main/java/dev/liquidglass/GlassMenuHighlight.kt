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

import android.graphics.Path
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath

/** Menu lighting only; both variants share the same multilevel route and motion. */
enum class GlassMenuHighlight { Ios26, Ios27 }

internal val LocalGlassMenuHighlight = staticCompositionLocalOf { GlassMenuHighlight.Ios27 }

internal val LocalGlassMenuSurfaceTint = staticCompositionLocalOf { true }

data class GlassMenuOpticalParams(
    val blurScale: Float = 1f,
    val tintAlphaScale: Float = 1f,
    val refractionScale: Float = 1f,
    val bevelScale: Float = 1f,
    val blurRadiusPx: Float? = null,
    val tintLuma: Float? = null,
)

val LocalGlassMenuOpticalParams = staticCompositionLocalOf { GlassMenuOpticalParams() }

/** Scope menu surfaces separately from dialogs and sheets sharing the same renderer. */
@Composable
fun GlassMenuMaterialScope(
    standard: GlassStandard = currentGlassMaterial(),
    opticalParams: GlassMenuOpticalParams = GlassMenuOpticalParams(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalGlassMenuSurfaceTint provides (standard != GlassStandard.Ios26),
        LocalGlassMenuOpticalParams provides opticalParams,
        content = content,
    )
}

// A new immutable shape per contour invalidates the iOS 26 outline cache during Goo motion.
internal fun menuHighlightShape(path: Path): Shape {
    val outline = Outline.Generic(path.asComposePath())
    return object : Shape {
        override fun createOutline(
            size: androidx.compose.ui.geometry.Size,
            layoutDirection: androidx.compose.ui.unit.LayoutDirection,
            density: androidx.compose.ui.unit.Density,
        ): Outline = outline
    }
}
