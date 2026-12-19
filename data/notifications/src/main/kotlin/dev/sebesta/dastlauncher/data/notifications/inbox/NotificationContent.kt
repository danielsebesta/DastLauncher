package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProgressReport

internal data class NotificationContent(
    val title: String = "",
    val body: String = "",
    val bigText: String = "",
    val messages: List<ConversationLine> = emptyList(),
    val progress: ProgressReport? = null,
    val systemRedacted: Boolean = false,
    val publicTitle: String = "",
    val publicBody: String = "",
) {
    override fun toString(): String =
        "NotificationContent(hasTitle=${title.isNotEmpty()}, hasBody=${body.isNotEmpty()}, " +
            "hasBigText=${bigText.isNotEmpty()}, messages=${messages.size}, systemRedacted=$systemRedacted, " +
            "hasPublicTitle=${publicTitle.isNotEmpty()}, hasPublicBody=${publicBody.isNotEmpty()})"
}
