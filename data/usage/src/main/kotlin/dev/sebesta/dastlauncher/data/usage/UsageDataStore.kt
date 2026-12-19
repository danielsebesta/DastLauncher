package dev.sebesta.dastlauncher.data.usage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore

internal const val USAGE_STORE = "usage"

internal val Context.usageStore: DataStore<Preferences> by preferencesDataStore(
    name = USAGE_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)
