package dev.liquidglass.coui

import android.graphics.drawable.Drawable
import android.view.View
import android.widget.CompoundButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier

enum class CouiCheckState(val nativeValue: Int) {
    Unchecked(0),
    Indeterminate(1),
    Checked(2),
    ;

    companion object {
        fun fromNative(value: Int): CouiCheckState = entries.firstOrNull { it.nativeValue == value } ?: Unchecked
    }
}

data class CouiChipItem(
    val id: Int,
    val text: String,
    val icon: Drawable? = null,
    val enabled: Boolean = true,
)

@Composable
fun CouiSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val syncingRef = remember { object { var syncing = false } }
    CouiNativeViewHost(
        componentName = "COUISwitch",
        modifier = modifier,
        wrapWidth = true,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val sw = session.constructView("com.coui.appcompat.couiswitch.COUISwitch") as CompoundButton
                sw.isChecked = checked
                sw.isEnabled = enabled
                sw.setOnCheckedChangeListener { _, value ->
                    if (!syncingRef.syncing) latestOnCheckedChange(value)
                }
                sw
            }
        },
        update = { session, sw ->
            session.runOnUi {
                syncingRef.syncing = true
                try {
                    if (sw.isChecked != checked) sw.isChecked = checked
                    if (sw.isEnabled != enabled) sw.isEnabled = enabled
                    val isLoading = session.invokeMethod(sw, "isLoading") == true
                    if (isLoading != loading) session.invokeMethod(sw, "setLoadingStyle", loading)
                } finally {
                    syncingRef.syncing = false
                }
            }
        },
    )
}

@Composable
fun CouiCheckbox(
    state: CouiCheckState,
    onStateChange: (CouiCheckState) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnStateChange by rememberUpdatedState(onStateChange)
    val syncingRef = remember { object { var syncing = false } }
    CouiNativeViewHost(
        componentName = "COUICheckBox",
        modifier = modifier,
        wrapWidth = true,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val box = session.constructView("com.coui.appcompat.checkbox.COUICheckBox")
                session.invokeMethod(box, "setState", state.nativeValue)
                box.isEnabled = enabled
                session.bindListener(box, "setOnStateChangeListener") { _, args ->
                    if (!syncingRef.syncing) {
                        val nativeState = (args?.getOrNull(1) as? Int) ?: 0
                        latestOnStateChange(CouiCheckState.fromNative(nativeState))
                    }
                }
                box
            }
        },
        update = { session, box ->
            session.runOnUi {
                syncingRef.syncing = true
                try {
                    val current = session.invokeMethod(box, "getState") as? Int
                    if (current != state.nativeValue) session.invokeMethod(box, "setState", state.nativeValue)
                    if (box.isEnabled != enabled) box.isEnabled = enabled
                } finally {
                    syncingRef.syncing = false
                }
            }
        },
    )
}

@Composable
fun CouiCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiCheckbox(
        state = if (checked) CouiCheckState.Checked else CouiCheckState.Unchecked,
        onStateChange = { onCheckedChange(it == CouiCheckState.Checked) },
        modifier = modifier,
        enabled = enabled,
        unavailable = unavailable,
        onError = onError,
    )
}

@Composable
fun CouiChip(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkable: Boolean = true,
    icon: Drawable? = null,
    closeIconVisible: Boolean = false,
    onCloseClick: (() -> Unit)? = null,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val latestOnCloseClick by rememberUpdatedState(onCloseClick)
    val syncingRef = remember { object { var syncing = false } }
    CouiNativeViewHost(
        componentName = "COUIChip",
        modifier = modifier,
        wrapWidth = true,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val chip = session.constructView("com.coui.appcompat.chip.COUIChip") as CompoundButton
                chip.text = text
                session.invokeMethod(chip, "setCheckable", checkable)
                chip.isChecked = checked
                chip.isEnabled = enabled
                chip.setOnCheckedChangeListener { _, value ->
                    if (!syncingRef.syncing) latestOnCheckedChange(value)
                }
                chip
            }
        },
        update = { session, chip ->
            session.runOnUi {
                syncingRef.syncing = true
                try {
                    if (chip.text.toString() != text) chip.text = text
                    if (chip.isEnabled != enabled) chip.isEnabled = enabled
                    session.invokeMethod(chip, "setCheckable", checkable)
                    if (chip.isChecked != checked) chip.isChecked = checked
                    if (icon != null) {
                        session.invokeMethod(chip, "setChipIcon", icon)
                        session.invokeMethod(chip, "setChipIconVisible", true)
                    } else {
                        session.invokeMethod(chip, "setChipIconVisible", false)
                    }
                    session.invokeMethod(chip, "setCloseIconVisible", closeIconVisible)
                    val closeHandler = latestOnCloseClick
                    if (closeHandler != null) {
                        session.invokeMethod(chip, "setOnCloseIconClickListener", View.OnClickListener { closeHandler() })
                    }
                } finally {
                    syncingRef.syncing = false
                }
            }
        },
    )
}

@Composable
fun CouiChipGroup(
    items: List<CouiChipItem>,
    selectedIds: Set<Int>,
    onSelectionChange: (Set<Int>) -> Unit,
    modifier: Modifier = Modifier,
    singleSelection: Boolean = true,
    selectionRequired: Boolean = false,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnSelectionChange by rememberUpdatedState(onSelectionChange)
    val cache = remember(CouiNativeTheme.session) {
        object {
            var lastItems: List<CouiChipItem>? = null
            var syncing = false
        }
    }
    CouiNativeViewHost(
        componentName = "COUIChipGroup",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val group = session.constructView("com.coui.appcompat.chip.COUIChipGroup")
                session.invokeMethod(group, "setSingleSelection", singleSelection)
                session.invokeMethod(group, "setSelectionRequired", selectionRequired)
                session.bindListener(group, "setOnCheckedStateChangeListener") { _, args ->
                    if (!cache.syncing) {
                        val ids = (args?.getOrNull(1) as? List<*>)?.mapNotNull { it as? Int }?.toSet() ?: emptySet()
                        latestOnSelectionChange(ids)
                    }
                }
                group
            }
        },
        update = { session, group ->
            session.runOnUi {
                cache.syncing = true
                try {
                    session.invokeMethod(group, "setSingleSelection", singleSelection)
                    session.invokeMethod(group, "setSelectionRequired", selectionRequired)
                    if (cache.lastItems != items) {
                        session.invokeMethod(group, "removeAllChips")
                        for (item in items) {
                            val chip = session.constructView("com.coui.appcompat.chip.COUIChip") as CompoundButton
                            chip.id = item.id
                            chip.text = item.text
                            chip.isEnabled = item.enabled
                            session.invokeMethod(chip, "setCheckable", true)
                            if (item.icon != null) {
                                session.invokeMethod(chip, "setChipIcon", item.icon)
                                session.invokeMethod(chip, "setChipIconVisible", true)
                            }
                            chip.isChecked = item.id in selectedIds
                            session.invokeMethod(group, "addChip", chip)
                        }
                        cache.lastItems = items
                    } else {
                        val count = (session.invokeMethod(group, "getChipCount") as? Int) ?: 0
                        for (i in 0 until count) {
                            val chip = session.invokeMethod(group, "getChipAt", i) as? CompoundButton ?: continue
                            val shouldCheck = chip.id in selectedIds
                            if (chip.isChecked != shouldCheck) chip.isChecked = shouldCheck
                        }
                    }
                } finally {
                    cache.syncing = false
                }
            }
        },
    )
}

@Composable
fun CouiSegmentButton(
    segments: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    materialEffectEnabled: Boolean? = null,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnSelectedIndexChange by rememberUpdatedState(onSelectedIndexChange)
    val cache = remember(CouiNativeTheme.session) {
        object {
            var lastSegments: List<String>? = null
            var syncing = false
        }
    }
    CouiNativeViewHost(
        componentName = "COUISegmentButtonLayout",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val seg = session.constructView("com.coui.appcompat.segmentbutton.COUISegmentButtonLayout")
                session.bindListener(seg, "setOnSegmentSelectedListener") { _, args ->
                    if (!cache.syncing) {
                        val index = (args?.firstOrNull() as? Int) ?: return@bindListener
                        latestOnSelectedIndexChange(index)
                    }
                }
                seg
            }
        },
        update = { session, seg ->
            session.runOnUi {
                cache.syncing = true
                try {
                    if (cache.lastSegments != segments && segments.isNotEmpty()) {
                        session.invokeMethod(seg, "setSegmentButtons", segments.toTypedArray())
                        cache.lastSegments = segments
                    }
                    if (seg.isEnabled != enabled) session.invokeMethod(seg, "setEnabled", enabled)
                    if (materialEffectEnabled != null) {
                        session.invokeMethod(seg, "setMaterialEffectEnabled", materialEffectEnabled)
                    }
                    val current = session.invokeMethod(seg, "getSelectedSegmentPosition") as? Int
                    if (selectedIndex in segments.indices && current != selectedIndex) {
                        session.invokeMethod(seg, "selectSegmentAt", selectedIndex)
                    }
                } finally {
                    cache.syncing = false
                }
            }
        },
    )
}
