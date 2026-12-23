package dev.sebesta.dastlauncher.data.notifications.inbox

internal data class NotificationReading(
    val subject: String,
    val detail: String,
) {
    override fun toString(): String =
        "NotificationReading(subjectChars=${subject.length}, detailChars=${detail.length})"
}

internal fun NotificationContent.heading(): String =
    conversationTitle.trim().ifEmpty { partnerOfAnsweredChat() ?: title.trim() }

private fun NotificationContent.partnerOfAnsweredChat(): String? {
    if (messages.lastOrNull()?.own != true) return null
    return messages.lastOrNull { !it.own && it.sender.isNotBlank() }?.sender?.trim()
}

internal fun NotificationContent.reading(): NotificationReading {
    val short = body.trim()
    val long = bigText.trim().ifEmpty { messages.joinToString("\n") { it.text.trim() }.trim() }
    val rest = if (short.isNotEmpty() && long.startsWith(short)) long.removePrefix(short) else ""
    return when {
        systemRedacted -> NotificationReading("", short)
        rest.isNotBlank() && (email || rest.startsWith('\n')) -> NotificationReading(short, rest.trim())
        !email -> NotificationReading("", long.ifEmpty { short })
        long.isEmpty() || long == short -> firstLineAsSubject(short)
        short.isEmpty() -> firstLineAsSubject(long)
        else -> NotificationReading(short, long)
    }
}

private fun firstLineAsSubject(text: String): NotificationReading =
    NotificationReading(text.substringBefore('\n').trim(), text.substringAfter('\n', "").trim())
