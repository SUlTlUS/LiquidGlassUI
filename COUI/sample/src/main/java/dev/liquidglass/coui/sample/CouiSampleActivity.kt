package dev.liquidglass.coui.sample

import android.app.UiModeManager
import android.content.pm.ApplicationInfo
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import dev.liquidglass.coloros17.ColorOs17ComponentCatalog
import dev.liquidglass.coloros17.ColorOs17ExamplePage
import dev.liquidglass.coui.CouiCatalogGallery
import dev.liquidglass.coui.CouiNativeTheme
import dev.liquidglass.coui.CouiSessionState
import dev.liquidglass.coui.CouiUnavailableNotice

class CouiSampleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val debuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val initialExampleKey = if (debuggable) intent?.getStringExtra("example_key") else null

        setCouiSampleContent(
            navigator = {
                rememberActivitySampleNavigator(
                    onPush = { route -> startActivity(CouiSampleSubActivity.createIntent(this, route)) },
                    onPop = { false },
                )
            },
        ) {
            SampleMainShell()
        }

        if (savedInstanceState == null && !initialExampleKey.isNullOrBlank()) {
            val routes = resolveInitialRoutes(initialExampleKey)
            if (routes.size > 1) {
                val intents = routes.drop(1).map { CouiSampleSubActivity.createIntent(this, it) }.toTypedArray()
                startActivities(intents)
            }
        }
    }
}

internal fun ComponentActivity.setCouiSampleContent(
    navigator: @Composable () -> SampleNavigator,
    content: @Composable () -> Unit,
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        window.decorView.isForceDarkAllowed = false
    }
    val initialMode = SampleColorMode.entries[SamplePreferencesStore(this).readThemeIndex()]
    syncSampleNightMode(initialMode)

    setContent {
        val settings = rememberSampleSettings()
        val dark = settings.colorMode.isDark(isSystemInDarkTheme())
        val resolvedNavigator = navigator()

        LaunchedEffect(settings.colorMode) {
            syncSampleNightMode(settings.colorMode)
        }

        DisposableEffect(dark) {
            val barStyle = if (dark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            }
            enableEdgeToEdge(
                statusBarStyle = barStyle,
                navigationBarStyle = barStyle,
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
            onDispose {}
        }

        CouiNativeTheme(
            dark = dark,
            enforceSystemDensity = settings.enforceSystemDensity,
        ) {
            val palette = rememberSamplePalette(dark)
            DisposableEffect(palette.pageBg) {
                window.setBackgroundDrawable(ColorDrawable(palette.pageBg.toArgb()))
                onDispose {}
            }
            MaterialTheme(colors = if (dark) darkColors() else lightColors()) {
                CompositionLocalProvider(
                    LocalSampleSettings provides settings,
                    LocalSamplePalette provides palette,
                    LocalSampleNavigator provides resolvedNavigator,
                ) {
                    when (val state = CouiNativeTheme.sessionState) {
                        is CouiSessionState.Loading -> Box(
                            modifier = Modifier.fillMaxSize().background(palette.pageBg),
                        )
                        is CouiSessionState.Unavailable -> Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(palette.pageBg)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CouiUnavailableNotice("ColorOS 17 COUI", state.error)
                        }
                        is CouiSessionState.Ready -> content()
                    }
                }
            }
        }
    }
}

private var appliedSampleNightMode: Int? = null

private fun ComponentActivity.syncSampleNightMode(mode: SampleColorMode) {
    val target = when (mode) {
        SampleColorMode.System -> UiModeManager.MODE_NIGHT_AUTO
        SampleColorMode.Light -> UiModeManager.MODE_NIGHT_NO
        SampleColorMode.Dark -> UiModeManager.MODE_NIGHT_YES
    }
    if (appliedSampleNightMode == target) return
    appliedSampleNightMode = target
    getSystemService(UiModeManager::class.java)?.setApplicationNightMode(target)
}

internal fun resolveInitialRoutes(exampleKey: String?): List<SampleRoute> {
    if (exampleKey.isNullOrBlank()) return listOf(SampleRoute.Main)
    if (exampleKey == "gallery") return listOf(SampleRoute.Main, SampleRoute.Gallery)
    SampleDemoCatalog.byId(exampleKey)?.let { demo ->
        return listOf(
            SampleRoute.Main,
            SampleRoute.Category(demo.category.id),
            SampleRoute.Demo(demo.id),
        )
    }
    ColorOs17ComponentCatalog.find(exampleKey)?.let { spec ->
        return listOf(
            SampleRoute.Main,
            SampleRoute.SingleItemCatalog,
            SampleRoute.SingleItemDetail(spec.key),
        )
    }
    return listOf(SampleRoute.Main)
}

@Composable
internal fun SampleRouteContent(
    route: SampleRoute,
    onInvalidRoute: @Composable () -> Unit,
) {
    val palette = LocalSamplePalette.current
    val navigator = LocalSampleNavigator.current
    when (route) {
        SampleRoute.Main -> SampleMainShell()
        is SampleRoute.Category -> {
            val category = SampleDemoCategory.byId(route.categoryId)
            if (category != null) {
                CategoryDetailPage(category)
            } else {
                onInvalidRoute()
            }
        }
        is SampleRoute.Demo -> {
            val demo = SampleDemoCatalog.byId(route.demoId)
            if (demo != null) {
                DemoHostPage(demo)
            } else {
                onInvalidRoute()
            }
        }
        SampleRoute.SingleItemCatalog -> SingleItemCatalogPage()
        is SampleRoute.SingleItemDetail -> {
            val spec = ColorOs17ComponentCatalog.find(route.specKey)
            if (spec != null) {
                ColorOs17ExamplePage(
                    spec = spec,
                    onBack = { navigator.pop() },
                )
            } else {
                onInvalidRoute()
            }
        }
        is SampleRoute.MappingSubPage -> when (route.pageId) {
            "registry" -> RegistryMappingPage()
            "session" -> SessionDiagnosticsPage()
            "omitted" -> OmittedComponentsPage()
            else -> onInvalidRoute()
        }
        SampleRoute.Gallery -> CouiCatalogGallery(
            dark = palette.dark,
            onBack = { navigator.pop() },
        )
        SampleRoute.About -> AboutPage()
    }
}
