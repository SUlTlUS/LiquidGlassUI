package dev.liquidglass.sample

import android.content.Context
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import dev.liquidglass.LiquidGlassAppearance
import dev.liquidglass.LiquidGlassAppearancePage
import dev.liquidglass.currentGlassMaterial

@Composable
internal fun LiquidGlassAppearanceExamplePage(onBack: () -> Unit) {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences("sample_appearance", Context.MODE_PRIVATE)
    }
    var tintLevel by rememberSaveable {
        mutableFloatStateOf(
            preferences.getFloat("liquid_glass_tint_level", LiquidGlassAppearance.DEFAULT_TINT_LEVEL)
                .coerceIn(0f, 1f),
        )
    }
    LiquidGlassAppearancePage(
        tintLevel = tintLevel,
        onTintLevelChange = { tintLevel = it },
        onTintLevelChangeFinished = { snapped ->
            tintLevel = snapped
            preferences.edit().putFloat("liquid_glass_tint_level", snapped).apply()
        },
        onBack = onBack,
        dark = !MaterialTheme.colors.isLight,
        standard = currentGlassMaterial(),
    )
}
