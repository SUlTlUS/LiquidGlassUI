package dev.liquidglass.coui

import android.content.res.ColorStateList
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import kotlin.math.abs

@Composable
fun CouiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    singleLine: Boolean = true,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val syncRef = remember { object { var syncing = false } }
    CouiNativeViewHost(
        componentName = "COUIEditText",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val edit = session.constructView("com.coui.appcompat.edittext.COUIEditText") as EditText
                edit.setText(value)
                edit.hint = placeholder
                edit.isEnabled = enabled
                edit.isSingleLine = singleLine
                edit.addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                    override fun afterTextChanged(s: Editable?) {
                        if (!syncRef.syncing) latestOnValueChange(s?.toString().orEmpty())
                    }
                })
                edit
            }
        },
        update = { session, edit ->
            session.runOnUi {
                syncRef.syncing = true
                try {
                    if (edit.text?.toString() != value) {
                        edit.setText(value)
                        edit.setSelection(value.length)
                    }
                    if (edit.hint?.toString() != placeholder) edit.hint = placeholder
                    if (edit.isEnabled != enabled) edit.isEnabled = enabled
                    edit.isSingleLine = singleLine
                } finally {
                    syncRef.syncing = false
                }
            }
        },
    )
}

@Composable
fun CouiInputView(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    placeholder: String = "",
    maxCount: Int? = null,
    enableInputCount: Boolean = maxCount != null,
    enablePassword: Boolean = false,
    enabled: Boolean = true,
    cardStyle: Boolean = false,
    multiLine: Boolean = false,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val className = when {
        multiLine -> "com.coui.appcompat.edittext.COUICardMultiInputView"
        cardStyle -> "com.coui.appcompat.edittext.COUICardSingleInputView"
        else -> "com.coui.appcompat.edittext.COUIInputView"
    }
    val syncRef = remember { object { var syncing = false } }
    CouiNativeViewHost(
        componentName = className.substringAfterLast('.'),
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val input = session.constructView(className)
                val edit = session.invokeMethod(input, "getEditText") as EditText
                edit.setText(value)
                edit.addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                    override fun afterTextChanged(s: Editable?) {
                        if (!syncRef.syncing) latestOnValueChange(s?.toString().orEmpty())
                    }
                })
                input
            }
        },
        update = { session, input ->
            session.runOnUi {
                syncRef.syncing = true
                try {
                    session.invokeMethod(input, "setHint", placeholder as CharSequence)
                    if (!multiLine) {
                        if (title != null) session.invokeMethod(input, "setTitle", title as CharSequence)
                        session.invokeMethod(input, "setEnableInputCount", enableInputCount)
                        session.invokeMethod(input, "setEnablePassword", enablePassword)
                    }
                    if (maxCount != null) session.invokeMethod(input, "setMaxCount", maxCount)
                    if (input.isEnabled != enabled) input.isEnabled = enabled
                    val edit = session.invokeMethod(input, "getEditText") as EditText
                    if (edit.text?.toString() != value) {
                        edit.setText(value)
                        edit.setSelection(value.length)
                    }
                } finally {
                    syncRef.syncing = false
                }
            }
        },
    )
}

@Composable
fun CouiCodeInput(
    onComplete: (String) -> Unit,
    modifier: Modifier = Modifier,
    onInput: () -> Unit = {},
    clearTrigger: Int = 0,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnComplete by rememberUpdatedState(onComplete)
    val latestOnInput by rememberUpdatedState(onInput)
    val triggerRef = remember { object { var lastTrigger = clearTrigger } }
    CouiNativeViewHost(
        componentName = "COUICodeInputView",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val code = session.constructView("com.coui.appcompat.edittext.COUICodeInputView")
                session.bindListener(code, "setOnInputListener") { method, args ->
                    when (method) {
                        "onInput" -> latestOnInput()
                        "onSuccess" -> latestOnComplete(args?.firstOrNull()?.toString().orEmpty())
                    }
                }
                code
            }
        },
        update = { session, code ->
            session.runOnUi {
                if (triggerRef.lastTrigger != clearTrigger) {
                    triggerRef.lastTrigger = clearTrigger
                    session.invokeMethod(code, "clearAll")
                }
            }
        },
    )
}

@Composable
fun CouiSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    editState: Boolean = false,
    onStateChange: (Boolean) -> Unit = {},
    noMaterialInContent: Boolean = true,
    noShadowInNormalState: Boolean = true,
    materialProgress: Float = 0f,
    backgroundColor: Int? = null,
    functionalButtonText: String? = null,
    onSearch: ((String) -> Unit)? = null,
    onCancelClick: (() -> Unit)? = null,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnQueryChange by rememberUpdatedState(onQueryChange)
    val latestOnStateChange by rememberUpdatedState(onStateChange)
    val latestOnSearch by rememberUpdatedState(onSearch)
    val latestOnCancelClick by rememberUpdatedState(onCancelClick)
    val clampedProgress = materialProgress.coerceIn(0f, 1f)
    val effectiveNoMaterial = noMaterialInContent && clampedProgress < 0.995f
    val effectiveNoShadow = noShadowInNormalState && clampedProgress < 0.995f
    val targetMaterial = if (noMaterialInContent) clampedProgress else 1f
    val targetShadow = if (noShadowInNormalState) clampedProgress else 1f
    val syncRef = remember(CouiNativeTheme.session) {
        object {
            var syncing = false
            var lastAppliedEditState = editState
            var lastEffectiveNoMaterial = effectiveNoMaterial
            var lastEffectiveNoShadow = effectiveNoShadow
            var lastTargetMaterial = targetMaterial
            var lastTargetShadow = targetShadow
            var lastBackgroundColor: Int? = backgroundColor
        }
    }
    CouiNativeViewHost(
        componentName = "COUISearchBar",
        modifier = modifier,
        heightPx = { session ->
            val fallback = (52f * session.context.resources.displayMetrics.density).toInt()
            session.resolveDimensionPx("coui_search_bar_height", fallback)
        },
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val bar = session.constructView("com.coui.appcompat.searchview.COUISearchBar")
                session.invokeMethod(bar, "setNoMaterialInContent", effectiveNoMaterial)
                session.invokeMethod(bar, "setNoShadowInNormalState", effectiveNoShadow)
                if (backgroundColor != null) {
                    session.invokeMethod(bar, "setSearchBackgroundColor", ColorStateList.valueOf(backgroundColor))
                }
                val edit = session.invokeMethod(bar, "getSearchEditText") as EditText
                edit.setText(query)
                edit.hint = placeholder
                edit.addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                    override fun afterTextChanged(s: Editable?) {
                        if (!syncRef.syncing) latestOnQueryChange(s?.toString().orEmpty())
                    }
                })
                edit.setOnEditorActionListener { _, actionId, _ ->
                    if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                        latestOnSearch?.invoke(edit.text?.toString().orEmpty())
                        session.invokeMethod(bar, "openSoftInput", false)
                        true
                    } else {
                        false
                    }
                }
                bar.setOnClickListener {
                    val currentState = session.invokeMethod(bar, "getSearchState") as? Int ?: 0
                    if (currentState == 0) {
                        session.invokeMethod(bar, "changeState", 1, true)
                    }
                }
                val functionalButton = session.invokeMethod(bar, "getFunctionalButton") as? View
                if (functionalButtonText != null && functionalButton is TextView) {
                    functionalButton.text = functionalButtonText
                }
                functionalButton?.setOnClickListener {
                    latestOnCancelClick?.invoke()
                    val currentState = session.invokeMethod(bar, "getSearchState") as? Int ?: 0
                    if (currentState == 1) {
                        session.invokeMethod(bar, "changeState", 0, true)
                    }
                }
                bar.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                    val state = session.invokeMethod(bar, "getSearchState") as? Int ?: 0
                    val animating = session.invokeMethod(bar, "isStateChangedAnimRunning") as? Boolean ?: false
                    if (state == 0 && !animating && syncRef.lastEffectiveNoMaterial && syncRef.lastTargetMaterial > 0f) {
                        session.invokeMethod(bar, "updateMaterial", syncRef.lastTargetMaterial)
                        if (syncRef.lastEffectiveNoShadow) {
                            session.invokeMethod(bar, "updateDropShadow", syncRef.lastTargetShadow)
                        }
                    }
                }
                session.bindListener(bar, "addOnStateChangeListener") { _, args ->
                    if (!syncRef.syncing) {
                        val newState = args?.getOrNull(1) as? Int ?: 0
                        latestOnStateChange(newState == 1)
                    }
                }
                if (editState) {
                    session.invokeMethod(bar, "changeState", 1, false)
                } else {
                    session.invokeMethod(bar, "updateMaterial", targetMaterial)
                    session.invokeMethod(bar, "updateDropShadow", targetShadow)
                }
                syncRef.lastAppliedEditState = editState
                syncRef.lastEffectiveNoMaterial = effectiveNoMaterial
                syncRef.lastEffectiveNoShadow = effectiveNoShadow
                syncRef.lastTargetMaterial = targetMaterial
                syncRef.lastTargetShadow = targetShadow
                syncRef.lastBackgroundColor = backgroundColor
                bar
            }
        },
        update = { session, bar ->
            session.runOnUi {
                syncRef.syncing = true
                try {
                    val edit = session.invokeMethod(bar, "getSearchEditText") as EditText
                    if (edit.text?.toString() != query) {
                        edit.setText(query)
                        edit.setSelection(query.length)
                    }
                    if (edit.hint?.toString() != placeholder) edit.hint = placeholder
                    if (functionalButtonText != null) {
                        val functionalButton = session.invokeMethod(bar, "getFunctionalButton") as? TextView
                        if (functionalButton != null && functionalButton.text?.toString() != functionalButtonText) {
                            functionalButton.text = functionalButtonText
                        }
                    }
                    if (syncRef.lastBackgroundColor != backgroundColor) {
                        if (backgroundColor != null) {
                            session.invokeMethod(bar, "setSearchBackgroundColor", ColorStateList.valueOf(backgroundColor))
                        }
                        syncRef.lastBackgroundColor = backgroundColor
                    }
                    val currentState = session.invokeMethod(bar, "getSearchState") as? Int ?: 0
                    val stateAnimating = session.invokeMethod(bar, "isStateChangedAnimRunning") as? Boolean ?: false
                    if (syncRef.lastEffectiveNoMaterial != effectiveNoMaterial || syncRef.lastEffectiveNoShadow != effectiveNoShadow) {
                        session.invokeMethod(bar, "setNoMaterialInContent", effectiveNoMaterial)
                        session.invokeMethod(bar, "setNoShadowInNormalState", effectiveNoShadow)
                        syncRef.lastEffectiveNoMaterial = effectiveNoMaterial
                        syncRef.lastEffectiveNoShadow = effectiveNoShadow
                        if (currentState == 0 && !stateAnimating) {
                            session.invokeMethod(bar, "updateMaterial", targetMaterial)
                            session.invokeMethod(bar, "updateDropShadow", targetShadow)
                            syncRef.lastTargetMaterial = targetMaterial
                            syncRef.lastTargetShadow = targetShadow
                            bar.invalidate()
                        }
                    } else if (
                        currentState == 0 &&
                        !stateAnimating &&
                        (abs(syncRef.lastTargetMaterial - targetMaterial) > 0.001f ||
                            abs(syncRef.lastTargetShadow - targetShadow) > 0.001f)
                    ) {
                        session.invokeMethod(bar, "updateMaterial", targetMaterial)
                        session.invokeMethod(bar, "updateDropShadow", targetShadow)
                        syncRef.lastTargetMaterial = targetMaterial
                        syncRef.lastTargetShadow = targetShadow
                    }
                    if (syncRef.lastAppliedEditState != editState) {
                        syncRef.lastAppliedEditState = editState
                        val targetState = if (editState) 1 else 0
                        if (currentState != targetState) {
                            session.invokeMethod(bar, "changeState", targetState, true)
                        }
                    }
                } finally {
                    syncRef.syncing = false
                }
            }
        },
    )
}
