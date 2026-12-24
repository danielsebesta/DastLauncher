package dev.sebesta.dastlauncher.feature.home.returning

internal interface LandingHome {
    val isAtRest: Boolean

    val keepsPlace: Boolean

    fun rest()
}
