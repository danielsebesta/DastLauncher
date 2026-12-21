package dev.sebesta.dastlauncher.feature.home.rail

internal class RailBubbleDodge {
    var dodging: Boolean = false
        private set

    fun update(bubbleRoom: Float, bubbleDiameter: Float): Boolean {
        if (!bubbleRoom.isFinite() || !bubbleDiameter.isFinite()) return false
        val next = if (dodging) bubbleRoom < bubbleDiameter.coerceAtLeast(0f) else bubbleRoom < 0f
        val changed = next != dodging
        dodging = next
        return changed
    }

    fun reset() {
        dodging = false
    }
}
