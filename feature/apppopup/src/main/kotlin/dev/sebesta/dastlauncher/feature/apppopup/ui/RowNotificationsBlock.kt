package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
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

@Composable
internal fun RowNotificationsBlock(
    notifications: List<RowNotification>,
    nowMillis: Long,
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
    segmented: Boolean = false,
    showHeading: Boolean = true,
    headingStyle: TextStyle? = null,
    replies: Map<String, ReplyStatus> = emptyMap(),
    performed: Map<String, String> = emptyMap(),
    notificationsOnly: Boolean = false,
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
        replies = replies,
        performed = performed,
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
        val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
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

private data class CardParams(
    val nowMillis: Long,
    val onEvent: (AppPopupEvent) -> Unit,
    val undo: NotificationDismissUndo,
    val segmented: Boolean,
    val onReject: () -> Unit,
    val replies: Map<String, ReplyStatus>,
    val performed: Map<String, String>,
)

@Composable
private fun NotificationCards(
    notifications: List<RowNotification>,
    params: CardParams,
) {
    val presence = remember { NotificationPresence() }
    val entries = remember(notifications, presence.departures) { presence.update(notifications) }
    Column(Modifier.fillMaxWidth()) {
        if (params.segmented) {
            val (silent, normal) = entries.partition { it.notification.silent }
            CardGroup(normal, params, presence)
            if (silent.isNotEmpty()) SilentHeading()
            CardGroup(silent, params, presence)
        } else {
            entries.forEachIndexed { index, entry ->
                key(entry.notification.key) {
                    if (entry.notification.silent && entries.getOrNull(index - 1)?.notification?.silent != true) {
                        SilentHeading()
                    }
                    NotificationEntry(entry, params, presence)
                }
            }
        }
    }
}

@Composable
private fun CardGroup(entries: List<NotificationPresence.Entry>, params: CardParams, presence: NotificationPresence) {
    if (entries.isEmpty()) return
    SegmentedCardGroup(Modifier.padding(horizontal = Spacing.Large)) {
        entries.forEach { entry ->
            item { key(entry.notification.key) { NotificationEntry(entry, params, presence) } }
        }
    }
}

@Composable
private fun NotificationEntry(
    entry: NotificationPresence.Entry,
    params: CardParams,
    presence: NotificationPresence,
) {
    val notification = entry.notification
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    val gone = entry.visibility.isIdle && !entry.visibility.currentState
    LaunchedEffect(gone) { if (gone) presence.forget(notification.key) }
    AnimatedVisibility(
        visibleState = entry.visibility,
        enter = fadeIn(effects) + expandVertically(spatial),
        exit = fadeOut(effects) + shrinkVertically(spatial),
        label = "row notification",
    ) {
        val dismissed = notification.key in params.undo.pending || notification.key in params.undo.hidden
        val draft = remember(notification.key) { ReplyDraft() }
        AnimatedContent(
            targetState = dismissed,
            transitionSpec = {
                (fadeIn(effects) togetherWith fadeOut(effects)).using(SizeTransform(clip = false) { _, _ -> spatial })
            },
            label = "row notification dismissed",
        ) { gone ->
            if (gone) {
                NotificationUndoRow(
                    contained = !params.segmented,
                    onUndo = { params.undo.undo(notification.key) },
                )
            } else {
                RowNotificationCard(
                    notification = notification,
                    nowMillis = params.nowMillis,
                    onEvent = params.onEvent,
                    contained = !params.segmented,
                    onArmDismiss = params.undo::arm,
                    onRejectDismiss = params.onReject,
                    draft = draft,
                    replyStatus = params.replies[notification.key],
                    performed = params.performed[notification.key],
                )
            }
        }
    }
}

@Composable
private fun NotificationUndoRow(contained: Boolean, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    val inset = if (contained) {
        Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.ExtraSmall)
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(inset)
            .clip(if (contained) MaterialTheme.shapes.large else RectangleShape)
            .background(
                with(MaterialTheme.colorScheme) { if (contained) surfaceContainerHighest else surfaceContainerHigh },
            )
            .heightIn(min = Sizes.MinTouchTarget)
            .padding(start = Spacing.Large, end = Spacing.Small),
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
    if (orderedSize <= PopupMetrics.MAX_NOTIFICATION_CARDS && clearable.isEmpty()) return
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
        if (clearable.isNotEmpty()) {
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
