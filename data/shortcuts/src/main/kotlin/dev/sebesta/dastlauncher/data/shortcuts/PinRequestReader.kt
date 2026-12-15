package dev.sebesta.dastlauncher.data.shortcuts

import android.content.Intent

/** Turns the system's confirm intent into an [IncomingPinRequest]. */
interface PinRequestReader {
    /** True while DastLauncher holds the home role; the system sends pin requests to the home app only. */
    fun holdsHomeRole(): Boolean

    /** Null when [intent] carries no request, a request of another type, or one that is no longer valid. */
    fun read(intent: Intent): IncomingPinRequest?
}
