package dev.sebesta.dastlauncher.core.ui.search

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
class SearchReveal {
    var progress: Float by mutableFloatStateOf(0f)
        private set

    var dragging: Boolean by mutableStateOf(false)
        private set

    fun drag(progress: Float) {
        dragging = true
        this.progress = progress.coerceIn(0f, 1f)
    }

    fun end() {
        dragging = false
        progress = 0f
    }
}
