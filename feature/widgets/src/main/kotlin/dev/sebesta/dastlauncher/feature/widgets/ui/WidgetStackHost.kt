package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetHostView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.ui.LocalWidgetColumnPadding
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.data.widgets.WidgetStack
import dev.sebesta.dastlauncher.data.widgets.WidgetStackHeight
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetStackRecord
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
internal fun WidgetStackHost(
    stack: WidgetStackRecord,
    members: List<WidgetPlacement>,
    session: WidgetHostSession,
    windowHeightDp: Int,
    density: Float,
    actions: HomeInlineSlotActions,
    onViewReady: (String, AppWidgetHostView?) -> Unit,
    onTouchDown: (String) -> Unit,
    onBoundsChange: (Rect?) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (members.size < 2) return
    val reducedMotion = DastTheme.reducedMotion
    val pageCount = members.size
    val pagerState = rememberPagerState(
        initialPage = stack.selectedPage.coerceIn(0, members.lastIndex),
    ) { pageCount }
    val scope = rememberCoroutineScope()
    val stackBounds = remember(windowHeightDp) { WidgetHeightBounds.forProvider(windowHeightDp) }
    val stackHeightDp = resolveStackHeightDp(members, session, windowHeightDp, density, stackBounds)
    val currentPage = pagerState.settledPage.coerceIn(0, members.lastIndex)
    val pageLabel = stringResource(R.string.widgets_stack_page, currentPage + 1, members.size)
    val currentOnBoundsChange by rememberUpdatedState(onBoundsChange)

    val haptics by rememberUpdatedState(rememberDastHaptics())
    var askedPage by remember(stack.id) { mutableStateOf<Int?>(null) }
    LaunchedEffect(stack.id) {
        var settled = pagerState.settledPage
        snapshotFlow { pagerState.settledPage }.collect { page ->
            if (page != settled && page != askedPage) haptics.perform(DastHaptic.Snap)
            settled = page
            askedPage = null
            actions.onStackPageSelected?.invoke(stack.id, page)
        }
    }
    LaunchedEffect(members.size) {
        if (pagerState.settledPage >= members.size) pagerState.scrollToPage(members.size - 1)
    }
    DisposableEffect(stack.id) {
        onDispose { currentOnBoundsChange(null) }
    }

    fun goToPage(page: Int) {
        val target = page.coerceIn(0, members.lastIndex)
        askedPage = target
        scope.launch {
            if (reducedMotion) pagerState.scrollToPage(target) else pagerState.animateScrollToPage(target)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { currentOnBoundsChange(it.boundsInWindow()) }
            .semantics { contentDescription = pageLabel },
    ) {
        StackPager(
            pagerState = pagerState,
            members = members,
            session = session,
            windowHeightDp = windowHeightDp,
            density = density,
            stackHeightDp = stackHeightDp,
            actions = actions,
            onPage = { page -> goToPage(page) },
            onViewReady = onViewReady,
            onTouchDown = onTouchDown,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun resolveStackHeightDp(
    members: List<WidgetPlacement>,
    session: WidgetHostSession,
    windowHeightDp: Int,
    density: Float,
    bounds: WidgetHeightBounds,
): Int {
    val memberHeights = members.associate { placement ->
        val info = session.infoFor(placement)
        placement.uuid to (
            info?.let {
                widgetHeightLayout(placement, it, windowHeightDp, density).first
            } ?: bounds.minDp
            )
    }
    return WidgetStackHeight.of(
        stack = WidgetStack(memberKeys = members.map { it.uuid }),
        memberHeightsDp = memberHeights,
        bounds = bounds,
    )
}

@Composable
private fun StackPager(
    pagerState: PagerState,
    members: List<WidgetPlacement>,
    session: WidgetHostSession,
    windowHeightDp: Int,
    density: Float,
    stackHeightDp: Int,
    actions: HomeInlineSlotActions,
    onPage: (Int) -> Unit,
    onViewReady: (String, AppWidgetHostView?) -> Unit,
    onTouchDown: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        val resizing = members.any { it.uuid == actions.resizingUuid }
        WidgetResizeFrame(
            resizing = resizing,
            heightDp = stackHeightDp,
            bounds = actions.resizeBounds,
            onHeightChange = actions.onResizeHeight,
            onDone = actions.onResizeEnd,
            outlinePadding = LocalWidgetColumnPadding.current,
            onBoundsChange = actions.onEditorBounds,
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stackHeightDp.dp),
                userScrollEnabled = !resizing,
                pageSpacing = Spacing.Small,
                key = { page -> members.getOrNull(page)?.uuid ?: page },
            ) { page ->
                val placement = members.getOrNull(page) ?: return@HorizontalPager
                StackedWidgetPage(
                    placement = placement,
                    pageIndex = page,
                    pageCount = members.size,
                    session = session,
                    windowHeightDp = windowHeightDp,
                    density = density,
                    stackHeightDp = stackHeightDp,
                    actions = actions,
                    onPage = onPage,
                    onViewReady = onViewReady,
                    onTouchDown = onTouchDown,
                    modifier = Modifier.passing { pagerState.getOffsetDistanceInPages(page) },
                )
            }
        }
        StackIndicator(
            pageCount = members.size,
            currentPage = pagerState.settledPage.coerceIn(0, members.lastIndex),
            position = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
            onPage = onPage,
            modifier = Modifier
                .padding(LocalWidgetColumnPadding.current)
                .align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun StackedWidgetPage(
    placement: WidgetPlacement,
    pageIndex: Int,
    pageCount: Int,
    session: WidgetHostSession,
    windowHeightDp: Int,
    density: Float,
    stackHeightDp: Int,
    actions: HomeInlineSlotActions,
    onPage: (Int) -> Unit,
    onViewReady: (String, AppWidgetHostView?) -> Unit,
    onTouchDown: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnViewReady by rememberUpdatedState(onViewReady)
    val currentOnTouchDown by rememberUpdatedState(onTouchDown)
    val appWidgetId = placement.appWidgetId
    val info = remember(appWidgetId) { session.infoFor(placement) }
    var reloads by remember { mutableIntStateOf(0) }
    val view = remember(appWidgetId, reloads) {
        if (appWidgetId != null && info != null) {
            runCatching { session.createView(appWidgetId, info) }.getOrNull()
        } else {
            null
        }
    }
    DisposableEffect(view) {
        currentOnViewReady(placement.uuid, view)
        onDispose { currentOnViewReady(placement.uuid, null) }
    }
    val memberMaxHeightDp = info?.let {
        widgetHeightLayout(placement, it, windowHeightDp, density).second
    } ?: stackHeightDp
    val optionActions = hostedWidgetOptionActions(placement, actions).copy(
        previousPageLabel = stringResource(R.string.widgets_stack_previous),
        onPreviousPage = if (pageIndex > 0) ({ onPage(pageIndex - 1) }) else null,
        nextPageLabel = stringResource(R.string.widgets_stack_next),
        onNextPage = if (pageIndex < pageCount - 1) ({ onPage(pageIndex + 1) }) else null,
    )
    InlineItemBody(
        placement = placement,
        info = info,
        view = view,
        onReload = { reloads++ },
        index = pageIndex,
        totalCount = pageCount,
        actions = actions,
        windowHeightDp = windowHeightDp,
        density = density,
        onTouchDown = { currentOnTouchDown(placement.uuid) },
        onBoundsChange = {},
        moveActionsOverride = HostedWidgetMoveActions(),
        optionActionsOverride = optionActions,
        heightDpOverride = stackHeightDp,
        resizesItself = false,
        maxHeightDpOverride = if (LocalDensity.current.fontScale > 1f) {
            maxOf(stackHeightDp, memberMaxHeightDp)
        } else {
            stackHeightDp
        },
        modifier = modifier.fillMaxSize().widgetSides(placement, view),
    )
}

@Composable
private fun Modifier.passing(distanceInPages: () -> Float): Modifier {
    if (DastTheme.reducedMotion) return this
    return graphicsLayer {
        val away = abs(distanceInPages()).coerceIn(0f, 1f)
        val scale = lerp(1f, WidgetTokens.PASSING_PAGE_SCALE, away)
        scaleX = scale
        scaleY = scale
        alpha = lerp(1f, WidgetTokens.PASSING_PAGE_ALPHA, away)
    }
}
