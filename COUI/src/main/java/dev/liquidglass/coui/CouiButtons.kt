package dev.liquidglass.coui

import android.graphics.drawable.Drawable
import android.view.View
import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier

@Composable
fun CouiButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Drawable? = null,
    description: String? = null,
    cornerRadiusPx: Int? = null,
    solidColor: Int? = null,
    drawableMaterialEffect: Boolean? = null,
    onViewCreated: ((View) -> Unit)? = null,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnClick by rememberUpdatedState(onClick)
    val latestOnViewCreated by rememberUpdatedState(onViewCreated)
    CouiNativeViewHost(
        componentName = "COUIButton",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val button = session.constructView("com.coui.appcompat.button.COUIButton") as TextView
                button.setOnClickListener { latestOnClick() }
                latestOnViewCreated?.invoke(button)
                button
            }
        },
        update = { session, button ->
            session.runOnUi {
                if (button.text.toString() != text) button.text = text
                if (button.isEnabled != enabled) button.isEnabled = enabled
                button.contentDescription = description ?: text
                if (icon != null) {
                    val tinted = icon.mutate().apply { setTint(button.currentTextColor) }
                    button.setCompoundDrawablesRelativeWithIntrinsicBounds(tinted, null, null, null)
                } else {
                    button.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null)
                }
                if (description != null) {
                    session.invokeMethod(button, "setDescType", true, description)
                } else {
                    session.invokeMethod(button, "setDescType", false, "")
                }
                if (cornerRadiusPx != null) session.invokeMethod(button, "setDrawableRadius", cornerRadiusPx)
                if (solidColor != null) session.invokeMethod(button, "setDrawableColor", solidColor)
                if (drawableMaterialEffect != null) {
                    session.invokeMethod(button, "setIsDrawableMaterialEffect", drawableMaterialEffect)
                }
            }
        },
    )
}

@Composable
fun CouiLoadingButton(
    text: String,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loadingText: String? = null,
    showLoadingText: Boolean = loadingText != null,
    enabled: Boolean = true,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnClick by rememberUpdatedState(onClick)
    CouiNativeViewHost(
        componentName = "COUILoadingButton",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val button = session.constructView("com.coui.appcompat.button.COUILoadingButton") as TextView
                button.setOnClickListener { latestOnClick() }
                button
            }
        },
        update = { session, button ->
            session.runOnUi {
                session.invokeMethod(button, "setOriginalText", text)
                if (loadingText != null) session.invokeMethod(button, "setLoadingText", loadingText)
                session.invokeMethod(button, "setShowLoadingText", showLoadingText)
                if (button.isEnabled != enabled) button.isEnabled = enabled
                val currentlyLoading = session.invokeMethod(button, "getButtonState") == 1
                if (loading && !currentlyLoading) {
                    session.invokeMethod(button, "switchToLoadingState")
                } else if (!loading && currentlyLoading) {
                    session.invokeMethod(button, "resetButtonState")
                } else if (!loading && button.text.toString() != text) {
                    button.text = text
                }
            }
        },
    )
}

@Composable
fun CouiFloatingActionButton(
    contentDescription: String,
    icon: Drawable,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnClick by rememberUpdatedState(onClick)
    CouiNativeViewHost(
        componentName = "COUIFloatingButton",
        modifier = modifier,
        wrapWidth = true,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.createFloatingActionButton(contentDescription, icon) { latestOnClick() }
        },
        update = { session, view ->
            session.runOnUi {
                session.invokeMethod(view, "setMainFabDrawable", icon)
                (session.invokeMethod(view, "getMainFloatingButton") as View).contentDescription = contentDescription
            }
        },
    )
}

@Composable
fun CouiText(
    text: String,
    modifier: Modifier = Modifier,
    textAppearanceRes: Int? = null,
    textSizeSp: Float? = null,
    textColor: Int? = null,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiNativeViewHost(
        componentName = "COUITextView",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                session.constructView("com.coui.appcompat.textview.COUITextView") as TextView
            }
        },
        update = { session, view ->
            session.runOnUi {
                if (textAppearanceRes != null) view.setTextAppearance(textAppearanceRes)
                if (textSizeSp != null) view.textSize = textSizeSp
                if (textColor != null) {
                    view.setTextColor(textColor)
                } else if (textAppearanceRes == null) {
                    session.resolveThemeColor("couiColorPrimaryNeutral")?.let(view::setTextColor)
                }
                if (view.text.toString() != text) view.text = text
            }
        },
    )
}

@Composable
fun CouiMarqueeText(
    text: String,
    modifier: Modifier = Modifier,
    marqueeEnabled: Boolean = true,
    textColor: Int? = null,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiNativeViewHost(
        componentName = "COUIMarqueeTextView",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                session.constructView("com.coui.appcompat.tips.COUIMarqueeTextView") as TextView
            }
        },
        update = { session, view ->
            session.runOnUi {
                if (view.text.toString() != text) view.text = text
                if (textColor != null) {
                    view.setTextColor(textColor)
                } else {
                    session.resolveThemeColor("couiColorPrimaryNeutral")?.let(view::setTextColor)
                }
                session.invokeMethod(view, "setMarqueeEnable", marqueeEnabled)
            }
        },
        onRelease = { session, view ->
            session.runOnUi { session.invokeMethod(view, "stopRoll") }
        },
    )
}
