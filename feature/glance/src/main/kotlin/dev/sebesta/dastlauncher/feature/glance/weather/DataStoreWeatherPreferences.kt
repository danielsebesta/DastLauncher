package dev.sebesta.dastlauncher.feature.glance.weather

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.isStored
import dev.sebesta.dastlauncher.core.datastore.readableData
import dev.sebesta.dastlauncher.core.model.WeatherCondition
import dev.sebesta.dastlauncher.core.model.WeatherSnapshot
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

internal const val WEATHER_STORE = "weather_preferences"

internal val Context.weatherStore: DataStore<Preferences> by preferencesDataStore(
    name = WEATHER_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

@Singleton
internal class DataStoreWeatherPreferences internal constructor(
    private val store: DataStore<Preferences>,
) : WeatherPreferences {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context.weatherStore)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val loaded = CompletableDeferred<Unit>()
    private val snapshotFlow = MutableStateFlow(WeatherSettingsState())

    @Volatile
    private var storedToken: String? = null

    override val changes: StateFlow<WeatherSettingsState> = snapshotFlow.asStateFlow()

    override val state: WeatherSettingsState get() = snapshotFlow.value

    override val token: String? get() = storedToken

    init {
        scope.launch {
            store.readableData().collect { preferences ->
                storedToken = preferences[TOKEN]?.takeIf { it.isNotEmpty() }
                snapshotFlow.value = decode(preferences).copy(hasToken = storedToken != null)
                if (preferences.isStored) loaded.complete(Unit)
            }
        }
    }

    override suspend fun awaitLoaded() = loaded.await()

    override suspend fun setEnabled(on: Boolean) {
        store.edit { it[ENABLED] = on }
    }

    override suspend fun setProviderPackage(packageName: String?) {
        val cleaned = packageName?.trim()?.takeIf { it.isNotEmpty() }
        store.edit { preferences ->
            if (cleaned == null) preferences.remove(PROVIDER) else preferences[PROVIDER] = cleaned
        }
    }

    override suspend fun setToken(token: String?) {
        val cleaned = token?.trim()?.takeIf { it.isNotEmpty() }
        store.edit { preferences ->
            if (cleaned == null) preferences.remove(TOKEN) else preferences[TOKEN] = cleaned
        }
    }

    override suspend fun setUnit(unit: WeatherUnit) {
        store.edit { it[UNIT] = unit.name }
    }

    override suspend fun cache(snapshot: WeatherSnapshot, providerPackage: String?) {
        store.edit { preferences ->
            preferences[TIMESTAMP] = snapshot.timestampEpochMs
            preferences[TEMPERATURE] = snapshot.temperatureC
            preferences[CONDITION] = snapshot.condition.name
            putOrRemove(preferences, LABEL, snapshot.locationLabel)
            putOrRemove(preferences, TEMP_MIN, snapshot.tempMinC)
            putOrRemove(preferences, TEMP_MAX, snapshot.tempMaxC)
            val precip = snapshot.precipProbabilityPercent
            if (precip == null) preferences.remove(PRECIP) else preferences[PRECIP] = precip
            putOrRemove(preferences, LAST_PROVIDER, providerPackage)
        }
    }

    override fun toString(): String = "DataStoreWeatherPreferences"

    private fun putOrRemove(preferences: MutablePreferences, key: Preferences.Key<String>, value: String?) {
        if (value == null) preferences.remove(key) else preferences[key] = value
    }

    private fun putOrRemove(preferences: MutablePreferences, key: Preferences.Key<Double>, value: Double?) {
        if (value == null) preferences.remove(key) else preferences[key] = value
    }

    private companion object {
        val ENABLED = booleanPreferencesKey("enabled")
        val PROVIDER = stringPreferencesKey("provider_package")
        val TOKEN = stringPreferencesKey("token")
        val UNIT = stringPreferencesKey("unit")
        val TIMESTAMP = longPreferencesKey("timestamp")
        val TEMPERATURE = doublePreferencesKey("temperature_c")
        val CONDITION = stringPreferencesKey("condition")
        val LABEL = stringPreferencesKey("location_label")
        val TEMP_MIN = doublePreferencesKey("temp_min_c")
        val TEMP_MAX = doublePreferencesKey("temp_max_c")
        val PRECIP = intPreferencesKey("precip_percent")
        val LAST_PROVIDER = stringPreferencesKey("last_provider")

        fun decode(preferences: Preferences): WeatherSettingsState {
            val timestamp = preferences[TIMESTAMP]
            val temperature = preferences[TEMPERATURE]
            val condition = WeatherCondition.entries.firstOrNull { it.name == preferences[CONDITION] }
            val snapshot = if (timestamp != null && temperature != null && condition != null) {
                WeatherSnapshot(
                    timestampEpochMs = timestamp,
                    temperatureC = temperature,
                    condition = condition,
                    locationLabel = preferences[LABEL],
                    tempMinC = preferences[TEMP_MIN],
                    tempMaxC = preferences[TEMP_MAX],
                    precipProbabilityPercent = preferences[PRECIP],
                )
            } else {
                null
            }
            return WeatherSettingsState(
                enabled = preferences[ENABLED] ?: false,
                providerPackage = preferences[PROVIDER]?.takeIf { it.isNotBlank() },
                unit = WeatherUnit.entries.firstOrNull { it.name == preferences[UNIT] } ?: WeatherUnit.Auto,
                snapshot = snapshot,
                lastProvider = preferences[LAST_PROVIDER]?.takeIf { it.isNotBlank() },
            )
        }
    }
}
