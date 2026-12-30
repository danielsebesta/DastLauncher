package dev.sebesta.dastlauncher.data.notifications.inbox

import android.app.PendingIntent
import dev.sebesta.dastlauncher.core.model.NoticeOptions

internal data class IncomingNotification(
    val key: String,
    val app: AppTarget,
    val postedAtMillis: Long,
    val content: NotificationContent,
    val ranking: NotificationRanking,
    val flags: NotificationFlags = NotificationFlags(),
    val contentIntent: PendingIntent? = null,
    val actions: List<IncomingAction> = emptyList(),
    val replyAction: IncomingReplyAction? = null,
    val options: NoticeOptions? = null,
) {
    override fun toString(): String =
        "IncomingNotification(keyHash=${key.hashCode()}, app=$app, postedAtMillis=$postedAtMillis, " +
            "content=$content, hasContentIntent=${contentIntent != null}, actions=${actions.size}, " +
            "hasReplyAction=${replyAction != null})"
}
