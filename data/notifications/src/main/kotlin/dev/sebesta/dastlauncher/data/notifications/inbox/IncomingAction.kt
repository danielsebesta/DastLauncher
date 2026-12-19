package dev.sebesta.dastlauncher.data.notifications.inbox

import android.app.PendingIntent

internal data class IncomingAction(
    val id: String,
    val label: String,
    val intent: PendingIntent?,
) {
    override fun toString(): String =
        "IncomingAction(labelChars=${label.length}, hasIntent=${intent != null})"
}
