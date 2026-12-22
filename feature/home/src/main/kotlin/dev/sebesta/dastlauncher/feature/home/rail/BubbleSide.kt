package dev.sebesta.dastlauncher.feature.home.rail

internal class BubbleSide {
    var behindFinger: Boolean = false
        private set

    fun update(edgeDistance: Float, coveredFrom: Float, returnCushion: Float): Boolean {
        val next = edgeDistance >= if (behindFinger) coveredFrom - returnCushion else coveredFrom
        val changed = next != behindFinger
        behindFinger = next
        return changed
    }

    fun reset() {
        behindFinger = false
    }
}
