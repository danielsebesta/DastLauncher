package dev.sebesta.dastlauncher.feature.widgets.pin

import android.content.Intent

interface WidgetPinRequests {
    fun read(intent: Intent): PinnedWidgetRequest?
}
