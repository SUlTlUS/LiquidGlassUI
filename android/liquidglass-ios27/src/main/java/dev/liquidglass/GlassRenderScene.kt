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

import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.liquidglass.backdrop.backdrops.layerBackdrop
import dev.liquidglass.backdrop.backdrops.rememberLayerBackdrop

/** Records only [background] into a sibling Sketch LayerBackdrop for glass overlays in [content]. */
@RequiresApi(33)
@Composable
internal fun RenderGlassScene(
    modifier: Modifier = Modifier,
    background: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val sketchBackdrop = rememberLayerBackdrop()
    val sketchMaterials = remember { SketchMaterialCache() }
    Box(modifier) {
        Box(
            Modifier.fillMaxSize().layerBackdrop(sketchBackdrop),
            content = background,
        )
        CompositionLocalProvider(
            LocalSketchGlassBackdrop provides sketchBackdrop,
            LocalSketchMaterialCache provides sketchMaterials,
        ) {
            content()
        }
    }
}
