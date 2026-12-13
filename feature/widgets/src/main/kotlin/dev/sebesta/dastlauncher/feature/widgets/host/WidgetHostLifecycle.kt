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
        host.startListening()
        listening = true
    }

    fun onStop() {
        if (!listening) return
        host.stopListening()
        listening = false
    }
}
