package dev.sebesta.dastlauncher.data.notifications.inbox

import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.core.model.NotificationPicture

internal data class ConversationLine(
    val sender: String,
    val text: String,
    val sentAtMillis: Long = 0L,
    val own: Boolean = false,
    val avatar: NotificationPicture? = null,
    val attachment: MessageAttachment? = null,
) {
    override fun toString(): String =
        "ConversationLine(senderChars=${sender.length}, textChars=${text.length}, own=$own, " +
            "hasAvatar=${avatar != null}, attachment=$attachment)"
}
