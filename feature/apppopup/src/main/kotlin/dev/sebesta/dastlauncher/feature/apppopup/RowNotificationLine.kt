package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class RowNotificationLine(
    val lead: String,
    val text: String,
) {
    override fun toString(): String = "RowNotificationLine(leadChars=${lead.length}, textChars=${text.length})"
}
