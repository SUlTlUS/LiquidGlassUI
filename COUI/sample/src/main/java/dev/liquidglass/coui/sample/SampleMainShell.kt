package dev.liquidglass.coui.sample

import android.view.animation.OvershootInterpolator
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import dev.liquidglass.coui.CouiFloatingNavigationBar
import dev.liquidglass.coui.CouiNavItem
import kotlin.math.roundToInt

enum class SampleMainTab(
    val id: Int,
    val label: String,
    val iconRes: Int,
) {
    Components(1, "组件", R.drawable.ic_coui_tab_components),
    Notes(2, "说明", R.drawable.ic_coui_tab_notes),
    Settings(3, "设置", R.drawable.ic_coui_tab_settings),
}

private const val TabSettleDurationMillis = 380
private val TabSettleInterpolator by lazy { OvershootInterpolator(1.1f) }
private val TabSettleEasing = Easing { fraction ->
    TabSettleInterpolator.getInterpolation(fraction)
}

@Composable
fun SampleMainShell(modifier: Modifier = Modifier) {
    val palette = LocalSamplePalette.current
    val settings = LocalSampleSettings.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    val navItems = SampleMainTab.entries.map { tab ->
        CouiNavItem(
            id = tab.id,
            title = tab.label,
            icon = rememberStatefulTintedDrawable(
                resId = tab.iconRes,
                selectedTintArgb = palette.accent.toArgb(),
                unselectedTintArgb = palette.labelPrimary.toArgb(),
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.pageBg),
    ) {
        CompositionLocalProvider(LocalHostBottomPadding provides SampleMetrics.BottomBarClearance) {
            SampleTabPageTransition(
                selectedTabIndex = selectedTab,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                when (SampleMainTab.entries[page]) {
                    SampleMainTab.Components -> CatalogHomePage()
                    SampleMainTab.Notes -> NotesPage()
                    SampleMainTab.Settings -> SettingsPage()
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 640.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            CouiFloatingNavigationBar(
                items = navItems,
                selectedId = selectedTab + 1,
                onSelected = { id ->
                    selectedTab = (id - 1).coerceIn(0, SampleMainTab.entries.lastIndex)
                },
                useFrameworkMaterial = settings.useFrameworkMaterial,
                contentPadding = PaddingValues(bottom = (navBottom - 12.dp).coerceAtLeast(0.dp)),
            )
        }
    }
}

/**
 * Tab page transition matching `android/sample/TabPageTransition.kt` (`QweaTabPageTransition`).
 */
@Composable
private fun SampleTabPageTransition(
    selectedTabIndex: Int,
    modifier: Modifier = Modifier,
    content: @Composable (Int) -> Unit,
) {
    AnimatedContent(
        targetState = selectedTabIndex,
        modifier = modifier.clipToBounds(),
        transitionSpec = {
            val direction = if (targetState >= initialState) 1 else -1
            val enter = slideInHorizontally(
                animationSpec = tween(
                    durationMillis = TabSettleDurationMillis,
                    easing = TabSettleEasing,
                ),
                initialOffsetX = { width -> (direction * width * 0.12f).roundToInt() },
            ) + scaleIn(
                animationSpec = tween(
                    durationMillis = TabSettleDurationMillis,
                    easing = TabSettleEasing,
                ),
                initialScale = 0.985f,
            ) + fadeIn(animationSpec = tween(durationMillis = 180))

            val exit = slideOutHorizontally(
                animationSpec = tween(
                    durationMillis = TabSettleDurationMillis,
                    easing = TabSettleEasing,
                ),
                targetOffsetX = { width -> (-direction * width * 0.06f).roundToInt() },
            ) + scaleOut(
                animationSpec = tween(
                    durationMillis = TabSettleDurationMillis,
                    easing = TabSettleEasing,
                ),
                targetScale = 0.992f,
            ) + fadeOut(animationSpec = tween(durationMillis = 160))

            enter togetherWith exit
        },
        label = "SampleTabPageTransition",
    ) { page ->
        Box(Modifier.fillMaxSize()) {
            content(page)
        }
    }
}
