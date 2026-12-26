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
import android.graphics.RectF
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.lladlam.melox.ui.TabBarFusionPill
import dev.liquidglass.backdrop.Backdrop
import dev.liquidglass.backdrop.drawBackdrop
import dev.liquidglass.backdrop.effects.blur
import dev.liquidglass.backdrop.effects.vibrancy
import dev.liquidglass.rendering.drawGlassHighlight
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min

/**
 * Converts a [TabBarFusionPill] into a [GlassPill] using the stretched rest
 * contour (`GlassStandard.Ios26`), matching the `graphicsLayer { scaleX; scaleY }`
 * transform applied to both the navigation capsule and search button.
 */
internal fun tabBarFusionPillToGlassPill(pill: TabBarFusionPill): GlassPill = GlassPill(
    centerX = pill.centerX,
    centerY = pill.centerY,
    halfWidth = pill.halfWidth,
    halfHeight = pill.halfHeight,
    buttonEffect = GlassStandard.Ios26,
    restHalfWidth = pill.restHalfWidth,
    restHalfHeight = pill.restHalfHeight,
)

/**
 * Orders the navigation capsule and search button left-to-right when they sit
 * on the same horizontal row with finite, positive dimensions. Works for both
 * LTR and RTL layouts.
 */
internal fun tabBarFusionOrderedPair(
    navPill: TabBarFusionPill,
    searchPill: TabBarFusionPill,
): Pair<GlassPill, GlassPill>? {
    if (!navPill.centerX.isFinite() || !navPill.centerY.isFinite() ||
        !navPill.halfWidth.isFinite() || !navPill.halfHeight.isFinite() ||
        !navPill.restHalfWidth.isFinite() || !navPill.restHalfHeight.isFinite() ||
        navPill.halfWidth <= 0.5f || navPill.halfHeight <= 0.5f ||
        navPill.restHalfWidth <= 0.5f || navPill.restHalfHeight <= 0.5f
    ) return null
    if (!searchPill.centerX.isFinite() || !searchPill.centerY.isFinite() ||
        !searchPill.halfWidth.isFinite() || !searchPill.halfHeight.isFinite() ||
        !searchPill.restHalfWidth.isFinite() || !searchPill.restHalfHeight.isFinite() ||
        searchPill.halfWidth <= 0.5f || searchPill.halfHeight <= 0.5f ||
        searchPill.restHalfWidth <= 0.5f || searchPill.restHalfHeight <= 0.5f
    ) return null
    if (abs(navPill.centerY - searchPill.centerY) >= min(navPill.halfHeight, searchPill.halfHeight)) {
        return null
    }
    val a = tabBarFusionPillToGlassPill(navPill)
    val b = tabBarFusionPillToGlassPill(searchPill)
    return if (a.centerX <= b.centerX) a to b else b to a
}

internal fun tabBarFusionCanConnect(
    left: GlassPill,
    right: GlassPill,
    blendDp: Float,
    density: Float,
): Boolean {
    if (!blendDp.isFinite() || !density.isFinite() || blendDp <= 0f || density <= 0f) return false
    val gapPx = (right.centerX - right.halfWidth) - (left.centerX + left.halfWidth)
    return gapPx < blendDp * density
}

internal class TabBarFusionConnection(
    val bounds: Rect,
    val outline: Path,
    val pills: List<GlassPill>,
)

internal fun tabBarFusionConnection(
    a: GlassPill,
    b: GlassPill,
    blendDp: Float,
    density: Float,
    cache: GooRowPathCache,
): TabBarFusionConnection? {
    if (!tabBarFusionCanConnect(a, b, blendDp, density)) return null
    val union = gooRowOutline(listOf(a, b), listOf(blendDp), density, cache)
    val bodies = Path().apply {
        addPath(cache.pill(0, a) { buttonPillOutline(a) })
        addPath(cache.pill(1, b) { buttonPillOutline(b) })
    }
    val neck = Path()
    val hasNeck = neck.op(union, bodies, Path.Op.DIFFERENCE) && !neck.isEmpty
    val area = RectF()
    if (hasNeck) {
        neck.computeBounds(area, true)
    } else {
        val rectA = RectF(
            a.centerX - a.halfWidth,
            a.centerY - a.halfHeight,
            a.centerX + a.halfWidth,
            a.centerY + a.halfHeight,
        )
        val rectB = RectF(
            b.centerX - b.halfWidth,
            b.centerY - b.halfHeight,
            b.centerX + b.halfWidth,
            b.centerY + b.halfHeight,
        )
        if (!area.setIntersect(rectA, rectB)) return null
    }
    if (area.width() < 0.1f || area.height() < 0.1f) return null
    // Include feathered attachment plus refraction lookups; no hard patch edge is painted.
    val pad = (32f + 8f) * density
    val left = floor(area.left - pad)
    val top = floor(area.top - pad)
    val bounds = Rect(left, top, ceil(area.right + pad), ceil(area.bottom + pad))
    if (bounds.width < 1f || bounds.height < 1f) return null
    val shiftA = a.copy(centerX = a.centerX - left, centerY = a.centerY - top)
    val shiftB = b.copy(centerX = b.centerX - left, centerY = b.centerY - top)
    union.offset(-left, -top)
    return TabBarFusionConnection(bounds, union, listOf(shiftA, shiftB))
}

/**
 * Renders the flowing liquid-glass fusion bridge between the navigation capsule
 * and the search button when they approach or overlap, matching Flutter's
 * `FloatingNavigationBar` goo fusion (`blend = 8 + 8 * max(navLift, searchLift)`).
 */
@RequiresApi(33)
@Composable
internal fun TabBarFusionNeckOverlay(
    backdrop: Backdrop,
    highlight27: Boolean,
    navPill: TabBarFusionPill,
    searchPill: TabBarFusionPill,
    blendDp: Float,
    surfaceColor: Color,
    blurDp: Dp,
    dark: Boolean,
    tone: Float,
) {
    val pair = tabBarFusionOrderedPair(navPill, searchPill) ?: return
    val density = LocalDensity.current.density
    val (leftPill, rightPill) = pair
    if (!tabBarFusionCanConnect(leftPill, rightPill, blendDp, density)) return

    val cache = remember { GooRowPathCache() }
    val connection = remember(leftPill, rightPill, blendDp, density) {
        tabBarFusionConnection(leftPill, rightPill, blendDp, density, cache)
    } ?: return

    val context = LocalContext.current
    val shader = remember(context) {
        context.assets.open("shaders/sketch_goo_lens.agsl").bufferedReader().use { it.readText() }
    }
    val feather = remember(context) {
        RuntimeShader(
            context.assets.open("shaders/ios26_fusion_feather.agsl").bufferedReader().use { it.readText() },
        )
    }
    val contour = remember(connection) { menuHighlightShape(connection.outline) }
    val pillStyle = remember(dark, tone) {
        val base = GlassStyle.interpolate(GlassStyle.pill(false), GlassStyle.pill(true), tone.coerceIn(0f, 1f))
        if (dark) base.copy(rimWidth = base.rimWidth * 0.7f) else base
    }
    val lighting = if (highlight27) {
        rememberFlClashControlHighlight(
            style = pillStyle,
            cornerDp = 0f,
            pills = connection.pills,
            blendsDp = listOf(blendDp),
            morph = null,
            outline = null,
            nativePath = connection.outline,
            glow = Offset.Unspecified,
            glowStrength = 0f,
        )
    } else {
        Modifier.drawGlassHighlight(shape = { contour })
    }
    val opticalShape = remember { SketchGlassShape(null, CornerSize(0f)) }

    Canvas(
        Modifier
            .layout { measurable, constraints ->
                val bounds = connection.bounds
                val child = measurable.measure(
                    Constraints.fixed(bounds.width.toInt().coerceAtLeast(1), bounds.height.toInt().coerceAtLeast(1)),
                )
                layout(constraints.maxWidth, constraints.maxHeight) {
                    child.place(bounds.left.toInt(), bounds.top.toInt())
                }
            }
            .drawWithCache {
                val outline = connection.outline.asComposePath()
                onDrawWithContent { clipPath(outline) { this@onDrawWithContent.drawContent() } }
            }
            .graphicsLayer {
                val a = connection.pills[0]
                val b = connection.pills[1]
                feather.setFloatUniform("uPillA", a.centerX, a.centerY, a.halfWidth, a.halfHeight)
                feather.setFloatUniform("uPillB", b.centerX, b.centerY, b.halfWidth, b.halfHeight)
                fun bindScale(name: String, pill: GlassPill) {
                    val stretched = usesStretchedButtonContour(pill.buttonEffect)
                    feather.setFloatUniform(
                        name,
                        if (stretched) pill.halfWidth / pill.restHalfWidth else 1f,
                        if (stretched) pill.halfHeight / pill.restHalfHeight else 1f,
                    )
                }
                bindScale("uScaleA", a)
                bindScale("uScaleB", b)
                feather.setFloatUniform("uBlend", blendDp * density)
                feather.setFloatUniform("uDensity", density)
                renderEffect = RenderEffect.createRuntimeShaderEffect(feather, "uContent").asComposeRenderEffect()
            }
            .then(lighting)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { opticalShape },
                effects = {
                    vibrancy()
                    blur(blurDp.toPx())
                    gooAwareSketchLens(
                        shaderText = shader,
                        morph = null,
                        outline = null,
                        pills = connection.pills,
                        blendsDp = listOf(blendDp),
                        densityPx = density,
                        cornerPower = 2f,
                        radiusPx = 0f,
                        refractionDp = 24f,
                        bevelDp = 24f,
                        dispersionDp = 0f,
                        endShade = 0f,
                    )
                },
                highlight = null,
                shadow = null,
                onDrawSurface = {
                    if (surfaceColor.isSpecified) drawRect(surfaceColor)
                },
            ),
    ) {}
}
