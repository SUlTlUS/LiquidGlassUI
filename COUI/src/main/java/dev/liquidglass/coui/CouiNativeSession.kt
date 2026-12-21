package dev.liquidglass.coui

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import dev.liquidglass.coloros17.ColorOs17SettingsComponents

/** Lifecycle state of a native ColorOS 17 cross-package COUI session. */
sealed interface CouiSessionState {
    data object Loading : CouiSessionState
    data class Ready(val session: ColorOs17SettingsComponents) : CouiSessionState
    data class Unavailable(val error: Throwable, val message: String) : CouiSessionState
}

val LocalCouiSessionState = staticCompositionLocalOf<CouiSessionState> {
    val err = IllegalStateException("No CouiNativeTheme in composition")
    CouiSessionState.Unavailable(err, ColorOs17SettingsComponents.failure(err))
}

val LocalCouiUnavailableSlot =
    staticCompositionLocalOf<(@Composable (componentName: String, error: Throwable) -> Unit)?> { null }

/**
 * Provides an active [CouiSessionState] backed by the device's platform-signed ColorOS 17
 * Settings package (`com.android.settings`) and enforces native system density/fontScale.
 */
@Composable
fun CouiNativeTheme(
    dark: Boolean = isSystemInDarkTheme(),
    enforceSystemDensity: Boolean = true,
    unavailable: (@Composable (componentName: String, error: Throwable) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val host = LocalContext.current
    val configuration = LocalConfiguration.current
    var state by remember(host, dark, configuration) {
        val initial = ColorOs17SettingsComponents.openCachedIfReady(host, dark)?.fold(
            onSuccess = { CouiSessionState.Ready(it) },
            onFailure = { CouiSessionState.Unavailable(it, ColorOs17SettingsComponents.failure(it)) },
        ) ?: CouiSessionState.Loading
        mutableStateOf(initial)
    }

    LaunchedEffect(host, dark, configuration) {
        if (state !is CouiSessionState.Ready) {
            val result = ColorOs17SettingsComponents.open(host, dark)
            state = result.fold(
                onSuccess = { CouiSessionState.Ready(it) },
                onFailure = { CouiSessionState.Unavailable(it, ColorOs17SettingsComponents.failure(it)) },
            )
        }
    }

    val activeSession = (state as? CouiSessionState.Ready)?.session
    DisposableEffect(activeSession) {
        onDispose { activeSession?.close() }
    }

    val targetDensity = if (enforceSystemDensity) {
        Density(host.resources.displayMetrics.density, configuration.fontScale)
    } else {
        LocalDensity.current
    }

    CompositionLocalProvider(
        LocalCouiSessionState provides state,
        LocalCouiUnavailableSlot provides unavailable,
        LocalDensity provides targetDensity,
    ) {
        content()
    }
}

object CouiNativeTheme {
    val sessionState: CouiSessionState
        @Composable @ReadOnlyComposable
        get() = LocalCouiSessionState.current

    val session: ColorOs17SettingsComponents?
        @Composable @ReadOnlyComposable
        get() = (LocalCouiSessionState.current as? CouiSessionState.Ready)?.session

    val isAvailable: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalCouiSessionState.current is CouiSessionState.Ready

    @Composable
    fun resolveColor(attrName: String): Color? {
        val s = session ?: return null
        return remember(s, attrName) {
            s.resolveThemeColor(attrName)?.let(::Color)
        }
    }
}

/** Minimal default unavailable notice; does not emulate COUI visuals in Compose. */
@Composable
fun CouiUnavailableNotice(
    componentName: String,
    error: Throwable,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "$componentName 不可用：${ColorOs17SettingsComponents.failure(error)}",
        modifier = modifier,
        color = MaterialTheme.colors.onSurface.copy(alpha = 0.65f),
        style = MaterialTheme.typography.caption,
    )
}

private class CouiViewRef<V : View>(var view: V? = null)

@Composable
internal fun <V : View> CouiNativeViewHost(
    componentName: String,
    modifier: Modifier = Modifier,
    wrapWidth: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    heightPx: ((ColorOs17SettingsComponents) -> Int)? = null,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
    factory: (ColorOs17SettingsComponents) -> Result<V>,
    update: (ColorOs17SettingsComponents, V) -> Result<Unit> = { _, _ -> Result.success(Unit) },
    onRelease: (ColorOs17SettingsComponents, V) -> Unit = { _, _ -> },
) {
    val sessionState = LocalCouiSessionState.current
    val fallbackSlot = unavailable ?: LocalCouiUnavailableSlot.current
        ?: { name, err -> CouiUnavailableNotice(name, err, modifier) }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val padStartPx = with(density) { contentPadding.calculateStartPadding(layoutDirection).roundToPx() }
    val padTopPx = with(density) { contentPadding.calculateTopPadding().roundToPx() }
    val padEndPx = with(density) { contentPadding.calculateEndPadding(layoutDirection).roundToPx() }
    val padBottomPx = with(density) { contentPadding.calculateBottomPadding().roundToPx() }

    when (sessionState) {
        is CouiSessionState.Loading -> Box(modifier)
        is CouiSessionState.Unavailable -> {
            LaunchedEffect(componentName, sessionState.error) {
                onError?.invoke(sessionState.error)
            }
            fallbackSlot(componentName, sessionState.error)
        }
        is CouiSessionState.Ready -> {
            val session = sessionState.session
            var runtimeError by remember(session, componentName) { mutableStateOf<Throwable?>(null) }
            val currentError = runtimeError
            if (currentError != null) {
                fallbackSlot(componentName, currentError)
            } else {
                key(session, componentName) {
                    val viewRef = remember(session, componentName) { CouiViewRef<V>() }
                    val sizeModifier = if (wrapWidth) Modifier.wrapContentHeight() else Modifier.fillMaxWidth().wrapContentHeight()
                    AndroidView(
                        modifier = modifier.then(sizeModifier),
                        factory = { context ->
                            FrameLayout(context).apply {
                                clipChildren = false
                                clipToPadding = false
                                setPaddingRelative(padStartPx, padTopPx, padEndPx, padBottomPx)
                                addOnAttachStateChangeListener(
                                    object : View.OnAttachStateChangeListener {
                                        override fun onViewAttachedToWindow(v: View) {
                                            disableAncestorClipping(v)
                                        }

                                        override fun onViewDetachedFromWindow(v: View) = Unit
                                    },
                                )
                            }.also { container ->
                                factory(session)
                                    .onSuccess { view ->
                                        viewRef.view = view
                                        val widthParam = if (wrapWidth) {
                                            FrameLayout.LayoutParams.WRAP_CONTENT
                                        } else {
                                            FrameLayout.LayoutParams.MATCH_PARENT
                                        }
                                        val heightParam = heightPx?.invoke(session)
                                            ?: FrameLayout.LayoutParams.WRAP_CONTENT
                                        container.addView(
                                            view,
                                            FrameLayout.LayoutParams(widthParam, heightParam),
                                        )
                                    }
                                    .onFailure { err ->
                                        container.post {
                                            runtimeError = err
                                            onError?.invoke(err)
                                        }
                                    }
                            }
                        },
                        update = { container ->
                            container.clipChildren = false
                            container.clipToPadding = false
                            if (container.paddingStart != padStartPx ||
                                container.paddingTop != padTopPx ||
                                container.paddingEnd != padEndPx ||
                                container.paddingBottom != padBottomPx
                            ) {
                                container.setPaddingRelative(padStartPx, padTopPx, padEndPx, padBottomPx)
                            }
                            disableAncestorClipping(container)
                            val view = viewRef.view ?: return@AndroidView
                            if (heightPx != null) {
                                val targetHeight = heightPx.invoke(session)
                                val lp = view.layoutParams
                                if (lp != null && lp.height != targetHeight) {
                                    lp.height = targetHeight
                                    view.layoutParams = lp
                                    view.requestLayout()
                                }
                            }
                            update(session, view).onFailure { err ->
                                container.post {
                                    runtimeError = err
                                    onError?.invoke(err)
                                }
                            }
                        },
                        onRelease = { container ->
                            val view = viewRef.view
                            if (view != null) {
                                onRelease(session, view)
                                viewRef.view = null
                            }
                            container.removeAllViews()
                        },
                    )
                }
            }
        }
    }
}

private fun disableAncestorClipping(view: View) {
    var parent = view.parent
    var depth = 0
    while (parent is ViewGroup && depth < 4) {
        parent.clipChildren = false
        parent.clipToPadding = false
        parent = parent.parent
        depth++
    }
}
