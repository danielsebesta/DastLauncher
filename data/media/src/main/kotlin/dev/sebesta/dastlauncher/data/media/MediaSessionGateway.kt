package dev.sebesta.dastlauncher.data.media

import android.content.ComponentName

/**
 * The `MediaSessionManager` calls the repository needs, behind an interface so session discovery can be tested with
 * a fake. [watch] reports every change to the active session set; the callback runs on the main thread.
 */
internal interface MediaSessionGateway {
    /** The active sessions authorised by [listener], in `MediaSessionManager` list order. */
    fun controllers(listener: ComponentName): List<SessionController>

    /** Calls [onChanged] whenever the active session set changes; returns the registration to close. */
    fun watch(listener: ComponentName, onChanged: () -> Unit): AutoCloseable
}
