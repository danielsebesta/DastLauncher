package dev.sebesta.dastlauncher.feature.home.rail

/** Distances are in pixels. [tickStrengths] has one entry per rail slot. */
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
        /** Share of a slot the finger must be past a boundary before the selection changes (rule 26). */
        const val DEFAULT_HYSTERESIS = 0.2f
    }
}
