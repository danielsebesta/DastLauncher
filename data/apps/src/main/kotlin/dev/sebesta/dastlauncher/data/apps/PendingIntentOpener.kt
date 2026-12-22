package dev.sebesta.dastlauncher.data.apps

import android.app.PendingIntent

fun interface PendingIntentOpener {
    fun open(intent: PendingIntent, sourceBounds: SourceBounds?): Boolean
}
