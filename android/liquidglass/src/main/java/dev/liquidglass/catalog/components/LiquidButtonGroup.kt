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

import androidx.annotation.DrawableRes
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Capsule
import dev.liquidglass.backdrop.Backdrop
import dev.liquidglass.backdrop.drawBackdrop
import dev.liquidglass.backdrop.effects.blur
import dev.liquidglass.backdrop.effects.colorControls
import dev.liquidglass.backdrop.effects.lens
import dev.liquidglass.backdrop.effects.vibrancy
import dev.liquidglass.catalog.utils.AdaptiveLuminanceGlassState
import dev.liquidglass.catalog.utils.InteractiveHighlight

@Composable
fun LiquidButtonGroup(
    buttonCount: Int,
    onButtonClick: (index: Int) -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    isInteractive: Boolean = true,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = Color.Unspecified,
    luminanceState: AdaptiveLuminanceGlassState? = null,
    style: LiquidButtonStyle = LiquidButtonStyle.Default,
    buttonHeight: Dp = style.height,
    buttonWidth: Dp = buttonHeight,
    contentPadding: PaddingValues = PaddingValues(horizontal = style.horizontalPadding),
    buttonSpacing: Dp = 0.dp,
    enabled: (index: Int) -> Boolean = { true },
    @DrawableRes iconRes: (index: Int) -> Int? = { null },
    iconContentDescription: (index: Int) -> String? = { null },
    iconSize: (index: Int) -> Dp = { 20.dp },
    iconTint: (index: Int) -> Color = { Color.Unspecified },
    iconOffsetX: (index: Int) -> Dp = { 0.dp },
    iconOffsetY: (index: Int) -> Dp = { 0.dp },
    content: (@Composable RowScope.(index: Int) -> Unit)? = null
) {
    if (buttonCount <= 0) return

    val safeButtonCount = buttonCount
    val groupWidth = buttonWidth * safeButtonCount.toFloat() +
        buttonSpacing * (safeButtonCount - 1).coerceAtLeast(0).toFloat()
    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(animationScope) {
        InteractiveHighlight(animationScope = animationScope)
    }

    Row(
        modifier
            .width(groupWidth)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { Capsule() },
                effects = {
                    luminanceState?.let { state ->
                        colorControls(
                            brightness = state.brightness,
                            contrast = state.contrast,
                            saturation = state.saturation
                        )
                    } ?: vibrancy()
                    blur(style.blurRadius.toPx())
                    lens(style.lensRadiusX.toPx(), style.lensRadiusY.toPx())
                },
                layerBlock = if (isInteractive) {
                    {
                        applyDefaultButtonTransform(interactiveHighlight, style)
                    }
                } else null,
                onDrawSurface = {
                    if (tint.isSpecified) {
                        drawRect(tint, blendMode = BlendMode.Hue)
                        drawRect(tint.copy(alpha = 0.75f))
                    }
                    if (surfaceColor.isSpecified) drawRect(surfaceColor)
                }
            )
            .then(
                if (isInteractive) {
                    Modifier.then(interactiveHighlight.modifier).then(interactiveHighlight.gestureModifier)
                } else Modifier
            )
            .height(buttonHeight),
        horizontalArrangement = Arrangement.spacedBy(buttonSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(safeButtonCount) { index ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        enabled = enabled(index),
                        interactionSource = null,
                        indication = if (isInteractive) null else LocalIndication.current,
                        role = Role.Button,
                        onClick = { onButtonClick(index) }
                    )
                    .padding(contentPadding),
                horizontalArrangement = Arrangement.spacedBy(style.contentSpacing, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val itemIconRes = iconRes(index)
                when {
                    content != null -> content.invoke(this, index)
                    itemIconRes != null -> Icon(
                        painter = painterResource(id = itemIconRes),
                        contentDescription = iconContentDescription(index),
                        modifier = Modifier
                            .size(iconSize(index))
                            .offset(x = iconOffsetX(index), y = iconOffsetY(index)),
                        tint = iconTint(index)
                    )
                }
            }
        }
    }
}
