package dev.sebesta.dastlauncher.core.inbox

/** One messaging-style line the caller already extracted. */
data class ConversationLine(
    val sender: String,
    val text: String,
)
