package dev.sebesta.dastlauncher.data.notifications.model

import dev.sebesta.dastlauncher.core.model.NotificationActionKind

data class SheetAction(
    val id: String,
    val label: String,
    val kind: NotificationActionKind = NotificationActionKind.Other,
    val opensApp: Boolean = false,
) {
    override fun toString(): String = "SheetAction(labelChars=${label.length}, kind=$kind, opensApp=$opensApp)"
}
