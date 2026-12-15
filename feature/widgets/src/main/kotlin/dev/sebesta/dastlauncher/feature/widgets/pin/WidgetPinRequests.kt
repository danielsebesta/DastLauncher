package dev.sebesta.dastlauncher.feature.widgets.pin

import android.content.Intent

/** Reads what another app asks to pin, the widget half of the system's confirm intents (widgets spec rule 19). */
interface WidgetPinRequests {
    /** The widget request [intent] carries, or null when it is not one this launcher answers. */
    fun read(intent: Intent): PinnedWidgetRequest?
}
