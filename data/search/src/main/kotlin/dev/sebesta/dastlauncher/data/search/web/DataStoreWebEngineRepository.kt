package dev.sebesta.dastlauncher.data.search.web

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.search.WebPrivacyAcknowledgements
import dev.sebesta.dastlauncher.data.search.canAcknowledgeWebTarget
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

private val EngineIdKey = stringPreferencesKey("web_engine")
private val AcknowledgedEnginesKey = stringSetPreferencesKey("acknowledged_web_engines")

/**
 * Keeps the chosen engine id, and the engines the user has allowed to receive typed text, in the existing engine
 * file. A missing or unknown id reads as [WebEngine.Default].
 */
internal class DataStoreWebEngineRepository(private val store: DataStore<Preferences>) :
    WebEngineRepository,
    WebPrivacyAcknowledgements {
    private val preferences = store.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }

    override val engine: Flow<WebEngine> = preferences
        .map { WebEngine.byId(it[EngineIdKey]) ?: WebEngine.Default }
        .distinctUntilChanged()

    override val acknowledgedIds: Flow<Set<String>> = preferences
        .map { it[AcknowledgedEnginesKey].orEmpty() }
        .distinctUntilChanged()

    override suspend fun select(engineId: String) {
        if (WebEngine.byId(engineId) == null) return
        store.edit { it[EngineIdKey] = engineId }
    }

    override suspend fun acknowledge(engineId: String) {
        if (!canAcknowledgeWebTarget(engineId)) return
        store.edit { prefs ->
            // A new set: DataStore forbids mutating the stored one in place.
            prefs[AcknowledgedEnginesKey] = prefs[AcknowledgedEnginesKey].orEmpty() + engineId
        }
    }
}
