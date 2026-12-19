package dev.sebesta.dastlauncher.data.shortcuts

import android.content.Intent

interface PinRequestReader {
    fun holdsHomeRole(): Boolean

    fun read(intent: Intent): IncomingPinRequest?
}
