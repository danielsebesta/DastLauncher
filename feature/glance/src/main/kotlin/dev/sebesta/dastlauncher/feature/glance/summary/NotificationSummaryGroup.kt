package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntryId

/**
 * The notifications of one app as the summary shows them: how many, when the newest came, and the newest one's
 * lock-screen title (notifications spec §2.9).
 *
 * @property title the title a lock screen would show for the newest notification, or null when the app marked it
 *   secret, or private without a public version; the row then shows the app and the count only.
 * @property newestKey the notification a tap opens. It is a notification key, so it never leaves memory.
 * @property clearableKeys the notifications "Dismiss" may cancel; empty when the system lets none go.
 */
@Immutable
data class NotificationSummaryGroup(
    val appId: AppEntryId,
    val label: String,
    val workProfile: Boolean,
    val count: Int,
    val title: String?,
    val postedAtMillis: Long,
    val newestKey: String,
    val clearableKeys: List<String>,
) {
    /** Notifications spec rule 36: no label, package, title or key reaches a log line or a test-failure message. */
    override fun toString(): String =
        "NotificationSummaryGroup(count=$count, hasTitle=${title != null}, clearable=${clearableKeys.size}, " +
            "workProfile=$workProfile, postedAtMillis=$postedAtMillis)"
}
