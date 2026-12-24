package dev.sebesta.dastlauncher.core.ui.rail

sealed interface RailState {
    data object Idle : RailState

    data class Scrubbing(val selected: Int, val choosing: Boolean) : RailState
}
