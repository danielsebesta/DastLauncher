package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class RowNotificationAction(
    val id: String,
    val label: String,
) {
    override fun toString(): String = "RowNotificationAction(labelChars=${label.length})"
}
