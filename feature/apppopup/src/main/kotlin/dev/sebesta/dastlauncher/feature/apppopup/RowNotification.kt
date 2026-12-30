package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NotificationPicture

@Immutable
data class RowNotification(
    val key: String,
    val title: String,
    val body: String,
    val postedAtMillis: Long,
    val clearable: Boolean = true,
    val silent: Boolean = false,
    val progress: RowProgress? = null,
    val actions: List<RowNotificationAction> = emptyList(),
    val reply: RowNotificationReply? = null,
    val subject: String = "",
    val conversation: RowConversation? = null,
    val lines: List<RowNotificationLine> = emptyList(),
    val avatar: NotificationPicture? = null,
    val image: NotificationPicture? = null,
    val account: String = "",
    val status: String = "",
    val chronometer: RowChronometer? = null,
    val imageDescription: String = "",
    val repliesSent: List<String> = emptyList(),
    val attachment: MessageAttachment? = null,
    val options: NoticeOptions? = null,
) {
    val isFromSomeone: Boolean
        get() = avatar != null || conversation != null || subject.isNotEmpty()

    override fun toString(): String =
        "RowNotification(titleChars=${title.length}, bodyChars=${body.length}, actions=${actions.size}, " +
            "hasReply=${reply != null}, subjectChars=${subject.length}, conversation=$conversation, " +
            "lines=${lines.size}, hasAvatar=${avatar != null}, hasImage=${image != null}, " +
            "accountChars=${account.length}, statusChars=${status.length}, repliesSent=${repliesSent.size})"
}
