package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.flow.Flow

internal interface GlanceMediaVisibility {
    val isCardShown: Flow<Boolean>

    fun hideCard()

    fun showCard()
}
