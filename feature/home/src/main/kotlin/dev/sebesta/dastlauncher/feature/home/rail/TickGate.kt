package dev.sebesta.dastlauncher.feature.home.rail

/** Lets one tick through per change of selection, so a repeated report of the same entry never buzzes twice. */
internal class TickGate {
    private var last = NONE

    fun accept(entry: Int): Boolean {
        if (entry == last) return false
        last = entry
        return true
    }

    fun reset() {
        last = NONE
    }

    private companion object {
        const val NONE = -1
    }
}
