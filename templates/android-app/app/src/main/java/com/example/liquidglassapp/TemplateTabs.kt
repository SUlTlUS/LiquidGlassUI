package com.example.liquidglassapp

import android.view.animation.OvershootInterpolator
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.liquidglass.AnimatedGlassGlyph
import dev.liquidglass.GlassGlyph
import dev.liquidglass.GlassGlyphs
import dev.liquidglass.GlassTab
import dev.liquidglass.GlassTabBar
import dev.liquidglass.GlassTabBarDefaults
import dev.liquidglass.GlassTabBarPreset
import dev.liquidglass.LiquidGlassAppearance
import dev.liquidglass.backdrop.Backdrop
import dev.liquidglass.ios27.LocalIos27PageColors
import kotlin.math.roundToInt

enum class TemplateTab(
    @param:StringRes val labelRes: Int,
    @param:StringRes val titleRes: Int,
    private val glyphProvider: () -> GlassGlyph,
) {
    HOME(R.string.tab_home, R.string.tab_home_title, { GlassGlyphs.dashboard }),
    FEATURES(R.string.tab_features, R.string.tab_features_title, { GlassGlyphs.sliders }),
    SETTINGS(R.string.tab_settings, R.string.tab_settings_title, { GlassGlyphs.settings }),
    ;

    fun glyph(): GlassGlyph = glyphProvider()
}

@Composable
fun TemplateTabBar(
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onQuickAction: () -> Unit,
    backdrop: Backdrop,
    isLightTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    if (LocalAppAppearance.current.native != null) {
        NativeTemplateTabBar(selectedTabIndex, onTabSelected, onQuickAction, modifier)
        return
    }
    val colors = LocalIos27PageColors.current
    val dark = !isLightTheme
    val surfaceColor = LiquidGlassAppearance.resolveTabBarSurfaceColor(
        standard = LocalAppAppearance.current.material.toGlassStandard(),
        tintLevel = LiquidGlassAppearance.DEFAULT_TINT_LEVEL,
        dark = dark,
    )
    val labels = TemplateTab.entries.map { stringResource(it.labelRes) }
    val actionLabel = stringResource(R.string.action_quick)
    GlassTabBar(
        items = labels.map { GlassTab(it) },
        selectedIndex = selectedTabIndex,
        onSelectedIndexChange = onTabSelected,
        backdrop = backdrop,
        darkTheme = dark,
        accentColor = colors.accent,
        surfaceColor = surfaceColor,
        blurRadius = 2.dp,
        lensHeight = 24.dp,
        lensAmount = 24.dp,
        modifier = modifier
            .padding(horizontal = 20.dp)
            .widthIn(max = 360.dp)
            .fillMaxWidth(),
        preset = GlassTabBarPreset.MeloX,
        layout = GlassTabBarDefaults.layout(GlassTabBarPreset.MeloX, showSearchButton = true),
        fontFamily = FontFamily.SansSerif,
        searchItem = GlassTab(actionLabel) { iconModifier, _, _ ->
            AnimatedGlassGlyph(
                GlassGlyphs.refresh,
                filled = false,
                color = colors.label,
                modifier = iconModifier.size(24.dp),
            )
        },
        onSearchClick = onQuickAction,
        itemContent = { index, color, selected ->
            val tab = TemplateTab.entries[index]
            val active = selected || index == selectedTabIndex || color == colors.accent
            val tint = if (active) colors.accent else colors.secondaryLabel
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedGlassGlyph(
                    tab.glyph(),
                    filled = active,
                    color = tint,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    labels[index],
                    color = tint,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        },
    )
}

private val tabSettleInterpolator = OvershootInterpolator(1.1f)
private val tabSettleEasing = Easing { tabSettleInterpolator.getInterpolation(it) }

@Composable
fun TemplateTabPageTransition(
    selectedTabIndex: Int,
    modifier: Modifier = Modifier,
    content: @Composable (Int) -> Unit,
) {
    AnimatedContent(
        targetState = selectedTabIndex,
        modifier = modifier.clipToBounds(),
        transitionSpec = {
            val direction = if (targetState >= initialState) 1 else -1
            val enter = slideInHorizontally(tween(380, easing = tabSettleEasing)) {
                (direction * it * 0.12f).roundToInt()
            } + scaleIn(tween(380, easing = tabSettleEasing), initialScale = 0.985f) +
                fadeIn(tween(180))
            val exit = slideOutHorizontally(tween(380, easing = tabSettleEasing)) {
                (-direction * it * 0.06f).roundToInt()
            } + scaleOut(tween(380, easing = tabSettleEasing), targetScale = 0.992f) +
                fadeOut(tween(160))
            enter togetherWith exit
        },
        label = "TemplateTabPageTransition",
    ) { page ->
        Box(Modifier.fillMaxSize()) { content(page) }
    }
}
