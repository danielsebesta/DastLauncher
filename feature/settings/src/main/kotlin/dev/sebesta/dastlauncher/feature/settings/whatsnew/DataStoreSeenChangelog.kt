package dev.sebesta.dastlauncher.feature.settings.whatsnew

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import java.io.IOException
import javax.inject.Inject

internal const val WHATS_NEW_STORE = "whats_new"

internal val Context.whatsNewStore: DataStore<Preferences> by preferencesDataStore(
    name = WHATS_NEW_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

internal class DataStoreSeenChangelog @Inject constructor(
    @WhatsNewDataStore private val store: DataStore<Preferences>,
) : SeenChangelog {
    override suspend fun lastSeen(): Int? = try {
        store.data.first()[LastSeen]
    } catch (_: IOException) {
        Int.MAX_VALUE
    }

    override suspend fun markSeen(versionCode: Int) {
        try {
            store.edit { it[LastSeen] = versionCode }
        } catch (_: IOException) {
            return
        }
    }

    private companion object {
        val LastSeen = intPreferencesKey("last_seen_changelog_version_code")
    }
}
