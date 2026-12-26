package dev.sebesta.dastlauncher.feature.glance.weather

import dev.sebesta.dastlauncher.core.model.WeatherSnapshot
import kotlinx.coroutines.flow.StateFlow

interface WeatherPreferences {
    val state: WeatherSettingsState

    val changes: StateFlow<WeatherSettingsState>

    val token: String?

    suspend fun awaitLoaded() = Unit

    suspend fun setEnabled(on: Boolean)

    suspend fun setProviderPackage(packageName: String?)

    suspend fun setToken(token: String?)

    suspend fun setUnit(unit: WeatherUnit)

    suspend fun cache(snapshot: WeatherSnapshot, providerPackage: String?)
}
