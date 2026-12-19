package dev.sebesta.dastlauncher.feature.widgets.host

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class WidgetHostLifecycle @Inject constructor(private val host: WidgetHostGateway) {
    private var listening = false

    fun onStart() {
        if (listening) return
        listening = runCatching { host.startListening() }.isSuccess
    }

    fun onStop() {
        if (!listening) return
        runCatching { host.stopListening() }
        listening = false
    }
}
