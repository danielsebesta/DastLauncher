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
) : SearchPreferences, SearchOptionPreferences {
    /** A settings file that cannot be read leaves the defaults in place instead of failing search itself. */
    private val preferences = store.data.catch { cause ->
        if (cause is IOException) emit(emptyPreferences()) else throw cause
    }

    override val autoLaunch: StateFlow<Boolean> = flag(Keys.AUTO_LAUNCH, false, scope)

    override val contacts: StateFlow<Boolean> = flag(Keys.CONTACTS, true, scope)

    override val calculator: StateFlow<Boolean> = flag(Keys.CALCULATOR, true, scope)

    override val emptyFieldSuggestions: StateFlow<Boolean> = flag(Keys.EMPTY_FIELD_SUGGESTIONS, true, scope)

    override suspend fun setAutoLaunch(enabled: Boolean) = set(Keys.AUTO_LAUNCH, enabled)

    override suspend fun setContacts(enabled: Boolean) = set(Keys.CONTACTS, enabled)

    override suspend fun setCalculator(enabled: Boolean) = set(Keys.CALCULATOR, enabled)

    override suspend fun setEmptyFieldSuggestions(enabled: Boolean) = set(Keys.EMPTY_FIELD_SUGGESTIONS, enabled)

    private fun flag(key: Preferences.Key<Boolean>, default: Boolean, scope: CoroutineScope): StateFlow<Boolean> =
        preferences
            .map { it[key] ?: default }
            .stateIn(scope, SharingStarted.Eagerly, default)

    private suspend fun set(key: Preferences.Key<Boolean>, enabled: Boolean) {
        store.edit { it[key] = enabled }
    }

    private object Keys {
        val AUTO_LAUNCH = booleanPreferencesKey("auto_launch")
        val CONTACTS = booleanPreferencesKey("search_contacts")
        val CALCULATOR = booleanPreferencesKey("search_calculator")
        val EMPTY_FIELD_SUGGESTIONS = booleanPreferencesKey("search_suggestions")
    }
}
