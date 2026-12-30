package dev.sebesta.dastlauncher.data.notifications.model

import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NotificationPicture

data class SheetEntry(
    val key: String,
    val title: String,
    val body: String,
    val postedAtMillis: Long,
    val clearable: Boolean,
    val progress: ProgressReport?,
    val actions: List<SheetAction> = emptyList(),
    val reply: SheetReply? = null,
    val summary: SheetSummary = SheetSummary(),
    val subject: String = "",
    val conversation: SheetConversation? = null,
    val lines: List<SheetLine> = emptyList(),
    val avatar: NotificationPicture? = null,
    val image: NotificationPicture? = null,
    val writtenAtMillis: Long = postedAtMillis,
    val account: String = "",
    val status: String = "",
    val chronometer: SheetChronometer? = null,
    val imageDescription: String = "",
    val repliesSent: List<String> = emptyList(),
    val attachment: MessageAttachment? = null,
    val collected: Boolean = false,
    val options: NoticeOptions? = null,
) {
    override fun toString(): String =
        "SheetEntry(keyHash=${key.hashCode()}, titleChars=${title.length}, bodyChars=${body.length}, " +
            "clearable=$clearable, actions=${actions.size}, hasReply=${reply != null}, " +
            "summary=$summary, " +
            "subjectChars=${subject.length}, conversation=$conversation, lines=${lines.size}, " +
            "hasAvatar=${avatar != null}, hasImage=${image != null}, accountChars=${account.length}, " +
            "statusChars=${status.length}, chronometer=$chronometer, repliesSent=${repliesSent.size})"
}
