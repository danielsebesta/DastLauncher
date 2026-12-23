package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationAvatar
import dev.sebesta.dastlauncher.core.ui.notifications.rememberNotificationPicture
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.RowConversation
import dev.sebesta.dastlauncher.feature.apppopup.RowMessage
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationLine
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics

@Composable
internal fun NotificationCardContent(
    notification: RowNotification,
    nowMillis: Long,
    modifier: Modifier = Modifier,
) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
        if (notification.isFromSomeone) NotificationAvatar(notification.avatar, notification.title)
        Column(Modifier.weight(1f)) {
            CardTitle(notification, nowMillis)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
                Column(
                    modifier = Modifier.weight(1f).padding(
                        end =
                        Spacing.Large.takeIf { notification.image == null } ?: 0.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
                ) {
                    CardBody(notification, nowMillis)
                }
                notification.image?.let { NotificationThumbnail(it, Modifier.padding(end = Spacing.Large)) }
            }
        }
    }
}

@Composable
private fun CardTitle(notification: RowNotification, nowMillis: Long) {
    val spokenAge = relativeTime(notification.postedAtMillis, nowMillis)
        ?: stringResource(R.string.apppopup_notification_just_now)
    val age = shortAge(notification.postedAtMillis, nowMillis, LocalLocale.current.platformLocale) ?: spokenAge
    Row(
        modifier = Modifier.heightIn(min = Sizes.RowIcon).padding(end = Spacing.Large),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        Text(
            text = notification.title,
            modifier = Modifier.weight(1f, fill = false).alignByBaseline(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = age,
            modifier = Modifier.alignByBaseline().semantics { contentDescription = spokenAge },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun CardBody(notification: RowNotification, nowMillis: Long) {
    if (notification.subject.isNotEmpty()) CardText(notification.subject, maxLines = 2, tone = TextTone.Heading)
    val conversation = notification.conversation
    when {
        conversation != null -> ConversationLines(conversation, nowMillis)
        notification.lines.isNotEmpty() -> InboxLines(notification.lines)
        notification.body.isNotBlank() -> CardText(notification.body, PopupMetrics.NOTIFICATION_BODY_LINES)
    }
}

@Composable
private fun ConversationLines(conversation: RowConversation, nowMillis: Long) {
    val messages = conversation.messages
    messages.forEachIndexed { index, message ->
        val previous = messages.getOrNull(index - 1)
        val continues = previous != null && previous.own == message.own && previous.sender == message.sender
        if (conversation.group && !continues) SenderLine(message, nowMillis)
        val newest = index == messages.lastIndex
        CardText(
            text = if (message.own && !conversation.group) {
                stringResource(R.string.apppopup_own_message, message.text)
            } else {
                message.text
            },
            maxLines = if (newest) PopupMetrics.NOTIFICATION_BODY_LINES else 2,
            tone = if (newest && !message.own) TextTone.Emphasised else TextTone.Quiet,
        )
    }
}

@Composable
private fun SenderLine(message: RowMessage, nowMillis: Long) {
    val sender = if (message.own) stringResource(R.string.apppopup_you) else message.sender
    val spoken = listOfNotNull(sender, relativeTime(message.sentAtMillis, nowMillis)).joinToString(", ")
    Text(
        text = sender,
        modifier = Modifier.padding(top = Spacing.ExtraSmall).semantics { contentDescription = spoken },
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun InboxLines(lines: List<RowNotificationLine>) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        lines.forEach { line ->
            Column {
                if (line.lead.isNotEmpty()) CardText(line.lead, maxLines = 1, tone = TextTone.Heading)
                CardText(line.text, maxLines = 1)
            }
        }
    }
}

private enum class TextTone { Quiet, Emphasised, Heading }

@Composable
private fun CardText(text: String, maxLines: Int, tone: TextTone = TextTone.Quiet) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = if (tone == TextTone.Quiet) colors.onSurfaceVariant else colors.onSurface,
        fontWeight = FontWeight.SemiBold.takeIf { tone == TextTone.Heading },
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun NotificationThumbnail(picture: NotificationPicture, modifier: Modifier = Modifier) {
    val bitmap = rememberNotificationPicture(picture, Sizes.NotificationImage) ?: return
    Image(
        bitmap = bitmap,
        contentDescription = null,
        modifier = modifier
            .padding(top = Spacing.ExtraSmall)
            .size(Sizes.NotificationImage)
            .clip(MaterialTheme.shapes.medium),
        contentScale = ContentScale.Crop,
    )
}

@Preview
@Composable
private fun NotificationCardContentPreview() {
    DastLauncherTheme {
        NotificationCardContent(
            notification = RowNotification(
                key = "a",
                title = "Family",
                body = "",
                postedAtMillis = 0,
                conversation = RowConversation(
                    group = true,
                    messages = listOf(RowMessage("Alice", "Who buys bread?", 0), RowMessage("Bob", "I do", 0)),
                ),
            ),
            nowMillis = 120_000,
        )
    }
}
