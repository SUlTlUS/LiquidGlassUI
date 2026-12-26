package com.example.liquidglassapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.liquidglass.ios27.Ios27ListSection
import dev.liquidglass.ios27.Ios27PageContent
import dev.liquidglass.ios27.LocalIos27ListTypography

/**
 * Secondary host Activity using SecondaryPageScaffold so the system provides
 * native Activity transitions and Predictive Back gestures.
 */
class DetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.isForceDarkAllowed = false
        setContent {
            val dark = isSystemInDarkTheme()
            AppAppearanceHost(this) {
                CompositionLocalProvider(LocalIos27ListTypography provides AppListTypography) {
                    AppPageTheme(dark) {
                        ConfigureSystemBars(this, dark)
                        DetailScreen(dark = dark, onBack = { finish() })
                    }
                }
            }
        }
    }

    companion object {
        fun createIntent(context: Context): Intent = Intent(context, DetailActivity::class.java)
    }
}

@Composable
private fun DetailScreen(dark: Boolean, onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scrollState = rememberScrollState()
    var settings by remember { mutableStateOf(AppPreferences.load(context)) }
    var intensity by remember(settings.intensity) { mutableFloatStateOf(settings.intensity) }
    var cornerScale by remember(settings.cornerScale) { mutableFloatStateOf(settings.cornerScale) }

    fun saveSettings(value: TemplateSettings) {
        settings = value
        AppPreferences.save(context, value)
    }

    SecondaryPageScaffold(
        title = stringResource(R.string.detail_page_title),
        scrollState = scrollState,
        dark = dark,
        onBack = onBack,
    ) { topPadding ->
        Ios27PageContent(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = topPadding, bottom = 32.dp),
        ) {
            Spacer(Modifier.height(10.dp))
            Ios27ListSection(title = stringResource(R.string.section_switches)) {
                TemplateListRows(listOf(0, 1)) { row ->
                    when (row) {
                        0 -> TemplateSwitchRow(
                            title = stringResource(R.string.row_enable_feature),
                            checked = settings.enabled,
                            onCheckedChange = { saveSettings(settings.copy(enabled = it)) },
                        )
                        else -> TemplateSwitchRow(
                            title = stringResource(R.string.row_compact_mode),
                            checked = settings.compactMode,
                            onCheckedChange = { saveSettings(settings.copy(compactMode = it)) },
                        )
                    }
                }
            }
            Ios27ListSection(title = stringResource(R.string.section_sliders)) {
                TemplateListRows(listOf(0, 1)) { row ->
                    when (row) {
                        0 -> TemplateSlider(
                            title = stringResource(R.string.slider_intensity),
                            value = intensity,
                            defaultValue = 0.5f,
                            onValueChange = { intensity = it },
                            onValueChangeFinished = { saveSettings(settings.copy(intensity = intensity)) },
                            onReset = {
                                intensity = 0.5f
                                saveSettings(settings.copy(intensity = 0.5f))
                            },
                        )
                        else -> TemplateSlider(
                            title = stringResource(R.string.slider_corner_scale),
                            value = cornerScale,
                            defaultValue = 1f,
                            onValueChange = { cornerScale = it },
                            onValueChangeFinished = { saveSettings(settings.copy(cornerScale = cornerScale)) },
                            onReset = {
                                cornerScale = 1f
                                saveSettings(settings.copy(cornerScale = 1f))
                            },
                        )
                    }
                }
            }
        }
    }
}
