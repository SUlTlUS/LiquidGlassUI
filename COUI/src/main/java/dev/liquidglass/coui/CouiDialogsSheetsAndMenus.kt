package dev.liquidglass.coui

import android.app.Dialog
import android.content.DialogInterface
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.AdapterView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import dev.liquidglass.coloros17.ColorOs17SettingsComponents

data class CouiMenuItem(
    val id: Int,
    val title: String,
    val description: String? = null,
    val icon: Drawable? = null,
    val enabled: Boolean = true,
    val checkable: Boolean = false,
    val checked: Boolean = false,
    val redDotCount: Int = 0,
)

data class CouiGuidePage(
    val title: String,
    val description: String,
    val imageResId: Int = 0,
)

@Composable
fun CouiAlertDialog(
    visible: Boolean,
    title: String,
    message: String,
    onDismissRequest: () -> Unit,
    positiveText: String? = null,
    onPositiveClick: (() -> Unit)? = null,
    negativeText: String? = null,
    onNegativeClick: (() -> Unit)? = null,
    neutralText: String? = null,
    onNeutralClick: (() -> Unit)? = null,
    blurBackground: Boolean = false,
    onError: ((Throwable) -> Unit)? = null,
) {
    val session = CouiNativeTheme.session
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestPos by rememberUpdatedState(onPositiveClick)
    val latestNeg by rememberUpdatedState(onNegativeClick)
    val latestNeu by rememberUpdatedState(onNeutralClick)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(visible, session, title, message, positiveText, negativeText, neutralText, blurBackground) {
        if (!visible || session == null) return@DisposableEffect onDispose {}
        var dialog: Dialog? = null
        session.runOnUi {
            val builder = session.constructObject("com.coui.appcompat.dialog.COUIAlertDialogBuilder", session.context)
            session.invokeMethod(builder, "setTitle", title as CharSequence)
            session.invokeMethod(builder, "setMessage", message as CharSequence)
            if (blurBackground) {
                session.invokeMethod(builder, "setBlurBackgroundDrawable", true)
            }
            if (positiveText != null) {
                session.invokeMethod(
                    builder,
                    "setPositiveButton",
                    positiveText as CharSequence,
                    DialogInterface.OnClickListener { _, _ -> latestPos?.invoke() },
                )
            }
            if (negativeText != null) {
                session.invokeMethod(
                    builder,
                    "setNegativeButton",
                    negativeText as CharSequence,
                    DialogInterface.OnClickListener { _, _ -> latestNeg?.invoke() },
                )
            }
            if (neutralText != null) {
                session.invokeMethod(
                    builder,
                    "setNeutralButton",
                    neutralText as CharSequence,
                    DialogInterface.OnClickListener { _, _ -> latestNeu?.invoke() },
                )
            }
            (session.invokeMethod(builder, "create") as Dialog).also { created ->
                created.setOnDismissListener { latestDismiss() }
                session.showOwnedDialog(created)
                session.invokeMethod(builder, "updateViewAfterShown")
                dialog = created
            }
        }.onFailure { latestErr?.invoke(it) }
        onDispose {
            dialog?.let { d -> session.runOnUi { if (d.isShowing) d.dismiss() } }
        }
    }
}

@Composable
fun CouiSingleChoiceDialog(
    visible: Boolean,
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    blurBackground: Boolean = false,
    onError: ((Throwable) -> Unit)? = null,
) {
    val session = CouiNativeTheme.session
    val latestSelected by rememberUpdatedState(onSelected)
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(visible, session, title, items, selectedIndex, blurBackground) {
        if (!visible || session == null) return@DisposableEffect onDispose {}
        var dialog: Dialog? = null
        session.showSingleChoiceDialog(
            title = title,
            choices = items,
            selected = selectedIndex,
            onSelected = { latestSelected(it) },
            onDismiss = { latestDismiss() },
            blurBackground = blurBackground,
        ).onSuccess { dialog = it }.onFailure { latestErr?.invoke(it) }
        onDispose {
            dialog?.let { d -> session.runOnUi { if (d.isShowing) d.dismiss() } }
        }
    }
}

@Composable
fun CouiMultiChoiceDialog(
    visible: Boolean,
    title: String,
    items: List<String>,
    selectedIndices: Set<Int>,
    onSelectionChange: (Set<Int>) -> Unit,
    onConfirm: (Set<Int>) -> Unit,
    onDismissRequest: () -> Unit,
    confirmText: String = "确定",
    cancelText: String = "取消",
    blurBackground: Boolean = false,
    onError: ((Throwable) -> Unit)? = null,
) {
    val session = CouiNativeTheme.session
    val latestChange by rememberUpdatedState(onSelectionChange)
    val latestConfirm by rememberUpdatedState(onConfirm)
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(visible, session, title, items, blurBackground) {
        if (!visible || session == null) return@DisposableEffect onDispose {}
        var dialog: Dialog? = null
        val checked = BooleanArray(items.size) { it in selectedIndices }
        session.runOnUi {
            val builder = session.constructObject("com.coui.appcompat.dialog.COUIAlertDialogBuilder", session.context)
            session.invokeMethod(builder, "setTitle", title as CharSequence)
            if (blurBackground) {
                session.invokeMethod(builder, "setBlurBackgroundDrawable", true)
            }
            val listener = DialogInterface.OnMultiChoiceClickListener { _, which, isChecked ->
                if (which in checked.indices) checked[which] = isChecked
                val current = checked.indices.filter { checked[it] }.toSet()
                latestChange(current)
            }
            session.invokeMethod(
                builder,
                "setMultiChoiceItems",
                items.toTypedArray<CharSequence>(),
                checked,
                listener,
            )
            session.invokeMethod(
                builder,
                "setPositiveButton",
                confirmText as CharSequence,
                DialogInterface.OnClickListener { _, _ ->
                    latestConfirm(checked.indices.filter { checked[it] }.toSet())
                },
            )
            session.invokeMethod(
                builder,
                "setNegativeButton",
                cancelText as CharSequence,
                DialogInterface.OnClickListener { d, _ -> d.dismiss() },
            )
            (session.invokeMethod(builder, "create") as Dialog).also { created ->
                created.setOnDismissListener { latestDismiss() }
                session.showOwnedDialog(created)
                session.invokeMethod(builder, "updateViewAfterShown")
                dialog = created
            }
        }.onFailure { latestErr?.invoke(it) }
        onDispose {
            dialog?.let { d -> session.runOnUi { if (d.isShowing) d.dismiss() } }
        }
    }
}

@Composable
fun CouiSecurityDialog(
    visible: Boolean,
    title: String,
    message: String,
    checkBoxText: String,
    checked: Boolean,
    positiveText: String,
    negativeText: String,
    onResult: (which: Int, checked: Boolean) -> Unit,
    onDismissRequest: () -> Unit,
    blurBackground: Boolean = false,
    onError: ((Throwable) -> Unit)? = null,
) {
    val session = CouiNativeTheme.session
    val latestOnResult by rememberUpdatedState(onResult)
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(
        visible,
        session,
        title,
        message,
        checkBoxText,
        checked,
        positiveText,
        negativeText,
        blurBackground,
    ) {
        if (!visible || session == null) return@DisposableEffect onDispose {}
        var dialog: Dialog? = null
        session.runOnUi {
            val builder = session.constructObject(
                "com.coui.appcompat.dialog.COUISecurityAlertDialogBuilder",
                session.context,
            )
            session.invokeMethod(builder, "setTitle", title as CharSequence)
            session.invokeMethod(builder, "setMessage", message as CharSequence)
            session.invokeMethod(builder, "setCheckBoxString", checkBoxText as CharSequence)
            session.invokeMethod(builder, "setChecked", checked)
            session.invokeMethod(builder, "setPositiveString", positiveText as CharSequence)
            session.invokeMethod(builder, "setNegativeString", negativeText as CharSequence)
            if (blurBackground) {
                session.invokeMethod(builder, "setBlurBackgroundDrawable", true)
            }
            session.bindListener(builder, "setOnSelectedListener") { _, args ->
                val which = args?.getOrNull(0) as? Int ?: 0
                val isChecked = args?.getOrNull(1) == true
                latestOnResult(which, isChecked)
            }
            (session.invokeMethod(builder, "create") as Dialog).also { created ->
                created.setOnDismissListener { latestDismiss() }
                session.showOwnedDialog(created)
                session.invokeMethod(builder, "updateViewAfterShown")
                dialog = created
            }
        }.onFailure { latestErr?.invoke(it) }
        onDispose {
            dialog?.let { d -> session.runOnUi { if (d.isShowing) d.dismiss() } }
        }
    }
}

@Composable
fun CouiGuideDialog(
    visible: Boolean,
    pages: List<CouiGuidePage>,
    onDismissRequest: () -> Unit,
    nextText: String = "下一步",
    skipText: String = "跳过",
    completeText: String = "开始使用",
    blurBackground: Boolean = true,
    onComplete: (() -> Unit)? = null,
    onSkip: (() -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val session = CouiNativeTheme.session
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestComplete by rememberUpdatedState(onComplete)
    val latestSkip by rememberUpdatedState(onSkip)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(visible, session, pages, nextText, skipText, completeText, blurBackground) {
        if (!visible || pages.isEmpty() || session == null) return@DisposableEffect onDispose {}
        var dialog: Dialog? = null
        session.runOnUi {
            val builder = session.constructObject(
                "com.coui.appcompat.dialog.COUIGuideDialogBuilder",
                session.context,
            )
            val pageItemClass = session.loadClass("com.coui.appcompat.dialog.COUIGuidePageItem")
            val ctor = pageItemClass.getConstructor(
                Integer.TYPE,
                CharSequence::class.java,
                CharSequence::class.java,
            )
            val nativePages = pages.map { page ->
                ctor.newInstance(page.imageResId, page.title as CharSequence, page.description as CharSequence)
            }
            session.invokeMethod(builder, "setGuidePages", nativePages)
            session.invokeMethod(builder, "setBlurBackgroundDrawable", blurBackground)
            if (pages.size <= 1) {
                session.invokeMethod(builder, "setButtonText", completeText as CharSequence)
            } else {
                session.invokeMethod(
                    builder,
                    "setButtonText",
                    nextText as CharSequence,
                    skipText as CharSequence,
                    completeText as CharSequence,
                )
            }
            session.bindListener(builder, "addButtonClickListener") { method, _ ->
                when (method) {
                    "onSkipClick" -> {
                        latestSkip?.invoke()
                        dialog?.let { d -> if (d.isShowing) d.dismiss() }
                    }
                    "onStartClick", "onCompleteClick", "onFinishClick" -> {
                        latestComplete?.invoke()
                        dialog?.let { d -> if (d.isShowing) d.dismiss() }
                    }
                }
            }
            val created = session.invokeMethod(builder, "show") as Dialog
            created.setOnDismissListener { latestDismiss() }
            session.registerCloser { if (created.isShowing) created.dismiss() }
            dialog = created
        }.onFailure { latestErr?.invoke(it) }
        onDispose {
            dialog?.let { d -> session.runOnUi { if (d.isShowing) d.dismiss() } }
        }
    }
}

@Composable
fun CouiRotatingDialog(
    visible: Boolean,
    message: String,
    onDismissRequest: () -> Unit,
    title: String? = null,
    cancelText: String? = "取消",
    onCancelClick: (() -> Unit)? = null,
    blurBackground: Boolean = true,
    onError: ((Throwable) -> Unit)? = null,
) {
    val session = CouiNativeTheme.session
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestCancel by rememberUpdatedState(onCancelClick)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(visible, session, message, title, cancelText, blurBackground) {
        if (!visible || session == null) return@DisposableEffect onDispose {}
        var dialog: Dialog? = null
        session.runOnUi {
            val builder = session.constructObject(
                "com.coui.appcompat.dialog.COUIRotatingDialogBuilder",
                session.context,
                message,
            )
            if (title != null) {
                session.invokeMethod(builder, "setDialogTitle", title)
            }
            session.invokeMethod(builder, "setBlurBackgroundWindow", blurBackground)
            if (cancelText != null) {
                session.invokeMethod(
                    builder,
                    "setCancelButton",
                    cancelText,
                    DialogInterface.OnClickListener { d, _ ->
                        latestCancel?.invoke()
                        d.dismiss()
                    },
                )
            }
            session.invokeMethod(
                builder,
                "setDismissListener",
                DialogInterface.OnDismissListener { latestDismiss() },
            )
            val created = session.invokeMethod(builder, "show") as Dialog
            session.registerCloser { if (created.isShowing) created.dismiss() }
            dialog = created
        }.onFailure { latestErr?.invoke(it) }
        onDispose {
            dialog?.let { d -> session.runOnUi { if (d.isShowing) d.dismiss() } }
        }
    }
}

/**
 * Floating frosted-glass bottom action sheet backed by `COUIAlertDialogBuilder` with
 * `COUIAlertDialog.Bottom` and `setBlurBackgroundDrawable(true)`.
 */
@Composable
fun CouiBottomActionSheet(
    visible: Boolean,
    title: String,
    items: List<String>,
    onSelected: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    summaries: List<String>? = null,
    cancelText: String? = "取消",
    recommendCancel: Boolean = true,
    blurBackground: Boolean = true,
    onCancelClick: (() -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val session = CouiNativeTheme.session
    val latestSelected by rememberUpdatedState(onSelected)
    val latestCancel by rememberUpdatedState(onCancelClick)
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(visible, session, title, items, summaries, cancelText, recommendCancel, blurBackground) {
        if (!visible || session == null) return@DisposableEffect onDispose {}
        var dialog: Dialog? = null
        session.runOnUi {
            val styleId = session.context.resources.getIdentifier(
                "COUIAlertDialog.Bottom",
                "style",
                ColorOs17SettingsComponents.SETTINGS_PACKAGE,
            )
            val builder = if (styleId != 0) {
                session.constructObject("com.coui.appcompat.dialog.COUIAlertDialogBuilder", session.context, styleId)
            } else {
                session.constructObject("com.coui.appcompat.dialog.COUIAlertDialogBuilder", session.context)
            }
            session.invokeMethod(builder, "setTitle", title as CharSequence)
            session.invokeMethod(builder, "setBlurBackgroundDrawable", blurBackground)
            session.invokeMethod(
                builder,
                "setItems",
                items.toTypedArray<CharSequence>(),
                DialogInterface.OnClickListener { d, which ->
                    latestSelected(which)
                    d.dismiss()
                },
            )
            if (summaries != null && summaries.size == items.size) {
                session.invokeMethod(builder, "setSummaryItems", summaries.toTypedArray<CharSequence>())
            }
            if (cancelText != null) {
                session.invokeMethod(
                    builder,
                    "setNegativeButton",
                    cancelText as CharSequence,
                    DialogInterface.OnClickListener { d, _ ->
                        latestCancel?.invoke()
                        d.dismiss()
                    },
                    recommendCancel,
                )
            }
            (session.invokeMethod(builder, "create") as Dialog).also { created ->
                created.setOnDismissListener { latestDismiss() }
                session.showOwnedDialog(created)
                session.invokeMethod(builder, "updateViewAfterShown")
                dialog = created
            }
        }.onFailure { latestErr?.invoke(it) }
        onDispose {
            dialog?.let { d -> session.runOnUi { if (d.isShowing) d.dismiss() } }
        }
    }
}

@Composable
fun CouiBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    contentViewFactory: (ColorOs17SettingsComponents) -> Result<View>,
    blurBackground: Boolean = false,
    isShowInMaxHeight: Boolean = false,
    draggable: Boolean = true,
    canPullUp: Boolean = true,
    skipCollapsed: Boolean = true,
    cancelable: Boolean = true,
    canceledOnTouchOutside: Boolean = true,
    peekHeightPx: Int? = null,
    isHandlePanel: Boolean = false,
    onError: ((Throwable) -> Unit)? = null,
) {
    val session = CouiNativeTheme.session
    val latestFactory by rememberUpdatedState(contentViewFactory)
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(
        visible,
        session,
        blurBackground,
        isShowInMaxHeight,
        draggable,
        canPullUp,
        skipCollapsed,
        cancelable,
        canceledOnTouchOutside,
        peekHeightPx,
        isHandlePanel,
    ) {
        if (!visible || session == null) return@DisposableEffect onDispose {}
        var dialog: Dialog? = null
        session.runOnUi {
            val sheet = session.constructObject(
                "com.coui.appcompat.panel.COUIBottomSheetDialog",
                session.panelContext,
            ) as Dialog
            session.invokeMethod(sheet, "setSkipCollapsed", skipCollapsed)
            if (peekHeightPx != null) {
                session.invokeMethod(sheet, "setPeekHeight", peekHeightPx)
            }
            if (isHandlePanel) {
                session.invokeMethod(sheet, "setIsHandlePanel", true)
            }
            session.invokeMethod(sheet, "setIsShowInMaxHeight", isShowInMaxHeight)
            val content = latestFactory(session).getOrThrow()
            session.invokeMethod(sheet, "setContentView", content)
            session.invokeMethod(sheet, "setIsShowInMaxHeight", isShowInMaxHeight)
            session.invokeMethod(sheet, "setDraggable", draggable)
            session.invokeMethod(sheet, "setCanPullUp", canPullUp)
            sheet.setCancelable(cancelable)
            sheet.setCanceledOnTouchOutside(canceledOnTouchOutside)
            if (blurBackground) {
                session.invokeMethod(sheet, "setBackgroundBlur", true, true)
            }
            sheet.setOnDismissListener { latestDismiss() }
            session.showOwnedDialog(sheet)
            dialog = sheet
        }.onFailure { latestErr?.invoke(it) }
        onDispose {
            dialog?.let { d -> session.runOnUi { if (d.isShowing) d.dismiss() } }
        }
    }
}

@Composable
fun CouiListBottomSheet(
    visible: Boolean,
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    summaries: List<String>? = null,
    blurBackground: Boolean = false,
    isShowInMaxHeight: Boolean = false,
    onError: ((Throwable) -> Unit)? = null,
) {
    val session = CouiNativeTheme.session
    val latestSelected by rememberUpdatedState(onSelected)
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(visible, session, title, items, selectedIndex, summaries, blurBackground, isShowInMaxHeight) {
        if (!visible || session == null) return@DisposableEffect onDispose {}
        var sheet: Any? = null
        session.runOnUi {
            val builder = session.constructObject(
                "com.coui.appcompat.panel.COUIListBottomSheetDialog\$Builder",
                session.panelContext,
            )
            session.invokeMethod(builder, "setTitle", title as CharSequence)
            val clickListener = DialogInterface.OnClickListener { d, which ->
                latestSelected(which)
                d.dismiss()
                latestDismiss()
            }
            if (summaries != null && summaries.size == items.size) {
                session.invokeMethod(
                    builder,
                    "setSingleChoiceItems",
                    items.toTypedArray<CharSequence>(),
                    selectedIndex,
                    summaries.toTypedArray<CharSequence>(),
                    clickListener,
                )
            } else {
                session.invokeMethod(
                    builder,
                    "setSingleChoiceItems",
                    items.toTypedArray<CharSequence>(),
                    selectedIndex,
                    clickListener,
                )
            }
            session.invokeMethod(builder, "setOnDismissListener", DialogInterface.OnDismissListener {
                latestDismiss()
            })
            val created = session.invokeMethod(builder, "createDialog")!!
            val innerDialog = session.invokeMethod(builder, "getBottomSheetDialog") as? Dialog
            if (innerDialog != null) {
                session.invokeMethod(innerDialog, "setIsShowInMaxHeight", isShowInMaxHeight)
                if (blurBackground) {
                    session.invokeMethod(innerDialog, "setBackgroundBlur", true, true)
                }
                innerDialog.setOnDismissListener { latestDismiss() }
                session.showOwnedDialog(innerDialog)
                sheet = innerDialog
            } else {
                session.registerCloser { session.invokeMethod(created, "dismiss") }
                session.invokeMethod(created, "show")
                sheet = created
            }
        }.onFailure { latestErr?.invoke(it) }
        onDispose {
            val current = sheet ?: return@onDispose
            session.runOnUi {
                if (current is Dialog) {
                    if (current.isShowing) current.dismiss()
                } else {
                    session.invokeMethod(current, "dismiss")
                }
            }
        }
    }
}

private fun buildPopupListItems(
    session: ColorOs17SettingsComponents,
    items: List<CouiMenuItem>,
): List<Any> {
    val builderClass = session.loadClass("com.coui.appcompat.poplist.PopupListItem\$Builder")
    return items.map { item ->
        val b = builderClass.getConstructor().newInstance()
        session.invokeMethod(b, "setId", item.id)
        session.invokeMethod(b, "setTitle", item.title)
        if (item.description != null) session.invokeMethod(b, "setDescription", item.description)
        if (item.icon != null) session.invokeMethod(b, "setIcon", item.icon)
        session.invokeMethod(b, "setIsEnable", item.enabled)
        session.invokeMethod(b, "setIsCheckable", item.checkable)
        session.invokeMethod(b, "setIsChecked", item.checked)
        if (item.redDotCount > 0) {
            session.invokeMethod(b, "setHintType", 0)
            session.invokeMethod(b, "setRedDotAmount", item.redDotCount)
        }
        session.invokeMethod(b, "build")!!
    }
}

@Composable
fun CouiPopupMenu(
    expanded: Boolean,
    anchorView: View?,
    items: List<CouiMenuItem>,
    onItemClick: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    blurBackground: Boolean = true,
    onError: ((Throwable) -> Unit)? = null,
) {
    val session = CouiNativeTheme.session
    val latestOnItemClick by rememberUpdatedState(onItemClick)
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(expanded, anchorView, session, items, blurBackground) {
        if (!expanded || anchorView == null || !anchorView.isAttachedToWindow || session == null) {
            return@DisposableEffect onDispose {}
        }
        var popup: Any? = null
        session.runOnUi {
            val menuObj = session.constructObject("com.coui.appcompat.poplist.COUIPopupMenu", session.context)
            val popupWin = session.invokeMethod(menuObj, "getPopup")!!
            session.invokeMethod(popupWin, "setItemList", buildPopupListItems(session, items))
            session.invokeMethod(popupWin, "setDismissTouchOutside", true)
            session.invokeMethod(popupWin, "setUseBackgroundBlur", blurBackground)
            session.invokeMethod(
                popupWin,
                "setOnItemClickListener",
                AdapterView.OnItemClickListener { _, _, position, _ ->
                    items.getOrNull(position)?.let { if (it.enabled) latestOnItemClick(it.id) }
                    session.runOnUi { session.invokeMethod(menuObj, "dismiss") }
                },
            )
            session.bindListener(popupWin, "setOnDismissListener") { _, _ -> latestDismiss() }
            session.registerCloser { session.invokeMethod(menuObj, "dismiss") }
            session.invokeMethod(menuObj, "show", anchorView)
            popup = menuObj
        }.onFailure { latestErr?.invoke(it) }
        onDispose {
            popup?.let { p -> session.runOnUi { session.invokeMethod(p, "dismiss") } }
        }
    }
}

@Composable
fun CouiPopupListWindow(
    expanded: Boolean,
    anchorView: View?,
    items: List<CouiMenuItem>,
    onItemClick: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    blurBackground: Boolean = true,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiPopupListWindowInternal(
        className = "com.coui.appcompat.poplist.COUIPopupListWindow",
        expanded = expanded,
        anchorView = anchorView,
        items = items,
        onItemClick = onItemClick,
        onDismissRequest = onDismissRequest,
        blurBackground = blurBackground,
        onError = onError,
    )
}

@Composable
fun CouiIsolatedPopupListWindow(
    expanded: Boolean,
    anchorView: View?,
    items: List<CouiMenuItem>,
    onItemClick: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    blurBackground: Boolean = true,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiPopupListWindowInternal(
        className = "com.coui.appcompat.poplist.COUIIsolatedPopupListWindow",
        expanded = expanded,
        anchorView = anchorView,
        items = items,
        onItemClick = onItemClick,
        onDismissRequest = onDismissRequest,
        blurBackground = blurBackground,
        onError = onError,
    )
}

@Composable
fun CouiRotatingPopupListWindow(
    expanded: Boolean,
    anchorView: View?,
    items: List<CouiMenuItem>,
    onItemClick: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    blurBackground: Boolean = true,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiPopupListWindowInternal(
        className = "com.coui.appcompat.poplist.COUIRotatingPopupListWindow",
        expanded = expanded,
        anchorView = anchorView,
        items = items,
        onItemClick = onItemClick,
        onDismissRequest = onDismissRequest,
        blurBackground = blurBackground,
        onError = onError,
    )
}

@Composable
private fun CouiPopupListWindowInternal(
    className: String,
    expanded: Boolean,
    anchorView: View?,
    items: List<CouiMenuItem>,
    onItemClick: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    blurBackground: Boolean,
    onError: ((Throwable) -> Unit)?,
) {
    val session = CouiNativeTheme.session
    val latestOnItemClick by rememberUpdatedState(onItemClick)
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(className, expanded, anchorView, session, items, blurBackground) {
        if (!expanded || anchorView == null || !anchorView.isAttachedToWindow || session == null) {
            return@DisposableEffect onDispose {}
        }
        var windowObj: Any? = null
        session.runOnUi {
            val win = session.constructObject(className, session.context)
            session.invokeMethod(win, "setItemList", buildPopupListItems(session, items))
            session.invokeMethod(win, "setDismissTouchOutside", true)
            session.invokeMethod(win, "setUseBackgroundBlur", blurBackground)
            session.invokeMethod(
                win,
                "setOnItemClickListener",
                AdapterView.OnItemClickListener { _, _, position, _ ->
                    items.getOrNull(position)?.let { if (it.enabled) latestOnItemClick(it.id) }
                    session.runOnUi { session.invokeMethod(win, "dismiss") }
                },
            )
            session.bindListener(win, "setOnDismissListener") { _, _ -> latestDismiss() }
            session.registerCloser { session.invokeMethod(win, "dismiss") }
            session.invokeMethod(win, "show", anchorView)
            windowObj = win
        }.onFailure { latestErr?.invoke(it) }
        onDispose {
            windowObj?.let { w -> session.runOnUi { session.invokeMethod(w, "dismiss") } }
        }
    }
}

@Composable
fun CouiContextMenu(
    expanded: Boolean,
    anchorView: View?,
    items: List<CouiMenuItem>,
    onItemClick: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    blurBackground: Boolean = true,
    onError: ((Throwable) -> Unit)? = null,
) {
    val session = CouiNativeTheme.session
    val latestOnItemClick by rememberUpdatedState(onItemClick)
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(expanded, anchorView, session, items, blurBackground) {
        if (!expanded || anchorView == null || !anchorView.isAttachedToWindow || session == null) {
            return@DisposableEffect onDispose {}
        }
        var contextMenu: Any? = null
        session.runOnUi {
            val menuObj = session.constructObject(
                "com.coui.appcompat.poplist.COUIContextMenu",
                session.context,
                anchorView,
            )
            val popupWin = session.invokeMethod(menuObj, "getPopupListWindow")!!
            session.invokeMethod(popupWin, "setItemList", buildPopupListItems(session, items))
            session.invokeMethod(popupWin, "setDismissTouchOutside", true)
            session.invokeMethod(popupWin, "setUseBackgroundBlur", blurBackground)
            session.invokeMethod(
                menuObj,
                "setOnItemClickListener",
                AdapterView.OnItemClickListener { _, _, position, _ ->
                    items.getOrNull(position)?.let { if (it.enabled) latestOnItemClick(it.id) }
                    session.runOnUi { session.invokeMethod(menuObj, "dismiss") }
                },
            )
            session.bindListener(popupWin, "setOnDismissListener") { _, _ -> latestDismiss() }
            session.invokeMethod(menuObj, "registerForContextMenu", anchorView, popupWin)
            session.registerCloser { session.invokeMethod(menuObj, "dismiss") }
            session.invokeMethod(popupWin, "show", anchorView)
            contextMenu = menuObj
        }.onFailure { latestErr?.invoke(it) }
        onDispose {
            contextMenu?.let { m -> session.runOnUi { session.invokeMethod(m, "dismiss") } }
        }
    }
}

@Composable
fun CouiClickSelectMenu(
    expanded: Boolean,
    anchorView: View?,
    items: List<CouiMenuItem>,
    onItemClick: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    blurBackground: Boolean = true,
    onError: ((Throwable) -> Unit)? = null,
) {
    val session = CouiNativeTheme.session
    val latestOnItemClick by rememberUpdatedState(onItemClick)
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestErr by rememberUpdatedState(onError)

    DisposableEffect(expanded, anchorView, session, items, blurBackground) {
        if (!expanded || anchorView == null || !anchorView.isAttachedToWindow || session == null) {
            return@DisposableEffect onDispose {}
        }
        var selectMenu: Any? = null
        session.runOnUi {
            val menuObj = session.constructObject(
                "com.coui.appcompat.poplist.COUIClickSelectMenu",
                session.context,
                anchorView,
            )
            val popupWin = session.invokeMethod(menuObj, "getPopup")!!
            session.invokeMethod(popupWin, "setDismissTouchOutside", true)
            session.invokeMethod(popupWin, "setUseBackgroundBlur", blurBackground)
            session.invokeMethod(
                menuObj,
                "registerForClickSelectItems",
                anchorView,
                ArrayList(buildPopupListItems(session, items)),
            )
            session.invokeMethod(menuObj, "setHelperEnabled", true)
            session.invokeMethod(
                menuObj,
                "setOnItemClickListener",
                AdapterView.OnItemClickListener { _, _, position, _ ->
                    items.getOrNull(position)?.let { if (it.enabled) latestOnItemClick(it.id) }
                    session.runOnUi { session.invokeMethod(menuObj, "dismiss") }
                },
            )
            session.bindListener(popupWin, "setOnDismissListener") { _, _ -> latestDismiss() }
            session.registerCloser { session.invokeMethod(menuObj, "dismiss") }
            session.invokeMethod(menuObj, "setPopupShow", anchorView)
            selectMenu = menuObj
        }.onFailure { latestErr?.invoke(it) }
        onDispose {
            selectMenu?.let { m -> session.runOnUi { session.invokeMethod(m, "dismiss") } }
        }
    }
}
