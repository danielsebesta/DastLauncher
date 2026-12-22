package dev.sebesta.dastlauncher.feature.glance.steps

import kotlinx.coroutines.flow.StateFlow

internal interface StepsPreferences {
    val enabled: StateFlow<Boolean>

    suspend fun setEnabled(on: Boolean)
}
