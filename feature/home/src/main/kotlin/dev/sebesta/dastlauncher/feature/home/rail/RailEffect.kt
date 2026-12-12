package dev.sebesta.dastlauncher.feature.home.rail

internal sealed interface RailEffect {
    data class Selected(val index: Int) : RailEffect

    data class Tick(val strength: TickStrength) : RailEffect

    data class ChoosingChanged(val choosing: Boolean) : RailEffect

    /** [launchHighlighted] asks the host to open the app under the finger, if there is one. */
    data class Released(val index: Int, val launchHighlighted: Boolean) : RailEffect

    data object Cancelled : RailEffect
}
