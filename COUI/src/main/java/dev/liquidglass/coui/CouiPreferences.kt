package dev.liquidglass.coui

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.liquidglass.coloros17.ColorOs17SettingsComponents
import dev.liquidglass.coloros17.InflatedPreference

enum class CouiCardPosition(val nativeValue: Int) {
    None(0),
    Head(1),
    Middle(2),
    Tail(3),
    Full(4),
    ;

    companion object {
        fun forIndex(index: Int, count: Int): CouiCardPosition = when {
            count <= 1 -> Full
            index == 0 -> Head
            index == count - 1 -> Tail
            else -> Middle
        }
    }
}

@Composable
fun CouiPreferenceCategory(
    title: String,
    modifier: Modifier = Modifier,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiPreferenceHost(
        componentName = "COUIPreferenceCategory",
        className = "com.coui.appcompat.preference.COUIPreferenceCategory",
        modifier = modifier,
        cardPosition = null,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            session.invokeMethod(pref, "setTitle", title as CharSequence)
        },
        update = { session, pref ->
            session.invokeMethod(pref, "setTitle", title as CharSequence)
        },
    )
}

@Composable
fun CouiPreference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    assignment: String? = null,
    enabled: Boolean = true,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    onClick: () -> Unit = {},
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnClick by rememberUpdatedState(onClick)
    CouiPreferenceHost(
        componentName = "COUIPreference",
        className = "com.coui.appcompat.preference.COUIPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, assignment, enabled)
        },
        update = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, assignment, enabled)
        },
        onClick = { _, _ -> latestOnClick() },
    )
}

@Composable
fun CouiJumpPreference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    assignment: String? = null,
    enabled: Boolean = true,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    onClick: () -> Unit = {},
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnClick by rememberUpdatedState(onClick)
    CouiPreferenceHost(
        componentName = "COUIJumpPreference",
        className = "com.coui.appcompat.preference.COUIJumpPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, assignment, enabled)
        },
        update = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, assignment, enabled)
        },
        onClick = { _, _ -> latestOnClick() },
    )
}

@Composable
fun CouiSwitchPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    assignment: String? = null,
    enabled: Boolean = true,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val latestChecked by rememberUpdatedState(checked)
    val syncRef = remember { object { var syncing = false } }
    CouiPreferenceHost(
        componentName = "COUISwitchPreference",
        className = "com.coui.appcompat.preference.COUISwitchPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            syncRef.syncing = true
            try {
                applyStandardPreferenceFields(session, pref, title, summary, assignment, enabled)
                session.invokeMethod(pref, "setChecked", checked)
            } finally {
                syncRef.syncing = false
            }
        },
        update = { session, pref ->
            syncRef.syncing = true
            try {
                applyStandardPreferenceFields(session, pref, title, summary, assignment, enabled)
                if (session.invokeMethod(pref, "isChecked") != checked) {
                    session.invokeMethod(pref, "setChecked", checked)
                }
            } finally {
                syncRef.syncing = false
            }
        },
        onPreferenceChange = { _, newValue ->
            val next = newValue as? Boolean ?: return@CouiPreferenceHost
            if (!syncRef.syncing && next != latestChecked) {
                latestOnCheckedChange(next)
            }
        },
        onClick = { session, pref ->
            if (enabled) {
                session.invokeMethod(pref, "performClick")
                val next = session.invokeMethod(pref, "isChecked") == true
                if (next != latestChecked) {
                    latestOnCheckedChange(next)
                }
            }
        },
    )
}

@Composable
fun CouiSwitchLoadingPreference(
    title: String,
    checked: Boolean,
    loading: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val latestChecked by rememberUpdatedState(checked)
    val syncRef = remember { object { var syncing = false } }
    CouiPreferenceHost(
        componentName = "COUISwitchLoadingPreference",
        className = "com.coui.appcompat.preference.COUISwitchLoadingPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            syncRef.syncing = true
            try {
                applyStandardPreferenceFields(session, pref, title, summary, null, enabled)
                session.invokeMethod(pref, "setChecked", checked)
            } finally {
                syncRef.syncing = false
            }
        },
        update = { session, pref ->
            syncRef.syncing = true
            try {
                applyStandardPreferenceFields(session, pref, title, summary, null, enabled)
                if (session.invokeMethod(pref, "isChecked") != checked) {
                    session.invokeMethod(pref, "setChecked", checked)
                }
                if (loading) {
                    session.invokeMethod(pref, "startLoading")
                } else {
                    session.invokeMethod(pref, "stopLoading")
                }
            } finally {
                syncRef.syncing = false
            }
        },
        onPreferenceChange = { _, newValue ->
            val next = newValue as? Boolean ?: return@CouiPreferenceHost
            if (!syncRef.syncing && next != latestChecked) {
                latestOnCheckedChange(next)
            }
        },
        onClick = { session, pref ->
            if (enabled && !loading) {
                session.invokeMethod(pref, "performClick")
                val next = session.invokeMethod(pref, "isChecked") == true
                if (next != latestChecked) {
                    latestOnCheckedChange(next)
                }
            }
        },
    )
}

@Composable
fun CouiSwitchWithDividerPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onMainClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val latestOnMainClick by rememberUpdatedState(onMainClick)
    val latestChecked by rememberUpdatedState(checked)
    val syncRef = remember { object { var syncing = false } }
    CouiPreferenceHost(
        componentName = "COUISwitchWithDividerPreference",
        className = "com.coui.appcompat.preference.COUISwitchWithDividerPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            syncRef.syncing = true
            try {
                applyStandardPreferenceFields(session, pref, title, summary, null, enabled)
                session.invokeMethod(pref, "setChecked", checked)
                session.bindListener(pref, "setOnMainLayoutListener") { _, _ -> latestOnMainClick() }
            } finally {
                syncRef.syncing = false
            }
        },
        update = { session, pref ->
            syncRef.syncing = true
            try {
                applyStandardPreferenceFields(session, pref, title, summary, null, enabled)
                if (session.invokeMethod(pref, "isChecked") != checked) {
                    session.invokeMethod(pref, "setChecked", checked)
                }
            } finally {
                syncRef.syncing = false
            }
        },
        onPreferenceChange = { _, newValue ->
            val next = newValue as? Boolean ?: return@CouiPreferenceHost
            if (!syncRef.syncing && next != latestChecked) {
                latestOnCheckedChange(next)
            }
        },
        onClick = { session, pref ->
            if (enabled) {
                session.invokeMethod(pref, "performClick")
                val next = session.invokeMethod(pref, "isChecked") == true
                if (next != latestChecked) {
                    latestOnCheckedChange(next)
                }
            }
        },
    )
}

@Composable
fun CouiCheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    assignment: String? = null,
    enabled: Boolean = true,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnCheckedChange by rememberUpdatedState(onCheckedChange)
    CouiPreferenceHost(
        componentName = "COUICheckBoxPreference",
        className = "com.coui.appcompat.preference.COUICheckBoxPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, assignment, enabled)
            session.invokeMethod(pref, "setChecked", checked)
        },
        update = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, assignment, enabled)
            if (session.invokeMethod(pref, "isChecked") != checked) {
                session.invokeMethod(pref, "setChecked", checked)
            }
        },
        onClick = { session, pref ->
            if (enabled) {
                session.invokeMethod(pref, "performClick")
                latestOnCheckedChange(session.invokeMethod(pref, "isChecked") == true)
            }
        },
    )
}

@Composable
fun CouiMarkPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    assignment: String? = null,
    enabled: Boolean = true,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnCheckedChange by rememberUpdatedState(onCheckedChange)
    CouiPreferenceHost(
        componentName = "COUIMarkPreference",
        className = "com.coui.appcompat.preference.COUIMarkPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, assignment, enabled)
            session.invokeMethod(pref, "setChecked", checked)
        },
        update = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, assignment, enabled)
            if (session.invokeMethod(pref, "isChecked") != checked) {
                session.invokeMethod(pref, "setChecked", checked)
            }
        },
        onClick = { session, pref ->
            if (enabled) {
                session.invokeMethod(pref, "performClick")
                latestOnCheckedChange(session.invokeMethod(pref, "isChecked") == true)
            }
        },
    )
}

@Composable
fun CouiStepperPreference(
    title: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = 10,
    step: Int = 1,
    summary: String? = null,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val syncRef = remember { object { var syncing = false } }
    CouiPreferenceHost(
        componentName = "COUIStepperPreference",
        className = "com.coui.appcompat.preference.COUIStepperPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, null, true)
            session.invokeMethod(pref, "setMinimum", min)
            session.invokeMethod(pref, "setMaximum", max)
            session.invokeMethod(pref, "setUnit", step)
            session.invokeMethod(pref, "setCurStep", value.coerceIn(min, max))
            session.bindListener(pref, "setOnStepChangeListener") { _, args ->
                if (!syncRef.syncing) {
                    val cur = args?.firstOrNull() as? Int ?: return@bindListener
                    latestOnValueChange(cur)
                }
            }
        },
        update = { session, pref ->
            syncRef.syncing = true
            try {
                applyStandardPreferenceFields(session, pref, title, summary, null, true)
                if (session.invokeMethod(pref, "getMinimum") != min) session.invokeMethod(pref, "setMinimum", min)
                if (session.invokeMethod(pref, "getMaximum") != max) session.invokeMethod(pref, "setMaximum", max)
                if (session.invokeMethod(pref, "getUnit") != step) session.invokeMethod(pref, "setUnit", step)
                val clamped = value.coerceIn(min, max)
                if (session.invokeMethod(pref, "getCurStep") != clamped) {
                    session.invokeMethod(pref, "setCurStep", clamped)
                }
            } finally {
                syncRef.syncing = false
            }
        },
    )
}

@Composable
fun CouiButtonPreference(
    title: String,
    buttonText: String,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnButtonClick by rememberUpdatedState(onButtonClick)
    CouiPreferenceHost(
        componentName = "COUIButtonPreference",
        className = "com.coui.appcompat.preference.COUIButtonPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, null, true)
            session.invokeMethod(pref, "setBtnText", buttonText as CharSequence)
            session.bindListener(pref, "setOnButtonClickListener") { _, _ -> latestOnButtonClick() }
        },
        update = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, null, true)
            session.invokeMethod(pref, "setBtnText", buttonText as CharSequence)
        },
    )
}

@Composable
fun CouiInputPreference(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String = "",
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val syncRef = remember(CouiNativeTheme.session) {
        object {
            var syncing = false
            var attached = false
        }
    }
    CouiPreferenceHost(
        componentName = "COUIInputPreference",
        className = "com.coui.appcompat.preference.COUIInputPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, null, null, true)
            session.invokeMethod(pref, "setHint", hint as CharSequence)
            session.invokeMethod(pref, "setContent", value as CharSequence)
        },
        update = { session, pref ->
            syncRef.syncing = true
            try {
                applyStandardPreferenceFields(session, pref, title, null, null, true)
                session.invokeMethod(pref, "setHint", hint as CharSequence)
                val edit = session.invokeMethod(pref, "getEditText") as? EditText
                if (edit != null) {
                    if (!syncRef.attached) {
                        edit.addTextChangedListener(object : TextWatcher {
                            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                            override fun afterTextChanged(s: Editable?) {
                                if (!syncRef.syncing) latestOnValueChange(s?.toString().orEmpty())
                            }
                        })
                        syncRef.attached = true
                    }
                    if (edit.text?.toString() != value) {
                        edit.setText(value)
                        edit.setSelection(value.length)
                    }
                }
            } finally {
                syncRef.syncing = false
            }
        },
    )
}

@Composable
fun CouiListPreference(
    title: String,
    entries: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    assignment: String? = entries.getOrNull(selectedIndex),
    blurBackground: Boolean = true,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    var open by remember { mutableStateOf(false) }
    CouiPreferenceHost(
        componentName = "COUIListPreference",
        className = "com.coui.appcompat.preference.COUIListPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, assignment, true)
            val arr = entries.toTypedArray<CharSequence>()
            session.invokeMethod(pref, "setEntries", arr)
            session.invokeMethod(pref, "setEntryValues", arr)
            if (selectedIndex in entries.indices) session.invokeMethod(pref, "setValueIndex", selectedIndex)
        },
        update = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, assignment, true)
            val arr = entries.toTypedArray<CharSequence>()
            session.invokeMethod(pref, "setEntries", arr)
            session.invokeMethod(pref, "setEntryValues", arr)
            if (selectedIndex in entries.indices) session.invokeMethod(pref, "setValueIndex", selectedIndex)
        },
        onClick = { _, _ -> open = true },
    )
    CouiSingleChoiceDialog(
        visible = open,
        title = title,
        items = entries,
        selectedIndex = selectedIndex,
        blurBackground = blurBackground,
        onSelected = {
            onSelected(it)
            open = false
        },
        onDismissRequest = { open = false },
        onError = onError,
    )
}

@Composable
fun CouiMultiSelectListPreference(
    title: String,
    entries: List<String>,
    selectedIndices: Set<Int>,
    onSelectionChange: (Set<Int>) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    assignment: String? = null,
    blurBackground: Boolean = true,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    var open by remember { mutableStateOf(false) }
    CouiPreferenceHost(
        componentName = "COUIMultiSelectListPreference",
        className = "com.coui.appcompat.preference.COUIMultiSelectListPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, assignment, true)
            val arr = entries.toTypedArray<CharSequence>()
            session.invokeMethod(pref, "setEntries", arr)
            session.invokeMethod(pref, "setEntryValues", arr)
        },
        update = { session, pref ->
            applyStandardPreferenceFields(session, pref, title, summary, assignment, true)
            val arr = entries.toTypedArray<CharSequence>()
            session.invokeMethod(pref, "setEntries", arr)
            session.invokeMethod(pref, "setEntryValues", arr)
        },
        onClick = { _, _ -> open = true },
    )
    CouiMultiChoiceDialog(
        visible = open,
        title = title,
        items = entries,
        selectedIndices = selectedIndices,
        blurBackground = blurBackground,
        onSelectionChange = onSelectionChange,
        onConfirm = {
            onSelectionChange(it)
            open = false
        },
        onDismissRequest = { open = false },
        onError = onError,
    )
}

@Composable
fun CouiMenuPreference(
    title: String,
    entries: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    assignment: String? = entries.getOrNull(selectedIndex),
    blurBackground: Boolean = true,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnSelected by rememberUpdatedState(onSelected)
    val latestEntries by rememberUpdatedState(entries)
    val cache = remember(CouiNativeTheme.session) {
        object {
            var lastEntries: List<String>? = null
            var syncing = false
        }
    }
    CouiPreferenceHost(
        componentName = "COUIMenuPreference",
        className = "com.coui.appcompat.preference.COUIMenuPreference",
        modifier = modifier,
        cardPosition = cardPosition.nativeValue,
        unavailable = unavailable,
        onError = onError,
        configure = { session, pref ->
            cache.syncing = true
            try {
                applyStandardPreferenceFields(session, pref, title, summary, assignment, true)
                val arr = entries.toTypedArray<CharSequence>()
                session.invokeMethod(pref, "setEntries", arr)
                session.invokeMethod(pref, "setEntryValues", arr)
                cache.lastEntries = entries
                session.invokeMethod(pref, "setUseBackgroundBlur", blurBackground)
                if (selectedIndex in entries.indices) {
                    session.invokeMethod(pref, "setValue", entries[selectedIndex])
                }
            } finally {
                cache.syncing = false
            }
        },
        update = { session, pref ->
            cache.syncing = true
            try {
                applyStandardPreferenceFields(session, pref, title, summary, assignment, true)
                if (cache.lastEntries != entries) {
                    val arr = entries.toTypedArray<CharSequence>()
                    session.invokeMethod(pref, "setEntries", arr)
                    session.invokeMethod(pref, "setEntryValues", arr)
                    cache.lastEntries = entries
                }
                session.invokeMethod(pref, "setUseBackgroundBlur", blurBackground)
                if (selectedIndex in entries.indices) {
                    val target = entries[selectedIndex]
                    if (session.invokeMethod(pref, "getValue") != target) {
                        session.invokeMethod(pref, "setValue", target)
                    }
                }
            } finally {
                cache.syncing = false
            }
        },
        onPreferenceChange = { _, newValue ->
            if (!cache.syncing) {
                val str = newValue?.toString() ?: return@CouiPreferenceHost
                val idx = latestEntries.indexOf(str)
                if (idx >= 0) latestOnSelected(idx)
            }
        },
        onClick = null,
    )
}

@Composable
private fun CouiPreferenceHost(
    componentName: String,
    className: String,
    modifier: Modifier = Modifier,
    cardPosition: Int? = CouiCardPosition.Full.nativeValue,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
    configure: (ColorOs17SettingsComponents, Any) -> Unit,
    update: (ColorOs17SettingsComponents, Any) -> Unit,
    onPreferenceChange: ((ColorOs17SettingsComponents, Any?) -> Unit)? = null,
    onClick: ((ColorOs17SettingsComponents, Any) -> Unit)? = null,
) {
    val latestConfigure by rememberUpdatedState(configure)
    val latestUpdate by rememberUpdatedState(update)
    val latestOnChange by rememberUpdatedState(onPreferenceChange)
    val latestOnClick by rememberUpdatedState(onClick)
    val holderRef = remember(CouiNativeTheme.session) { object { var inflated: InflatedPreference? = null } }
    CouiNativeViewHost(
        componentName = componentName,
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val clickFn = latestOnClick
                val changeFn = latestOnChange
                val inflated = session.inflatePreference(
                    className = className,
                    configure = { pref -> latestConfigure(session, pref) },
                    onClick = if (clickFn != null) ({ pref -> clickFn(session, pref) }) else null,
                    cardPosition = cardPosition,
                    onPreferenceChange = if (changeFn != null) ({ _, next -> changeFn(session, next) }) else null,
                )
                holderRef.inflated = inflated
                inflated.view
            }
        },
        update = { session, _ ->
            session.runOnUi {
                val inflated = holderRef.inflated ?: return@runOnUi
                inflated.cardPosition = cardPosition
                latestUpdate(session, inflated.preference)
                inflated.rebind()
            }
        },
    )
}

private fun applyStandardPreferenceFields(
    session: ColorOs17SettingsComponents,
    pref: Any,
    title: String,
    summary: String?,
    assignment: String?,
    enabled: Boolean,
) {
    session.invokeMethod(pref, "setTitle", title as CharSequence)
    session.invokeMethod(pref, "setSummary", (summary ?: "") as CharSequence)
    session.invokeMethod(pref, "setEnabled", enabled)
    if (assignment != null) {
        runCatching { session.invokeMethod(pref, "setAssignment", assignment as CharSequence) }
    }
}
