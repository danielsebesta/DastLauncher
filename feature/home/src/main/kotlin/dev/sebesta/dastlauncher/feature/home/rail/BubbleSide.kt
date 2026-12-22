package dev.sebesta.dastlauncher.feature.home.rail

internal class BubbleSide {
    var behindFinger: Boolean = false
        private set

    fun update(edgeDistance: Float, letters: Float, tremble: Float): Boolean {
        val next = edgeDistance > if (behindFinger) letters - tremble else letters
        val changed = next != behindFinger
        behindFinger = next
        return changed
    }

    fun reset() {
        behindFinger = false
    }
}
