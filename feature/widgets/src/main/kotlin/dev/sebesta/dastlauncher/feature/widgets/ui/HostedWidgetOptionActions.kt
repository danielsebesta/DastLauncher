package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement

/**
 * TalkBack actions for the widget options that are not already a move.
 * Each one is also a visible row in the options sheet, so none of them is gesture-only.
 */
internal data class HostedWidgetOptionActions(
    val replaceClockLabel: String = "",
    val onReplaceClock: (() -> Unit)? = null,
    val fillScreenLabel: String = "",
    val onFillScreen: (() -> Unit)? = null,
    val addAnotherLabel: String = "",
    val onAddAnother: (() -> Unit)? = null,
    val addToStackLabel: String = "",
    val onAddToStack: (() -> Unit)? = null,
    val removeFromStackLabel: String = "",
    val onRemoveFromStack: (() -> Unit)? = null,
    val previousPageLabel: String = "",
    val onPreviousPage: (() -> Unit)? = null,
    val nextPageLabel: String = "",
    val onNextPage: (() -> Unit)? = null,
    val removeLabel: String = "",
    val onRemove: (() -> Unit)? = null,
)

@Composable
internal fun hostedWidgetOptionActions(
    placement: WidgetPlacement,
    actions: HomeInlineSlotActions,
): HostedWidgetOptionActions = HostedWidgetOptionActions(
    replaceClockLabel = stringResource(
        if (placement.replacesClock) R.string.widgets_action_show_clock else R.string.widgets_action_replace_clock,
    ),
    onReplaceClock = actions.onReplaceClock?.let { callback ->
        { callback(placement.uuid, !placement.replacesClock) }
    },
    fillScreenLabel = stringResource(
        if (placement.fillsScreen) R.string.widgets_fill_screen_close else R.string.widgets_action_fill_screen,
    ),
    onFillScreen = actions.onFillScreen?.let { callback ->
        { callback(placement.uuid, !placement.fillsScreen) }
    },
    addAnotherLabel = stringResource(R.string.widgets_action_add_another),
    onAddAnother = actions.onAddAnother,
    addToStackLabel = stringResource(R.string.widgets_action_add_to_stack),
    onAddToStack = if (placement.stackId == null) {
        actions.onAddToStack?.let { callback -> { callback(placement.uuid) } }
    } else {
        null
    },
    removeFromStackLabel = stringResource(R.string.widgets_action_remove_from_stack),
    onRemoveFromStack = if (placement.stackId != null) {
        actions.onRemoveFromStack?.let { callback -> { callback(placement.uuid) } }
    } else {
        null
    },
    removeLabel = stringResource(R.string.widgets_action_remove),
    onRemove = { actions.onRemove(placement.uuid) },
)
