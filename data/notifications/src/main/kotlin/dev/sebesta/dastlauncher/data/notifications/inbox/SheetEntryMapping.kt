package dev.sebesta.dastlauncher.data.notifications.inbox

import android.app.RemoteInput
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.data.notifications.model.SheetAction
import dev.sebesta.dastlauncher.data.notifications.model.SheetConversation
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import dev.sebesta.dastlauncher.data.notifications.model.SheetLine
import dev.sebesta.dastlauncher.data.notifications.model.SheetMessage
import dev.sebesta.dastlauncher.data.notifications.model.SheetReply

internal const val MAX_SHEET_MESSAGES = 3

internal const val MAX_SHEET_LINES = 5

internal fun IncomingNotification.toSheetEntry(): SheetEntry {
    val reading = content.reading()
    val conversation = conversation()
    return SheetEntry(
        key = key,
        title = content.heading().ifEmpty { app.label.trim() },
        body = if (conversation == null) reading.detail else "",
        attachment = content.messages.lastOrNull()?.attachment.takeIf {
            conversation == null && !content.systemRedacted
        },
        postedAtMillis = postedAtMillis,
        clearable = flags.clearable,
        progress = content.progress?.takeIf { it.isPresent() },
        actions = actions.map { SheetAction(it.id, it.label, it.kind, it.opensApp) },
        reply = replyAction?.let {
            SheetReply(
                id = it.id,
                label = it.remoteInput.label?.toString().orEmpty(),
                choices = it.choices,
                freeForm = it.remoteInput.allowFreeFormInput,
                editChoices = it.remoteInput.editChoicesBeforeSending ==
                    RemoteInput.EDIT_CHOICES_BEFORE_SENDING_ENABLED,
            )
        },
        lockScreenTitle = lockScreenTitle(),
        lockScreenText = lockScreenText(),
        subject = if (conversation == null) reading.subject else "",
        conversation = conversation,
        lines = lines(),
        avatar = avatar(),
        writtenAtMillis = content.writtenAtMillis?.coerceAtMost(postedAtMillis) ?: postedAtMillis,
        account = account(),
        status = content.status.trim(),
        chronometer = content.chronometer,
        imageDescription = content.imageDescription.trim(),
        repliesSent = if (conversation == null) content.repliesSent else emptyList(),
        image = content.image.takeUnless { content.systemRedacted },
    )
}

private fun IncomingNotification.account(): String {
    val account = content.account.trim()
    val repeats = account == content.heading() || account == app.label.trim()
    return if (repeats || content.systemRedacted) "" else account
}

internal fun IncomingNotification.avatar(): NotificationPicture? {
    if (content.systemRedacted) return null
    return content.messages.lastOrNull { !it.own && it.avatar != null }?.avatar
        ?: content.callerIcon
        ?: content.largeIcon
        ?: content.conversationIcon.takeIf { content.hasNamedChat() }
}

private fun NotificationContent.hasNamedChat(): Boolean =
    messages.takeLast(MAX_SHEET_MESSAGES).any { it.own || it.sender.isNotBlank() }

private fun IncomingNotification.conversation(): SheetConversation? {
    val written = content.messages.takeLast(MAX_SHEET_MESSAGES)
    if (!content.hasNamedChat() || content.systemRedacted) return null
    return SheetConversation(
        group = content.groupConversation,
        messages = written.map { line ->
            SheetMessage(
                sender = line.sender.trim(),
                text = line.text.trim(),
                sentAtMillis = line.sentAtMillis.takeIf { it > 0L } ?: postedAtMillis,
                own = line.own,
                avatar = line.avatar,
                attachment = line.attachment,
            )
        },
    )
}

private fun IncomingNotification.lines(): List<SheetLine> =
    if (content.systemRedacted) emptyList() else content.lines.take(MAX_SHEET_LINES).map { SheetLine(it.lead, it.text) }
