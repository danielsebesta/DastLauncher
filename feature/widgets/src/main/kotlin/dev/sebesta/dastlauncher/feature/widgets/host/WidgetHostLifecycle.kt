package dev.sebesta.dastlauncher.feature.widgets.host

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Listens for widget updates only while home is started (widgets spec rule 22): the host holds a connection to the
 * system for as long as it listens, so it must not outlive the screen.
 */
@Singleton
internal class WidgetHostLifecycle @Inject constructor(private val host: WidgetHostGateway) {
    private var listening = false

    fun onStart() {
        if (listening) return
        // A host that refuses to listen leaves widgets stale; it must not crash the home screen.
        listening = runCatching { host.startListening() }.isSuccess
    }

    fun onStop() {
        if (!listening) return
        runCatching { host.stopListening() }
        listening = false
    }
}
