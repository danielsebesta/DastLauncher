package dev.sebesta.dastlauncher.feature.home.rail

internal sealed interface RailState {
    data object Idle : RailState

    /** [choosing] is true while the finger is far enough inward to pick an app instead of a section. */
    data class Scrubbing(val selected: Int, val choosing: Boolean) : RailState
}
