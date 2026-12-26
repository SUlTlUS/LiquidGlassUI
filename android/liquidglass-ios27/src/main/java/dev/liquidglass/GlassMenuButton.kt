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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import dev.liquidglass.catalog.components.LiquidButtonStyle

/**
 * Ready-to-use high-level menu button that manages its own popup anchor, open state,
 * and morphing glass menu overlay without wiring [GlassPopupAnchor] / [GlassMorphMenu] manually.
 */
@RequiresApi(33)
@Composable
fun GlassMenuButton(
    actions: List<GlassMenuAction>,
    modifier: Modifier = Modifier,
    placement: GlassMenuPlacement = GlassMenuPlacement.OverAnchorEnd,
    maxVisibleItems: Int? = null,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = Color.Unspecified,
    style: LiquidButtonStyle = LiquidButtonStyle.Default,
    height: Dp = style.height,
    contentPadding: PaddingValues = PaddingValues(horizontal = style.horizontalPadding),
    enabled: Boolean = true,
    dark: Boolean = isGlassDarkTheme(),
    content: @Composable RowScope.() -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val anchor = rememberGlassPopupAnchor()
    GlassButton(
        onClick = { expanded = true },
        modifier = modifier.glassPopupAnchor(anchor),
        tint = tint,
        surfaceColor = surfaceColor,
        style = style,
        height = height,
        contentPadding = contentPadding,
        enabled = enabled,
        content = content,
    )
    GlassMorphMenu(
        expanded = expanded,
        anchor = anchor.bounds,
        actions = actions,
        dark = dark,
        onDismiss = { expanded = false },
        placement = placement,
        maxVisibleItems = maxVisibleItems,
    )
}
