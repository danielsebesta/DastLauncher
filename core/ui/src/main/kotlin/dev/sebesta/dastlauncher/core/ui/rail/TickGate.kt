package dev.sebesta.dastlauncher.core.ui.rail

class TickGate {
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
