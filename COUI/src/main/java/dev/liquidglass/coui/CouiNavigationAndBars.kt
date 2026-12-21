package dev.liquidglass.coui

import android.graphics.drawable.Drawable
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.liquidglass.coloros17.ColorOs17NavigationItem
import dev.liquidglass.coloros17.ColorOs17SettingsComponents

data class CouiNavItem(
    val id: Int,
    val title: String,
    val icon: Drawable?,
    val redDotMode: Int = 0,
    val redDotCount: Int = 0,
)

data class CouiToolbarAction(
    val id: Int,
    val title: String,
    val icon: Drawable? = null,
    val description: String = title,
    val enabled: Boolean = true,
    val showRedDot: Boolean = false,
)

@Composable
fun CouiToolbar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    navigationIcon: Drawable? = null,
    onNavigationClick: (() -> Unit)? = null,
    actions: List<CouiToolbarAction> = emptyList(),
    onActionClick: (Int) -> Unit = {},
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnNavClick by rememberUpdatedState(onNavigationClick)
    val latestOnActionClick by rememberUpdatedState(onActionClick)
    val cache = remember(CouiNativeTheme.session) { object { var lastActions: List<CouiToolbarAction>? = null } }
    CouiNativeViewHost(
        componentName = "COUIToolbar",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val toolbar = session.constructView("com.coui.appcompat.toolbar.COUIToolbar")
                session.invokeMethod(toolbar, "setNavigationOnClickListener", View.OnClickListener {
                    latestOnNavClick?.invoke()
                })
                session.bindListener(toolbar, "setOnMenuItemClickListener") { _, args ->
                    val item = args?.firstOrNull() as? MenuItem ?: return@bindListener
                    latestOnActionClick(item.itemId)
                }
                toolbar
            }
        },
        update = { session, toolbar ->
            session.runOnUi {
                session.invokeMethod(toolbar, "setTitle", title as CharSequence)
                session.invokeMethod(toolbar, "setSubtitle", (subtitle ?: "") as CharSequence)
                if (navigationIcon != null) {
                    session.invokeMethod(toolbar, "setNavigationIcon", navigationIcon)
                } else if (latestOnNavClick != null) {
                    val backId = session.context.resources.getIdentifier(
                        "coui_back_arrow",
                        "drawable",
                        ColorOs17SettingsComponents.SETTINGS_PACKAGE,
                    )
                    if (backId != 0) session.invokeMethod(toolbar, "setNavigationIcon", backId)
                } else {
                    session.invokeMethod(toolbar, "setNavigationIcon", null as Drawable?)
                }
                if (cache.lastActions != actions) {
                    session.invokeMethod(toolbar, "clearMenu")
                    val menu = session.invokeMethod(toolbar, "getMenu") as Menu
                    actions.forEachIndexed { index, action ->
                        val item = menu.add(0, action.id, index, action.title)
                        if (action.icon != null) item.icon = action.icon
                        item.isEnabled = action.enabled
                        item.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
                    }
                    cache.lastActions = actions
                }
            }
        },
        onRelease = { session, toolbar ->
            session.runOnUi { session.invokeMethod(toolbar, "dismissPopupMenus") }
        },
    )
}

@Composable
fun CouiFloatingNavigationBar(
    items: List<CouiNavItem>,
    selectedId: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    useFrameworkMaterial: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnSelected by rememberUpdatedState(onSelected)
    val cache = remember(CouiNativeTheme.session) {
        object {
            var lastItems: List<CouiNavItem>? = null
            var syncing = false
        }
    }
    CouiNativeViewHost(
        componentName = "COUIBottomFloatingNavigationBar",
        modifier = modifier,
        contentPadding = contentPadding,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            val compatItems = items.map { ColorOs17NavigationItem(it.id, it.title, it.icon) }
            session.createNavigation(compatItems, selectedId) { id ->
                if (!cache.syncing) latestOnSelected(id)
            }.also { result ->
                if (result.isSuccess) cache.lastItems = items
            }
        },
        update = { session, nav ->
            session.runOnUi {
                cache.syncing = true
                try {
                    if (cache.lastItems != items && items.isNotEmpty()) {
                        val nativeItems = buildFloatingNavItems(session, items)
                        session.invokeMethod(nav, "addItems", nativeItems)
                        cache.lastItems = items
                    }
                    // false enables TYPE_FRAMEWORK_BOTTOM_BAR; true clears native blur.
                    session.invokeMethod(nav, "setIsDrawableMaterialEffect", !useFrameworkMaterial)
                    items.forEach { item ->
                        if (item.redDotMode > 0) {
                            session.invokeMethod(nav, "setRedDot", item.id, item.redDotMode, item.redDotCount)
                        }
                    }
                    if (session.invokeMethod(nav, "getSelectedItemId") != selectedId) {
                        session.invokeMethod(nav, "setSelectedItemId", selectedId)
                    }
                } finally {
                    cache.syncing = false
                }
            }
        },
    )
}

@Composable
fun CouiFloatingAccessoryNavigationBar(
    items: List<CouiNavItem>,
    selectedId: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    startAccessoryIcon: Drawable? = null,
    onStartAccessoryClick: (() -> Unit)? = null,
    endAccessoryIcon: Drawable? = null,
    onEndAccessoryClick: (() -> Unit)? = null,
    showStartAccessory: Boolean = startAccessoryIcon != null,
    showEndAccessory: Boolean = endAccessoryIcon != null,
    animateAccessory: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnSelected by rememberUpdatedState(onSelected)
    val latestStartClick by rememberUpdatedState(onStartAccessoryClick)
    val latestEndClick by rememberUpdatedState(onEndAccessoryClick)
    val cache = remember(CouiNativeTheme.session) {
        object {
            var lastItems: List<CouiNavItem>? = null
            var syncing = false
            var initialized = false
            var startVisible = false
            var endVisible = false
        }
    }
    CouiNativeViewHost(
        componentName = "COUIBottomFloatingAccessoryNavigationBar",
        modifier = modifier,
        contentPadding = contentPadding,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val nav = session.constructView(
                    "com.coui.appcompat.bottomfloatingaccessorynavigationbar.COUIBottomFloatingAccessoryNavigationBar",
                )
                session.bindListener(nav, "setOnItemSelectedListener") { _, args ->
                    if (!cache.syncing) {
                        val item = args?.getOrNull(1) ?: return@bindListener
                        latestOnSelected(session.invokeMethod(item, "getId") as Int)
                    }
                }
                session.bindListener(nav, "setOnStartAccessoryClickListener") { _, _ -> latestStartClick?.invoke() }
                session.bindListener(nav, "setOnEndAccessoryClickListener") { _, _ -> latestEndClick?.invoke() }
                nav
            }
        },
        update = { session, nav ->
            session.runOnUi {
                cache.syncing = true
                try {
                    if (cache.lastItems != items && items.isNotEmpty()) {
                        session.invokeMethod(nav, "addItems", buildFloatingNavItems(session, items))
                        cache.lastItems = items
                    }
                    if (startAccessoryIcon != null) {
                        session.invokeMethod(nav, "setStartAccessoryDrawable", startAccessoryIcon)
                    }
                    if (endAccessoryIcon != null) {
                        session.invokeMethod(nav, "setEndAccessoryDrawable", endAccessoryIcon)
                    }
                    val wantStart = showStartAccessory && startAccessoryIcon != null
                    val wantEnd = showEndAccessory && endAccessoryIcon != null
                    val animate = cache.initialized && animateAccessory
                    if (wantStart != cache.startVisible || !cache.initialized) {
                        session.invokeMethod(
                            nav,
                            if (wantStart) "showStartAccessoryView" else "hideStartAccessoryView",
                            animate,
                        )
                        cache.startVisible = wantStart
                    }
                    if (wantEnd != cache.endVisible || !cache.initialized) {
                        session.invokeMethod(
                            nav,
                            if (wantEnd) "showEndAccessoryView" else "hideEndAccessoryView",
                            animate,
                        )
                        cache.endVisible = wantEnd
                    }
                    cache.initialized = true
                    if (session.invokeMethod(nav, "getSelectedItemId") != selectedId) {
                        session.invokeMethod(nav, "setSelectedItemId", selectedId)
                    }
                } finally {
                    cache.syncing = false
                }
            }
        },
    )
}

@Composable
fun CouiNavigationBar(
    items: List<CouiNavItem>,
    selectedId: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnSelected by rememberUpdatedState(onSelected)
    val cache = remember(CouiNativeTheme.session) {
        object {
            var lastItems: List<CouiNavItem>? = null
            var syncing = false
        }
    }
    CouiNativeViewHost(
        componentName = "COUINavigationView",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val nav = session.constructView("com.coui.appcompat.bottomnavigation.COUINavigationView")
                session.bindListener(nav, "setOnItemSelectedListener") { _, args ->
                    if (!cache.syncing) {
                        val menuItem = args?.firstOrNull() as? MenuItem ?: return@bindListener
                        latestOnSelected(menuItem.itemId)
                    }
                }
                nav
            }
        },
        update = { session, nav ->
            session.runOnUi {
                cache.syncing = true
                try {
                    if (cache.lastItems != items) {
                        val menu = session.invokeMethod(nav, "getMenu") as Menu
                        menu.clear()
                        items.forEachIndexed { index, item ->
                            val mi = menu.add(0, item.id, index, item.title)
                            if (item.icon != null) mi.icon = item.icon
                        }
                        cache.lastItems = items
                    }
                    val menu = session.invokeMethod(nav, "getMenu") as Menu
                    menu.findItem(selectedId)?.isChecked = true
                } finally {
                    cache.syncing = false
                }
            }
        },
    )
}

@Composable
fun CouiFloatingToolbar(
    actions: List<CouiToolbarAction>,
    onActionClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnActionClick by rememberUpdatedState(onActionClick)
    val cache = remember(CouiNativeTheme.session) { object { var lastActions: List<CouiToolbarAction>? = null } }
    CouiNativeViewHost(
        componentName = "COUIBottomFloatingToolbar",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val bar = session.constructView("com.coui.appcompat.bottomfloatingtoolbar.COUIBottomFloatingToolbar")
                session.bindListener(bar, "registerItemClick") { _, args ->
                    val itemView = args?.firstOrNull() as? View ?: return@bindListener
                    latestOnActionClick(itemView.id)
                }
                bar
            }
        },
        update = { session, bar ->
            session.runOnUi {
                if (cache.lastActions != actions) {
                    val builderClass = session.loadClass(
                        "com.coui.appcompat.bottomfloatingtoolbar.COUIBottomFloatingToolbarItem\$Builder",
                    )
                    val nativeItems = actions.map { action ->
                        val builder = builderClass.getConstructor().newInstance()
                        session.invokeMethod(builder, "setId", action.id)
                        session.invokeMethod(builder, "setTitle", action.title)
                        if (action.icon != null) session.invokeMethod(builder, "setIcon", action.icon)
                        val item = session.invokeMethod(builder, "build")!!
                        session.invokeMethod(item, "setDescription", action.description as CharSequence)
                        session.invokeMethod(item, "setEnabled", action.enabled)
                        session.invokeMethod(item, "setShowRedDot", action.showRedDot)
                        item
                    }
                    session.invokeMethod(bar, "setItemList", nativeItems)
                    cache.lastActions = actions
                }
            }
        },
        onRelease = { session, bar ->
            session.runOnUi { session.invokeMethod(bar, "unRegisterItemClick") }
        },
    )
}

@Composable
fun CouiFloatingEditToolbar(
    actions: List<CouiToolbarAction>,
    onActionClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnActionClick by rememberUpdatedState(onActionClick)
    val cache = remember(CouiNativeTheme.session) { object { var lastActions: List<CouiToolbarAction>? = null } }
    CouiNativeViewHost(
        componentName = "COUIBottomFloatingEditToolbar",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val bar = session.constructView("com.coui.appcompat.bottomfloatingedittoolbar.COUIBottomFloatingEditToolbar")
                session.bindListener(bar, "setOnItemClickListener") { _, args ->
                    val item = args?.getOrNull(1) ?: return@bindListener
                    latestOnActionClick(session.invokeMethod(item, "getId") as Int)
                }
                bar
            }
        },
        update = { session, bar ->
            session.runOnUi {
                if (cache.lastActions != actions) {
                    val builderClass = session.loadClass(
                        "com.coui.appcompat.bottomfloatingedittoolbar.COUIBottomFloatingEditToolbarItem\$Builder",
                    )
                    val nativeItems = actions.map { action ->
                        val builder = builderClass.getConstructor().newInstance()
                        session.invokeMethod(builder, "setId", action.id)
                        session.invokeMethod(builder, "setTitle", action.title)
                        if (action.icon != null) session.invokeMethod(builder, "setIcon", action.icon)
                        session.invokeMethod(builder, "build")!!
                    }
                    session.invokeMethod(bar, "addItems", nativeItems)
                    actions.forEach { action ->
                        session.invokeMethod(bar, "setItemEnable", action.id, action.enabled)
                    }
                    session.invokeMethod(bar, "showMenuView")
                    cache.lastActions = actions
                }
            }
        },
    )
}

@Composable
fun CouiTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val latestOnSelectedIndexChange by rememberUpdatedState(onSelectedIndexChange)
    val cache = remember(CouiNativeTheme.session) {
        object {
            var lastTabs: List<String>? = null
            var syncing = false
        }
    }
    CouiNativeViewHost(
        componentName = "COUITabLayout",
        modifier = modifier,
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val layout = session.constructView("com.coui.appcompat.tablayout.COUITabLayout")
                session.bindListener(layout, "addOnTabSelectedListener") { method, args ->
                    if (!cache.syncing && method == "onTabSelected") {
                        val pos = session.invokeMethod(layout, "getSelectedTabPosition") as? Int
                        if (pos != null && pos >= 0) {
                            latestOnSelectedIndexChange(pos)
                        } else {
                            val tab = args?.firstOrNull()
                            val text = tab?.let { session.invokeMethod(it, "getText")?.toString() }
                            val idx = tabs.indexOf(text)
                            if (idx >= 0) latestOnSelectedIndexChange(idx)
                        }
                    }
                }
                layout
            }
        },
        update = { session, layout ->
            session.runOnUi {
                cache.syncing = true
                try {
                    if (cache.lastTabs != tabs) {
                        session.invokeMethod(layout, "removeAllTabs")
                        for (title in tabs) {
                            val tab = session.invokeMethod(layout, "newTab")!!
                            session.invokeMethod(tab, "setText", title as CharSequence)
                            session.invokeMethod(layout, "addTab", tab)
                        }
                        cache.lastTabs = tabs
                    }
                    val current = session.invokeMethod(layout, "getSelectedTabPosition") as? Int
                    if (selectedIndex in tabs.indices && current != selectedIndex) {
                        val tab = session.invokeMethod(layout, "getTabAt", selectedIndex)
                        if (tab != null) session.invokeMethod(layout, "selectTab", tab)
                    }
                } finally {
                    cache.syncing = false
                }
            }
        },
        onRelease = { session, layout ->
            session.runOnUi { session.invokeMethod(layout, "clearOnTabSelectedListeners") }
        },
    )
}

@Composable
fun CouiAppBarBlurOverlay(
    height: Dp,
    modifier: Modifier = Modifier,
    surfaceColor: Int? = null,
    alpha: Float = 1f,
    unavailable: (@Composable (String, Throwable) -> Unit)? = null,
    onError: ((Throwable) -> Unit)? = null,
) {
    val targetHeightPx = with(LocalDensity.current) { height.roundToPx().coerceAtLeast(1) }
    val cache = remember(CouiNativeTheme.session) {
        object {
            var lastSurfaceColor: Int? = null
        }
    }
    CouiNativeViewHost(
        componentName = "AppBarBlurOverlayView",
        modifier = modifier.fillMaxWidth().height(height),
        heightPx = { targetHeightPx },
        unavailable = unavailable,
        onError = onError,
        factory = { session ->
            session.runOnUi {
                val overlay = session.constructView("com.coui.appcompat.toolbar.AppBarBlurOverlayView")
                overlay.setWillNotDraw(false)
                val baseColor = surfaceColor ?: session.resolveThemeColor("couiColorBackgroundWithCard")
                if (baseColor != null) {
                    overlay.setBackgroundColor(baseColor)
                }
                cache.lastSurfaceColor = baseColor
                session.invokeStatic(
                    "com.coui.appcompat.toolbar.AppBarBlurHelper",
                    "setUpGradientBlurBackground",
                    overlay,
                )
                overlay
            }
        },
        update = { session, overlay ->
            session.runOnUi {
                val baseColor = surfaceColor ?: session.resolveThemeColor("couiColorBackgroundWithCard")
                if (cache.lastSurfaceColor != baseColor) {
                    session.invokeStatic(
                        "com.coui.appcompat.toolbar.AppBarBlurHelper",
                        "clearGradientBlur",
                        overlay,
                    )
                    if (baseColor != null) {
                        overlay.setBackgroundColor(baseColor)
                    }
                    session.invokeStatic(
                        "com.coui.appcompat.toolbar.AppBarBlurHelper",
                        "setUpGradientBlurBackground",
                        overlay,
                    )
                    cache.lastSurfaceColor = baseColor
                }
                val clampedAlpha = alpha.coerceIn(0f, 1f)
                if (overlay.alpha != clampedAlpha) {
                    overlay.alpha = clampedAlpha
                }
                val targetVisibility = if (clampedAlpha <= 0f) View.INVISIBLE else View.VISIBLE
                if (overlay.visibility != targetVisibility) {
                    overlay.visibility = targetVisibility
                }
            }
        },
        onRelease = { session, overlay ->
            session.runOnUi {
                session.invokeStatic(
                    "com.coui.appcompat.toolbar.AppBarBlurHelper",
                    "clearGradientBlur",
                    overlay,
                )
            }
        },
    )
}

private fun buildFloatingNavItems(
    session: ColorOs17SettingsComponents,
    items: List<CouiNavItem>,
): List<Any> {
    val builderClass = session.loadClass(
        "com.coui.appcompat.bottomfloatingnavigationbar.COUIBottomFloatingNavigationBarItem\$Builder",
    )
    return items.map { item ->
        val builder = builderClass.getConstructor().newInstance()
        session.invokeMethod(builder, "setId", item.id)
        session.invokeMethod(builder, "setTitle", item.title)
        session.invokeMethod(builder, "setIcon", item.icon)
        session.invokeMethod(builder, "build")!!
    }
}
