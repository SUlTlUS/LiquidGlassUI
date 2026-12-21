package dev.liquidglass.coui.sample

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.liquidglass.coui.CouiAppBarBlurOverlay
import dev.liquidglass.coui.CouiCardPosition
import dev.liquidglass.coui.CouiJumpPreference
import dev.liquidglass.coui.CouiListPreference
import dev.liquidglass.coui.CouiMarkPreference
import dev.liquidglass.coui.CouiNativeComponentRegistry
import dev.liquidglass.coui.CouiPreference
import dev.liquidglass.coui.CouiPreferenceCategory
import dev.liquidglass.coui.CouiSearchBar
import dev.liquidglass.coui.CouiSwitchPreference
import dev.liquidglass.coui.CouiText
import kotlin.math.roundToInt

@Composable
fun SampleCouiPage(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    extraBottomPadding: Dp = 16.dp,
    listState: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,
) {
    val palette = LocalSamplePalette.current
    val hostBottom = LocalHostBottomPadding.current
    val density = LocalDensity.current
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var topBarHeightPx by remember { mutableIntStateOf(0) }
    val topBarHeight = if (topBarHeightPx > 0) {
        with(density) { topBarHeightPx.toDp() }
    } else {
        statusTop + 56.dp
    }
    val blurThresholdPx = with(density) { 30.dp.toPx() }
    val blurAlpha by remember(listState, blurThresholdPx) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                (listState.firstVisibleItemScrollOffset / blurThresholdPx).coerceIn(0f, 1f)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.pageBg),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = topBarHeight + 4.dp,
                bottom = maxOf(hostBottom, navBottom) + extraBottomPadding,
            ),
            content = content,
        )

        CouiAppBarBlurOverlay(
            height = topBarHeight + 24.dp,
            surfaceColor = palette.pageBg.toArgb(),
            alpha = blurAlpha,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        dev.liquidglass.coui.CouiToolbar(
            title = title,
            subtitle = subtitle,
            onNavigationClick = onBack,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .onSizeChanged { topBarHeightPx = it.height }
                .padding(top = statusTop),
        )
    }
}

@Composable
fun SampleCouiSearchPage(
    title: String,
    query: String,
    onQueryChange: (String) -> Unit,
    searching: Boolean,
    onSearchingChange: (Boolean) -> Unit,
    searchPlaceholder: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    compactSpacer: Boolean = false,
    extraBottomPadding: Dp = 16.dp,
    listState: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,
) {
    val palette = LocalSamplePalette.current
    val hostBottom = LocalHostBottomPadding.current
    val density = LocalDensity.current
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val searchBarHeight = 52.dp
    val blurExtraHeight = 14.dp
    val defaultTitlePx = with(density) { 58.dp.roundToPx() }
    var titleAreaHeightPx by remember { mutableIntStateOf(0) }
    val collapseRangePx = if (titleAreaHeightPx > 0) titleAreaHeightPx else defaultTitlePx
    val titleAreaHeight = with(density) { collapseRangePx.toDp() }
    val scrollProgress by remember(listState, collapseRangePx) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                (listState.firstVisibleItemScrollOffset / collapseRangePx.toFloat()).coerceIn(0f, 1f)
            }
        }
    }
    val editLiftProgress by animateFloatAsState(
        targetValue = if (searching) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 420f),
        label = "coui_search_edit_lift",
    )
    val effectiveCollapseProgress = maxOf(scrollProgress, editLiftProgress)
    val blurThresholdPx = with(density) { 30.dp.toPx() }
    val blurAlpha by remember(listState, blurThresholdPx) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                (listState.firstVisibleItemScrollOffset / blurThresholdPx).coerceIn(0f, 1f)
            }
        }
    }
    val effectiveBlurAlpha = maxOf(blurAlpha, editLiftProgress)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.pageBg),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = statusTop,
                bottom = maxOf(hostBottom, navBottom) + extraBottomPadding,
            ),
        ) {
            item(key = "search_header_spacer") {
                Spacer(
                    modifier = Modifier.height(
                        if (compactSpacer) searchBarHeight + 6.dp else titleAreaHeight + searchBarHeight + 6.dp,
                    ),
                )
            }
            content()
        }

        CouiAppBarBlurOverlay(
            height = statusTop + searchBarHeight + blurExtraHeight,
            surfaceColor = palette.pageBg.toArgb(),
            alpha = effectiveBlurAlpha,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        dev.liquidglass.coui.CouiToolbar(
            title = title,
            subtitle = subtitle,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = statusTop)
                .onSizeChanged {
                    if (it.height > 0) titleAreaHeightPx = it.height
                }
                .offset { IntOffset(0, -(collapseRangePx * effectiveCollapseProgress).roundToInt()) }
                .graphicsLayer {
                    alpha = 1f - (effectiveCollapseProgress / 0.65f).coerceIn(0f, 1f)
                },
        )

        CouiSearchBar(
            query = query,
            onQueryChange = onQueryChange,
            placeholder = searchPlaceholder,
            editState = searching,
            onStateChange = onSearchingChange,
            noMaterialInContent = true,
            noShadowInNormalState = true,
            materialProgress = scrollProgress,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = statusTop)
                .offset { IntOffset(0, (collapseRangePx * (1f - effectiveCollapseProgress)).roundToInt()) },
        )
    }
}

@Composable
fun SamplePreferenceSection(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalSamplePalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        if (!title.isNullOrBlank()) {
            CouiPreferenceCategory(title = title)
        }
        Column(modifier = Modifier.fillMaxWidth(), content = content)
        if (!footer.isNullOrBlank()) {
            CouiText(
                text = footer,
                textSizeSp = 12f,
                textColor = palette.labelSecondary.toArgb(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
fun SampleInfoRow(
    title: String,
    summary: String? = null,
    assignment: String? = null,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    onClick: () -> Unit = {},
) {
    CouiPreference(
        title = title,
        summary = summary,
        assignment = assignment,
        cardPosition = cardPosition,
        onClick = onClick,
    )
}

@Composable
fun SampleNavRow(
    title: String,
    summary: String? = null,
    assignment: String? = null,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
    onClick: () -> Unit,
) {
    CouiJumpPreference(
        title = title,
        summary = summary,
        assignment = assignment,
        cardPosition = cardPosition,
        onClick = onClick,
    )
}

@Composable
fun SampleSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
) {
    CouiSwitchPreference(
        title = title,
        checked = checked,
        onCheckedChange = onCheckedChange,
        summary = summary,
        cardPosition = cardPosition,
    )
}

@Composable
fun SampleMarkRow(
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
    summary: String? = null,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
) {
    var resyncToken by remember { mutableIntStateOf(0) }
    CouiMarkPreference(
        title = title,
        checked = selected,
        onCheckedChange = { checked ->
            if (checked) {
                onSelect()
            } else if (selected) {
                resyncToken++
            }
        },
        modifier = if (resyncToken >= 0) Modifier else Modifier,
        summary = summary,
        cardPosition = cardPosition,
    )
}

@Composable
fun SampleListRow(
    title: String,
    entries: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    summary: String? = null,
    cardPosition: CouiCardPosition = CouiCardPosition.Full,
) {
    CouiListPreference(
        title = title,
        entries = entries,
        selectedIndex = selectedIndex,
        onSelected = onSelected,
        summary = summary,
        assignment = entries.getOrNull(selectedIndex).orEmpty(),
        cardPosition = cardPosition,
    )
}

fun LazyListScope.demoPlayground(
    key: String = "playground",
    content: @Composable ColumnScope.() -> Unit,
) {
    item(key = key) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
fun DemoPlaygroundPreview(
    caption: String? = null,
    horizontalPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        CouiPreferenceCategory(title = "实时预览")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content()
            if (!caption.isNullOrBlank()) {
                DemoValueCaption(
                    text = caption,
                    modifier = if (horizontalPadding == 0.dp) {
                        Modifier.padding(horizontal = 16.dp)
                    } else {
                        Modifier
                    },
                )
            }
        }
    }
}

@Composable
fun DemoPlaygroundControls(
    content: @Composable ColumnScope.() -> Unit,
) {
    SamplePreferenceSection(title = "参数控制", content = content)
}

fun LazyListScope.demoVariant(
    key: String,
    title: String,
    horizontalPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    item(key = key) {
        Column(modifier = Modifier.fillMaxWidth()) {
            CouiPreferenceCategory(title = title)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content,
            )
        }
    }
}

fun LazyListScope.demoMetadata(
    registryKeys: List<String>,
) {
    item(key = "native_metadata") {
        val infos = registryKeys.mapNotNull { CouiNativeComponentRegistry.find(it) }
        if (infos.isNotEmpty()) {
            SamplePreferenceSection(title = "原生映射信息") {
                infos.forEachIndexed { index, info ->
                    val suffix = if (info.extractedSource) "" else "（仅运行期探测）"
                    SampleInfoRow(
                        title = info.composableName,
                        summary = "suqi8/coui：${info.suqi8Counterpart}\n${info.nativeClassName}$suffix",
                        cardPosition = CouiCardPosition.forIndex(index, infos.size),
                    )
                }
            }
        }
    }
}

@Composable
fun DemoValueCaption(
    text: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSamplePalette.current
    CouiText(
        text = text,
        textSizeSp = 13f,
        textColor = palette.labelSecondary.toArgb(),
        modifier = modifier.fillMaxWidth(),
    )
}
