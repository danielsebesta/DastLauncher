package dev.sebesta.dastlauncher.data.search.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import dev.sebesta.dastlauncher.data.search.SearchScope
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

internal class DataStoreSearchPreferences @Inject constructor(
    @SearchPreferencesDataStore private val store: DataStore<Preferences>,
    @SearchScope scope: CoroutineScope,
) : SearchPreferences, SearchOptionPreferences {
    private val autoLaunchFlag = Flag(booleanPreferencesKey("auto_launch"), default = false)
    private val contactsFlag = Flag(booleanPreferencesKey("search_contacts"), default = true)
    private val calculatorFlag = Flag(booleanPreferencesKey("search_calculator"), default = true)
    private val suggestionsFlag = Flag(booleanPreferencesKey("search_suggestions"), default = true)
    private val loaded = CompletableDeferred<Unit>()

    override val autoLaunch: StateFlow<Boolean> = autoLaunchFlag.value

    override val contacts: StateFlow<Boolean> = contactsFlag.value

    override val calculator: StateFlow<Boolean> = calculatorFlag.value

    override val emptyFieldSuggestions: StateFlow<Boolean> = suggestionsFlag.value

    init {
        val flags = listOf(autoLaunchFlag, contactsFlag, calculatorFlag, suggestionsFlag)
        scope.launch {
            store.data
                .catch { cause -> if (cause is IOException) emit(emptyPreferences()) else throw cause }
                .collect { preferences ->
                    flags.forEach { it.readFrom(preferences) }
                    loaded.complete(Unit)
                }
        }
    }

    override suspend fun awaitLoaded() = loaded.await()

    override suspend fun setAutoLaunch(enabled: Boolean) = set(autoLaunchFlag, enabled)

    override suspend fun setContacts(enabled: Boolean) = set(contactsFlag, enabled)

    override suspend fun setCalculator(enabled: Boolean) = set(calculatorFlag, enabled)

    override suspend fun setEmptyFieldSuggestions(enabled: Boolean) = set(suggestionsFlag, enabled)

    private suspend fun set(flag: Flag, enabled: Boolean) {
        store.edit { it[flag.key] = enabled }
    }

    private class Flag(val key: Preferences.Key<Boolean>, private val default: Boolean) {
        private val state = MutableStateFlow(default)
        val value: StateFlow<Boolean> = state.asStateFlow()

        fun readFrom(preferences: Preferences) {
            state.value = preferences[key] ?: default
        }
    }
}
