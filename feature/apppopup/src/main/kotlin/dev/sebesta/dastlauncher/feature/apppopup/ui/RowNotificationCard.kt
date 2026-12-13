package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RowNotificationCard(
    notification: RowNotification,
    nowMillis: Long,
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
    contained: Boolean = true,
    onArmDismiss: (String) -> Unit = { key -> onEvent(AppPopupEvent.DismissNotification(key)) },
    onRejectDismiss: () -> Unit = {},
    settled: Boolean = true,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when {
                value == SwipeToDismissBoxValue.Settled -> true

                notification.clearable -> {
                    onArmDismiss(notification.key)
                    true
                }

                else -> {
                    onRejectDismiss()
                    false
                }
            }
        },
    )
    LaunchedEffect(settled) {
        if (settled && dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
            dismissState.reset()
        }
    }
    val inset = if (contained) {
        Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.ExtraSmall)
    } else {
        Modifier
    }
    Box(modifier.fillMaxWidth().then(inset)) {
        SwipeToDismissBox(
            state = dismissState,
            modifier = Modifier.fillMaxWidth().testTag("notification-${notification.key}"),
            enableDismissFromStartToEnd = true,
            enableDismissFromEndToStart = true,
            backgroundContent = { DismissBackdrop() },
        ) {
            NotificationBody(
                notification = notification,
                nowMillis = nowMillis,
                onEvent = onEvent,
                contained = contained,
            )
        }
        // A sibling of the swipe box, so a tap reaches Dismiss instead of starting a drag.
        if (notification.clearable) {
            DismissButton(
                key = notification.key,
                onArmDismiss = onArmDismiss,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
    }
}

@Composable
private fun DismissBackdrop() {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.errorContainer),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Icon(
            imageVector = Icons.Filled.Delete,
            contentDescription = null,
            modifier = Modifier.padding(horizontal = Spacing.Large),
            tint = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}

@Composable
private fun NotificationBody(
    notification: RowNotification,
    nowMillis: Long,
    onEvent: (AppPopupEvent) -> Unit,
    contained: Boolean,
) {
    val open = { onEvent(AppPopupEvent.OpenNotification(notification.key)) }
    val endPad = if (notification.clearable) Modifier.padding(end = Sizes.MinTouchTarget) else Modifier
    val column: @Composable () -> Unit = {
        Column(
            Modifier.padding(start = Spacing.Medium, top = Spacing.Small, bottom = Spacing.Small).then(endPad),
        ) {
            CardText(notification, nowMillis, Modifier.fillMaxWidth())
            CardProgress(notification)
            CardActions(notification, onEvent)
            ReplySection(notification, onEvent)
        }
    }
    Box(Modifier.fillMaxWidth()) {
        if (contained) {
            Surface(
                onClick = open,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                column()
            }
        } else {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable(onClickLabel = notification.title, role = Role.Button, onClick = open),
            ) {
                column()
            }
        }
    }
}

@Composable
private fun CardText(notification: RowNotification, nowMillis: Long, modifier: Modifier = Modifier) {
    Column(modifier.padding(top = Spacing.Small), verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
        if (notification.title.isNotBlank()) {
            Text(
                text = notification.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (notification.body.isNotBlank()) {
            Text(
                text = notification.body,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = PopupMetrics.NOTIFICATION_BODY_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = relativeTime(notification.postedAtMillis, nowMillis),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DismissButton(key: String, onArmDismiss: (String) -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = { onArmDismiss(key) },
        modifier = modifier.size(Sizes.MinTouchTarget),
    ) {
        Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = stringResource(R.string.apppopup_dismiss_notification),
        )
    }
}

@Composable
private fun CardProgress(notification: RowNotification) {
    val bar = Modifier.fillMaxWidth().padding(end = Spacing.Medium, top = Spacing.Small)
    val progress = notification.progress
    when {
        progress != null -> LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = bar)
        notification.indeterminate -> LinearProgressIndicator(modifier = bar)
    }
}

@Composable
private fun CardActions(notification: RowNotification, onEvent: (AppPopupEvent) -> Unit) {
    val actions = notification.actions.take(PopupMetrics.MAX_NOTIFICATION_ACTIONS)
    if (actions.isEmpty()) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        for (action in actions) {
            TextButton(onClick = { onEvent(AppPopupEvent.NotificationAction(notification.key, action.id)) }) {
                Text(text = action.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/**
 * The card's inline reply: a Reply button where the notification offers one, then a text field and Send inside
 * the card. The draft lives only in this card's memory. Sending reports the event and leaves the field as it
 * is: the host closes the popup when the reply fired (the draft goes with the card), and keeps it open with the
 * draft when it did not.
 */
@Composable
private fun ReplySection(notification: RowNotification, onEvent: (AppPopupEvent) -> Unit) {
    val reply = notification.reply ?: return
    var open by remember(notification.key, reply.id) { mutableStateOf(false) }
    var draft by remember(notification.key, reply.id) { mutableStateOf("") }
    if (!open) {
        TextButton(onClick = { open = true }) {
            Text(text = stringResource(R.string.apppopup_reply))
        }
        return
    }
    ReplyField(
        label = reply.label,
        value = draft,
        onValueChange = { draft = it },
        onSend = {
            if (draft.isNotBlank()) {
                onEvent(AppPopupEvent.ReplyNotification(notification.key, reply.id, draft))
            }
        },
    )
}

@Composable
private fun ReplyField(label: String, value: String, onValueChange: (String) -> Unit, onSend: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Row(
        modifier = Modifier.fillMaxWidth().padding(end = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f).focusRequester(focus),
            label = { Text(text = label.ifBlank { stringResource(R.string.apppopup_reply) }) },
            placeholder = { Text(text = stringResource(R.string.apppopup_reply_hint)) },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Send,
            ),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
        )
        IconButton(
            onClick = onSend,
            enabled = value.isNotBlank(),
            modifier = Modifier.size(Sizes.MinTouchTarget),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = stringResource(R.string.apppopup_send_reply),
            )
        }
    }
}

private fun relativeTime(postedAtMillis: Long, nowMillis: Long): String = DateUtils.getRelativeTimeSpanString(
    postedAtMillis,
    nowMillis,
    DateUtils.MINUTE_IN_MILLIS,
    DateUtils.FORMAT_ABBREV_RELATIVE,
).toString()

@Preview
@Composable
private fun RowNotificationCardPreview() {
    DastLauncherTheme {
        RowNotificationCard(
            notification = RowNotification(
                key = "a",
                title = "Alice",
                body = "On my way",
                postedAtMillis = 0,
                progress = 0.4f,
                actions = listOf(RowNotificationAction("mute", "Mute")),
            ),
            nowMillis = 0,
            onEvent = {},
        )
    }
}
