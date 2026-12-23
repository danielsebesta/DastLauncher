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
        title = content.heading(),
        body = if (conversation == null) reading.detail else "",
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
    return content.messages.lastOrNull { !it.own && it.avatar != null }?.avatar ?: content.largeIcon
}

private fun IncomingNotification.conversation(): SheetConversation? {
    val written = content.messages.filter { it.text.isNotBlank() }.takeLast(MAX_SHEET_MESSAGES)
    if (written.isEmpty() || content.systemRedacted) return null
    return SheetConversation(
        group = content.groupConversation,
        messages = written.map { line ->
            SheetMessage(
                sender = line.sender.trim(),
                text = line.text.trim(),
                sentAtMillis = line.sentAtMillis.takeIf { it > 0L } ?: postedAtMillis,
                own = line.own,
                avatar = line.avatar,
            )
        },
    )
}

private fun IncomingNotification.lines(): List<SheetLine> =
    if (content.systemRedacted) emptyList() else content.lines.take(MAX_SHEET_LINES).map { SheetLine(it.lead, it.text) }
