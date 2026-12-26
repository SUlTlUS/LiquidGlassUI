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

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.semantics.*
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import dev.liquidglass.backdrop.Backdrop
import dev.liquidglass.backdrop.backdrops.rememberCanvasBackdrop
import dev.liquidglass.catalog.components.LiquidButton
import dev.liquidglass.catalog.components.LiquidButtonStyle
import dev.liquidglass.catalog.components.LiquidSlider
import dev.liquidglass.catalog.components.LiquidToggle
import dev.liquidglass.catalog.utils.AdaptiveLuminanceGlassState
import dev.liquidglass.GlassStandard

/** Shared source or an independent theme-colored fallback. Never captures a control's parent. */
@Composable
private fun resolveBackdrop(backdrop: Backdrop?): Backdrop {
    val background = LocalGlassBackgroundColor.current
    val fallback = rememberCanvasBackdrop { drawRect(background) }
    return backdrop ?: currentGlassBackdrop() ?: fallback
}

internal data class ResolvedGlassButtonParams(
    val tint: Color,
    val surfaceColor: Color,
    val showShadow: Boolean,
    val tintedHighlight: Boolean,
)

/** Both standards share LiquidButton's mechanism and interaction; only material parameters differ. */
internal fun resolveGlassButtonParams(
    material: GlassStandard,
    dark: Boolean,
    tint: Color,
    surfaceColor: Color,
): ResolvedGlassButtonParams {
    if (material == GlassStandard.Ios26) {
        return ResolvedGlassButtonParams(
            tint = tint,
            surfaceColor = surfaceColor,
            showShadow = true,
            tintedHighlight = tint.isSpecified,
        )
    }
    val style = (if (tint.isSpecified) GlassStyle.tinted(tint, dark) else GlassStyle.regular(dark))
        .let { if (surfaceColor.isSpecified) it.copy(tint = surfaceColor) else it }
    return ResolvedGlassButtonParams(
        tint = Color.Unspecified,
        surfaceColor = style.tint,
        showShadow = false,
        tintedHighlight = tint.isSpecified,
    )
}

/** A button following GlassTheme's standard. [animatePress] controls motion, [enabled] controls input. */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    backdrop: Backdrop? = currentGlassBackdrop(),
    modifier: Modifier = Modifier,
    animatePress: Boolean = true,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = Color.Unspecified,
    luminanceState: AdaptiveLuminanceGlassState? = null,
    style: LiquidButtonStyle = LiquidButtonStyle.Default,
    height: Dp = style.height,
    contentPadding: PaddingValues = PaddingValues(horizontal = style.horizontalPadding),
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val source = resolveBackdrop(backdrop)
    val params = resolveGlassButtonParams(currentGlassMaterial(), isGlassDarkTheme(), tint, surfaceColor)
    CompositionLocalProvider(LocalGlassButtonTinted provides params.tintedHighlight) {
        LiquidButton(
            onClick = onClick,
            backdrop = source,
            modifier = modifier,
            isInteractive = animatePress,
            tint = params.tint,
            surfaceColor = params.surfaceColor,
            luminanceState = luminanceState,
            style = style,
            buttonHeight = height,
            contentPadding = contentPadding,
            enabled = enabled,
            showShadow = params.showShadow,
            tintedHighlight = params.tintedHighlight,
            content = content,
        )
    }
}

/** Both standards share the same button fusion mechanism; only per-button material parameters vary. */
@Composable
fun GlassButtonGroup(modifier: Modifier = Modifier, backdrop: Backdrop? = currentGlassBackdrop(),
    content: @Composable BoxScope.() -> Unit) {
    val source = resolveBackdrop(backdrop)
    if (currentGlassBackdrop() === source) {
        Ios26FusionGroup(modifier, content)
    } else {
        GlassBackdropProvider(source) {
            Ios26FusionGroup(modifier, content)
        }
    }
}

/** Controlled switch; both standards intentionally use the same original switch implementation. */
@Composable
fun GlassSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier, backdrop: Backdrop? = currentGlassBackdrop(),
    darkTheme: Boolean = isGlassDarkTheme(),
    onDragStart: () -> Unit = {}, onDragEnd: () -> Unit = {}) {
    LiquidToggle(selected = { checked }, onSelect = onCheckedChange, backdrop = resolveBackdrop(backdrop),
        isLightTheme = !darkTheme, modifier = modifier.semantics(mergeDescendants = true) {
            role = Role.Switch
            toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            onClick { onCheckedChange(!checked); true }
        }, onDragStarted = onDragStart, onDragFinished = onDragEnd)
}

/** Controlled value; callers need not supply a value lambda or an animation convergence threshold. */
@Composable
fun GlassSlider(value: Float, onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier, valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    backdrop: Backdrop? = currentGlassBackdrop(), darkTheme: Boolean = isGlassDarkTheme(),
    dragAnywhere: Boolean = true, onValueChangeFinished: () -> Unit = {}) {
    LiquidSlider(value = { value }, onValueChange = onValueChange, valueRange = valueRange,
        visibilityThreshold = .001f, backdrop = resolveBackdrop(backdrop), isLightTheme = !darkTheme,
        modifier = modifier.semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(valueRange), valueRange)
            setProgress { target -> onValueChange(target.coerceIn(valueRange)); onValueChangeFinished(); true }
        }, dragWholeTrack = dragAnywhere, onValueChangeFinished = onValueChangeFinished)
}
