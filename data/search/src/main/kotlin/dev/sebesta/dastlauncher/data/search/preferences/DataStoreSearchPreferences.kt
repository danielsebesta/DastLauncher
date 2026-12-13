package dev.sebesta.dastlauncher.data.search.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import dev.sebesta.dastlauncher.data.search.SearchScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.io.IOException
import javax.inject.Inject

internal class DataStoreSearchPreferences @Inject constructor(
    @SearchPreferencesDataStore private val store: DataStore<Preferences>,
    @SearchScope scope: CoroutineScope,
) : SearchPreferences {
    /** A settings file that cannot be read leaves the defaults in place instead of failing search itself. */
    private val preferences = store.data.catch { cause ->
        if (cause is IOException) emit(emptyPreferences()) else throw cause
    }

    override val autoLaunch: StateFlow<Boolean> = preferences
        .map { it[Keys.AUTO_LAUNCH] ?: false }
        .stateIn(scope, SharingStarted.Eagerly, false)

    override suspend fun setAutoLaunch(enabled: Boolean) {
        store.edit { it[Keys.AUTO_LAUNCH] = enabled }
    }

    private object Keys {
        val AUTO_LAUNCH = booleanPreferencesKey("auto_launch")
    }
}
