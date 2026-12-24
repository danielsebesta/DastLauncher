package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightMetrics
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.WidgetsUiState
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.host.DastAppWidgetHostView
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import dev.sebesta.dastlauncher.feature.widgets.resize.WidgetResizePolicy
import kotlinx.coroutines.flow.StateFlow

@Composable
internal fun ClockReplacementContent(
    uiState: StateFlow<WidgetsUiState>,
    session: WidgetHostSession,
    actions: HomeInlineSlotActions,
    slot: WidgetSlotState,
    modifier: Modifier = Modifier,
) {
    val current by uiState.collectAsStateWithLifecycle()
    val placement = current.homeWidgets.firstOrNull { it.replacesClock && !it.fillsScreen } ?: return
    ClockReplacementItem(
        placement = placement,
        windowHeightDp = current.windowHeightDp,
        session = session,
        actions = actions,
        slot = slot,
        modifier = modifier,
    )
}

@Composable
private fun ClockReplacementItem(
    placement: WidgetPlacement,
    windowHeightDp: Int,
    session: WidgetHostSession,
    actions: HomeInlineSlotActions,
    slot: WidgetSlotState,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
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
    val currentActions by rememberUpdatedState(actions)
    val currentView by rememberUpdatedState(view)
    val currentUuid by rememberUpdatedState(placement.uuid)
    DisposableEffect(slot, placement.uuid) {
        slot.onLongPress = {
            (currentView as? DastAppWidgetHostView)?.claimTouch()
            currentActions.onOptions(currentUuid)
        }
        onDispose {
            slot.onLongPress = null
            slot.bounds = null
        }
    }
    val itemModifier = Modifier
        .fillMaxWidth()
        .widgetSides(placement, view, PaddingValues(horizontal = Spacing.Small))
        .then(modifier)
    when {
        info == null || appWidgetId == null -> WidgetStatusCard(
            message = stringResource(R.string.widgets_unavailable),
            actionLabel = stringResource(R.string.widgets_unavailable_replace),
            onAction = { actions.onReplace(placement.uuid) },
            onRemove = { actions.onRemove(placement.uuid) },
            modifier = itemModifier,
        )

        view == null -> WidgetStatusCard(
            message = stringResource(R.string.widgets_could_not_load),
            actionLabel = stringResource(R.string.widgets_reload),
            onAction = { reloads++ },
            onRemove = { actions.onRemove(placement.uuid) },
            modifier = itemModifier,
        )

        else -> ClockWidgetHost(
            placement = placement,
            info = info,
            view = view,
            windowHeightDp = windowHeightDp,
            density = density,
            actions = actions,
            slot = slot,
            modifier = itemModifier,
        )
    }
}

@Composable
private fun ClockWidgetHost(
    placement: WidgetPlacement,
    info: AppWidgetProviderInfo,
    view: AppWidgetHostView,
    windowHeightDp: Int,
    density: Float,
    actions: HomeInlineSlotActions,
    slot: WidgetSlotState,
    modifier: Modifier = Modifier,
) {
    val effectiveBounds = WidgetResizePolicy.bounds(info, windowHeightDp, density)
    val resolvedHeightDp = if (placement.heightDp > 0) {
        effectiveBounds.clamp(placement.heightDp)
    } else {
        WidgetResizePolicy.initialHeightDp(info, windowHeightDp, density)
    }
    val windowCapDp = maxOf(
        resolvedHeightDp,
        windowHeightDp * WidgetHeightMetrics.MAX_WINDOW_PERCENT / 100,
    )
    val maxHeightDp = maxOf(effectiveBounds.maxDp, windowCapDp)
    val hostedLabel = if (placement.profileKind == WidgetProfileKind.Work) {
        stringResource(R.string.widgets_label_work, placement.savedLabel)
    } else {
        placement.savedLabel
    }
    WidgetResizeFrame(
        resizing = actions.resizingUuid == placement.uuid,
        heightDp = resolvedHeightDp,
        bounds = actions.resizeBounds,
        onHeightChange = actions.onResizeHeight,
        onDone = actions.onResizeEnd,
        modifier = modifier,
        onBoundsChange = { slot.editorBounds = it },
    ) {
        HostedWidgetView(
            view = view,
            label = hostedLabel,
            minHeightDp = resolvedHeightDp,
            maxHeightDp = maxHeightDp,
            optionsActionLabel = stringResource(R.string.widgets_options),
            onOptions = { actions.onOptions(placement.uuid) },
            onTouchDown = {},
            onBoundsChange = { rect -> slot.bounds = rect },
            optionActions = hostedWidgetOptionActions(placement, actions),
        )
    }
}
