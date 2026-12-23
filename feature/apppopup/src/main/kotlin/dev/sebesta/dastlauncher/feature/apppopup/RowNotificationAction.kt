package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.NotificationActionKind

@Immutable
data class RowNotificationAction(
    val id: String,
    val label: String,
    val kind: NotificationActionKind = NotificationActionKind.Other,
    val opensApp: Boolean = false,
) {
    override fun toString(): String = "RowNotificationAction(labelChars=${label.length}, kind=$kind)"
}
