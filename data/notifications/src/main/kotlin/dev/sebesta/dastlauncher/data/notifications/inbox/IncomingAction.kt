package dev.sebesta.dastlauncher.data.notifications.inbox

import android.app.PendingIntent

/**
 * One standard action button of a posted notification, already read from the system by the caller.
 *
 * The label is notification content and the intent is part of it, so neither leaves memory and [toString] prints
 * only its length and whether an intent is present (spec §2.8).
 */
internal data class IncomingAction(
    val id: String,
    val label: String,
    val intent: PendingIntent?,
) {
    override fun toString(): String =
        "IncomingAction(labelChars=${label.length}, hasIntent=${intent != null})"
}
