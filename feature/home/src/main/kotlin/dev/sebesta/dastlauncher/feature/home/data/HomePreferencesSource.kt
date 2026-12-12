package dev.sebesta.dastlauncher.feature.home.data

import kotlinx.coroutines.flow.Flow

interface HomePreferencesSource {
    val preferences: Flow<HomePreferences>
}
