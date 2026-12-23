package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationAction
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationReply
import kotlinx.coroutines.flow.drop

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
    replyStatus: ReplyStatus? = null,
) {
    val haptics = rememberDastHaptics()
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
    LaunchedEffect(dismissState, notification.clearable) {
        snapshotFlow { dismissState.targetValue }.drop(1).collect { target ->
            if (notification.clearable && target != SwipeToDismissBoxValue.Settled) {
                haptics.perform(DastHaptic.GestureThreshold)
            }
        }
    }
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
            backgroundContent = {
                DismissBackdrop(
                    dragging =
                    dismissState.dismissDirection != SwipeToDismissBoxValue.Settled,
                    contained = contained,
                )
            },
        ) {
            NotificationBody(
                notification = notification,
                nowMillis = nowMillis,
                onEvent = onEvent,
                contained = contained,
                replyStatus = replyStatus,
                onDismiss = { onArmDismiss(notification.key) }.takeIf { notification.clearable },
            )
        }
    }
}

@Composable
private fun Modifier.dismissAction(onDismiss: (() -> Unit)?): Modifier {
    if (onDismiss == null) return this
    val label = stringResource(R.string.apppopup_dismiss_notification)
    return semantics {
        customActions = listOf(
            CustomAccessibilityAction(label) {
                onDismiss()
                true
            },
        )
    }
}

internal const val DISMISS_BACKDROP_TAG = "notification-dismiss-backdrop"

@Composable
private fun DismissBackdrop(dragging: Boolean, contained: Boolean) {
    if (!dragging) return
    val shape = if (contained) MaterialTheme.shapes.large else RectangleShape
    Box(
        modifier = Modifier.fillMaxSize().testTag(
            DISMISS_BACKDROP_TAG,
        ).clip(shape).background(MaterialTheme.colorScheme.errorContainer),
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
    replyStatus: ReplyStatus?,
    onDismiss: (() -> Unit)?,
) {
    val open = { onEvent(AppPopupEvent.OpenNotification(notification.key)) }
    val reply = notification.reply
    val draft = remember(notification.key) { ReplyDraft() }
    ReplyFeedback(replyStatus, draft)
    val textInset = if (notification.isFromSomeone) {
        Sizes.NotificationAvatar + Spacing.Medium
    } else {
        0.dp
    }
    val padding = PaddingValues(start = textInset, end = Spacing.Large)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(if (contained) MaterialTheme.shapes.large else RectangleShape)
            .background(
                with(MaterialTheme.colorScheme) { if (contained) surfaceContainerHighest else surfaceContainerHigh },
            )
            .dismissAction(onDismiss)
            .clickable(onClickLabel = notification.title, role = Role.Button, onClick = open)
            .padding(start = Spacing.Large, top = Spacing.Medium, bottom = Spacing.Medium),
    ) {
        NotificationCardContent(notification, nowMillis, Modifier.fillMaxWidth())
        CardProgress(notification)
        NotificationActionChips(
            actions = notification.actions,
            onAction = { onEvent(AppPopupEvent.NotificationAction(notification.key, it.id)) },
            onReply = draft::toggle.takeIf { reply?.freeForm == true && replyStatus != ReplyStatus.Sending },
            contentPadding = padding,
            modifier = Modifier.padding(top = Spacing.Small),
        )
        if (reply != null) {
            NotificationReplyArea(
                reply = reply,
                draft = draft,
                status = replyStatus,
                onSend = { onEvent(AppPopupEvent.ReplyNotification(notification.key, reply.id, it)) },
                contentPadding = padding,
            )
        }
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
private fun ReplyFeedback(status: ReplyStatus?, draft: ReplyDraft) {
    val haptics = rememberDastHaptics()
    LaunchedEffect(status) {
        when (status) {
            ReplyStatus.Sent -> {
                draft.finish()
                haptics.perform(DastHaptic.Success)
            }

            ReplyStatus.Failed -> haptics.perform(DastHaptic.Error)

            ReplyStatus.Sending, null -> Unit
        }
    }
}

internal fun relativeTime(postedAtMillis: Long, nowMillis: Long): String? =
    if (nowMillis - postedAtMillis < DateUtils.MINUTE_IN_MILLIS) {
        null
    } else {
        DateUtils.getRelativeTimeSpanString(
            postedAtMillis,
            nowMillis,
            DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE,
        ).toString()
    }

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
                reply = RowNotificationReply("reply", "Reply", choices = listOf("On my way", "Be there soon")),
            ),
            nowMillis = 0,
            onEvent = {},
        )
    }
}
