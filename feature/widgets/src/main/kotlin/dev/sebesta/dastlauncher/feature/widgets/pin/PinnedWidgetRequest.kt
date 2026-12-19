package dev.sebesta.dastlauncher.feature.widgets.pin

import android.app.Activity
import dev.sebesta.dastlauncher.data.shortcuts.IncomingPinRequest

interface PinnedWidgetRequest : IncomingPinRequest {
    fun startConfigure(activity: Activity): Boolean

    suspend fun finishConfigure(configured: Boolean): Boolean
}
