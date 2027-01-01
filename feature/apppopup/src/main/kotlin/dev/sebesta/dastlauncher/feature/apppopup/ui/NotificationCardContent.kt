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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.theme.greyInMonochrome
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationAvatar
import dev.sebesta.dastlauncher.core.ui.notifications.attachmentLabel
import dev.sebesta.dastlauncher.core.ui.notifications.rememberNotificationPicture
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.RowConversation
import dev.sebesta.dastlauncher.feature.apppopup.RowMessage
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationLine
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.givenName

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
            if (notification.account.isNotEmpty()) AccountLine(notification.account)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
                Column(
                    modifier = Modifier.weight(1f).padding(
                        end =
                        Spacing.Large.takeIf { notification.image == null } ?: 0.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
                ) {
                    CardBody(notification)
                }
                notification.image?.let { picture ->
                    NotificationThumbnail(
                        picture = picture,
                        description = notification.imageDescription.ifEmpty { null },
                        modifier = Modifier.padding(end = Spacing.Large),
                    )
                }
            }
        }
    }
}

@Composable
private fun CardTitle(notification: RowNotification, nowMillis: Long) {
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
        NotificationMeta(notification, nowMillis, Modifier.alignByBaseline())
    }
}

@Composable
private fun AccountLine(account: String) {
    Text(
        text = account,
        modifier = Modifier.padding(end = Spacing.Large, bottom = Spacing.ExtraSmall),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun CardBody(notification: RowNotification) {
    if (notification.subject.isNotEmpty()) CardText(notification.subject, maxLines = 2, tone = TextTone.Heading)
    val conversation = notification.conversation
    when {
        conversation != null -> ConversationLines(conversation)
        notification.lines.isNotEmpty() -> InboxLines(notification.lines)
        notification.body.isNotBlank() -> CardText(notification.body, PopupMetrics.NOTIFICATION_BODY_LINES)
        notification.attachment != null -> CardText(attachmentLabel(notification.attachment), maxLines = 1)
    }
    notification.repliesSent.forEach { reply ->
        MessageLine(stringResource(R.string.apppopup_you), reply, maxLines = 2, newest = false)
    }
}

@Composable
private fun ConversationLines(conversation: RowConversation) {
    val messages = conversation.messages
    val named = conversation.group || messages.any { it.own }
    messages.forEachIndexed { index, message ->
        val previous = messages.getOrNull(index - 1)
        val continues = previous != null && previous.own == message.own && previous.sender == message.sender
        val newest = index == messages.lastIndex
        MessageLine(
            sender = when {
                !named || continues -> null
                message.own -> stringResource(R.string.apppopup_you)
                conversation.group -> message.sender
                else -> givenName(message.sender)
            },
            text = message.text.ifEmpty { message.attachment?.let { attachmentLabel(it) }.orEmpty() },
            maxLines = if (newest) PopupMetrics.NOTIFICATION_BODY_LINES else 2,
            newest = newest,
        )
    }
}

@Composable
private fun MessageLine(sender: String?, text: String, maxLines: Int, newest: Boolean) {
    val colors = MaterialTheme.colorScheme
    val line = buildAnnotatedString {
        if (!sender.isNullOrEmpty()) {
            withStyle(SpanStyle(color = colors.onSurface, fontWeight = FontWeight.Medium)) {
                append(stringResource(R.string.apppopup_message_sender, sender))
            }
            append(' ')
        }
        append(text)
    }
    Text(
        text = line,
        style = MaterialTheme.typography.bodyMedium,
        color = if (newest) colors.onSurface else colors.onSurfaceVariant,
        maxLines = maxLines,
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

private enum class TextTone { Quiet, Heading }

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
private fun NotificationThumbnail(
    picture: NotificationPicture,
    description: String?,
    modifier: Modifier = Modifier,
) {
    val bitmap = rememberNotificationPicture(picture, Sizes.NotificationImage) ?: return
    Image(
        bitmap = bitmap,
        contentDescription = description,
        modifier = modifier
            .padding(top = Spacing.ExtraSmall)
            .size(Sizes.NotificationImage)
            .clip(MaterialTheme.shapes.medium)
            .greyInMonochrome(),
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
