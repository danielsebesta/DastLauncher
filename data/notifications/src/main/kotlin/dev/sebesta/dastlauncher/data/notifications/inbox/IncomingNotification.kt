package dev.sebesta.dastlauncher.data.notifications.inbox

import android.app.PendingIntent

/**
 * One posted or updated notification, already read from the system by the caller.
 *
 * [contentIntent] and the intents in [actions] stay in memory only: they are fired from here, never written
 * anywhere and never printed (spec §2.8).
 */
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
) {
    /** Notifications spec rule 36: the key is printed only as a hash, and the content through its own redaction. */
    override fun toString(): String =
        "IncomingNotification(keyHash=${key.hashCode()}, app=$app, postedAtMillis=$postedAtMillis, " +
            "content=$content, hasContentIntent=${contentIntent != null}, actions=${actions.size}, " +
            "hasReplyAction=${replyAction != null})"
}
