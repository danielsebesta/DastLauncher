package dev.sebesta.dastlauncher.data.search.web

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

private val EngineIdKey = stringPreferencesKey("web_engine")

/** Keeps only the id of the chosen engine. A missing or unknown id reads as [WebEngine.Default]. */
internal class DataStoreWebEngineRepository(private val store: DataStore<Preferences>) : WebEngineRepository {
    override val engine: Flow<WebEngine> = store.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { WebEngine.byId(it[EngineIdKey]) ?: WebEngine.Default }
        .distinctUntilChanged()

    override suspend fun select(engineId: String) {
        if (WebEngine.byId(engineId) == null) return
        store.edit { it[EngineIdKey] = engineId }
    }
}
