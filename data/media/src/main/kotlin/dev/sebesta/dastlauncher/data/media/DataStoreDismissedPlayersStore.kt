package dev.sebesta.dastlauncher.data.media

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.io.IOException
import javax.inject.Inject

internal class DataStoreDismissedPlayersStore internal constructor(
    private val dataStore: DataStore<Preferences>,
) : DismissedPlayersStore {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context.musicAppsStore)

    override suspend fun read(): Set<String> = try {
        dataStore.data.first()[DismissedPlayersKey].orEmpty()
    } catch (_: IOException) {
        emptySet()
    }

    override suspend fun change(added: Set<String>, removed: Set<String>): Boolean = try {
        dataStore.edit { it[DismissedPlayersKey] = it[DismissedPlayersKey].orEmpty() - removed + added }
        true
    } catch (_: IOException) {
        false
    }

    private companion object {
        val DismissedPlayersKey = stringSetPreferencesKey("dismissed_players")
    }
}
