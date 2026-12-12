package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/** One of a notification's own buttons. The source runs it by [id]. */
@Immutable
data class RowNotificationAction(
    val id: String,
    val label: String,
) {
    override fun toString(): String = "RowNotificationAction(labelChars=${label.length})"
}
