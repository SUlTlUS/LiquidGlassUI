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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import com.lladlam.melox.ui.*
import dev.liquidglass.backdrop.Backdrop
import dev.liquidglass.backdrop.backdrops.LayerBackdrop
import dev.liquidglass.backdrop.backdrops.layerBackdrop
import dev.liquidglass.backdrop.backdrops.rememberLayerBackdrop
import dev.liquidglass.GlassStandard

val LocalGlassTabBarPreset = staticCompositionLocalOf { GlassTabBarPreset.MeloX }

/** Label and icon travel together, so changing item count cannot misalign parallel lists. */
data class GlassTab(val label: String,
    val icon: (@Composable (modifier: Modifier, color: Color, selected: Boolean) -> Unit)? = null)

/** One renderer. Theme supplies defaults; [layout] is the sole owner of geometry and visibility. */
@Composable
fun GlassTabBar(
    items: List<GlassTab>, selectedIndex: Int, onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier, backdrop: Backdrop? = currentGlassBackdrop(),
    darkTheme: Boolean = isGlassDarkTheme(), standard: GlassStandard = LocalGlassStandard.current,
    effects: GlassEffects = LocalGlassEffects.current,
    preset: GlassTabBarPreset = LocalGlassTabBarPreset.current,
    layout: GlassTabBarLayout = GlassTabBarDefaults.layout(preset),
    accentColor: Color = if (darkTheme) Color(0xFF0091FF) else Color(0xFF0088FF),
    collapsed: Boolean = false, frosted: Boolean = false, adaptToBackground: Boolean = false,
    searchSelected: Boolean = false, searchEnabled: Boolean = true, onSearchClick: () -> Unit = {},
    fontFamily: FontFamily = FontFamily.Default,
    itemContent: (@Composable (index: Int, color: Color, selected: Boolean) -> Unit)? = null,
    player: (@Composable (collapseProgress: Float) -> Unit)? = null,
    showLabels: Boolean = true,
    searchItem: GlassTab? = null,
    actionIndices: Set<Int> = emptySet(),
    panelDecoration: (androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit)? = null,
    animateSearchVisibility: Boolean = false,
    surfaceColor: Color = Color.Unspecified,
    blurRadius: Dp = Dp.Unspecified,
    lensHeight: Dp = Dp.Unspecified,
    lensAmount: Dp = Dp.Unspecified,
) {
    if (items.isEmpty()) return
    val tabs = remember(items.size) { List(items.size) { AppTab.custom(it.toString()) } }
    val labels = remember(tabs, items, searchItem) {
        tabs.zip(items.map { it.label }).toMap() +
            (searchItem?.let { mapOf(AppTab.Search to it.label) } ?: emptyMap())
    }
    val icons = remember(tabs, items, searchItem) {
        tabs.mapIndexedNotNull { index, tab -> items[index].icon?.let { tab to it } }.toMap() +
            (searchItem?.icon?.let { mapOf(AppTab.Search to it) } ?: emptyMap())
    }
    val tabContents = remember(tabs, itemContent) {
        if (itemContent == null) emptyMap() else tabs.mapIndexed { index, tab ->
            val content: MeloXTabContent = { color, selected -> itemContent(index, color, selected) }
            tab to content
        }.toMap()
    }
    val actionTabs = remember(tabs, actionIndices) {
        actionIndices.mapNotNull { tabs.getOrNull(it) }.toSet()
    }
    val miniPlayerSlot: @Composable (Float) -> Unit = remember(player) { { player?.invoke(it) } }
    var tone by remember(darkTheme) { mutableFloatStateOf(if (darkTheme) 1f else 0f) }
    val toneProvider = remember(darkTheme) { { tone } }
    val material27 = effects.materialFor(standard) == GlassStandard.Ios27
    val highlight27 = effects.highlightFor(standard) == GlassStandard.Ios27
    val appearance = if (highlight27) rememberDockAppearance(darkTheme, toneProvider) else null
    val dockShape = remember { GlassDockShape() }
    val fusionOverlay: TabBarFusionOverlay? = remember(backdrop, highlight27) {
        backdrop?.let { source ->
            { navPill, searchPill, blendDp, overlaySurfaceColor, blurDp, dark, overlayTone ->
                TabBarFusionNeckOverlay(
                    backdrop = source,
                    highlight27 = highlight27,
                    navPill = navPill,
                    searchPill = searchPill,
                    blendDp = blendDp,
                    surfaceColor = overlaySurfaceColor,
                    blurDp = blurDp,
                    dark = dark,
                    tone = overlayTone,
                )
            }
        }
    }
    MaterialTheme(colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()) {
        MeloXTabBar(
            selectedTab = if (layout.showSearchButton && searchSelected) AppTab.Search else tabs[selectedIndex.coerceIn(tabs.indices)],
            onTabSelected = { if (it == AppTab.Search) onSearchClick() else onSelectedIndexChange(tabs.indexOf(it)) },
            backdrop = backdrop, modifier = modifier, tabs = tabs,
            labels = labels,
            icons = icons,
            tabContents = tabContents,
            preset = preset, layout = layout,
            surfaceColor = if (surfaceColor.isSpecified) surfaceColor else if (material27) GlassStyle.interpolate(
                GlassStyle.regular(false), GlassStyle.regular(true), tone).tint else Color.Unspecified,
            blurRadius = blurRadius,
            lensHeight = lensHeight,
            lensAmount = lensAmount,
            surfaceShape = appearance?.shape ?: dockShape,
            surfaceLayer = if (highlight27) appearance?.layer else null,
            accentColor = accentColor, minimized = collapsed, frostedGlass = frosted, automaticTone = adaptToBackground,
            onToneChanged = { tone = it }, hasMedia = player != null, miniPlayer = miniPlayerSlot,
            searchEnabled = searchEnabled, fontFamily = fontFamily,
            showLabels = showLabels, panelDecoration = panelDecoration,
            actionTabs = actionTabs,
            animateSearchVisibility = animateSearchVisibility,
            limitButtonDrag = effects.limitButtonDrag,
            outerShadow = !material27,
            fusionOverlay = fusionOverlay,
        )
    }
}

/** Records content once; the tab bar remains a sibling and cannot sample itself. */
@Composable
fun GlassTabBarScaffold(
    items: List<GlassTab>, selectedIndex: Int, onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isGlassDarkTheme(), standard: GlassStandard = LocalGlassStandard.current,
    effects: GlassEffects = LocalGlassEffects.current,
    preset: GlassTabBarPreset = LocalGlassTabBarPreset.current,
    layout: GlassTabBarLayout = GlassTabBarDefaults.layout(preset, avoidNavigationBar = true),
    accentColor: Color = if (darkTheme) Color(0xFF0091FF) else Color(0xFF0088FF),
    collapsed: Boolean = false, frosted: Boolean = false, adaptToBackground: Boolean = false,
    searchSelected: Boolean = false, searchEnabled: Boolean = true, onSearchClick: () -> Unit = {},
    fontFamily: FontFamily = FontFamily.Default,
    itemContent: (@Composable (index: Int, color: Color, selected: Boolean) -> Unit)? = null,
    player: (@Composable (collapseProgress: Float) -> Unit)? = null,
    backdrop: LayerBackdrop = rememberLayerBackdrop(),
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier) {
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop), content = content)
        GlassTabBar(items, selectedIndex, onSelectedIndexChange,
            modifier = Modifier.align(Alignment.BottomCenter), backdrop = backdrop,
            darkTheme = darkTheme, standard = standard, effects = effects, preset = preset, layout = layout, accentColor = accentColor,
            collapsed = collapsed, frosted = frosted, adaptToBackground = adaptToBackground,
            searchSelected = searchSelected, searchEnabled = searchEnabled, onSearchClick = onSearchClick,
            fontFamily = fontFamily, itemContent = itemContent, player = player)
    }
}
