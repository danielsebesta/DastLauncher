package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Reply
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CallEnd
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.motion.confirmationMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.NotificationActionKind
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics

@Composable
internal fun NotificationActionChips(
    actions: List<RowNotificationAction>,
    onAction: (RowNotificationAction) -> Unit,
    onReply: (() -> Unit)?,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    performed: String? = null,
) {
    val haptics = rememberDastHaptics()
    LaunchedEffect(performed) { if (performed != null) haptics.perform(DastHaptic.Success) }
    val shown = actions.take(PopupMetrics.MAX_NOTIFICATION_ACTIONS)
    if (shown.isEmpty() && onReply == null) return
    val (first, others) = shown.partition { it.kind.comesBeforeReply() }
    val scroll = rememberScrollState()
    Row(
        modifier = modifier
            .scrollFade(scroll, Spacing.ExtraExtraLarge, Orientation.Horizontal)
            .horizontalScroll(scroll)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        first.forEach { action -> AppActionChip(action, action.id == performed) { onAction(action) } }
        if (onReply != null) {
            ActionChip(stringResource(R.string.apppopup_reply), Icons.AutoMirrored.Outlined.Reply, onReply)
        }
        others.forEach { action -> AppActionChip(action, action.id == performed) { onAction(action) } }
    }
}

@Composable
private fun AppActionChip(action: RowNotificationAction, confirmed: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (action.kind) {
        NotificationActionKind.AnswerCall -> scheme.primary to scheme.onPrimary
        NotificationActionKind.DeclineCall, NotificationActionKind.HangUpCall -> scheme.error to scheme.onError
        else -> scheme.secondaryContainer to scheme.onSecondaryContainer
    }
    ActionChip(
        label = action.label.ifEmpty { action.kind.callLabel()?.let { stringResource(it) }.orEmpty() },
        icon = if (confirmed) Icons.Filled.Check else action.kind.icon(),
        confirmed = confirmed,
        onClick = { if (!confirmed) onClick() },
        container = container,
        content = content,
    )
}

@Composable
private fun ActionChip(
    label: String,
    icon: ImageVector?,
    onClick: () -> Unit,
    confirmed: Boolean = false,
    container: Color = MaterialTheme.colorScheme.secondaryContainer,
    content: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    AssistChip(
        onClick = onClick,
        label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = icon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    modifier = Modifier.size(AssistChipDefaults.IconSize)
                        .confirmationMotion(confirmed, animateInitial = true),
                )
            }
        },
        shape = MaterialTheme.shapes.large,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = container,
            labelColor = content,
            leadingIconContentColor = content,
        ),
        border = null,
    )
}

private fun NotificationActionKind.comesBeforeReply(): Boolean = ordinal <= NotificationActionKind.ThumbsDown.ordinal

@StringRes
private fun NotificationActionKind.callLabel(): Int? = when (this) {
    NotificationActionKind.AnswerCall -> R.string.apppopup_call_answer
    NotificationActionKind.DeclineCall -> R.string.apppopup_call_decline
    NotificationActionKind.HangUpCall -> R.string.apppopup_call_hang_up
    else -> null
}

private fun NotificationActionKind.icon(): ImageVector? = when (this) {
    NotificationActionKind.AnswerCall -> Icons.Outlined.Call
    NotificationActionKind.DeclineCall, NotificationActionKind.HangUpCall -> Icons.Outlined.CallEnd
    NotificationActionKind.ThumbsUp -> Icons.Outlined.ThumbUp
    NotificationActionKind.ThumbsDown -> Icons.Outlined.ThumbDown
    NotificationActionKind.MarkAsRead -> Icons.Outlined.DoneAll
    NotificationActionKind.MarkAsUnread -> Icons.Outlined.MarkEmailUnread
    NotificationActionKind.Archive -> Icons.Outlined.Archive
    NotificationActionKind.Delete -> Icons.Outlined.Delete
    NotificationActionKind.Mute -> Icons.Outlined.NotificationsOff
    NotificationActionKind.Other -> null
}

@Preview
@Composable
private fun NotificationActionChipsPreview() {
    DastLauncherTheme {
        NotificationActionChips(
            actions = listOf(
                RowNotificationAction("like", "Like", NotificationActionKind.ThumbsUp),
                RowNotificationAction("read", "Mark as read", NotificationActionKind.MarkAsRead),
            ),
            onAction = {},
            onReply = {},
            contentPadding = PaddingValues(),
        )
    }
}
