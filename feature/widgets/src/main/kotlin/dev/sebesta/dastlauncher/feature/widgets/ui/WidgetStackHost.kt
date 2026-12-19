package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetHostView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.data.widgets.WidgetStack
import dev.sebesta.dastlauncher.data.widgets.WidgetStackHeight
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetStackRecord
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import kotlinx.coroutines.launch

/**
 * A swipeable stack of placed widgets: one uniform height, the tallest page, with dots and previous/next
 * buttons as the non-gesture path. The selected page persists so a recreated slot reopens on it.
 */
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

    LaunchedEffect(stack.id) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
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
            modifier = Modifier
                .fillMaxWidth()
                .height(stackHeightDp.dp),
        )
    }
}

/** The uniform stack height: the tallest member page, clamped to the provider bounds. */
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
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) { page ->
            // Members can shrink under a settled pager (a page removed while it was showing); composing
            // an out-of-range page must not crash home before the scroll correction runs.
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
            )
        }
        StackPageControls(
            pageCount = members.size,
            currentPage = pagerState.settledPage.coerceIn(0, members.lastIndex),
            onPage = onPage,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.ExtraSmall),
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
        maxHeightDpOverride = if (LocalDensity.current.fontScale > 1f) {
            maxOf(stackHeightDp, memberMaxHeightDp)
        } else {
            stackHeightDp
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun StackPageControls(
    pageCount: Int,
    currentPage: Int,
    onPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val previousLabel = stringResource(R.string.widgets_stack_previous)
    val nextLabel = stringResource(R.string.widgets_stack_next)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = { onPage(currentPage - 1) },
            enabled = currentPage > 0,
            modifier = Modifier
                .sizeIn(minWidth = Sizes.MinTouchTarget, minHeight = Sizes.MinTouchTarget)
                .semantics { contentDescription = previousLabel },
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = null,
                modifier = Modifier.size(Sizes.RowIcon),
            )
        }
        StackPageDots(pageCount = pageCount, currentPage = currentPage)
        IconButton(
            onClick = { onPage(currentPage + 1) },
            enabled = currentPage < pageCount - 1,
            modifier = Modifier
                .sizeIn(minWidth = Sizes.MinTouchTarget, minHeight = Sizes.MinTouchTarget)
                .semantics { contentDescription = nextLabel },
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(Sizes.RowIcon),
            )
        }
    }
}

@Composable
private fun StackPageDots(pageCount: Int, currentPage: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        repeat(pageCount) { page ->
            val color = if (page == currentPage) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = INACTIVE_DOT_ALPHA)
            }
            Box(
                modifier = Modifier
                    .size(Sizes.UnreadMarker)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun StackPageControlsPreview() {
    DastLauncherTheme {
        StackPageControls(pageCount = 3, currentPage = 1, onPage = {})
    }
}

private const val INACTIVE_DOT_ALPHA = 0.4f
