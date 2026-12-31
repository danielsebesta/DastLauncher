package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import dev.sebesta.dastlauncher.core.datastore.SettingsDataStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformLatest
import java.io.IOException
import java.time.Duration
import javax.inject.Inject
import javax.inject.Singleton

interface ModesOverrideStore {
    val manualModeId: Flow<String?>

    val timerEndsAt: Flow<Long?> get() = flowOf(null)

    suspend fun setManualModeId(modeId: String?)

    suspend fun startTimer(modeId: String, duration: Duration) = setManualModeId(modeId)
}

@Singleton
internal class DataStoreModesOverrideStore @Inject constructor(
    @SettingsDataStore private val dataStore: DataStore<Preferences>,
) : ModesOverrideStore {
    private val stored: Flow<Preferences> = dataStore.data
        .catch { cause ->
            if (cause is IOException || cause is CorruptionException) emit(emptyPreferences()) else throw cause
        }

    override val timerEndsAt: Flow<Long?> = stored.map { it[StoredKeys.ModesExpiresAt] }.distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    override val manualModeId: Flow<String?> = stored
        .transformLatest { preferences ->
            val mode = preferences[StoredKeys.ModesManualId]?.takeIf { it.isNotBlank() }
            val until = preferences[StoredKeys.ModesExpiresAt]
            val remaining = until?.minus(System.currentTimeMillis())
            emit(mode?.takeIf { remaining == null || remaining > 0 })
            if (mode != null && remaining != null && remaining > 0) {
                delay(remaining)
                emit(null)
            }
        }

    override suspend fun startTimer(modeId: String, duration: Duration) {
        dataStore.edit { preferences ->
            preferences[StoredKeys.ModesManualId] = modeId
            preferences[StoredKeys.ModesExpiresAt] = System.currentTimeMillis() + duration.toMillis()
        }
    }

    override suspend fun setManualModeId(modeId: String?) {
        dataStore.edit { preferences ->
            preferences.remove(StoredKeys.ModesExpiresAt)
            if (modeId.isNullOrBlank()) {
                preferences.remove(StoredKeys.ModesManualId)
            } else {
                preferences[StoredKeys.ModesManualId] = modeId
            }
        }
    }
}
