package dev.sebesta.dastlauncher.feature.home.rail

internal data class RailConfig(
    val geometry: RailGeometry,
    val tickStrengths: List<TickStrength>,
    val ticksEnabled: Boolean,
    val chooseEnabled: Boolean,
    val chooseEngageDistance: Float,
    val chooseDisengageDistance: Float,
    val hysteresis: Float = DEFAULT_HYSTERESIS,
) {
    companion object {
        const val DEFAULT_HYSTERESIS = 0.2f
    }
}
