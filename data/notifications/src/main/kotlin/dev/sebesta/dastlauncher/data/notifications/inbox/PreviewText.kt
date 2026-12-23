package dev.sebesta.dastlauncher.data.notifications.inbox

internal data class PreviewText(
    val title: String,
    val text: String,
    val own: Boolean = false,
) {
    val isBlank: Boolean
        get() = title.isBlank() && text.isBlank()

    override fun toString(): String = "PreviewText(titleChars=${title.length}, textChars=${text.length}, own=$own)"
}

internal fun homePreviewText(notification: IncomingNotification): PreviewText {
    val content = notification.content
    val label = notification.app.label.trim()
    val newest = content.messages.lastOrNull { it.text.isNotBlank() }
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
    return PreviewText(heading, if (showsSender) "$sender: $text" else text, newest.own)
}

private fun PreviewText.withoutRepeats(label: String): PreviewText = when {
    title == text -> copy(text = "")
    title == label && text.isNotEmpty() -> copy(title = "")
    else -> this
}
