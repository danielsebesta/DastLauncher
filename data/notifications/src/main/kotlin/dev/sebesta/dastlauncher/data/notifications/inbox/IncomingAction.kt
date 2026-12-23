package dev.sebesta.dastlauncher.data.notifications.inbox

import android.app.PendingIntent
import dev.sebesta.dastlauncher.core.model.NotificationActionKind

internal data class IncomingAction(
    val id: String,
    val label: String,
    val intent: PendingIntent?,
    val kind: NotificationActionKind = NotificationActionKind.Other,
    val opensApp: Boolean = false,
) {
    override fun toString(): String =
        "IncomingAction(labelChars=${label.length}, hasIntent=${intent != null}, kind=$kind)"
}
