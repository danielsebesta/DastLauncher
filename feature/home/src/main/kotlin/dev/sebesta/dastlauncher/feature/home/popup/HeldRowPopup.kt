package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.feature.home.HomeEvent

internal class HeldRowPopup(
    private val requestFor: (key: String) -> HomeEvent?,
    private val onEvent: (HomeEvent) -> Unit,
) {
    var held = false
        private set

    fun open(key: String, held: Boolean) {
        val request = requestFor(key) ?: return
        this.held = held
        onEvent(request)
    }

    fun release() {
        held = false
    }

    fun fold() {
        if (held) onEvent(HomeEvent.RowPopupDismissed)
        held = false
    }
}
