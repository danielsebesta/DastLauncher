package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.runtime.Immutable

/**
 * One notification as the summary shows it: only what a lock screen would show of it (notifications spec §2.9
 * rule 41).
 *
 * @property key the notification a tap opens or dismisses. It is a notification key, so it never leaves memory.
 * @property title the lock-screen title, or null when the lock screen would show none.
 * @property text the lock-screen text, on one line, or null by the same rule.
 */
@Immutable
data class SummaryNotification(
    val key: String,
    val title: String?,
    val text: String?,
    val postedAtMillis: Long,
    val clearable: Boolean,
) {
    /** Neither a title nor a text: the row says only that the contents are hidden. */
    val contentsHidden: Boolean get() = title == null && text == null

    /** Notifications spec rule 36: no key, title or text reaches a log line or a test-failure message. */
    override fun toString(): String =
        "SummaryNotification(hasTitle=${title != null}, hasText=${text != null}, clearable=$clearable, " +
            "postedAtMillis=$postedAtMillis)"
}
