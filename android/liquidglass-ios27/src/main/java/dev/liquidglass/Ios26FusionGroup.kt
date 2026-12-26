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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import dev.liquidglass.backdrop.drawBackdrop
import dev.liquidglass.backdrop.effects.*
import dev.liquidglass.backdrop.shadow.Shadow
import dev.liquidglass.rendering.*
import kotlin.math.*

private data class OriginalButtonTransform(
    val scaleX: Float = 1f, val scaleY: Float = 1f,
    val x: Float = 0f, val y: Float = 0f, val press: Float = 0f,
)

private class FusionButton(material: LiquidButtonFusionMaterial) {
    var material by mutableStateOf(material)
    var bounds by mutableStateOf(Rect.Zero)
    var transform by mutableStateOf(OriginalButtonTransform())
    var coordinates: LayoutCoordinates? = null
    fun painted(): Rect {
        val t = transform
        val center = bounds.center
        val w = bounds.width * t.scaleX / 2f
        val h = bounds.height * t.scaleY / 2f
        return Rect(center.x + t.x - w, center.y + t.y - h,
            center.x + t.x + w, center.y + t.y + h)
    }
    fun pill(): GlassPill {
        val rect = painted()
        return GlassPill(rect.center.x, rect.center.y, rect.width / 2f, rect.height / 2f,
            material.buttonEffect, bounds.width / 2f, bounds.height / 2f)
    }
}

private class FusionRegistry {
    val buttons = mutableStateListOf<FusionButton>()
    var coordinates: LayoutCoordinates? = null
    fun locate(button: FusionButton) {
        val parent = coordinates?.takeIf { it.isAttached } ?: return
        val child = button.coordinates?.takeIf { it.isAttached } ?: return
        button.bounds = parent.localBoundingBoxOf(child, clipBounds = false)
    }
}

internal fun fusionPaintBounds(viewport: IntSize, pills: List<GlassPill>, blendsDp: List<Float>, density: Float): IntRect {
    // Keep at least 24dp paint-only margin around live contours so unlimited drag,
    // outer shadows, and sketch_goo_lens halfMinor/bevel match the original 27 Goo layer
    // without adding any layout padding.
    val margin = max(24f, 2f + (blendsDp.maxOrNull() ?: 0f).coerceAtLeast(0f) * .25f) * density
    var left = 0f
    var top = 0f
    var right = viewport.width.toFloat()
    var bottom = viewport.height.toFloat()
    for (pill in pills) {
        left = minOf(left, pill.centerX - pill.halfWidth - margin)
        top = minOf(top, pill.centerY - pill.halfHeight - margin)
        right = maxOf(right, pill.centerX + pill.halfWidth + margin)
        bottom = maxOf(bottom, pill.centerY + pill.halfHeight + margin)
    }
    return IntRect(floor(left).toInt(), floor(top).toInt(), ceil(right).toInt(), ceil(bottom).toInt())
}

internal fun fusionColorRuns(colors: List<Pair<Color, Color>>): List<IntRange> {
    if (colors.isEmpty()) return emptyList()
    val runs = mutableListOf<IntRange>()
    var start = 0
    for (i in 1 until colors.size) {
        if (colors[i] != colors[i - 1]) {
            runs.add(start until i)
            start = i
        }
    }
    runs.add(start until colors.size)
    return runs
}

/**
 * Unified single-pass button fusion for both iOS 26 and iOS 27.
 * Buttons keep their own LiquidButtonCore layout, input, foreground and press glow;
 * the group draws one continuous SDF glass layer behind content so fusion refraction
 * matches original iOS 27 Goo with zero seam or bevel discontinuity.
 */
@RequiresApi(33)
@Composable
internal fun Ios26FusionGroup(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val registry = remember { FusionRegistry() }
    val density = LocalDensity.current.density
    Box(modifier.onGloballyPositioned {
        registry.coordinates = it
        registry.buttons.forEach(registry::locate)
    }) {
        val buttons = registry.buttons.filter { it.bounds.width > 0f && it.bounds.height > 0f }
        val pills = buttons.map { it.pill() }
        // Color does not divide geometry; optics and sampling boundaries still do.
        val rows = gooButtonBatches(pills, buttons.map {
            it.material.copy(
                tint = Color.Unspecified,
                surface = Color.Unspecified,
                buttonEffect = null,
                tintedHighlight = false,
            )
        })
        if (rows.isNotEmpty()) {
            BoxWithConstraints(Modifier.matchParentSize()) {
                val viewport = IntSize(constraints.maxWidth, constraints.maxHeight)
                for (row in rows) {
                    val group = row.map { buttons[it] }
                    val shapes = row.map { pills[it] }
                    val blends = (1 until group.size).map { i ->
                        val press = max(group[i - 1].transform.press, group[i].transform.press).coerceIn(0f, 1f)
                        8f + 8f * press
                    }
                    FusionBatchLayer(
                        viewport = viewport,
                        group = group,
                        pills = shapes,
                        blendsDp = blends,
                        density = density,
                    )
                }
            }
        }
        CompositionLocalProvider(LocalLiquidButtonFusion provides { material ->
            val button = remember(registry) { FusionButton(material) }
            SideEffect { button.material = material }
            DisposableEffect(registry, button) {
                registry.buttons.add(button)
                onDispose { registry.buttons.remove(button) }
            }
            val ownsSurface = button in registry.buttons && button.bounds.width > 0f && button.bounds.height > 0f
            remember(button, ownsSurface) {
                LiquidButtonFusionAttachment(
                    modifier = Modifier.onGloballyPositioned {
                        button.coordinates = it
                        registry.locate(button)
                    },
                    ownsGlassSurface = ownsSurface,
                ) { sx, sy, x, y, press ->
                    if (sx.isFinite() && sy.isFinite() && x.isFinite() && y.isFinite() &&
                        press.isFinite() && sx > 0f && sy > 0f) {
                        button.transform = OriginalButtonTransform(sx, sy, x, y, press)
                    }
                }
            }
        }) { content() }
    }
}

@RequiresApi(33)
@Composable
private fun FusionBatchLayer(
    viewport: IntSize,
    group: List<FusionButton>,
    pills: List<GlassPill>,
    blendsDp: List<Float>,
    density: Float,
) {
    val context = LocalContext.current
    val shader = remember(context) {
        context.assets.open("shaders/sketch_goo_lens.agsl").bufferedReader().use { it.readText() }
    }
    val bounds = fusionPaintBounds(viewport, pills, blendsDp, density)
    val origin = Offset(bounds.left.toFloat(), bounds.top.toFloat())
    val localPills = remember(pills, origin) {
        if (origin == Offset.Zero) pills else pills.map {
            it.copy(centerX = it.centerX - origin.x, centerY = it.centerY - origin.y)
        }
    }
    val rowCache = remember(density) { GooRowPathCache() }
    val unionPath = remember(localPills, blendsDp, density) {
        gooRowOutline(localPills, blendsDp, density, rowCache)
    }
    val primary = group.first().material
    val dark = isGlassDarkTheme()
    val highlight26 = currentGlassHighlight() == GlassMenuHighlight.Ios26
    val unionShape = remember(unionPath, highlight26, primary.showShadow) {
        if (highlight26 || primary.showShadow) menuHighlightShape(unionPath) else null
    }
    val batchHighlightStyle = remember(dark, group.map { it.material.tintedHighlight }) {
        if (group.all { it.material.tintedHighlight }) GlassStyle.tinted(Color.Transparent, dark)
        else GlassStyle.regular(dark)
    }
    val lighting = if (highlight26) {
        Modifier.drawGlassHighlight(shape = { unionShape!! })
    } else {
        rememberFlClashControlHighlight(
            style = batchHighlightStyle,
            cornerDp = 0f,
            pills = localPills,
            blendsDp = blendsDp,
            morph = null,
            outline = null,
            nativePath = unionPath,
            glow = Offset.Unspecified,
            glowStrength = 0f,
        )
    }
    val opticalShape = remember { SketchGlassShape(null, CornerSize(0f)) }
    val colorPairs = group.map { it.material.tint to it.material.surface }
    val colorRuns = remember(colorPairs) { fusionColorRuns(colorPairs) }
    val runCaches = remember(density) { List(6) { GooRowPathCache() } }
    val mixedRegions = remember(localPills, blendsDp, colorRuns, density) {
        if (colorRuns.size <= 1) emptyList() else colorRuns.map { run ->
            gooRowOutline(
                localPills.subList(run.first, run.last + 1),
                (run.first until run.last).map { blendsDp.getOrElse(it) { 0f } },
                density,
                runCaches[run.first],
            ).asComposePath() to colorPairs[run.first]
        }
    }
    val shadowModifier = if (primary.showShadow && unionShape != null) {
        Modifier.drawGlassShadow(shape = { unionShape }, shadow = { Shadow.Default })
    } else Modifier

    Canvas(
        Modifier
            .layout { measurable, constraints ->
                val child = measurable.measure(
                    Constraints.fixed(bounds.width.coerceAtLeast(1), bounds.height.coerceAtLeast(1)),
                )
                layout(constraints.maxWidth, constraints.maxHeight) {
                    child.place(bounds.left, bounds.top)
                }
            }
            .then(shadowModifier)
            .drawWithCache {
                val clip = unionPath.asComposePath()
                onDrawWithContent { clipPath(clip) { this@onDrawWithContent.drawContent() } }
            }
            .then(lighting)
            .drawBackdrop(
                backdrop = primary.backdrop,
                shape = { opticalShape },
                effects = {
                    // Match SketchMaterialCache.applyGoo stage order & optics for both 26 and 27:
                    // blur first keeps padding = 0 so sketch_goo_lens aligns with pill SDF coordinates.
                    blur(primary.style.blurRadius.toPx())
                    gooAwareSketchLens(
                        shaderText = shader,
                        morph = null,
                        outline = null,
                        pills = localPills,
                        blendsDp = blendsDp,
                        densityPx = density,
                        cornerPower = 2f,
                        radiusPx = 0f,
                        refractionDp = primary.style.lensRadiusX.value,
                        bevelDp = primary.style.lensRadiusY.value,
                        dispersionDp = 0f,
                        endShade = 0f,
                    )
                    if (!primary.style.preserveBackdropColors) {
                        primary.luminance?.let {
                            colorControls(brightness = it.brightness, contrast = it.contrast, saturation = it.saturation)
                        } ?: vibrancy()
                    }
                },
                highlight = null,
                shadow = null,
                onDrawSurface = {
                    fun paintColorPair(pair: Pair<Color, Color>) {
                        val (tint, surface) = pair
                        if (tint.isSpecified) {
                            drawRect(tint, blendMode = BlendMode.Hue)
                            drawRect(tint.copy(alpha = .75f))
                        }
                        if (surface.isSpecified) drawRect(surface)
                    }
                    if (mixedRegions.isEmpty()) {
                        paintColorPair(colorPairs.first())
                    } else {
                        mixedRegions.forEach { (body, pair) ->
                            if (pair.first.isSpecified || pair.second.isSpecified) {
                                clipPath(body) { paintColorPair(pair) }
                            }
                        }
                    }
                },
            ),
    ) {}
}
