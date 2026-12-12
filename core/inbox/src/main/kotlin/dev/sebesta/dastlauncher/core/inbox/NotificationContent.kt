package dev.sebesta.dastlauncher.core.inbox

/**
 * Text the system already delivered.
 * When [systemRedacted] is set, Home omits the body and the sheet shows [body] as the placeholder.
 */
data class NotificationContent(
    val title: String = "",
    val body: String = "",
    val bigText: String = "",
    val messages: List<ConversationLine> = emptyList(),
    val progress: ProgressReport? = null,
    val systemRedacted: Boolean = false,
)
