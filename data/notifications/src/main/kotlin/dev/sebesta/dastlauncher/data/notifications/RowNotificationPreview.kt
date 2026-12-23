package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.core.model.NotificationPicture

data class RowNotificationPreview(
    val key: String,
    val text: String,
    val postedAtMillis: Long,
    val clearable: Boolean = true,
    val title: String = "",
    val own: Boolean = false,
    val avatar: NotificationPicture? = null,
    val attachment: MessageAttachment? = null,
    val sender: String = "",
) {
    override fun toString(): String =
        "RowNotificationPreview(postedAtMillis=$postedAtMillis, clearable=$clearable, " +
            "own=$own, hasAvatar=${avatar != null}, key=<redacted>, title=<redacted>, text=<redacted>)"
}
