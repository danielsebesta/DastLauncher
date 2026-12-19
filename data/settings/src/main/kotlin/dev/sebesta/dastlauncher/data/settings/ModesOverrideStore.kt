package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import dev.sebesta.dastlauncher.core.datastore.SettingsDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The manual mode pin: one scalar in the settings DataStore, beside the
 * other stored keys. Null is Automatic (NFC, then schedule). The pin lasts
 * until Automatic is chosen and beats schedule and NFC (D10); the settings
 * summary always says why the active mode is active, so a forgotten pin is
 * discoverable. The key is not backup-eligible: a restored phone starts
 * automatic. A damaged file reads as automatic, like every other setting.
 */
interface ModesOverrideStore {
    val manualModeId: Flow<String?>

    /** Pins [modeId], or returns to automatic when null. */
    suspend fun setManualModeId(modeId: String?)
}

@Singleton
internal class DataStoreModesOverrideStore @Inject constructor(
    @SettingsDataStore private val dataStore: DataStore<Preferences>,
) : ModesOverrideStore {
    override val manualModeId: Flow<String?> = dataStore.data
        .catch { cause ->
            if (cause is IOException || cause is CorruptionException) emit(emptyPreferences()) else throw cause
        }
        .map { preferences -> preferences[StoredKeys.ModesManualId]?.takeIf { it.isNotBlank() } }

    override suspend fun setManualModeId(modeId: String?) {
        dataStore.edit { preferences ->
            if (modeId.isNullOrBlank()) {
                preferences.remove(StoredKeys.ModesManualId)
            } else {
                preferences[StoredKeys.ModesManualId] = modeId
            }
        }
    }
}
