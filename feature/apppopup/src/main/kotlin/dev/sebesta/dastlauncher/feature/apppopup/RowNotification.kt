package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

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
    override fun toString(): String =
        "RowNotification(titleChars=${title.length}, bodyChars=${body.length}, actions=${actions.size}, " +
            "hasReply=${reply != null})"
}
