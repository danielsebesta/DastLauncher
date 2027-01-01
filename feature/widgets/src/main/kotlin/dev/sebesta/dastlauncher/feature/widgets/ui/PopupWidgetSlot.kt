package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.feature.widgets.WidgetsEvent
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.host.DastAppWidgetHostView
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import dev.sebesta.dastlauncher.feature.widgets.resize.WidgetResizePolicy

@Composable
internal fun PopupWidgetSlot(
    placement: WidgetPlacement,
    session: WidgetHostSession,
    onEvent: (WidgetsEvent) -> Unit,
    windowHeightDp: Int,
    modifier: Modifier = Modifier,
    resizing: Boolean = false,
    resizeBounds: WidgetHeightBounds? = null,
) {
    val density = LocalDensity.current
    val capDp = WidgetResizePolicy.popupMaxHeightDp(windowHeightDp)
    val hosted = rememberHostedWidget(placement, session)
    val info = hosted.info
    val view = hosted.view as? DastAppWidgetHostView
    remember(view) { view?.apply { fillsFrame = true } }
    val actions = remember(onEvent) {
        HomeInlineSlotActions(
            onOptions = { uuid -> onEvent(WidgetsEvent.WidgetOptionsOpened(uuid)) },
            onReplace = { uuid -> onEvent(WidgetsEvent.ReplaceWidgetRequested(uuid)) },
            onRemove = { uuid -> onEvent(WidgetsEvent.RemoveWidgetRequested(uuid)) },
            onSetUp = { uuid -> onEvent(WidgetsEvent.SetUpRequested(uuid)) },
        )
    }
    val savedDp = if (info != null) {
        widgetHeightLayout(placement, info, windowHeightDp, density.density).first
    } else {
        placement.savedHeightDp()
    }
    val heightDp = savedDp.coerceIn(1, capDp)
    val haptics by rememberUpdatedState(rememberDastHaptics())
    val openOptions = remember(view, placement.uuid, onEvent) {
        {
            haptics.perform(DastHaptic.LongPress)
            view?.claimTouch()
            onEvent(WidgetsEvent.WidgetOptionsOpened(placement.uuid))
        }
    }
    WidgetResizeFrame(
        resizing = resizing,
        heightDp = heightDp,
        bounds = resizeBounds,
        onHeightChange = { onEvent(WidgetsEvent.HeightChanged(it)) },
        onDone = { onEvent(WidgetsEvent.ResizeFinished) },
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        endsWhenGone = true,
    ) {
        InlineItemBody(
            placement = placement,
            hosted = hosted,
            index = 0,
            totalCount = 1,
            actions = actions,
            windowHeightDp = windowHeightDp,
            density = density.density,
            onTouchDown = {},
            onBoundsChange = {},
            modifier = if (resizing) Modifier else Modifier.onWidgetLongPress(openOptions),
            moveActionsOverride = HostedWidgetMoveActions(),
            optionActionsOverride = hostedWidgetOptionActions(placement, actions),
            heightDpOverride = heightDp,
            maxHeightDpOverride = if (density.fontScale > 1f) capDp else heightDp,
        )
    }
}
