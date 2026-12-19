package dev.sebesta.dastlauncher.data.search.preferences

import kotlinx.coroutines.flow.StateFlow

interface SearchPreferences {
    val autoLaunch: StateFlow<Boolean>

    suspend fun setAutoLaunch(enabled: Boolean)
}
