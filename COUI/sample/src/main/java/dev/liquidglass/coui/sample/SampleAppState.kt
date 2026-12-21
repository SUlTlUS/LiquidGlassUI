package dev.liquidglass.coui.sample

import android.content.Context
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.liquidglass.coui.CouiNativeTheme

object SampleMetrics {
    val PageMargin = 16.dp
    val ReadableWidth = 680.dp
    val BottomBarClearance = 108.dp
}

enum class SampleColorMode(val label: String) {
    System("跟随系统"),
    Light("浅色"),
    Dark("深色"),
    ;

    fun isDark(systemDark: Boolean): Boolean = when (this) {
        System -> systemDark
        Light -> false
        Dark -> true
    }
}

class SamplePreferencesStore(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences("coui_sample_appearance", Context.MODE_PRIVATE)

    fun readThemeIndex(): Int = prefs.getInt(KEY_THEME, 0).coerceIn(0, SampleColorMode.entries.lastIndex)

    fun saveThemeIndex(index: Int) {
        prefs.edit().putInt(KEY_THEME, index.coerceIn(0, SampleColorMode.entries.lastIndex)).apply()
    }

    fun readUseFrameworkMaterial(): Boolean = prefs.getBoolean(KEY_USE_FRAMEWORK_MATERIAL, true)

    fun saveUseFrameworkMaterial(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_USE_FRAMEWORK_MATERIAL, enabled).apply()
    }

    fun readEnforceSystemDensity(): Boolean = prefs.getBoolean(KEY_ENFORCE_SYSTEM_DENSITY, true)

    fun saveEnforceSystemDensity(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENFORCE_SYSTEM_DENSITY, enabled).apply()
    }

    private companion object {
        const val KEY_THEME = "theme"
        const val KEY_USE_FRAMEWORK_MATERIAL = "use_framework_material"
        const val KEY_ENFORCE_SYSTEM_DENSITY = "enforce_system_density"
    }
}

@Stable
class SampleSettings(
    initialColorMode: SampleColorMode = SampleColorMode.System,
    initialUseFrameworkMaterial: Boolean = true,
    initialEnforceSystemDensity: Boolean = true,
    private val store: SamplePreferencesStore? = null,
) {
    private var colorModeState by mutableStateOf(initialColorMode)
    private var useFrameworkMaterialState by mutableStateOf(initialUseFrameworkMaterial)
    private var enforceSystemDensityState by mutableStateOf(initialEnforceSystemDensity)

    var colorMode: SampleColorMode
        get() = colorModeState
        set(value) {
            colorModeState = value
            store?.saveThemeIndex(value.ordinal)
        }

    var useFrameworkMaterial: Boolean
        get() = useFrameworkMaterialState
        set(value) {
            useFrameworkMaterialState = value
            store?.saveUseFrameworkMaterial(value)
        }

    var enforceSystemDensity: Boolean
        get() = enforceSystemDensityState
        set(value) {
            enforceSystemDensityState = value
            store?.saveEnforceSystemDensity(value)
        }
}

@Composable
fun rememberSampleSettings(): SampleSettings {
    val context = LocalContext.current
    return remember(context) {
        val store = SamplePreferencesStore(context)
        SampleSettings(
            initialColorMode = SampleColorMode.entries[store.readThemeIndex()],
            initialUseFrameworkMaterial = store.readUseFrameworkMaterial(),
            initialEnforceSystemDensity = store.readEnforceSystemDensity(),
            store = store,
        )
    }
}

@Immutable
data class SamplePalette(
    val dark: Boolean,
    val pageBg: Color,
    val cardBg: Color,
    val labelPrimary: Color,
    val labelSecondary: Color,
    val accent: Color,
    val divider: Color,
) {
    companion object {
        fun forDark(dark: Boolean): SamplePalette = if (dark) {
            SamplePalette(
                dark = true,
                pageBg = Color.Black,
                cardBg = Color(0x1AFFFFFF),
                labelPrimary = Color(0xE6FFFFFF),
                labelSecondary = Color(0x8AFFFFFF),
                accent = Color(0xFF1A8CFF),
                divider = Color(0x33FFFFFF),
            )
        } else {
            SamplePalette(
                dark = false,
                pageBg = Color(0xFFF0F1F2),
                cardBg = Color.White,
                labelPrimary = Color(0xE6000000),
                labelSecondary = Color(0x8A000000),
                accent = Color(0xFF0080FF),
                divider = Color(0x1F000000),
            )
        }
    }
}

@Composable
fun rememberSamplePalette(dark: Boolean): SamplePalette {
    val fallback = remember(dark) { SamplePalette.forDark(dark) }
    val pageBg = CouiNativeTheme.resolveColor("couiColorBackgroundWithCard") ?: fallback.pageBg
    val cardBg = CouiNativeTheme.resolveColor("couiColorCardBackground") ?: fallback.cardBg
    val labelPrimary = CouiNativeTheme.resolveColor("couiColorPrimaryNeutral") ?: fallback.labelPrimary
    val labelSecondary = CouiNativeTheme.resolveColor("couiColorSecondNeutral") ?: fallback.labelSecondary
    val accent = CouiNativeTheme.resolveColor("couiColorPrimary") ?: fallback.accent
    val divider = CouiNativeTheme.resolveColor("couiColorDivider") ?: fallback.divider
    return remember(dark, pageBg, cardBg, labelPrimary, labelSecondary, accent, divider) {
        SamplePalette(
            dark = dark,
            pageBg = pageBg,
            cardBg = cardBg,
            labelPrimary = labelPrimary,
            labelSecondary = labelSecondary,
            accent = accent,
            divider = divider,
        )
    }
}

sealed interface SampleRoute {
    fun encode(): String

    data object Main : SampleRoute {
        override fun encode(): String = "main"
    }

    data class Category(val categoryId: String) : SampleRoute {
        override fun encode(): String = "category:$categoryId"
    }

    data class Demo(val demoId: String) : SampleRoute {
        override fun encode(): String = "demo:$demoId"
    }

    data object SingleItemCatalog : SampleRoute {
        override fun encode(): String = "single_catalog"
    }

    data class SingleItemDetail(val specKey: String) : SampleRoute {
        override fun encode(): String = "single_detail:$specKey"
    }

    data class MappingSubPage(val pageId: String) : SampleRoute {
        override fun encode(): String = "mapping:$pageId"
    }

    data object Gallery : SampleRoute {
        override fun encode(): String = "gallery"
    }

    data object About : SampleRoute {
        override fun encode(): String = "about"
    }

    companion object {
        fun decode(raw: String): SampleRoute = when {
            raw == "main" -> Main
            raw.startsWith("category:") -> Category(raw.removePrefix("category:"))
            raw.startsWith("demo:") -> Demo(raw.removePrefix("demo:"))
            raw == "single_catalog" -> SingleItemCatalog
            raw.startsWith("single_detail:") -> SingleItemDetail(raw.removePrefix("single_detail:"))
            raw.startsWith("mapping:") -> MappingSubPage(raw.removePrefix("mapping:"))
            raw == "gallery" -> Gallery
            raw == "about" -> About
            else -> Main
        }
    }
}

@Stable
class SampleNavigator internal constructor(
    initialStack: List<String>,
    private val onPushDelegate: ((SampleRoute) -> Unit)? = null,
    private val onPopDelegate: (() -> Boolean)? = null,
) {
    internal val encodedStack = mutableStateListOf<String>().apply {
        addAll(initialStack.ifEmpty { listOf(SampleRoute.Main.encode()) })
    }

    val current: SampleRoute
        get() = SampleRoute.decode(encodedStack.lastOrNull() ?: SampleRoute.Main.encode())

    val stack: List<SampleRoute>
        get() = encodedStack.map { SampleRoute.decode(it) }

    val backStackSize: Int
        get() = encodedStack.size

    fun push(route: SampleRoute) {
        if (onPushDelegate != null) {
            onPushDelegate.invoke(route)
            return
        }
        val encoded = route.encode()
        if (encodedStack.lastOrNull() != encoded) {
            encodedStack.add(encoded)
        }
    }

    fun pop(): Boolean {
        if (onPopDelegate != null) {
            return onPopDelegate.invoke()
        }
        if (encodedStack.size <= 1) return false
        encodedStack.removeAt(encodedStack.lastIndex)
        return true
    }
}

@Composable
fun rememberActivitySampleNavigator(
    onPush: (SampleRoute) -> Unit,
    onPop: () -> Boolean,
): SampleNavigator {
    val latestOnPush by rememberUpdatedState(onPush)
    val latestOnPop by rememberUpdatedState(onPop)
    return remember {
        SampleNavigator(
            initialStack = listOf(SampleRoute.Main.encode()),
            onPushDelegate = { route -> latestOnPush(route) },
            onPopDelegate = { latestOnPop() },
        )
    }
}

@Composable
fun rememberSampleNavigator(
    initialRoutes: List<SampleRoute> = listOf(SampleRoute.Main),
): SampleNavigator {
    val saver = remember {
        listSaver<SampleNavigator, String>(
            save = { it.encodedStack.toList() },
            restore = { SampleNavigator(it) },
        )
    }
    return rememberSaveable(initialRoutes, saver = saver) {
        SampleNavigator(initialRoutes.map { it.encode() })
    }
}

val LocalSampleNavigator = staticCompositionLocalOf<SampleNavigator> {
    error("No SampleNavigator provided")
}

val LocalSampleSettings = staticCompositionLocalOf<SampleSettings> {
    error("No SampleSettings provided")
}

val LocalSamplePalette = staticCompositionLocalOf {
    SamplePalette.forDark(dark = false)
}

val LocalHostBottomPadding = staticCompositionLocalOf<Dp> { 0.dp }

@Composable
fun rememberDrawable(resId: Int): Drawable? {
    val context = LocalContext.current
    return remember(context, resId) {
        context.getDrawable(resId)?.mutate()
    }
}

@Composable
fun rememberTintedDrawable(resId: Int, tintArgb: Int): Drawable? {
    val context = LocalContext.current
    return remember(context, resId, tintArgb) {
        context.getDrawable(resId)?.mutate()?.apply {
            setTint(tintArgb)
        }
    }
}

@Composable
fun rememberStatefulTintedDrawable(
    resId: Int,
    selectedTintArgb: Int,
    unselectedTintArgb: Int,
): Drawable? {
    val context = LocalContext.current
    return remember(context, resId, selectedTintArgb, unselectedTintArgb) {
        context.getDrawable(resId)?.mutate()?.apply {
            setTintList(
                ColorStateList(
                    arrayOf(
                        intArrayOf(android.R.attr.state_selected),
                        intArrayOf(android.R.attr.state_checked),
                        IntArray(0),
                    ),
                    intArrayOf(selectedTintArgb, selectedTintArgb, unselectedTintArgb),
                ),
            )
        }
    }
}
