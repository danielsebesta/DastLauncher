package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.model.WeatherSnapshot
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherPreferences
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherSettingsState
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeBackupWeatherPreferences : WeatherPreferences {
    private val mutable = MutableStateFlow(WeatherSettingsState())

    override val changes: StateFlow<WeatherSettingsState> = mutable.asStateFlow()

    override val state: WeatherSettingsState get() = mutable.value

    override var token: String? = null
        private set

    override suspend fun setEnabled(on: Boolean) {
        mutable.value = mutable.value.copy(enabled = on)
    }

    override suspend fun setProviderPackage(packageName: String?) {
        mutable.value = mutable.value.copy(providerPackage = packageName?.takeIf { it.isNotBlank() })
    }

    override suspend fun setToken(token: String?) {
        this.token = token?.takeIf { it.isNotBlank() }
        mutable.value = mutable.value.copy(hasToken = this.token != null)
    }

    override suspend fun setUnit(unit: WeatherUnit) {
        mutable.value = mutable.value.copy(unit = unit)
    }

    override suspend fun cache(snapshot: WeatherSnapshot, providerPackage: String?) {
        mutable.value = mutable.value.copy(snapshot = snapshot, lastProvider = providerPackage)
    }
}
