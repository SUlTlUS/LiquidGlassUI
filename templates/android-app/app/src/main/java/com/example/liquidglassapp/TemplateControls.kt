package com.example.liquidglassapp

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import dev.liquidglass.GlassBackdropProvider
import dev.liquidglass.GlassDialog
import dev.liquidglass.GlassDialogAction
import dev.liquidglass.GlassSlider
import dev.liquidglass.GlassSwitch
import dev.liquidglass.backdrop.Backdrop
import dev.liquidglass.backdrop.backdrops.rememberCanvasBackdrop
import dev.liquidglass.coui.CouiAlertDialog
import dev.liquidglass.ios27.Ios27IndicatorGlyph
import dev.liquidglass.ios27.Ios27IndicatorVariant
import dev.liquidglass.ios27.Ios27ListRow
import dev.liquidglass.ios27.Ios27ListRows
import dev.liquidglass.ios27.Ios27Tokens
import dev.liquidglass.ios27.LocalIos27PageColors
import dev.liquidglass.ios27.ios27PressedClickable

@Composable
fun <T> TemplateListRows(
    items: List<T>,
    showSeparator: (Int) -> Boolean = { true },
    row: @Composable (T) -> Unit,
) {
    val separator = LocalIos27PageColors.current.separator
    Ios27ListRows(items.withIndex().toList(), showSeparator = { false }) { (index, item) ->
        Box(
            Modifier.fillMaxWidth().drawWithContent {
                drawContent()
                if (index > 0 && showSeparator(index)) {
                    val inset = Ios27Tokens.SeparatorInset.dp.toPx()
                    val thickness = Ios27Tokens.SeparatorRenderHeight.dp.toPx()
                    drawRect(
                        separator,
                        topLeft = Offset(inset, -thickness / 2f),
                        size = Size((size.width - 2f * inset).coerceAtLeast(0f), thickness),
                    )
                }
            },
        ) {
            row(item)
        }
    }
}

@Composable
fun TemplateSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    if (LocalAppAppearance.current.native != null) {
        Ios27ListRow(
            title = title,
            onClick = { onCheckedChange(!checked) },
            disclosure = false,
            trailing = { NativeTemplateSwitch(title, checked, onCheckedChange) },
        )
        return
    }
    val colors = LocalIos27PageColors.current
    val backdrop = if (colors.group.alpha < 1f) null else rememberCanvasBackdrop { drawRect(colors.group) }
    val light = colors.page != Ios27Tokens.PageDark
    Ios27ListRow(title, trailing = {
        GlassSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            backdrop = backdrop,
            darkTheme = !light,
            modifier = Modifier.semantics { contentDescription = title },
        )
    })
}

@Composable
fun TemplateSwitchDetailRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    val colors = LocalIos27PageColors.current
    val native = LocalAppAppearance.current.native != null
    val backdrop = if (native || colors.group.alpha < 1f) null else rememberCanvasBackdrop { drawRect(colors.group) }
    val light = colors.page != Ios27Tokens.PageDark
    Ios27ListRow(
        title = title,
        onClick = onClick,
        disclosure = false,
        trailing = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.secondaryLabel,
                    modifier = Modifier.size(20.dp),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.dp)
                        .background(colors.separator),
                )
                if (native) {
                    NativeTemplateSwitch(title, checked, onCheckedChange)
                } else {
                    GlassSwitch(
                        checked = checked,
                        onCheckedChange = onCheckedChange,
                        backdrop = backdrop,
                        darkTheme = !light,
                        modifier = Modifier.semantics { contentDescription = title },
                    )
                }
            }
        },
    )
}

@Composable
fun TemplateSlider(
    title: String,
    value: Float,
    defaultValue: Float = 0.5f,
    canReset: Boolean = value != defaultValue,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    onReset: () -> Unit,
) {
    val colors = LocalIos27PageColors.current
    Column(verticalArrangement = Arrangement.spacedBy((-8).dp)) {
        Ios27ListRow(
            title = title,
            trailing = {
                Text(
                    text = stringResource(if (!canReset) R.string.slider_default else R.string.slider_reset),
                    style = Ios27Tokens.Type.Body,
                    color = if (!canReset) colors.secondaryLabel else colors.accent,
                    modifier = Modifier.ios27PressedClickable(
                        shape = RectangleShape,
                        enabled = canReset,
                        onClick = onReset,
                    ),
                )
            },
        )
        if (LocalAppAppearance.current.native != null) {
            NativeTemplateSlider(title, value, onValueChange, onValueChangeFinished)
        } else {
            val backdrop = if (colors.group.alpha < 1f) null else rememberCanvasBackdrop { drawRect(colors.group) }
            GlassSlider(
                value = value,
                backdrop = backdrop,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Ios27Tokens.RowPadding.dp)
                    .heightIn(min = Ios27Tokens.RowHeight.dp)
                    .semantics { contentDescription = title },
                onValueChange = onValueChange,
                onValueChangeFinished = onValueChangeFinished,
            )
        }
    }
}

@Composable
fun OptionPopupValue(text: String, color: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = text,
            style = Ios27Tokens.Type.Body,
            color = color,
            maxLines = 1,
            softWrap = false,
        )
        Ios27IndicatorGlyph(
            variant = Ios27IndicatorVariant.PopupMenu,
            color = color,
        )
    }
}

@Composable
fun OptionPopupRow(
    title: String,
    valueText: String,
    hideValue: Boolean = false,
    onAnchorRect: (Rect) -> Unit,
    onAnchorView: (View) -> Unit,
    onAnchorViewRelease: (View) -> Unit,
    onClick: () -> Unit,
) {
    val colors = LocalIos27PageColors.current
    val nativeSession = LocalAppAppearance.current.native
    Ios27ListRow(
        title = title,
        disclosure = false,
        onClick = onClick,
        trailing = {
            Box(
                modifier = Modifier.onGloballyPositioned { onAnchorRect(it.boundsInWindow()) },
                contentAlignment = Alignment.Center,
            ) {
                key(nativeSession) {
                    AndroidView(
                        factory = { View(nativeSession?.context ?: it) },
                        modifier = Modifier.matchParentSize(),
                        update = onAnchorView,
                        onRelease = onAnchorViewRelease,
                    )
                }
                OptionPopupValue(
                    text = valueText,
                    color = colors.secondaryLabel,
                    modifier = Modifier.graphicsLayer { alpha = if (hideValue) 0f else 1f },
                )
            }
        },
    )
}

@Composable
fun TemplateConfirmDialog(
    visible: Boolean,
    title: String,
    message: String,
    confirmText: String,
    destructive: Boolean = false,
    dark: Boolean,
    backdrop: Backdrop,
    showCancel: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val cancelText = stringResource(R.string.dialog_cancel)
    if (LocalAppAppearance.current.native != null) {
        CouiAlertDialog(
            visible = visible,
            title = title,
            message = message,
            onDismissRequest = onDismiss,
            positiveText = confirmText,
            onPositiveClick = {
                onDismiss()
                onConfirm()
            },
            negativeText = if (showCancel) cancelText else null,
            onNegativeClick = onDismiss,
            blurBackground = true,
        )
        return
    }
    val colors = LocalIos27PageColors.current
    val actions = buildList {
        if (showCancel) add(GlassDialogAction(cancelText, onClick = onDismiss))
        add(
            GlassDialogAction(confirmText, onClick = {
                onDismiss()
                onConfirm()
            }),
        )
    }
    GlassBackdropProvider(backdrop) {
        GlassDialog(
            visible = visible,
            dark = dark,
            title = title,
            onDismissRequest = onDismiss,
            destructive = destructive,
            actions = actions,
        ) {
            Text(
                text = message,
                style = Ios27Tokens.Type.Body,
                color = colors.secondaryLabel,
            )
        }
    }
}
