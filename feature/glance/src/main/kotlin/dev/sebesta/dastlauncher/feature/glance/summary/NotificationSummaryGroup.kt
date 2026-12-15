package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntryId

/**
 * The notifications of one app as the summary lists them (notifications spec §2.9 rules 39–40).
 *
 * @property notifications every normal notification of the app, newest first and never empty. The sheet shows the
 *   first [COLLAPSED_COUNT] until the group is expanded.
 */
@Immutable
data class NotificationSummaryGroup(
    val appId: AppEntryId,
    val label: String,
    val workProfile: Boolean,
    val notifications: List<SummaryNotification>,
) {
    val count: Int get() = notifications.size

    val postedAtMillis: Long get() = notifications.maxOf { it.postedAtMillis }

    /** Notifications spec rule 36: no label, package, title, text or key reaches a log line or a failure message. */
    override fun toString(): String =
        "NotificationSummaryGroup(count=$count, workProfile=$workProfile, postedAtMillis=$postedAtMillis)"

    companion object {
        /** How many notifications of an app show before "Show more". */
        const val COLLAPSED_COUNT: Int = 5
    }
}
