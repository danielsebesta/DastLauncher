package dev.sebesta.dastlauncher.data.notifications.inbox

import dev.sebesta.dastlauncher.core.model.MessageAttachment

internal data class PreviewText(
    val title: String,
    val text: String,
    val own: Boolean = false,
    val attachment: MessageAttachment? = null,
    val sender: String = "",
) {
    val isBlank: Boolean
        get() = title.isBlank() && text.isBlank() && attachment == null

    override fun toString(): String = "PreviewText(titleChars=${title.length}, textChars=${text.length}, own=$own)"
}

internal fun homePreviewText(notification: IncomingNotification): PreviewText {
    val content = notification.content
    val label = notification.app.label.trim()
    val newest = content.messages.lastOrNull()
    val line = content.lines.firstOrNull()
    val preview = when {
        content.systemRedacted -> PreviewText(content.heading(), "")
        newest != null -> messagePreview(content, newest, label)
        line != null -> PreviewText(line.lead.ifEmpty { content.heading() }, line.text)
        else -> content.reading().let { PreviewText(content.heading(), it.subject.ifEmpty { it.detail }) }
    }
    return preview.withoutRepeats(label)
}

private fun messagePreview(content: NotificationContent, newest: ConversationLine, label: String): PreviewText {
    val sender = newest.sender.trim()
    val heading = content.heading().takeUnless { it == label }.orEmpty().ifEmpty { sender }
    val showsSender = content.groupConversation && !newest.own && sender.isNotEmpty() && sender != heading
    val text = newest.text.trim()
    val shown = if (showsSender) "$sender: $text" else text
    if (text.isNotEmpty()) return PreviewText(heading, shown, newest.own)
    return PreviewText(heading, "", newest.own, newest.attachment, if (showsSender) sender else "")
}

private fun PreviewText.withoutRepeats(label: String): PreviewText = when {
    title == text && title.isNotEmpty() -> copy(text = "")
    title == label && text.isNotEmpty() -> copy(title = "")
    else -> this
}
