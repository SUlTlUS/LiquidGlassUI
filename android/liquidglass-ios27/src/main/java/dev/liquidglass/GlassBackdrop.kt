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

import android.content.Context
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.liquidglass.backdrop.Backdrop
import dev.liquidglass.backdrop.backdrops.LayerBackdrop
import dev.liquidglass.backdrop.backdrops.layerBackdrop
import dev.liquidglass.backdrop.backdrops.rememberLayerBackdrop

/** Safe to call at application startup on every supported Android version. */
fun prewarmGlass(context: Context) {
    GlassShaderPrograms.prepare(context.applicationContext)
}

// ── High-level entry points (recommended for regular Compose apps) ──────────

/** Standard entry: records [background] as an independent sibling layer for glass controls in [content]. */
@RequiresApi(33)
@Composable
fun GlassScene(
    modifier: Modifier = Modifier,
    background: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    RenderGlassScene(modifier = modifier, background = background, content = content)
}

/**
 * Opaque backdrop handle for high-level Compose callers that need to separate the recorded
 * background layer from glass controls without importing `dev.liquidglass.backdrop.*`.
 */
@Stable
class GlassBackdropState internal constructor(
    internal val backdrop: LayerBackdrop,
)

/** Create and remember an opaque [GlassBackdropState] for [glassBackdropSource] + [GlassBackdropScope]. */
@RequiresApi(33)
@Composable
fun rememberGlassBackdropState(): GlassBackdropState {
    val layerBackdrop = rememberLayerBackdrop()
    return remember(layerBackdrop) { GlassBackdropState(layerBackdrop) }
}

/** Record this composable's content as the background source for [state]. Never apply to a parent of glass controls. */
fun Modifier.glassBackdropSource(state: GlassBackdropState): Modifier =
    layerBackdrop(state.backdrop)

/** Provide [state] to all glass controls inside [content]. */
@RequiresApi(33)
@Composable
fun GlassBackdropScope(
    state: GlassBackdropState,
    content: @Composable () -> Unit,
) {
    GlassBackdropProvider(backdrop = state.backdrop, content = content)
}

// ── Low-level entry points (for system-app hooks & custom Backdrop bridges) ─

/** Independent source inherited by host controls, including a popup's content backdrop. */
@Composable
fun currentGlassBackdrop(): Backdrop? = LocalSketchGlassBackdrop.current

/**
 * Connect an existing independent Sketch [Backdrop] (e.g. from a system-app hook, custom
 * [LayerBackdrop], or [TransformAwareBackdrop]) to glass controls.
 * The supplied backdrop MUST exclude this scope's controls and overlays.
 * Anchored popup hosts must span the root window used by positionInRoot().
 */
@RequiresApi(33)
@Composable
fun GlassBackdropProvider(backdrop: Backdrop, content: @Composable () -> Unit) {
    val materials = remember { SketchMaterialCache() }
    CompositionLocalProvider(
        LocalSketchGlassBackdrop provides backdrop,
        LocalSketchMaterialCache provides materials,
        content = content,
    )
}
