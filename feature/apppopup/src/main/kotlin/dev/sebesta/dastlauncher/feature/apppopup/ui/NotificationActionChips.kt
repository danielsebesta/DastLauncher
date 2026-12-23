package dev.sebesta.dastlauncher.feature.apppopup.ui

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.NotificationActionKind
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import kotlinx.coroutines.delay

@Composable
internal fun NotificationActionChips(
    actions: List<RowNotificationAction>,
    onAction: (RowNotificationAction) -> Unit,
    onReply: (() -> Unit)?,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    var confirmed by remember(actions) { mutableStateOf<String?>(null) }
    val haptics = rememberDastHaptics()
    LaunchedEffect(confirmed) {
        if (confirmed != null) {
            delay(PopupMetrics.ACTION_CONFIRM_MILLIS)
            confirmed = null
        }
    }
    val run = { action: RowNotificationAction ->
        confirmed = action.id
        haptics.perform(DastHaptic.Success)
        onAction(action)
    }
    val shown = actions.take(PopupMetrics.MAX_NOTIFICATION_ACTIONS)
    if (shown.isEmpty() && onReply == null) return
    val (reactions, others) = shown.partition { it.kind.isReaction() }
    val scroll = rememberScrollState()
    Row(
        modifier = modifier
            .scrollFade(scroll, Spacing.ExtraExtraLarge, Orientation.Horizontal)
            .horizontalScroll(scroll)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        reactions.forEach { action -> AppActionChip(action, action.id == confirmed) { run(action) } }
        if (onReply != null) {
            ActionChip(stringResource(R.string.apppopup_reply), Icons.AutoMirrored.Outlined.Reply, onReply)
        }
        others.forEach { action -> AppActionChip(action, action.id == confirmed) { run(action) } }
    }
}

@Composable
private fun AppActionChip(action: RowNotificationAction, confirmed: Boolean, onClick: () -> Unit) {
    ActionChip(
        label = action.label,
        icon = if (confirmed) Icons.Filled.Check else action.kind.icon(),
        onClick = { if (!confirmed) onClick() },
    )
}

@Composable
private fun ActionChip(label: String, icon: ImageVector?, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = icon?.let {
            { Icon(imageVector = it, contentDescription = null, modifier = Modifier.size(AssistChipDefaults.IconSize)) }
        },
        shape = MaterialTheme.shapes.large,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            leadingIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
        border = null,
    )
}

private fun NotificationActionKind.isReaction(): Boolean =
    this == NotificationActionKind.ThumbsUp || this == NotificationActionKind.ThumbsDown

private fun NotificationActionKind.icon(): ImageVector? = when (this) {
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
