package dev.sebesta.dastlauncher.data.notifications.inbox

internal data class ConversationLine(
    val sender: String,
    val text: String,
) {
    override fun toString(): String = "ConversationLine(senderChars=${sender.length}, textChars=${text.length})"
}
