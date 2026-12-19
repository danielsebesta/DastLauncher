package dev.sebesta.dastlauncher.feature.home.rail

internal sealed interface RailEffect {
    data class Selected(val index: Int) : RailEffect

    data class Tick(val strength: TickStrength) : RailEffect

    data class ChoosingChanged(val choosing: Boolean) : RailEffect

    data class Released(val index: Int, val launchHighlighted: Boolean) : RailEffect

    data object Cancelled : RailEffect
}
