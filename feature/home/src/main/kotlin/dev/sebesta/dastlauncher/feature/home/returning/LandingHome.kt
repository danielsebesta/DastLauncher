package dev.sebesta.dastlauncher.feature.home.returning

internal interface LandingHome {
    val isAtRest: Boolean

    fun rest()
}
