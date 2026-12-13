package dev.sebesta.dastlauncher.data.notifications.inbox

/** One messaging-style line the caller already extracted. */
internal data class ConversationLine(
    val sender: String,
    val text: String,
) {
    /** Notifications spec rule 36: a sender and a message are never printed, only how long they are. */
    override fun toString(): String = "ConversationLine(senderChars=${sender.length}, textChars=${text.length})"
}
