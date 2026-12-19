package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetHostView
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import dev.sebesta.dastlauncher.feature.widgets.host.DastAppWidgetHostView

/**
 * The only place a platform widget view enters Compose. Home's arbiter owns the touch: it reads where the widget is
 * from [onBoundsChange], and when it decides a touch is a long-press it calls back into the slot, where
 * [DastAppWidgetHostView.claimTouch] lets go of the touch.
 *
 * Uses [heightIn] with [minHeightDp]..[maxHeightDp] and sets [AppWidgetHostView.setMinimumHeight]. Callers pass the
 * same value twice for the user's exact height; with enlarged text they pass a higher [maxHeightDp], so wrapping
 * widget content at 200 % font scale can expand without clipping.
 *
 * @param label what TalkBack reads for the widget, such as "Weather, work".
 * @param optionsActionLabel the TalkBack action that does what a long-press does.
 */
@Composable
internal fun HostedWidgetView(
    view: AppWidgetHostView,
    label: String,
    minHeightDp: Int,
    maxHeightDp: Int,
    optionsActionLabel: String,
    onOptions: () -> Unit,
    onTouchDown: () -> Unit,
    onBoundsChange: (Rect?) -> Unit,
    modifier: Modifier = Modifier,
    moveActions: HostedWidgetMoveActions = HostedWidgetMoveActions(),
    optionActions: HostedWidgetOptionActions = HostedWidgetOptionActions(),
) {
    val currentOnOptions by rememberUpdatedState(onOptions)
    val currentOnTouchDown by rememberUpdatedState(onTouchDown)
    val currentOnBoundsChange by rememberUpdatedState(onBoundsChange)
    val currentMoveActions by rememberUpdatedState(moveActions)
    val currentOptionActions by rememberUpdatedState(optionActions)
    val minHeightPx = with(LocalDensity.current) { minHeightDp.dp.roundToPx() }

    DisposableEffect(view) {
        (view as? DastAppWidgetHostView)?.onTouchDown = { currentOnTouchDown() }
        onDispose {
            (view as? DastAppWidgetHostView)?.onTouchDown = null
            currentOnBoundsChange(null)
        }
    }

    key(view) {
        AndroidView(
            factory = {
                (view.parent as? ViewGroup)?.removeView(view)
                view.minimumHeight = minHeightPx
                view
            },
            update = { hostView ->
                if (hostView.minimumHeight != minHeightPx) {
                    hostView.minimumHeight = minHeightPx
                    hostView.requestLayout()
                }
            },
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = minHeightDp.dp, max = maxOf(minHeightDp, maxHeightDp).dp)
                .onGloballyPositioned { currentOnBoundsChange(it.boundsInWindow()) }
                .semantics {
                    contentDescription = label
                    customActions = buildCustomActions(
                        optionsActionLabel = optionsActionLabel,
                        onOptions = { currentOnOptions() },
                        moveActions = currentMoveActions,
                        optionActions = currentOptionActions,
                    )
                },
        )
    }
}

private fun buildCustomActions(
    optionsActionLabel: String,
    onOptions: () -> Unit,
    moveActions: HostedWidgetMoveActions,
    optionActions: HostedWidgetOptionActions,
): List<CustomAccessibilityAction> = buildList {
    addAction(optionsActionLabel, onOptions)
    addAction(moveActions.moveUpLabel, moveActions.onMoveUp)
    addAction(moveActions.moveDownLabel, moveActions.onMoveDown)
    addAction(optionActions.replaceClockLabel, optionActions.onReplaceClock)
    addAction(optionActions.fillScreenLabel, optionActions.onFillScreen)
    addAction(optionActions.addAnotherLabel, optionActions.onAddAnother)
    addAction(optionActions.addToStackLabel, optionActions.onAddToStack)
    addAction(optionActions.removeFromStackLabel, optionActions.onRemoveFromStack)
    addAction(optionActions.previousPageLabel, optionActions.onPreviousPage)
    addAction(optionActions.nextPageLabel, optionActions.onNextPage)
    addAction(optionActions.removeLabel, optionActions.onRemove)
}

private fun MutableList<CustomAccessibilityAction>.addAction(label: String, onAction: (() -> Unit)?) {
    val action = onAction ?: return
    if (label.isEmpty()) return
    add(
        CustomAccessibilityAction(label) {
            action()
            true
        },
    )
}

/** A provider's generated preview, drawn by the platform from its [RemoteViews]. */
@Composable
internal fun GeneratedWidgetPreview(views: RemoteViews, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            // A malformed generated preview from another app must not crash the picker.
            FrameLayout(context).also { parent ->
                runCatching { parent.addView(views.apply(context, parent)) }
            }
        },
        modifier = modifier,
    )
}
