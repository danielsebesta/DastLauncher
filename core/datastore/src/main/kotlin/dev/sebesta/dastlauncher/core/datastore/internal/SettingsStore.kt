package dev.sebesta.dastlauncher.core.datastore.internal

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import java.io.File

internal const val SETTINGS_STORE = "settings"

internal fun settingsStoreFile(context: Context): File =
    context.dataStoreFile("$SETTINGS_STORE.preferences_pb")

internal val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(
    name = SETTINGS_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)
