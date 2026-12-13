package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * One notification card. Its text comes from memory and is never written anywhere.
 *
 * @property progress 0 to 1 for a determinate progress bar, null for none.
 * @property indeterminate true for a bar without a known end; ignored when [progress] is set.
 * @property clearable false for an ongoing notification: it shows no dismiss button.
 * @property silent true when the system ranks it low; silent cards are listed under the others.
 */
@Immutable
data class RowNotification(
    val key: String,
    val title: String,
    val body: String,
    val postedAtMillis: Long,
    val clearable: Boolean = true,
    val silent: Boolean = false,
    val progress: Float? = null,
    val indeterminate: Boolean = false,
    val actions: List<RowNotificationAction> = emptyList(),
    val reply: RowNotificationReply? = null,
) {
    /** Notifications spec rule 36: the text and the key never reach a log, an exception or a failure message. */
    override fun toString(): String =
        "RowNotification(titleChars=${title.length}, bodyChars=${body.length}, actions=${actions.size}, " +
            "hasReply=${reply != null})"
}
