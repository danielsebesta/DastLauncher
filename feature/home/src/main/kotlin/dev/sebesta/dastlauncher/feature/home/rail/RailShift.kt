package dev.sebesta.dastlauncher.feature.home.rail

internal object RailShift {
    fun following(fingerY: Float, shift: Float, geometry: RailGeometry): Float =
        shift.coerceIn(fingerY - geometry.bottom, fingerY - geometry.top)
}
