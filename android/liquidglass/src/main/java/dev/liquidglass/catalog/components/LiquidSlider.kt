/*
 * Copyright 2025 Kyant
 * Modifications Copyright (c) 2026 LiquidGlassUI contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Modified from Kyant0/AndroidLiquidGlass (package renamed to
 * dev.liquidglass.* and adapted for LiquidGlassUI, 2026).
 */

package dev.liquidglass.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import dev.liquidglass.backdrop.Backdrop
import dev.liquidglass.backdrop.backdrops.layerBackdrop
import dev.liquidglass.backdrop.backdrops.rememberBackdrop
import dev.liquidglass.backdrop.backdrops.rememberCombinedBackdrop
import dev.liquidglass.backdrop.backdrops.rememberLayerBackdrop
import dev.liquidglass.catalog.utils.DampedDragAnimation
import dev.liquidglass.catalog.utils.inspectDragGestures
import dev.liquidglass.backdrop.drawBackdrop
import dev.liquidglass.backdrop.effects.blur
import dev.liquidglass.backdrop.effects.lens
import dev.liquidglass.backdrop.highlight.Highlight
import dev.liquidglass.backdrop.shadow.InnerShadow
import dev.liquidglass.backdrop.shadow.Shadow
import dev.liquidglass.backdrop.shadow.ShadowElement
import dev.liquidglass.backdrop.ShapeProvider
import com.kyant.shapes.Capsule
import kotlinx.coroutines.flow.collectLatest

/** Let a transparent pressed thumb reveal a completely filled track at maximum. */
val LocalSliderFillToEnd = staticCompositionLocalOf { false }

@Composable
fun LiquidSlider(
    value: () -> Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    visibilityThreshold: Float,
    backdrop: Backdrop,
    isLightTheme: Boolean,
    modifier: Modifier = Modifier,
    onValueChangeFinished: (() -> Unit)? = null,
    dragWholeTrack: Boolean = false
) {
    val accentColor = MaterialTheme.colors.primary
    val fillToEnd = LocalSliderFillToEnd.current
    val trackColor =
        if (isLightTheme) Color(0xFF787878).copy(0.2f)
        else Color(0xFF787880).copy(0.36f)

    val trackBackdrop = rememberLayerBackdrop()

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .then(if (dragWholeTrack) Modifier.height(44.dp) else Modifier),
        contentAlignment = Alignment.CenterStart
    ) {
        val trackWidth = constraints.maxWidth
        val thumbWidthPx = with(androidx.compose.ui.platform.LocalDensity.current) { 40.dp.toPx() }
        val travelPx = (trackWidth.toFloat() - thumbWidthPx).coerceAtLeast(1f)

        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        fun valueForPositionX(positionX: Float): Float {
            if (trackWidth <= 0) return value().coerceIn(valueRange)
            val fraction = ((positionX - thumbWidthPx / 2f) / travelPx).coerceIn(0f, 1f)
            val delta = (valueRange.endInclusive - valueRange.start) * fraction
            return (if (isLtr) valueRange.start + delta else valueRange.endInclusive - delta)
                .coerceIn(valueRange)
        }

        val animationScope = rememberCoroutineScope()
        val currentValue by rememberUpdatedState(value)
        val currentOnValueChange by rememberUpdatedState(onValueChange)
        val currentOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)
        var didDrag by remember { mutableStateOf(false) }
        val dampedDragAnimation = remember(animationScope) {
            DampedDragAnimation(
                animationScope = animationScope,
                initialValue = value(),
                valueRange = valueRange,
                visibilityThreshold = visibilityThreshold,
                initialScale = 1f,
                pressedScale = 1.5f,
                onDragStarted = {},
                onDragStopped = {
                    if (didDrag) {
                        currentOnValueChange(targetValue)
                        currentOnValueChangeFinished?.invoke()
                    }
                },
                onDrag = { _, dragAmount ->
                    if (!didDrag) {
                        didDrag = dragAmount.x != 0f
                    }
                    val delta = (valueRange.endInclusive - valueRange.start) * (dragAmount.x / travelPx)
                    currentOnValueChange(
                        if (isLtr) (targetValue + delta).coerceIn(valueRange)
                        else (targetValue - delta).coerceIn(valueRange)
                    )
                }
            )
        }
        LaunchedEffect(dampedDragAnimation) {
            snapshotFlow { currentValue() }
                .collectLatest { value ->
                    if (dampedDragAnimation.targetValue != value) {
                        dampedDragAnimation.updateValue(value)
                    }
                }
        }

        Box(Modifier.layerBackdrop(trackBackdrop)) {
            Box(
                Modifier
                    .clip(Capsule())
                    .background(trackColor)
                    .pointerInput(animationScope) {
                        detectTapGestures { position ->
                            val targetValue = valueForPositionX(position.x)
                            dampedDragAnimation.animateToValue(targetValue)
                            currentOnValueChange(targetValue)
                            currentOnValueChangeFinished?.invoke()
                        }
                    }
                    .height(6f.dp)
                    .fillMaxWidth()
            )

            Box(
                Modifier
                    .clip(Capsule())
                    .background(accentColor)
                    .height(6f.dp)
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        val width = sliderActiveTrackWidth(
                            trackWidth = constraints.maxWidth.toFloat(),
                            thumbWidth = thumbWidthPx,
                            progress = dampedDragAnimation.progress,
                            fillToEnd = fillToEnd,
                        ).fastRoundToInt()
                        layout(width, placeable.height) {
                            placeable.place(0, 0)
                        }
                    }
            )
        }

        Box(
            Modifier
                .graphicsLayer {
                    translationX = sliderThumbTranslation(
                        trackWidth.toFloat(), size.width, dampedDragAnimation.progress, isLtr
                    )
                }
                .then(dampedDragAnimation.modifier)
                .then(ShadowElement(remember { ShapeProvider { Capsule() } }) {
                    sliderAmbientShadow(dampedDragAnimation.pressProgress)
                })
                .drawBackdrop(
                    backdrop = rememberCombinedBackdrop(
                        backdrop,
                        rememberBackdrop(trackBackdrop) { drawBackdrop ->
                            val progress = dampedDragAnimation.pressProgress
                            val scaleX = lerp(2f / 3f, 1f, progress)
                            val scaleY = lerp(0f, 1f, progress)
                            scale(scaleX, scaleY) {
                                drawBackdrop()
                            }
                        }
                    ),
                    shape = { Capsule() },
                    effects = {
                        val progress = dampedDragAnimation.pressProgress
                        blur(8f.dp.toPx() * (1f - progress))
                        lens(
                            10f.dp.toPx() * progress,
                            14f.dp.toPx() * progress,
                            chromaticAberration = true
                        )
                    },
                    highlight = {
                        val progress = dampedDragAnimation.pressProgress
                        Highlight.Ambient.copy(
                            width = Highlight.Ambient.width / 1.5f,
                            blurRadius = Highlight.Ambient.blurRadius / 1.5f,
                            alpha = progress
                        )
                    },
                    shadow = {
                        sliderContactShadow(dampedDragAnimation.pressProgress)
                    },
                    innerShadow = {
                        val progress = dampedDragAnimation.pressProgress
                        InnerShadow(
                            radius = 4f.dp * progress,
                            alpha = progress
                        )
                    },
                    layerBlock = {
                        scaleX = dampedDragAnimation.scaleX
                        scaleY = dampedDragAnimation.scaleY
                        val velocity = dampedDragAnimation.velocity / 10f
                        scaleX /= 1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                        scaleY *= 1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                    },
                    onDrawSurface = {
                        val progress = dampedDragAnimation.pressProgress
                        drawRect(Color.White.copy(alpha = 1f - progress))
                    }
                )
                .size(40f.dp, 24f.dp)
        )

        if (dragWholeTrack) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .pointerInput(trackWidth, valueRange, isLtr) {
                        inspectDragGestures(
                            onDragStart = { down ->
                                didDrag = false
                                dampedDragAnimation.press()
                                val targetValue = valueForPositionX(down.position.x)
                                dampedDragAnimation.updateValue(targetValue)
                                currentOnValueChange(targetValue)
                            },
                            onDragEnd = {
                                currentOnValueChangeFinished?.invoke()
                                dampedDragAnimation.release()
                            },
                            onDragCancel = {
                                currentOnValueChangeFinished?.invoke()
                                dampedDragAnimation.release()
                            }
                        ) { change, _ ->
                            didDrag = true
                            change.consume()
                            val targetValue = valueForPositionX(change.position.x)
                            dampedDragAnimation.updateValue(targetValue)
                            currentOnValueChange(targetValue)
                        }
                    }
            )
        }
    }
}

// Local Figma node 1:38: two visible 12% black shadows (13/6 and 4/0.5).
// The original pressed shadow is restored at progress=1; optical effects are unchanged.
internal fun sliderThumbTranslation(trackWidth: Float, thumbWidth: Float, progress: Float, isLtr: Boolean): Float {
    val travel = (trackWidth - thumbWidth).coerceAtLeast(0f)
    val offset = travel * progress.coerceIn(0f, 1f)
    // Box is aligned to Start, so RTL translates left from its right-aligned origin.
    return if (isLtr) offset else -offset
}

internal fun sliderActiveTrackWidth(trackWidth: Float, thumbWidth: Float, progress: Float, fillToEnd: Boolean = false): Float {
    val p = progress.coerceIn(0f, 1f)
    if (trackWidth <= 0f || p <= 0f) return 0f
    val clampedThumb = thumbWidth.coerceIn(0f, trackWidth)
    val travel = (trackWidth - clampedThumb).coerceAtLeast(0f)
    // Mirror the start ramp in the last 5% when the host wants a full end cap.
    // The thumb always keeps its own travel and pointer mapping.
    val centerOffset = (clampedThumb * 0.5f) * (p / 0.05f).coerceIn(0f, 1f)
    val endOffset = if (fillToEnd) (clampedThumb * 0.5f) * ((p - 0.95f) / 0.05f).coerceIn(0f, 1f) else 0f
    return (travel * p + centerOffset + endOffset).coerceIn(0f, trackWidth)
}

internal fun sliderAmbientShadow(pressProgress: Float): Shadow = Shadow(
    radius = 13.dp,
    offset = DpOffset(0.dp, 6.dp),
    color = Color.Black.copy(alpha = 0.12f),
    alpha = 1f - pressProgress.coerceIn(0f, 1f),
)

internal fun sliderContactShadow(pressProgress: Float): Shadow {
    val progress = pressProgress.coerceIn(0f, 1f)
    return Shadow(
        radius = 4.dp,
        offset = DpOffset(0.dp, lerp(0.5f, 4f / 6f, progress).dp),
        color = Color.Black.copy(alpha = lerp(0.12f, 0.05f, progress)),
    )
}
