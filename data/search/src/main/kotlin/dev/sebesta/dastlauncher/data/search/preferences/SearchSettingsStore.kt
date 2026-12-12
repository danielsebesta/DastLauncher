package dev.sebesta.dastlauncher.data.search.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore

internal const val SEARCH_SETTINGS_STORE = "search_settings"

/** A corrupt file reads as empty, so search keeps its defaults instead of failing. */
internal val Context.searchSettingsStore: DataStore<Preferences> by preferencesDataStore(
    name = SEARCH_SETTINGS_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)
