package dev.sebesta.dastlauncher.data.search.web

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore

/** A corrupt file reads as empty, so the engine falls back to the default instead of failing every search. */
internal val Context.webEngineStore: DataStore<Preferences> by preferencesDataStore(
    name = "web_engine",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)
