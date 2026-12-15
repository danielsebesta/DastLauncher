package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import dev.sebesta.dastlauncher.feature.widgets.WidgetsEvent
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import kotlin.math.min

/** A popup widget never takes more than this share of the window height (widgets spec rule 2.1, app-popup rule 55). */
internal const val POPUP_WIDGET_MAX_WINDOW_FRACTION = 0.3f

/**
 * The one widget a popup holds, drawn inside the popup's own slot. It is capped at [POPUP_WIDGET_MAX_WINDOW_FRACTION]
 * of the window height so the popup's other blocks always stay reachable, it never resizes or moves, and its options
 * are the widget options sheet's — reachable by the "Widget options" TalkBack action, so nothing here is gesture-only.
 */
@Composable
internal fun PopupWidgetSlot(
    placement: WidgetPlacement,
    session: WidgetHostSession,
    onEvent: (WidgetsEvent) -> Unit,
    windowHeightDp: Int,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val capDp = (windowHeightDp * POPUP_WIDGET_MAX_WINDOW_FRACTION).toInt().coerceAtLeast(1)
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
    val actions = remember(onEvent) {
        HomeInlineSlotActions(
            onOptions = { uuid -> onEvent(WidgetsEvent.WidgetOptionsOpened(uuid)) },
            onReplace = { uuid -> onEvent(WidgetsEvent.ReplaceWidgetRequested(uuid)) },
            onRemove = { uuid -> onEvent(WidgetsEvent.RemoveWidgetRequested(uuid)) },
        )
    }
    val (memberHeightDp, _) = if (info != null) {
        widgetHeightLayout(placement, info, windowHeightDp, density)
    } else {
        0 to 0
    }
    InlineItemBody(
        placement = placement,
        info = info,
        view = view,
        onReload = { reloads++ },
        index = 0,
        totalCount = 1,
        actions = actions,
        windowHeightDp = windowHeightDp,
        density = density,
        onTouchDown = {},
        onBoundsChange = {},
        modifier = modifier,
        moveActionsOverride = HostedWidgetMoveActions(),
        optionActionsOverride = hostedWidgetOptionActions(placement, actions),
        heightDpOverride = min(memberHeightDp, capDp).coerceAtLeast(1),
        maxHeightDpOverride = capDp,
    )
}
