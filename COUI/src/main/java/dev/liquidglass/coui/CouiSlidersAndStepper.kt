package dev.liquidglass.coui

import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import dev.liquidglass.coloros17.ColorOs17SettingsComponents
import dev.liquidglass.coloros17.ColorOs17SliderBinding

@Composable
fun CouiSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    max: Int = 100,
    enabled: Boolean = true,
    onValueChangeFinished: () -> Unit = {},
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiSeekBarHost(
        componentName = "COUISeekBar",
        className = "com.coui.appcompat.seekbar.COUISeekBar",
        value = value,
        max = max,
        enabled = enabled,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
    )
}

@Composable
fun CouiSectionSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    sections: Int = 5,
    enabled: Boolean = true,
    onValueChangeFinished: () -> Unit = {},
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiSeekBarHost(
        componentName = "COUISectionSeekBar",
        className = "com.coui.appcompat.seekbar.COUISectionSeekBar",
        value = value,
        max = sections,
        enabled = enabled,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
    )
}

@Composable
fun CouiIntentSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    max: Int = 100,
    enabled: Boolean = true,
    onValueChangeFinished: () -> Unit = {},
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiSeekBarHost(
        componentName = "COUIIntentSeekBar",
        className = "com.coui.appcompat.seekbar.COUIIntentSeekBar",
        value = value,
        max = max,
        enabled = enabled,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
    )
}

@Composable
fun CouiVerticalSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    max: Int = 100,
    enabled: Boolean = true,
    onValueChangeFinished: () -> Unit = {},
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiSeekBarHost(
        componentName = "COUIVerticalSeekBar",
        className = "com.coui.appcompat.seekbar.COUIVerticalSeekBar",
        value = value,
        max = max,
        enabled = enabled,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier,
        wrapWidth = true,
        unavailable = unavailable,
        onError = onError,
        onRelease = { session, view ->
            session.runOnUi { session.invokeMethod(view, "releaseAnim") }
        },
    )
}

@Composable
private fun CouiSeekBarHost(
    componentName: String,
    className: String,
    value: Int,
    max: Int,
    enabled: Boolean,
    onValueChange: (Int) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
    wrapWidth: Boolean = false,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
    onRelease: (ColorOs17SettingsComponents, View) -> Unit = { _, _ -> },
) {
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestOnFinished by rememberUpdatedState(onValueChangeFinished)
    val binding = remember {
        ColorOs17SliderBinding(
            onProgress = { latestOnValueChange(it) },
            onFinished = { latestOnFinished() },
        )
    }
    CouiNativeViewHost(
        componentName = componentName,
        modifier = modifier,
        wrapWidth = wrapWidth,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val bar = session.constructView(className)
                session.invokeMethod(bar, "setMax", max)
                session.invokeMethod(bar, "setProgress", value.coerceIn(0, max))
                bar.isEnabled = enabled
                session.bindListener(bar, "setOnSeekBarChangeListener") { method, args ->
                    when (method) {
                        "onStartTrackingTouch" -> binding.start()
                        "onProgressChanged" -> binding.change(args!![1] as Int, args[2] == true)
                        "onStopTrackingTouch" -> binding.stop()
                    }
                }
                bar
            }
        },
        update = { session, bar ->
            session.runOnUi {
                val safeMax = max.coerceAtLeast(1)
                if (session.invokeMethod(bar, "getMax") != safeMax) session.invokeMethod(bar, "setMax", safeMax)
                val clamped = value.coerceIn(0, safeMax)
                if (session.invokeMethod(bar, "getProgress") != clamped) {
                    session.invokeMethod(bar, "setProgress", clamped)
                }
                if (bar.isEnabled != enabled) bar.isEnabled = enabled
            }
        },
        onRelease = onRelease,
    )
}

@Composable
fun CouiStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = 10,
    step: Int = 1,
    enabled: Boolean = true,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val syncingRef = remember { object { var syncing = false } }
    CouiNativeViewHost(
        componentName = "COUIStepperView",
        modifier = modifier,
        wrapWidth = true,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val stepper = session.constructView("com.coui.appcompat.stepper.COUIStepperView")
                session.invokeMethod(stepper, "setMinimum", min)
                session.invokeMethod(stepper, "setMaximum", max)
                session.invokeMethod(stepper, "setUnit", step)
                session.invokeMethod(stepper, "setCurStep", value.coerceIn(min, max))
                stepper.isEnabled = enabled
                session.bindListener(stepper, "setOnStepChangeListener") { _, args ->
                    if (!syncingRef.syncing) {
                        val cur = args?.firstOrNull() as? Int ?: return@bindListener
                        latestOnValueChange(cur)
                    }
                }
                stepper
            }
        },
        update = { session, stepper ->
            session.runOnUi {
                syncingRef.syncing = true
                try {
                    if (session.invokeMethod(stepper, "getMinimum") != min) session.invokeMethod(stepper, "setMinimum", min)
                    if (session.invokeMethod(stepper, "getMaximum") != max) session.invokeMethod(stepper, "setMaximum", max)
                    if (session.invokeMethod(stepper, "getUnit") != step) session.invokeMethod(stepper, "setUnit", step)
                    val clamped = value.coerceIn(min, max)
                    if (session.invokeMethod(stepper, "getCurStep") != clamped) {
                        session.invokeMethod(stepper, "setCurStep", clamped)
                    }
                    if (stepper.isEnabled != enabled) stepper.isEnabled = enabled
                } finally {
                    syncingRef.syncing = false
                }
            }
        },
        onRelease = { session, stepper ->
            session.runOnUi { session.invokeMethod(stepper, "release") }
        },
    )
}
