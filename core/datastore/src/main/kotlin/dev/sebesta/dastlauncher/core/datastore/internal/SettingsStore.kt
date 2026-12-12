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

/** The file every setting lives in, which a discard empties through the registry rather than deletes. */
internal fun settingsStoreFile(context: Context): File =
    context.dataStoreFile("$SETTINGS_STORE.preferences_pb")

/**
 * The typed settings store. A corrupt file becomes an empty one instead of failing every start, so the check reads
 * it as a missing settings copy; the settings module reports the "Settings partly unreadable" state when it lands.
 */
internal val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(
    name = SETTINGS_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)
