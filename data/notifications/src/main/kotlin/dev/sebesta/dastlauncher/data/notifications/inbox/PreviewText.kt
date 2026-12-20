package dev.sebesta.dastlauncher.data.notifications.inbox

internal fun homePreviewText(notification: IncomingNotification): String {
    val title = notification.content.title.trim()
    val label = notification.app.label.trim()
    val messages = notification.content.messages.filter { it.text.isNotBlank() }.takeLast(2)
    return if (messages.isNotEmpty()) {
        messagingPreview(title, label, messages)
    } else {
        plainPreview(title, label, homeBody(notification.content))
    }
}

internal fun sheetBody(notification: IncomingNotification): String {
    val content = notification.content
    val messages = content.messages.filter { it.text.isNotBlank() }
    return when {
        content.systemRedacted -> content.body.trim()
        messages.isNotEmpty() -> sheetConversation(content.title.trim(), messages)
        content.bigText.isNotBlank() -> content.bigText.trim()
        else -> content.body.trim()
    }
}

private fun sheetConversation(title: String, messages: List<ConversationLine>): String {
    val senderIsTitle = title.isNotEmpty() && messages.all { it.sender.trim() == title }
    return messages.joinToString("\n") { if (senderIsTitle) it.text.trim() else it.rendered() }
}

private fun homeBody(content: NotificationContent): String {
    if (content.systemRedacted) return ""
    val big = content.bigText.trim()
    return if (big.isNotEmpty()) big else content.body.trim()
}

private fun messagingPreview(title: String, label: String, messages: List<ConversationLine>): String {
    val lines = messages.joinToString("\n") { it.rendered() }
    val senderIsTitle = title.isNotEmpty() && messages.all { it.sender.trim() == title }
    val omitTitle = title.isEmpty() || title == label || senderIsTitle
    return if (omitTitle) lines else "$title\n$lines"
}

private fun plainPreview(title: String, label: String, body: String): String {
    val omitTitle = title.isEmpty() || title == label
    return when {
        omitTitle -> body
        body.isEmpty() || body == title -> title
        else -> "$title\n$body"
    }
}

private fun ConversationLine.rendered(): String {
    val senderName = sender.trim()
    val line = text.trim()
    return if (senderName.isEmpty()) line else "$senderName: $line"
}
