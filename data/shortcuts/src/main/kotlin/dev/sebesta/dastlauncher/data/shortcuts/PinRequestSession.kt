package dev.sebesta.dastlauncher.data.shortcuts

import kotlinx.coroutines.flow.StateFlow

/**
 * The confirmation of one incoming pin request, from the system's confirm intent to its answer. One session
 * serves one confirmation screen; a newer request replaces the pending one, which counts as cancelled
 * (app-popup rule 46). Everything is in memory: a refused or cancelled request leaves nothing behind.
 */
interface PinRequestSession {
    /** The sheet to draw, or null while there is nothing to ask. */
    val sheet: StateFlow<PinSheet?>

    /** Starts asking about [request]. False when no sheet will show, for example without the home role. */
    suspend fun receive(request: IncomingPinRequest): Boolean

    /**
     * Receives [request] and, for a shortcut the user already confirmed in the requesting app (a browser's
     * "Install app" or "Add to home screen"), accepts it at once and appends it to favourites without asking a
     * second time in the launcher (maintainer, 2026-12-17). Returns the outcome when nothing is left to ask, or
     * null when a sheet still has something to say: a widget, a duplicate, a lapsed request or Private Space.
     * False from [receive] also returns null, with no sheet.
     */
    suspend fun receiveAndConfirm(request: IncomingPinRequest): PinOutcome?

    /**
     * The user chose "Add": checks the request is still valid, accepts it, then appends the shortcut to favourites or
     * places the widget where the launcher keeps its widget slot.
     */
    suspend fun confirm(): PinOutcome

    /** Cancel, Back or a tap outside: nothing is stored and the requesting app is told nothing. */
    fun cancel()

    /** The screen is done with the sheet, for example after "Close". */
    fun close()
}
