package com.example.liquidglassapp

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.liquidglass.GlassStandard
import dev.liquidglass.GlassTheme
import dev.liquidglass.coloros17.ColorOs17SettingsComponents
import dev.liquidglass.coui.CouiNativeTheme
import dev.liquidglass.coui.CouiSessionState
import dev.liquidglass.coui.LocalCouiSessionState
import dev.liquidglass.ios27.Ios27ListRow
import dev.liquidglass.ios27.Ios27ListTypography
import dev.liquidglass.ios27.Ios27PageSurface
import dev.liquidglass.ios27.Ios27PageTheme
import dev.liquidglass.ios27.Ios27Tokens
import dev.liquidglass.ios27.LocalIos27PageColors
import java.util.concurrent.CopyOnWriteArrayList

enum class MaterialStyle(val key: String, val title: String) {
    COLOR_OS_17("coloros17", "ColorOS 17"),
    IOS_26("ios26", "iOS 26"),
    IOS_27("ios27", "iOS 27");

    fun toGlassStandard(): GlassStandard = when (this) {
        IOS_26 -> GlassStandard.Ios26
        COLOR_OS_17, IOS_27 -> GlassStandard.Ios27
    }

    companion object {
        fun fromKey(key: String?): MaterialStyle =
            entries.firstOrNull { it.key == key } ?: IOS_27
    }
}

enum class PresetOption(val index: Int, val labelRes: Int) {
    BALANCED(0, R.string.option_balanced),
    SUBTLE(1, R.string.option_subtle),
    VIVID(2, R.string.option_vivid),
    CONTRAST(3, R.string.option_contrast);

    companion object {
        fun fromIndex(index: Int): PresetOption =
            entries.firstOrNull { it.index == index } ?: BALANCED
    }
}

data class TemplateSettings(
    val enabled: Boolean = true,
    val compactMode: Boolean = false,
    val accentBoost: Boolean = true,
    val intensity: Float = 0.5f,
    val cornerScale: Float = 1f,
    val optionIndex: Int = 0,
)

object AppPreferences {
    private const val PREF_APPEARANCE = "appearance"
    private const val KEY_MATERIAL = "app_material"

    private const val PREF_SETTINGS = "template_settings"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_COMPACT = "compact_mode"
    private const val KEY_ACCENT_BOOST = "accent_boost"
    private const val KEY_INTENSITY = "intensity"
    private const val KEY_CORNER_SCALE = "corner_scale"
    private const val KEY_OPTION_INDEX = "option_index"

    private val settingsListeners = CopyOnWriteArrayList<() -> Unit>()

    fun addSettingsListener(listener: () -> Unit) {
        settingsListeners.addIfAbsent(listener)
    }

    fun removeSettingsListener(listener: () -> Unit) {
        settingsListeners.remove(listener)
    }

    fun material(context: Context): MaterialStyle {
        val prefs = context.getSharedPreferences(PREF_APPEARANCE, Context.MODE_PRIVATE)
        return MaterialStyle.fromKey(prefs.getString(KEY_MATERIAL, null))
    }

    fun setMaterial(context: Context, style: MaterialStyle) {
        context.getSharedPreferences(PREF_APPEARANCE, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MATERIAL, style.key)
            .apply()
    }

    fun load(context: Context): TemplateSettings {
        val prefs = context.getSharedPreferences(PREF_SETTINGS, Context.MODE_PRIVATE)
        return TemplateSettings(
            enabled = prefs.getBoolean(KEY_ENABLED, true),
            compactMode = prefs.getBoolean(KEY_COMPACT, false),
            accentBoost = prefs.getBoolean(KEY_ACCENT_BOOST, true),
            intensity = prefs.getFloat(KEY_INTENSITY, 0.5f).coerceIn(0f, 1f),
            cornerScale = prefs.getFloat(KEY_CORNER_SCALE, 1f).coerceIn(0f, 1f),
            optionIndex = prefs.getInt(KEY_OPTION_INDEX, 0).coerceIn(0, PresetOption.entries.lastIndex),
        )
    }

    fun save(context: Context, settings: TemplateSettings) {
        context.getSharedPreferences(PREF_SETTINGS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, settings.enabled)
            .putBoolean(KEY_COMPACT, settings.compactMode)
            .putBoolean(KEY_ACCENT_BOOST, settings.accentBoost)
            .putFloat(KEY_INTENSITY, settings.intensity.coerceIn(0f, 1f))
            .putFloat(KEY_CORNER_SCALE, settings.cornerScale.coerceIn(0f, 1f))
            .putInt(KEY_OPTION_INDEX, settings.optionIndex.coerceIn(0, PresetOption.entries.lastIndex))
            .apply()
        settingsListeners.forEach { runCatching { it() } }
    }

    fun reset(context: Context): TemplateSettings {
        val defaults = TemplateSettings()
        save(context, defaults)
        return defaults
    }
}

data class AppAppearanceState(
    val material: MaterialStyle,
    val native: ColorOs17SettingsComponents?,
    val onMaterialChange: (MaterialStyle) -> Unit,
) {
    val liquidGlass: Boolean get() = material != MaterialStyle.COLOR_OS_17
}

val LocalAppAppearance = staticCompositionLocalOf<AppAppearanceState> {
    error("AppAppearanceHost is required")
}

// ColorOS Settings: COUI preference titles/categories use sans-serif-medium.
val AppListTypography = Ios27ListTypography(
    title = Ios27Tokens.Type.Body.copy(fontWeight = FontWeight.Medium),
    sectionWeight = FontWeight.Medium,
)

@Composable
fun AppAppearanceHost(activity: ComponentActivity, content: @Composable () -> Unit) {
    val pageState = rememberSaveableStateHolder()
    var material by remember { mutableStateOf(AppPreferences.material(activity)) }
    val dark = isSystemInDarkTheme()
    val liquidGlass = material != MaterialStyle.COLOR_OS_17
    var hasShownContent by remember { mutableStateOf(liquidGlass) }
    val changeMaterial: (MaterialStyle) -> Unit = { next ->
        AppPreferences.setMaterial(activity, next)
        material = next
    }
    if (liquidGlass) {
        hasShownContent = true
        CompositionLocalProvider(
            LocalAppAppearance provides AppAppearanceState(material, null, changeMaterial),
            LocalCouiSessionState provides CouiSessionState.Loading,
        ) {
            pageState.SaveableStateProvider("root") { content() }
        }
    } else {
        CouiNativeTheme(dark = dark, enforceSystemDensity = false) {
            val state = CouiNativeTheme.sessionState
            val activeSession = (state as? CouiSessionState.Ready)?.session
            val failure = (state as? CouiSessionState.Unavailable)?.error
            val showContent = activeSession != null || (failure == null && hasShownContent)
            if (showContent) hasShownContent = true
            CompositionLocalProvider(
                LocalAppAppearance provides AppAppearanceState(material, activeSession, changeMaterial),
            ) {
                if (showContent) {
                    pageState.SaveableStateProvider("root") { content() }
                } else {
                    Ios27PageTheme(darkTheme = dark) {
                        val colors = LocalIos27PageColors.current
                        if (failure == null) {
                            Box(Modifier.fillMaxSize().background(colors.page))
                        } else {
                            Column(
                                Modifier
                                    .fillMaxSize()
                                    .background(colors.page)
                                    .safeDrawingPadding()
                                    .padding(16.dp),
                            ) {
                                Text(
                                    "无法调用 ColorOS 17 原组件：\n${ColorOs17SettingsComponents.failure(failure)}",
                                    color = colors.label,
                                )
                                Ios27ListRow(
                                    title = "使用液态玻璃",
                                    onClick = { changeMaterial(MaterialStyle.IOS_27) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppPageTheme(dark: Boolean, content: @Composable () -> Unit) {
    val accentBlue = if (dark) Color(0xFF0A84FF) else Color(0xFF007AFF)
    val appearance = LocalAppAppearance.current
    MaterialTheme(
        colors = if (dark) darkColors(primary = accentBlue) else lightColors(primary = accentBlue),
    ) {
        Ios27PageTheme(darkTheme = dark, surface = Ios27PageSurface.Grouped) {
            val colors = LocalIos27PageColors.current
            GlassTheme(
                standard = appearance.material.toGlassStandard(),
                darkTheme = dark,
                accentColor = colors.accent,
                backgroundColor = colors.page,
                content = content,
            )
        }
    }
}

@Composable
fun ConfigureSystemBars(activity: ComponentActivity, dark: Boolean) {
    val colors = LocalIos27PageColors.current
    DisposableEffect(activity, dark) {
        val barStyle = if (dark) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        }
        activity.enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
        activity.window.isNavigationBarContrastEnforced = false
        onDispose {}
    }
    DisposableEffect(activity, colors.page) {
        activity.window.setBackgroundDrawable(ColorDrawable(colors.page.toArgb()))
        onDispose {}
    }
}
