package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProgressReport

/**
 * Text the system already delivered.
 * When [systemRedacted] is set, Home omits the body and the sheet shows [body] as the placeholder.
 */
internal data class NotificationContent(
    val title: String = "",
    val body: String = "",
    val bigText: String = "",
    val messages: List<ConversationLine> = emptyList(),
    val progress: ProgressReport? = null,
    val systemRedacted: Boolean = false,
    /** The title of the notification's public version, what a lock screen shows for a private notification. */
    val publicTitle: String = "",
    /** The text of the notification's public version, what a lock screen shows under [publicTitle]. */
    val publicBody: String = "",
) {
    /** Notifications spec rule 36: no title, body or message text ever reaches a log line or an exception message. */
    override fun toString(): String =
        "NotificationContent(hasTitle=${title.isNotEmpty()}, hasBody=${body.isNotEmpty()}, " +
            "hasBigText=${bigText.isNotEmpty()}, messages=${messages.size}, systemRedacted=$systemRedacted, " +
            "hasPublicTitle=${publicTitle.isNotEmpty()}, hasPublicBody=${publicBody.isNotEmpty()})"
}
