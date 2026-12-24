package dev.sebesta.dastlauncher.feature.home.returning

internal interface LandingHome {
    val layer: ReturnLayer

    val isAtRest: Boolean

    fun rest()
}
