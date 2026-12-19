package dev.sebesta.dastlauncher.feature.home.rail

internal sealed interface RailState {
    data object Idle : RailState

    data class Scrubbing(val selected: Int, val choosing: Boolean) : RailState
}
