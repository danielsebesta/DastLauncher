package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef

internal data class HomePreview(
    val key: String,
    val packageName: String,
    val profile: ProfileRef,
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
        "HomePreview(keyHash=${key.hashCode()}, profile=${profile.kind}, titleChars=${title.length}, " +
            "textChars=${text.length}, own=$own, hasAvatar=${avatar != null}, " +
            "postedAtMillis=$postedAtMillis)"
}
