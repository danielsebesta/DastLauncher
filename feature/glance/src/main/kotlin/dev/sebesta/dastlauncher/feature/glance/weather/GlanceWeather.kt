package dev.sebesta.dastlauncher.feature.glance.weather

import dev.sebesta.dastlauncher.feature.glance.GlanceEvent
import dev.sebesta.dastlauncher.feature.glance.GlanceLauncher
import dev.sebesta.dastlauncher.feature.glance.MutableGlancePreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class GlanceWeather(
    private val preferences: WeatherPreferences,
    private val glancePreferences: MutableGlancePreferences,
    private val launcher: GlanceLauncher,
    private val scope: CoroutineScope,
    private val onChanged: () -> Unit,
) {
    val settings: WeatherSettingsState
        get() = preferences.state.copy(enabled = glancePreferences.weather)

    fun watch() {
        scope.launch {
            mirrorEnabled()
            preferences.changes.collect { onChanged() }
        }
    }

    fun resume() {
        scope.launch {
            mirrorEnabled()
            onChanged()
        }
    }

    fun handle(event: GlanceEvent): Boolean {
        when (event) {
            GlanceEvent.WeatherTapped -> open()

            is GlanceEvent.WeatherEnabledChanged -> scope.launch {
                glancePreferences.setWeather(event.enabled)
                preferences.setEnabled(event.enabled)
            }

            is GlanceEvent.WeatherProviderChanged -> scope.launch {
                preferences.setProviderPackage(event.packageName)
            }

            is GlanceEvent.WeatherTokenChanged -> scope.launch { preferences.setToken(event.token) }

            is GlanceEvent.WeatherUnitChanged -> scope.launch { preferences.setUnit(event.unit) }

            else -> return false
        }
        return true
    }

    private fun open() {
        launcher.openWeather(preferences.state.providerPackage ?: preferences.state.lastProvider)
    }

    private suspend fun mirrorEnabled() {
        preferences.awaitLoaded()
        glancePreferences.awaitLoaded()
        if (preferences.state.enabled != glancePreferences.weather) {
            preferences.setEnabled(glancePreferences.weather)
        }
    }
}
