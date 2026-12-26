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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.liquidglass.backdrop.Backdrop
import dev.liquidglass.catalog.utils.AdaptiveLuminanceGlassState

/**
 * 天音液态玻璃按钮公开入口。
 *
 * Shared rendering backend for iOS 26 and iOS 27 buttons. Public cross-standard controls live in dev.liquidglass.
 */
@Composable
fun LiquidButton(
    onClick: () -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    isInteractive: Boolean = true,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = Color.Unspecified,
    luminanceState: AdaptiveLuminanceGlassState? = null,
    style: LiquidButtonStyle = LiquidButtonStyle.Default,
    buttonHeight: Dp = style.height,
    contentPadding: PaddingValues = PaddingValues(horizontal = style.horizontalPadding),
    @DrawableRes iconRes: Int? = null,
    iconContentDescription: String? = null,
    iconSize: Dp = 20.dp,
    iconTint: Color = Color.Unspecified,
    iconOffsetX: Dp = 0.dp,
    iconOffsetY: Dp = 0.dp,
    enabled: Boolean = true,
    showShadow: Boolean = true,
    tintedHighlight: Boolean = tint.isSpecified,
    content: (@Composable RowScope.() -> Unit)? = null
) {
    LiquidButtonCore(
        onClick = onClick,
        backdrop = backdrop,
        modifier = modifier,
        isInteractive = isInteractive,
        tint = tint,
        surfaceColor = surfaceColor,
        luminanceState = luminanceState,
        style = style,
        buttonHeight = buttonHeight,
        contentPadding = contentPadding,
        iconRes = iconRes,
        iconContentDescription = iconContentDescription,
        iconSize = iconSize,
        iconTint = iconTint,
        iconOffsetX = iconOffsetX,
        iconOffsetY = iconOffsetY,
        content = content,
        enabled = enabled,
        showShadow = showShadow,
        tintedHighlight = tintedHighlight,
    )
}
