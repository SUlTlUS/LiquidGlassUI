package dev.liquidglass.coui

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import dev.liquidglass.coloros17.ColorOs17SettingsComponents

enum class CouiLoadingSize(val nativeType: Int) {
    Small(0),
    Medium(1),
    Large(2),
}

enum class CouiInstallProgressState(val nativeValue: Int) {
    Default(0),
    Downloading(1),
    Paused(2),
    Failed(3),
    Gift(4),
}

enum class CouiRedDotMode(val nativeValue: Int) {
    None(0),
    DotOnly(1),
    WithNumber(2),
    NavigationNumber(3),
    DotOnlyStroke(4),
    WithNumberStroke(5),
}

@Composable
fun CouiHorizontalProgressBar(
    progress: Int,
    max: Int = 100,
    modifier: Modifier = Modifier,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiNativeViewHost(
        componentName = "COUIHorizontalProgressBar",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi { session.constructView("com.coui.appcompat.progressbar.COUIHorizontalProgressBar") }
        },
        update = { session, bar ->
            session.runOnUi {
                val safeMax = max.coerceAtLeast(1)
                session.invokeMethod(bar, "setMax", safeMax)
                session.invokeMethod(bar, "setProgress", progress.coerceIn(0, safeMax))
            }
        },
    )
}

@Composable
fun CouiCircularProgressBar(
    progress: Int,
    max: Int = 100,
    modifier: Modifier = Modifier,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiNativeViewHost(
        componentName = "COUICircularProgressBar",
        modifier = modifier,
        wrapWidth = true,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi { session.constructView("com.coui.appcompat.progressbar.COUICircularProgressBar") }
        },
        update = { session, bar ->
            session.runOnUi {
                val safeMax = max.coerceAtLeast(1)
                if (session.invokeMethod(bar, "getMax") != safeMax) session.invokeMethod(bar, "setMax", safeMax)
                val clamped = progress.coerceIn(0, safeMax)
                if (session.invokeMethod(bar, "getProgress") != clamped) {
                    session.invokeMethod(bar, "setProgress", clamped)
                }
            }
        },
    )
}

@Composable
fun CouiLoadingView(
    modifier: Modifier = Modifier,
    size: CouiLoadingSize = CouiLoadingSize.Medium,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiNativeViewHost(
        componentName = "COUILoadingView",
        modifier = modifier,
        wrapWidth = true,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val view = session.constructView("com.coui.appcompat.progressbar.COUILoadingView")
                session.invokeMethod(view, "setLoadingType", size.nativeType)
                view
            }
        },
        update = { session, view ->
            session.runOnUi { session.invokeMethod(view, "setLoadingType", size.nativeType) }
        },
    )
}

@Composable
fun CouiCompProgressIndicator(
    tips: String? = null,
    modifier: Modifier = Modifier,
    loadingType: Int = if (tips.isNullOrEmpty()) 0 else 3,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    key(loadingType) {
        CouiNativeViewHost(
            componentName = "COUICompProgressIndicator",
            modifier = modifier,
            wrapWidth = true,
            unavailable = unavailable,
            onError = onError,
            factory = { session ->
                session.runOnUi {
                    val view = session.constructView("com.coui.appcompat.progressbar.COUICompProgressIndicator")
                    session.invokeMethod(view, "setLoadingType", loadingType)
                    if (tips != null) session.invokeMethod(view, "setLoadingTips", tips)
                    view
                }
            },
            update = { session, view ->
                session.runOnUi {
                    if (tips != null) session.invokeMethod(view, "setLoadingTips", tips)
                }
            },
        )
    }
}

@Composable
fun CouiInstallLoadProgress(
    text: String,
    progress: Int,
    max: Int = 100,
    state: CouiInstallProgressState = CouiInstallProgressState.Default,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    loadStyle: Int = 0,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnClick by rememberUpdatedState(onClick)
    CouiNativeViewHost(
        componentName = "COUIInstallLoadProgress",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val view = session.constructView("com.coui.appcompat.progressbar.COUIInstallLoadProgress")
                session.invokeMethod(view, "setLoadStyle", loadStyle)
                view.setOnClickListener { latestOnClick() }
                view
            }
        },
        update = { session, view ->
            session.runOnUi {
                val safeMax = max.coerceAtLeast(1)
                session.invokeMethod(view, "setText", text)
                session.invokeMethod(view, "setMax", safeMax)
                session.invokeMethod(view, "setState", state.nativeValue)
                session.invokeMethod(view, "setProgress", progress.coerceIn(0, safeMax))
            }
        },
    )
}

@Composable
fun CouiHintRedDot(
    mode: CouiRedDotMode,
    modifier: Modifier = Modifier,
    count: Int = 0,
    text: String? = null,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    CouiNativeViewHost(
        componentName = "COUIHintRedDot",
        modifier = modifier,
        wrapWidth = true,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi { session.constructView("com.coui.appcompat.reddot.COUIHintRedDot") }
        },
        update = { session, view ->
            session.runOnUi {
                session.invokeMethod(view, "setPointMode", mode.nativeValue)
                if (text != null) {
                    session.invokeMethod(view, "setPointText", text)
                } else {
                    session.invokeMethod(view, "setPointNumber", count)
                }
            }
        },
    )
}

@Composable
fun CouiCardView(
    modifier: Modifier = Modifier,
    cornerRadiusPx: Float? = null,
    elevationPx: Float? = null,
    backgroundColor: Int? = null,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
    contentView: (Context) -> View,
) {
    val latestContentView by rememberUpdatedState(contentView)
    val childRef = remember(CouiNativeTheme.session) { object { var added = false } }
    CouiNativeViewHost(
        componentName = "COUICardView",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val card = session.constructView("com.coui.appcompat.cardview.COUICardView") as ViewGroup
                if (!childRef.added) {
                    card.addView(latestContentView(session.context))
                    childRef.added = true
                }
                card
            }
        },
        update = { session, card ->
            session.runOnUi {
                if (cornerRadiusPx != null) session.invokeMethod(card, "setRadius", cornerRadiusPx)
                if (elevationPx != null) session.invokeMethod(card, "setCardElevation", elevationPx)
                if (backgroundColor != null) session.invokeMethod(card, "setCardBackgroundColor", backgroundColor)
            }
        },
    )
}

/** Imperative COUI feedback overlays backed by ColorOS 17 Settings classes. */
object CouiNativeFeedback {
    fun showSnackbar(
        session: ColorOs17SettingsComponents,
        anchorView: View,
        message: String,
        durationMs: Int = 2000,
        actionText: String? = null,
        onAction: (() -> Unit)? = null,
    ): Result<Any> = session.runOnUi {
        val bar = session.invokeStatic(
            "com.coui.appcompat.snackbar.COUISnackBar",
            "make",
            session.context,
            anchorView,
            message,
            durationMs,
        )!!
        if (actionText != null && onAction != null) {
            session.invokeMethod(bar, "setOnAction", actionText, View.OnClickListener { onAction() })
        }
        session.registerCloser { session.invokeMethod(bar, "dismiss") }
        session.invokeMethod(bar, "show")
        bar
    }

    fun showNotificationSnackbar(
        session: ColorOs17SettingsComponents,
        anchorView: View,
        title: String,
        subtitle: String,
        durationMs: Int = 3000,
        onButtonClick: (() -> Unit)? = null,
    ): Result<Any> = session.runOnUi {
        val bar = session.invokeStatic(
            "com.coui.appcompat.snackbar.COUINotificationSnackBar",
            "make",
            session.context,
            anchorView,
            title,
            subtitle,
            durationMs,
        )!!
        if (onButtonClick != null) {
            session.invokeMethod(bar, "setButtonClickListener", View.OnClickListener { onButtonClick() })
        }
        session.registerCloser { session.invokeMethod(bar, "dismiss") }
        session.invokeMethod(bar, "show")
        bar
    }

    fun showTooltip(
        session: ColorOs17SettingsComponents,
        anchorView: View,
        content: String,
        mode: Int = 0,
        dismissOnTouchOutside: Boolean = true,
    ): Result<Any> = session.runOnUi {
        val tips = session.constructObject(
            "com.coui.appcompat.tooltips.COUIToolTips",
            session.hostActivity.window,
            mode,
        )
        session.invokeMethod(tips, "setContent", content as CharSequence)
        session.invokeMethod(tips, "setDismissOnTouchOutside", dismissOnTouchOutside)
        session.registerCloser { session.invokeMethod(tips, "dismissImmediately") }
        session.invokeMethod(tips, "show", anchorView)
        tips
    }
}
