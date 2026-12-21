package dev.sebesta.dastlauncher.core.ui.firstframe

import androidx.compose.runtime.RememberObserver

internal class FirstFrameHolder : RememberObserver {
    var ready: Boolean = false

    override fun onRemembered() = Unit

    override fun onForgotten() {
        ready = true
    }

    override fun onAbandoned() {
        ready = true
    }
}
