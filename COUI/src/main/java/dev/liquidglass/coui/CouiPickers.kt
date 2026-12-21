package dev.liquidglass.coui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import java.util.Calendar

@Composable
fun CouiNumberPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    minValue: Int,
    maxValue: Int,
    modifier: Modifier = Modifier,
    displayedValues: List<String>? = null,
    wrapSelectorWheel: Boolean = true,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val syncRef = remember(CouiNativeTheme.session) {
        object {
            var syncing = false
            var lastDisplayed: List<String>? = null
        }
    }
    CouiNativeViewHost(
        componentName = "COUINumberPicker",
        modifier = modifier,
        wrapWidth = true,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val picker = session.constructView("com.coui.appcompat.picker.COUINumberPicker")
                session.invokeMethod(picker, "setMinValue", minValue)
                session.invokeMethod(picker, "setMaxValue", maxValue)
                session.invokeMethod(picker, "setValue", value.coerceIn(minValue, maxValue))
                session.invokeMethod(picker, "setWrapSelectorWheel", wrapSelectorWheel)
                session.bindListener(picker, "setOnValueChangedListener") { _, args ->
                    if (!syncRef.syncing) {
                        val newVal = args?.getOrNull(2) as? Int ?: return@bindListener
                        latestOnValueChange(newVal)
                    }
                }
                picker
            }
        },
        update = { session, picker ->
            session.runOnUi {
                syncRef.syncing = true
                try {
                    if (session.invokeMethod(picker, "getMinValue") != minValue) {
                        session.invokeMethod(picker, "setMinValue", minValue)
                    }
                    if (session.invokeMethod(picker, "getMaxValue") != maxValue) {
                        session.invokeMethod(picker, "setMaxValue", maxValue)
                    }
                    if (syncRef.lastDisplayed != displayedValues) {
                        session.invokeMethod(picker, "setDisplayedValues", displayedValues?.toTypedArray())
                        syncRef.lastDisplayed = displayedValues
                    }
                    session.invokeMethod(picker, "setWrapSelectorWheel", wrapSelectorWheel)
                    val clamped = value.coerceIn(minValue, maxValue)
                    if (session.invokeMethod(picker, "getValue") != clamped) {
                        session.invokeMethod(picker, "setValue", clamped)
                    }
                } finally {
                    syncRef.syncing = false
                }
            }
        },
    )
}

@Composable
fun CouiDatePicker(
    year: Int,
    month: Int,
    dayOfMonth: Int,
    onDateChanged: (year: Int, month: Int, dayOfMonth: Int) -> Unit,
    modifier: Modifier = Modifier,
    minDateMillis: Long? = null,
    maxDateMillis: Long? = null,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiDatePickerHost(
        componentName = "COUIDatePicker",
        className = "com.coui.appcompat.picker.COUIDatePicker",
        year = year,
        month = month,
        dayOfMonth = dayOfMonth,
        minDateMillis = minDateMillis,
        maxDateMillis = maxDateMillis,
        onDateChanged = onDateChanged,
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
    )
}

@Composable
fun CouiLunarDatePicker(
    year: Int,
    month: Int,
    dayOfMonth: Int,
    onDateChanged: (year: Int, month: Int, dayOfMonth: Int) -> Unit,
    modifier: Modifier = Modifier,
    minDateMillis: Long? = null,
    maxDateMillis: Long? = null,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiDatePickerHost(
        componentName = "COUILunarDatePicker",
        className = "com.coui.appcompat.picker.COUILunarDatePicker",
        year = year,
        month = month,
        dayOfMonth = dayOfMonth,
        minDateMillis = minDateMillis,
        maxDateMillis = maxDateMillis,
        onDateChanged = onDateChanged,
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
    )
}

@Composable
private fun CouiDatePickerHost(
    componentName: String,
    className: String,
    year: Int,
    month: Int,
    dayOfMonth: Int,
    minDateMillis: Long?,
    maxDateMillis: Long?,
    onDateChanged: (year: Int, month: Int, dayOfMonth: Int) -> Unit,
    modifier: Modifier = Modifier,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnDateChanged by rememberUpdatedState(onDateChanged)
    val syncRef = remember { object { var syncing = false } }
    CouiNativeViewHost(
        componentName = componentName,
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val picker = session.constructView(className)
                session.invokeMethod(picker, "init", year, month, dayOfMonth, null)
                session.bindListener(picker, "setOnDateChangedListener") { _, args ->
                    if (!syncRef.syncing && args != null && args.size >= 4) {
                        val y = args[1] as? Int ?: return@bindListener
                        val m = args[2] as? Int ?: return@bindListener
                        val d = args[3] as? Int ?: return@bindListener
                        latestOnDateChanged(y, m, d)
                    }
                }
                picker
            }
        },
        update = { session, picker ->
            session.runOnUi {
                syncRef.syncing = true
                try {
                    if (minDateMillis != null) session.invokeMethod(picker, "setMinDate", minDateMillis)
                    if (maxDateMillis != null) session.invokeMethod(picker, "setMaxDate", maxDateMillis)
                    val curY = session.invokeMethod(picker, "getYear") as? Int
                    val curM = session.invokeMethod(picker, "getMonth") as? Int
                    val curD = session.invokeMethod(picker, "getDayOfMonth") as? Int
                    if (curY != year || curM != month || curD != dayOfMonth) {
                        session.invokeMethod(picker, "init", year, month, dayOfMonth, null)
                    }
                } finally {
                    syncRef.syncing = false
                }
            }
        },
    )
}

@Composable
fun CouiTimePicker(
    initialTimeMillis: Long,
    onTimeChanged: (Long) -> Unit,
    modifier: Modifier = Modifier,
    minuteStepFive: Boolean = false,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnTimeChanged by rememberUpdatedState(onTimeChanged)
    val syncRef = remember(CouiNativeTheme.session) { object { var lastMillis = initialTimeMillis } }
    CouiNativeViewHost(
        componentName = "COUITimePicker",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val picker = session.constructView("com.coui.appcompat.picker.COUITimePicker")
                val cal = Calendar.getInstance().apply { timeInMillis = initialTimeMillis }
                session.invokeMethod(picker, "setTimePicker", cal)
                if (minuteStepFive) session.invokeMethod(picker, "setMinuteStepToFive")
                session.bindListener(picker, "setOnTimeChangeListener") { _, args ->
                    val updated = args?.getOrNull(1) as? Calendar ?: return@bindListener
                    syncRef.lastMillis = updated.timeInMillis
                    latestOnTimeChanged(updated.timeInMillis)
                }
                picker
            }
        },
        update = { session, picker ->
            session.runOnUi {
                if (syncRef.lastMillis != initialTimeMillis) {
                    syncRef.lastMillis = initialTimeMillis
                    val cal = Calendar.getInstance().apply { timeInMillis = initialTimeMillis }
                    session.invokeMethod(picker, "setTimePicker", cal)
                }
            }
        },
    )
}

@Composable
fun CouiTimeLimitPicker(
    hour: Int,
    minute: Int,
    onTimeChanged: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier,
    is24Hour: Boolean = true,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnTimeChanged by rememberUpdatedState(onTimeChanged)
    val syncRef = remember { object { var syncing = false } }
    CouiNativeViewHost(
        componentName = "COUITimeLimitPicker",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val picker = session.constructView("com.coui.appcompat.picker.COUITimeLimitPicker")
                session.invokeMethod(picker, "setIs24HourView", java.lang.Boolean.valueOf(is24Hour))
                session.invokeMethod(picker, "setCurrentHour", Integer.valueOf(hour))
                session.invokeMethod(picker, "setCurrentMinute", Integer.valueOf(minute))
                session.bindListener(picker, "setOnTimeChangedListener") { _, args ->
                    if (!syncRef.syncing && args != null && args.size >= 3) {
                        val h = args[1] as? Int ?: return@bindListener
                        val m = args[2] as? Int ?: return@bindListener
                        latestOnTimeChanged(h, m)
                    }
                }
                picker
            }
        },
        update = { session, picker ->
            session.runOnUi {
                syncRef.syncing = true
                try {
                    session.invokeMethod(picker, "setIs24HourView", java.lang.Boolean.valueOf(is24Hour))
                    val curH = session.invokeMethod(picker, "getCurrentHour") as? Int
                    val curM = session.invokeMethod(picker, "getCurrentMinute") as? Int
                    if (curH != hour || curM != minute) {
                        session.invokeMethod(picker, "setCurrentData", Integer.valueOf(hour), Integer.valueOf(minute))
                    }
                } finally {
                    syncRef.syncing = false
                }
            }
        },
    )
}
