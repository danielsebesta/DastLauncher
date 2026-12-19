package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightMetrics
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.WidgetsViewModel
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetStackRecord
import dev.sebesta.dastlauncher.feature.widgets.host.DastAppWidgetHostView
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import dev.sebesta.dastlauncher.feature.widgets.resize.WidgetResizePolicy
import kotlin.math.max
import kotlin.math.min

/**
 * Single-widget overload retained for callers and tests that render one slot directly.
 */
@Composable
internal fun HomeInlineWidgetSlot(
    placement: WidgetPlacement?,
    session: WidgetHostSession,
    slot: WidgetSlotState,
    onOptions: () -> Unit,
    onReplace: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    resizing: Boolean = false,
    resizeBounds: WidgetHeightBounds? = null,
    onResizeHeight: (Int) -> Unit = {},
    onResizeEnd: () -> Unit = {},
    windowHeightDp: Int? = null,
) {
    HomeInlineWidgetsSlot(
        placements = listOfNotNull(placement),
        session = session,
        slot = slot,
        actions = HomeInlineSlotActions(
            onOptions = { onOptions() },
            onReplace = { onReplace() },
            onRemove = { onRemove() },
            resizingUuid = placement?.uuid?.takeIf { resizing },
            resizeBounds = resizeBounds,
            onResizeHeight = onResizeHeight,
            onResizeEnd = onResizeEnd,
        ),
        modifier = modifier,
        windowHeightDp = windowHeightDp,
    )
}

/**
 * The widgets under the header, or nothing at all: with no widgets the slot has no height, so the favourites start
 * where they would without it. A widget whose provider is gone and one that fails to build become cards, never a
 * crash (widgets spec rules 24 and 26). Each widget may span full width or use the default horizontal inset.
 * A widget that fills the screen is drawn by [WidgetFillHost] and one that replaces the clock by the header slot
 * instead, so this slot does not attach a second view.
 */
@Composable
internal fun HomeInlineWidgetsSlot(
    placements: List<WidgetPlacement>,
    session: WidgetHostSession,
    slot: WidgetSlotState,
    actions: HomeInlineSlotActions,
    modifier: Modifier = Modifier,
    windowHeightDp: Int? = null,
    stacks: List<WidgetStackRecord> = emptyList(),
) {
    if (placements.isEmpty()) return
    val density = LocalDensity.current.density
    val containerHeightPx = LocalWindowInfo.current.containerSize.height
    val effectiveWindowHeightDp = windowHeightDp ?: if (containerHeightPx > 0) {
        with(LocalDensity.current) { containerHeightPx.toDp().value.toInt() }.coerceAtLeast(1)
    } else {
        WidgetsViewModel.DEFAULT_HEIGHT_DP
    }

    val viewsByUuid = remember { mutableStateMapOf<String, AppWidgetHostView>() }
    val boundsByUuid = remember { mutableStateMapOf<String, Rect>() }
    var lastTouchedUuid by remember { mutableStateOf<String?>(null) }
    val currentPlacements by rememberUpdatedState(placements)
    val currentOnOptions by rememberUpdatedState(actions.onOptions)

    DisposableEffect(slot) {
        slot.onLongPress = {
            val current = currentPlacements
            val targetUuid = lastTouchedUuid?.takeIf { id -> current.any { it.uuid == id } }
                ?: current.firstOrNull()?.uuid
            if (targetUuid != null) {
                (viewsByUuid[targetUuid] as? DastAppWidgetHostView)?.claimTouch()
                currentOnOptions(targetUuid)
            }
        }
        onDispose {
            slot.onLongPress = null
            slot.bounds = null
        }
    }

    val items = remember(placements, stacks) { homeSlotItems(placements, stacks) }
    Column(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            HomeSlotItemEntry(
                item = item,
                index = index,
                totalCount = items.size,
                session = session,
                windowHeightDp = effectiveWindowHeightDp,
                density = density,
                actions = actions,
                onViewReady = { uuid, view ->
                    if (view != null) {
                        viewsByUuid[uuid] = view
                    } else {
                        viewsByUuid.remove(uuid)
                    }
                },
                onBoundsChange = { uuid, rect ->
                    if (rect != null) {
                        boundsByUuid[uuid] = rect
                    } else {
                        boundsByUuid.remove(uuid)
                    }
                    slot.bounds = unionRect(boundsByUuid.values)
                },
                onTouchUuid = { lastTouchedUuid = it },
            )
        }
    }
}

@Composable
private fun HomeSlotItemEntry(
    item: HomeSlotItem,
    index: Int,
    totalCount: Int,
    session: WidgetHostSession,
    windowHeightDp: Int,
    density: Float,
    actions: HomeInlineSlotActions,
    onViewReady: (String, AppWidgetHostView?) -> Unit,
    onBoundsChange: (String, Rect?) -> Unit,
    onTouchUuid: (String) -> Unit,
) {
    when (item) {
        is HomeSlotItem.Single -> key(item.placement.uuid) {
            SingleInlineWidgetItem(
                placement = item.placement,
                index = index,
                totalCount = totalCount,
                session = session,
                windowHeightDp = windowHeightDp,
                density = density,
                actions = actions,
                onViewReady = { view -> onViewReady(item.placement.uuid, view) },
                onTouchDown = { onTouchUuid(item.placement.uuid) },
                onBoundsChange = { rect -> onBoundsChange(item.placement.uuid, rect) },
            )
        }

        is HomeSlotItem.Stack -> key(item.stack.id) {
            WidgetStackHost(
                stack = item.stack,
                members = item.members,
                session = session,
                windowHeightDp = windowHeightDp,
                density = density,
                actions = actions,
                onViewReady = onViewReady,
                onTouchDown = onTouchUuid,
                onBoundsChange = { rect -> onBoundsChange(item.stack.id, rect) },
            )
        }
    }
}

@Composable
private fun SingleInlineWidgetItem(
    placement: WidgetPlacement,
    index: Int,
    totalCount: Int,
    session: WidgetHostSession,
    windowHeightDp: Int,
    density: Float,
    actions: HomeInlineSlotActions,
    onViewReady: (AppWidgetHostView?) -> Unit,
    onTouchDown: () -> Unit,
    onBoundsChange: (Rect?) -> Unit,
) {
    val currentOnViewReady by rememberUpdatedState(onViewReady)
    val horizontalPadding = if (placement.fullWidth) 0.dp else Spacing.Large
    val slotModifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = horizontalPadding, vertical = Spacing.Small)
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
        currentOnViewReady(view)
        onDispose { currentOnViewReady(null) }
    }
    InlineItemBody(
        placement = placement,
        info = info,
        view = view,
        onReload = { reloads++ },
        index = index,
        totalCount = totalCount,
        actions = actions,
        windowHeightDp = windowHeightDp,
        density = density,
        onTouchDown = onTouchDown,
        onBoundsChange = onBoundsChange,
        modifier = slotModifier,
    )
}

@Composable
internal fun InlineItemBody(
    placement: WidgetPlacement,
    info: AppWidgetProviderInfo?,
    view: AppWidgetHostView?,
    onReload: () -> Unit,
    index: Int,
    totalCount: Int,
    actions: HomeInlineSlotActions,
    windowHeightDp: Int,
    density: Float,
    onTouchDown: () -> Unit,
    onBoundsChange: (Rect?) -> Unit,
    modifier: Modifier = Modifier,
    moveActionsOverride: HostedWidgetMoveActions? = null,
    optionActionsOverride: HostedWidgetOptionActions? = null,
    heightDpOverride: Int? = null,
    maxHeightDpOverride: Int? = null,
) {
    val appWidgetId = placement.appWidgetId
    when {
        info == null || appWidgetId == null -> WidgetStatusCard(
            message = stringResource(R.string.widgets_unavailable),
            actionLabel = stringResource(R.string.widgets_unavailable_replace),
            onAction = { actions.onReplace(placement.uuid) },
            onRemove = { actions.onRemove(placement.uuid) },
            modifier = modifier,
        )

        view == null -> WidgetStatusCard(
            message = stringResource(R.string.widgets_could_not_load),
            actionLabel = stringResource(R.string.widgets_reload),
            onAction = onReload,
            onRemove = { actions.onRemove(placement.uuid) },
            modifier = modifier,
        )

        else -> PlacedWidgetContent(
            placement = placement,
            info = info,
            view = view,
            windowHeightDp = windowHeightDp,
            density = density,
            moveActions = moveActionsOverride ?: inlineMoveActions(index, totalCount, placement.uuid, actions),
            onOptions = { actions.onOptions(placement.uuid) },
            optionActions = optionActionsOverride ?: hostedWidgetOptionActions(placement, actions),
            onTouchDown = onTouchDown,
            onBoundsChange = onBoundsChange,
            resizing = actions.resizingUuid == placement.uuid,
            resizeBounds = actions.resizeBounds,
            onResizeHeight = actions.onResizeHeight,
            onResizeEnd = actions.onResizeEnd,
            onEditorBounds = actions.onEditorBounds,
            modifier = modifier,
            heightDpOverride = heightDpOverride,
            maxHeightDpOverride = maxHeightDpOverride,
        )
    }
}

@Composable
private fun inlineMoveActions(
    index: Int,
    totalCount: Int,
    uuid: String,
    actions: HomeInlineSlotActions,
) = HostedWidgetMoveActions(
    moveUpLabel = stringResource(R.string.widgets_action_move_up),
    onMoveUp = if (index > 0) ({ actions.onMoveUp(uuid) }) else null,
    moveDownLabel = stringResource(R.string.widgets_action_move_down),
    onMoveDown = if (index < totalCount - 1) ({ actions.onMoveDown(uuid) }) else null,
)

/** The hosted widget itself, inside the resize frame while resizing and plain otherwise. */
@Composable
internal fun PlacedWidgetContent(
    placement: WidgetPlacement,
    info: AppWidgetProviderInfo,
    view: AppWidgetHostView,
    windowHeightDp: Int,
    density: Float,
    moveActions: HostedWidgetMoveActions,
    onOptions: () -> Unit,
    optionActions: HostedWidgetOptionActions,
    onTouchDown: () -> Unit,
    onBoundsChange: (Rect?) -> Unit,
    resizing: Boolean,
    resizeBounds: WidgetHeightBounds?,
    onResizeHeight: (Int) -> Unit,
    onResizeEnd: () -> Unit,
    modifier: Modifier = Modifier,
    onEditorBounds: (Rect?) -> Unit = {},
    heightDpOverride: Int? = null,
    maxHeightDpOverride: Int? = null,
) {
    val hostedLabel = if (placement.profileKind == WidgetProfileKind.Work) {
        stringResource(R.string.widgets_label_work, placement.savedLabel)
    } else {
        placement.savedLabel
    }
    val optionsLabel = stringResource(R.string.widgets_options)
    val (memberHeightDp, memberMaxHeightDp) = widgetHeightLayout(placement, info, windowHeightDp, density)
    val resolvedHeightDp = heightDpOverride ?: memberHeightDp
    // The height is the user's, exactly (widgets spec rule 18): a widget that fills its space must not spread to the
    // ceiling, or resizing it would change nothing. Only with enlarged text may wrapping content grow past it.
    val growsWithText = LocalDensity.current.fontScale > 1f
    val maxHeightDp = maxHeightDpOverride ?: if (growsWithText) {
        maxOf(memberMaxHeightDp, resolvedHeightDp)
    } else {
        resolvedHeightDp
    }

    val hosted: @Composable (Int, Int, Modifier) -> Unit = { minHeightDp, maxAllowedDp, hostedModifier ->
        HostedWidgetView(
            view = view,
            label = hostedLabel,
            minHeightDp = minHeightDp,
            maxHeightDp = maxAllowedDp,
            optionsActionLabel = optionsLabel,
            onOptions = onOptions,
            onTouchDown = onTouchDown,
            onBoundsChange = onBoundsChange,
            modifier = hostedModifier,
            moveActions = moveActions,
            optionActions = optionActions,
        )
    }
    if (resizing && resizeBounds != null) {
        WidgetResizeFrame(
            currentHeightDp = resolvedHeightDp,
            bounds = resizeBounds,
            onHeightChange = onResizeHeight,
            onDone = onResizeEnd,
            modifier = modifier,
            onBoundsChange = onEditorBounds,
        ) { previewHeightDp -> hosted(previewHeightDp, previewHeightDp, Modifier) }
    } else {
        hosted(resolvedHeightDp, maxHeightDp, modifier)
    }
}

/** Resolved height and the wrap ceiling for one placed widget, shared by single items and stack pages. */
internal fun widgetHeightLayout(
    placement: WidgetPlacement,
    info: AppWidgetProviderInfo,
    windowHeightDp: Int,
    density: Float,
): Pair<Int, Int> {
    val bounds = WidgetResizePolicy.bounds(info, windowHeightDp, density)
    val resolved = if (placement.heightDp > 0) {
        bounds.clamp(placement.heightDp)
    } else {
        WidgetResizePolicy.initialHeightDp(info, windowHeightDp, density)
    }
    val windowCap = maxOf(resolved, windowHeightDp * WidgetHeightMetrics.MAX_WINDOW_PERCENT / 100)
    return resolved to maxOf(bounds.maxDp, windowCap)
}

private sealed interface HomeSlotItem {
    val sortOrder: Int
    val key: String

    data class Single(
        val placement: WidgetPlacement,
        override val sortOrder: Int,
        override val key: String,
    ) : HomeSlotItem

    data class Stack(
        val stack: WidgetStackRecord,
        val members: List<WidgetPlacement>,
        override val sortOrder: Int,
        override val key: String,
    ) : HomeSlotItem
}

private fun homeSlotItems(
    placements: List<WidgetPlacement>,
    stacks: List<WidgetStackRecord>,
): List<HomeSlotItem> {
    val eligible = { placement: WidgetPlacement ->
        !placement.fillsScreen && !placement.replacesClock
    }
    val placementByUuid = placements.associateBy { it.uuid }
    val stackItems = stacks
        .filter { it.surface == WidgetSurface.HomeInline }
        .mapNotNull { stack ->
            val members = stack.memberUuids
                .mapNotNull(placementByUuid::get)
                .filter(eligible)
            if (members.size >= 2) {
                HomeSlotItem.Stack(stack, members, stack.sortOrder, stack.id)
            } else {
                null
            }
        }
    val stackedIds = stackItems.mapTo(HashSet()) { it.stack.id }
    val singles = placements
        .filter { eligible(it) && (it.stackId == null || it.stackId !in stackedIds) }
        .map { HomeSlotItem.Single(it, it.sortOrder, it.uuid) }
    return (singles + stackItems).sortedWith(compareBy({ it.sortOrder }, { it.key }))
}

private fun unionRect(rects: Collection<Rect>): Rect? {
    if (rects.isEmpty()) return null
    var left = Float.POSITIVE_INFINITY
    var top = Float.POSITIVE_INFINITY
    var right = Float.NEGATIVE_INFINITY
    var bottom = Float.NEGATIVE_INFINITY
    rects.forEach { rect ->
        left = min(left, rect.left)
        top = min(top, rect.top)
        right = max(right, rect.right)
        bottom = max(bottom, rect.bottom)
    }
    return Rect(left, top, right, bottom)
}
