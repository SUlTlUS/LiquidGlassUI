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

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.liquidglass.backdrop.backdrops.LayerBackdrop
import dev.liquidglass.backdrop.backdrops.layerBackdrop
import dev.liquidglass.backdrop.backdrops.rememberCanvasBackdrop
import dev.liquidglass.backdrop.backdrops.rememberLayerBackdrop
import dev.liquidglass.backdrop.drawPlainBackdrop
import dev.liquidglass.backdrop.effects.blur
import dev.liquidglass.backdrop.effects.runtimeShaderEffect
import dev.liquidglass.catalog.components.LiquidButtonStyle
import dev.liquidglass.catalog.components.LocalSliderFillToEnd
import dev.liquidglass.ios27.Ios27AndroidDesignBehavior
import dev.liquidglass.ios27.Ios27IndicatorGlyph
import dev.liquidglass.ios27.Ios27IndicatorVariant
import dev.liquidglass.ios27.Ios27PageContent
import dev.liquidglass.ios27.Ios27Tokens
import dev.liquidglass.ios27.LocalIos27PageColors
import dev.liquidglass.ios27.mechanisms.R
import kotlinx.coroutines.awaitCancellation

private const val TopProgressiveBlurMaskShader = """
uniform shader content;
uniform float2 size;
uniform float solidEnd;

half4 main(float2 coord) {
    float edge = clamp(coord.y / max(size.y, 1.0), 0.0, 1.0);
    float alpha = 1.0 - smoothstep(solidEnd, 1.0, edge);
    return content.eval(coord) * alpha;
}
"""

/**
 * 3-stop Clear / Balanced / Tinted pill slider card for controlling Liquid Glass appearance.
 */
@Composable
fun GlassTintSliderCard(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    onSelectStop: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    dark: Boolean = isGlassDarkTheme(),
    sliderContent: (@Composable BoxScope.(
        value: Float,
        enabled: Boolean,
        onValueChange: (Float) -> Unit,
        onValueChangeFinished: () -> Unit,
    ) -> Unit)? = null,
) {
    val colors = LocalIos27PageColors.current
    val sliderLabel = stringResource(R.string.lg_page_title)
    val iconColor = colors.secondaryLabel
    val tickColor = if (colors.label.red < 0.5f) Color(0xFF9E9EA3) else Color(0xFF636366)
    val disabledGrey = if (dark) Color(0xFF636366) else Color(0xFFA8A8AD)

    Box(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(colors.group),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .alpha(if (enabled) 1f else 0.45f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.lg_ic_clear),
                contentDescription = stringResource(R.string.lg_mode_clear),
                tint = iconColor,
                modifier = Modifier
                    .size(24.dp)
                    .clickable(
                        enabled = enabled,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelectStop(0f) },
                    ),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val dotY = size.height * 0.5f + 10.dp.toPx()
                    val dotRadius = 1.8.dp.toPx()
                    val xs = floatArrayOf(
                        size.width * LiquidGlassAppearance.LEFT_EDGE_DOT,
                        size.width * 0.5f,
                        size.width * LiquidGlassAppearance.RIGHT_EDGE_DOT,
                    )
                    for (x in xs) {
                        drawCircle(
                            color = tickColor,
                            radius = dotRadius,
                            center = Offset(x, dotY),
                        )
                    }
                }
                if (sliderContent != null) {
                    sliderContent(value, enabled, onValueChange, onValueChangeFinished)
                } else {
                    val backdrop = if (colors.group.alpha < 1f) null else rememberCanvasBackdrop {
                        drawRect(colors.group)
                    }
                    val sliderColors = if (enabled) MaterialTheme.colors else MaterialTheme.colors.copy(primary = disabledGrey)
                    val semantics = if (enabled) {
                        Modifier.semantics { contentDescription = sliderLabel }
                    } else {
                        Modifier.clearAndSetSemantics {
                            contentDescription = sliderLabel
                            progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f)
                            disabled()
                        }
                    }
                    MaterialTheme(colors = sliderColors) {
                        CompositionLocalProvider(LocalSliderFillToEnd provides true) {
                            GlassSlider(
                                value = value,
                                backdrop = backdrop,
                                darkTheme = dark,
                                modifier = Modifier.fillMaxWidth().height(44.dp).then(semantics),
                                onValueChange = { if (enabled) onValueChange(it) },
                                onValueChangeFinished = { if (enabled) onValueChangeFinished() },
                            )
                        }
                    }
                    if (!enabled) {
                        // GlassSlider has no enabled parameter; block touch without consuming scroll.
                        Box(Modifier.matchParentSize().pointerInput(Unit) { awaitCancellation() })
                    }
                }
            }
            Icon(
                painter = painterResource(R.drawable.lg_ic_tinted),
                contentDescription = stringResource(R.string.lg_mode_tinted),
                tint = iconColor,
                modifier = Modifier
                    .size(24.dp)
                    .clickable(
                        enabled = enabled,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelectStop(1f) },
                    ),
            )
        }
    }
}

/**
 * Full iOS 27 Liquid Glass appearance settings page with a scrollable editorial preview,
 * a 3-stop Clear / Balanced / Tinted slider with magnetic detents and haptics,
 * an AGSL progressive top blur, and an optional custom [topBar], [sliderContent], and [extraContent].
 */
@Composable
fun LiquidGlassAppearancePage(
    tintLevel: Float,
    onTintLevelChange: (Float) -> Unit,
    onTintLevelChangeFinished: (Float) -> Unit = onTintLevelChange,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    dark: Boolean = isGlassDarkTheme(),
    standard: GlassStandard = currentGlassMaterial(),
    title: String? = null,
    caption: String? = null,
    sliderEnabled: Boolean = true,
    whiteVeil: Boolean = true,
    buttonStyle: LiquidButtonStyle? = null,
    surfaceColorProvider: ((backdropLuma: Float) -> Color)? = null,
    sliderContent: (@Composable BoxScope.(
        value: Float,
        enabled: Boolean,
        onValueChange: (Float) -> Unit,
        onValueChangeFinished: () -> Unit,
    ) -> Unit)? = null,
    topBar: (@Composable BoxScope.(backdrop: LayerBackdrop?, topInset: Dp) -> Unit)? = null,
    extraContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = LocalIos27PageColors.current
    val systemDensity = LocalDensity.current
    val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
    val scrollState = rememberScrollState()
    val pageBackdrop = rememberLayerBackdrop {
        drawRect(colors.page)
        drawContent()
    }
    val view = LocalView.current
    var lastDetent by remember { mutableStateOf<Float?>(null) }

    fun handleDrag(raw: Float) {
        if (!sliderEnabled) return
        val next = LiquidGlassAppearance.magneticDragTintLevel(raw)
        val detent = when {
            next == 0.5f -> 0.5f
            next <= LiquidGlassAppearance.LEFT_EDGE_DOT -> 0f
            next >= LiquidGlassAppearance.RIGHT_EDGE_DOT -> 1f
            else -> null
        }
        if (detent != null && detent != lastDetent) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
        lastDetent = detent
        onTintLevelChange(next)
    }

    fun handleRelease(raw: Float) {
        if (!sliderEnabled) return
        val snapped = LiquidGlassAppearance.releaseSnapTintLevel(raw)
        onTintLevelChangeFinished(snapped)
    }

    val resolvedTitle = title ?: stringResource(R.string.lg_page_title)
    val resolvedCaption = caption ?: stringResource(R.string.lg_tint_caption)
    val backLabel = stringResource(R.string.lg_cd_back)

    Box(
        modifier
            .fillMaxSize()
            .background(colors.page)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)),
    ) {
        Ios27AndroidDesignBehavior(systemDensity) {
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(colors.page)
                        .layerBackdrop(pageBackdrop),
                ) {
                    Ios27PageContent(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(top = topInset + 64.dp, bottom = 32.dp),
                    ) {
                        Spacer(Modifier.height(14.dp))
                        GlassAppearancePreviewCard(
                            tintLevel = tintLevel,
                            dark = dark,
                            standard = standard,
                            whiteVeil = whiteVeil,
                            buttonStyle = buttonStyle,
                            surfaceColorProvider = surfaceColorProvider,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(24.dp))
                        GlassTintSliderCard(
                            value = tintLevel,
                            enabled = sliderEnabled,
                            dark = dark,
                            onValueChange = ::handleDrag,
                            onValueChangeFinished = { handleRelease(tintLevel) },
                            onSelectStop = { stop ->
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                lastDetent = stop
                                onTintLevelChangeFinished(stop)
                            },
                            sliderContent = sliderContent,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = resolvedCaption,
                            color = colors.secondaryLabel,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        if (extraContent != null) {
                            Spacer(Modifier.height(22.dp))
                            extraContent()
                        }
                    }
                }

                // Sibling overlay outside pageBackdrop to avoid recursive sampling.
                val fadeDistancePx = with(LocalDensity.current) { 30.dp.toPx() }
                val totalHeight = topInset + 64.dp
                val solidFraction = (topInset / totalHeight).coerceIn(0.25f, 0.55f) * 0.8f
                val topScrim = if (!dark) 0.55f else 0.45f
                val midScrim = if (!dark) 0.22f else 0.16f
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = (scrollState.value / fadeDistancePx).coerceIn(0f, 1f)
                        }
                        .drawPlainBackdrop(
                            backdrop = pageBackdrop,
                            shape = { RectangleShape },
                            effects = {
                                blur(20.dp.toPx())
                                runtimeShaderEffect(
                                    key = "AlphaMask",
                                    shaderString = TopProgressiveBlurMaskShader,
                                    uniformShaderName = "content",
                                ) {
                                    setFloatUniform("size", size.width, size.height)
                                    setFloatUniform("solidEnd", solidFraction)
                                }
                            },
                        )
                        .background(
                            Brush.verticalGradient(
                                0.0f to colors.page.copy(alpha = topScrim),
                                0.55f to colors.page.copy(alpha = midScrim),
                                1.0f to Color.Transparent,
                            ),
                        )
                        .height(totalHeight),
                )

                if (topBar != null) {
                    topBar(pageBackdrop, topInset)
                } else {
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(top = topInset + 6.dp, start = 16.dp, end = 16.dp)
                            .height(44.dp),
                    ) {
                        if (onBack != null) {
                            GlassButton(
                                onClick = onBack,
                                backdrop = pageBackdrop,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .size(44.dp)
                                    .semantics { contentDescription = backLabel },
                                height = 44.dp,
                                contentPadding = PaddingValues(0.dp),
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Ios27IndicatorGlyph(
                                        variant = Ios27IndicatorVariant.Back,
                                        color = colors.label,
                                    )
                                }
                            }
                        }
                        Text(
                            text = resolvedTitle,
                            color = colors.label,
                            style = Ios27Tokens.Type.Headline,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                }
            }
        }
    }
}
