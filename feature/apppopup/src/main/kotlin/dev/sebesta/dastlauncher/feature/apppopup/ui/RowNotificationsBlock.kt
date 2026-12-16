package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import kotlinx.coroutines.delay

@Composable
internal fun rememberNotificationDismissUndo(onCommit: (String) -> Unit): NotificationDismissUndo {
    val commit by rememberUpdatedState(onCommit)
    val undo = remember { NotificationDismissUndo { key -> commit(key) } }
    undo.pending.forEach { key ->
        key(key) {
            LaunchedEffect(key) {
                delay(PopupMetrics.DISMISS_UNDO_MILLIS)
                undo.commit(key)
            }
        }
    }
    return undo
}

/** The app's cards: normal ones first, silent ones under their own heading, five until "Show all". */
@Composable
internal fun RowNotificationsBlock(
    notifications: List<RowNotification>,
    nowMillis: Long,
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
    segmented: Boolean = false,
    showHeading: Boolean = true,
    headingStyle: TextStyle? = null,
    /** Keys whose inline reply is in flight; their cards show "Sending…" (spec §2.5 rule 23). */
    sendingKeys: Set<String> = emptySet(),
    /** True while the host reports the last reply failed, so the draft stays in the field. */
    replyFailed: Boolean = false,
    /** True while the popup shows nothing but these cards: every card is shown and the arrow points back. */
    notificationsOnly: Boolean = false,
    /** Switches [notificationsOnly]; null shows no arrow. */
    onToggleNotificationsOnly: (() -> Unit)? = null,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var cantDismiss by remember { mutableStateOf(false) }
    val undo = rememberNotificationDismissUndo { key -> onEvent(AppPopupEvent.DismissNotification(key)) }
    val ordered = notifications.filterNot { it.silent } + notifications.filter { it.silent }
    LaunchedEffect(ordered) { undo.retain(ordered.map { it.key }.toSet()) }
    val shown = if (expanded || notificationsOnly) ordered else ordered.take(PopupMetrics.MAX_NOTIFICATION_CARDS)
    val visible = shown.filter { it.key !in undo.hidden }
    val clearable = ordered.filter { it.clearable && it.key !in undo.hidden }.map { it.key }
    val params = CardParams(
        nowMillis = nowMillis,
        onEvent = onEvent,
        undo = undo,
        segmented = segmented,
        onReject = { cantDismiss = true },
        sendingKeys = sendingKeys,
        replyFailed = replyFailed,
    )
    Column(modifier.fillMaxWidth()) {
        if (showHeading) {
            BlockHeading(
                text = stringResource(R.string.apppopup_heading_notifications),
                style = headingStyle,
                trailing = onToggleNotificationsOnly?.let { toggle ->
                    { NotificationsOnlyArrow(notificationsOnly = notificationsOnly, onClick = toggle) }
                },
            )
        }
        val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntSize>()
        AnimatedVisibility(
            visible = cantDismiss,
            enter = fadeIn(effects) + expandVertically(spatial),
            exit = fadeOut(effects) + shrinkVertically(spatial),
            label = "row notification cant dismiss",
        ) {
            Text(
                text = stringResource(R.string.apppopup_cant_dismiss),
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.Large, vertical = Spacing.Small),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        NotificationCards(notifications = visible, params = params)
        NotificationListActions(
            orderedSize = if (notificationsOnly) 0 else ordered.size,
            expanded = expanded,
            clearable = clearable,
            onToggleExpand = { expanded = !expanded },
            onClear = { onEvent(AppPopupEvent.ClearNotifications(clearable)) },
        )
    }
}

/** What every card in the list shares, so each card's call site stays one line. */
private data class CardParams(
    val nowMillis: Long,
    val onEvent: (AppPopupEvent) -> Unit,
    val undo: NotificationDismissUndo,
    val segmented: Boolean,
    val onReject: () -> Unit,
    val sendingKeys: Set<String>,
    val replyFailed: Boolean,
)

@Composable
private fun NotificationCards(
    notifications: List<RowNotification>,
    params: CardParams,
) {
    Column(Modifier.fillMaxWidth()) {
        if (notifications.isNotEmpty()) {
            val contained = !params.segmented
            if (!params.segmented) {
                for (index in notifications.indices) {
                    val notification = notifications[index]
                    if (notification.silent && notifications.getOrNull(index - 1)?.silent != true) SilentHeading()
                    NotificationEntry(notification, params, contained)
                }
            } else {
                val normal = notifications.filterNot { it.silent }
                val silent = notifications.filter { it.silent }
                if (normal.isNotEmpty()) {
                    SegmentedCardGroup(Modifier.padding(horizontal = Spacing.Large)) {
                        normal.forEach { notification -> item { NotificationEntry(notification, params, contained) } }
                    }
                }
                if (silent.isNotEmpty()) {
                    SilentHeading()
                    SegmentedCardGroup(Modifier.padding(horizontal = Spacing.Large)) {
                        silent.forEach { notification -> item { NotificationEntry(notification, params, contained) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationEntry(
    notification: RowNotification,
    params: CardParams,
    contained: Boolean,
) {
    val pending = notification.key in params.undo.pending
    Box(Modifier.fillMaxWidth()) {
        if (notification.key !in params.undo.hidden) {
            RowNotificationCard(
                notification = notification,
                nowMillis = params.nowMillis,
                onEvent = params.onEvent,
                contained = contained,
                onArmDismiss = params.undo::arm,
                onRejectDismiss = params.onReject,
                settled = !pending,
                sending = notification.key in params.sendingKeys,
                replyFailed = params.replyFailed,
            )
        }
        if (pending) {
            NotificationUndoRow(onUndo = { params.undo.undo(notification.key) })
        }
    }
}

@Composable
private fun NotificationUndoRow(onUndo: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = Spacing.Medium),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.apppopup_notification_dismissed),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = onUndo) {
            Text(text = stringResource(R.string.apppopup_undo))
        }
    }
}

@Composable
private fun NotificationListActions(
    orderedSize: Int,
    expanded: Boolean,
    clearable: List<String>,
    onToggleExpand: () -> Unit,
    onClear: () -> Unit,
) {
    if (orderedSize <= PopupMetrics.MAX_NOTIFICATION_CARDS && clearable.size < 2) return
    Row(
        Modifier.fillMaxWidth().padding(horizontal = Spacing.Small),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (orderedSize > PopupMetrics.MAX_NOTIFICATION_CARDS) {
            TextButton(onClick = onToggleExpand) {
                Text(
                    text = if (expanded) {
                        stringResource(R.string.apppopup_show_fewer)
                    } else {
                        stringResource(R.string.apppopup_show_all, orderedSize)
                    },
                )
            }
        }
        if (clearable.size >= 2) {
            TextButton(onClick = onClear) {
                Text(text = stringResource(R.string.apppopup_clear_all))
            }
        }
    }
}

@Composable
private fun SilentHeading() {
    Text(
        text = stringResource(R.string.apppopup_heading_silent),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small)
            .semantics { heading() },
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Preview
@Composable
private fun RowNotificationsBlockPreview() {
    DastLauncherTheme {
        RowNotificationsBlock(
            notifications = listOf(
                RowNotification("a", "Alice", "On my way", postedAtMillis = 0),
                RowNotification("b", "Bob", "Lunch?", postedAtMillis = 0, silent = true),
            ),
            nowMillis = 0,
            onEvent = {},
        )
    }
}

/** Down to see only the app's notifications, up to bring the rest of the popup back. */
@Composable
private fun NotificationsOnlyArrow(notificationsOnly: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(Sizes.MinTouchTarget)) {
        Icon(
            imageVector = if (notificationsOnly) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
            contentDescription = stringResource(
                if (notificationsOnly) {
                    R.string.apppopup_notifications_with_shortcuts
                } else {
                    R.string.apppopup_notifications_only
                },
            ),
        )
    }
}
