package dev.sebesta.dastlauncher.data.notifications.model

import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.core.model.NotificationPicture

data class SheetMessage(
    val sender: String,
    val text: String,
    val sentAtMillis: Long,
    val own: Boolean = false,
    val avatar: NotificationPicture? = null,
    val attachment: MessageAttachment? = null,
) {
    override fun toString(): String =
        "SheetMessage(senderChars=${sender.length}, textChars=${text.length}, own=$own, hasAvatar=${avatar != null}, " +
            "attachment=$attachment)"
}
