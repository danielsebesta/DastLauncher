package dev.sebesta.dastlauncher.feature.home.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.readableData
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.ProfileKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

internal const val SUGGESTED_APPS_STORE = "home_suggestions"

internal val Context.suggestedAppsStore: DataStore<Preferences> by preferencesDataStore(
    name = SUGGESTED_APPS_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

@Singleton
internal class DataStoreSuggestionDismissalSource internal constructor(
    private val store: DataStore<Preferences>,
) : SuggestionDismissalSource {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context.suggestedAppsStore)

    override val dismissed: Flow<Set<AppKey>> =
        store.readableData().map { preferences -> preferences[DISMISSED_KEY].orEmpty().mapNotNull(::decode).toSet() }

    override suspend fun dismiss(key: AppKey) {
        store.edit { preferences ->
            preferences[DISMISSED_KEY] = preferences[DISMISSED_KEY].orEmpty() + encode(key)
        }
    }

    override suspend fun restore(key: AppKey) {
        store.edit { preferences ->
            preferences[DISMISSED_KEY] = preferences[DISMISSED_KEY].orEmpty() - encode(key)
        }
    }

    private companion object {
        val DISMISSED_KEY = stringSetPreferencesKey("dismissed_suggestions")
    }
}

private const val SEPARATOR = "|"
private const val PARTS = 3

private fun encode(key: AppKey): String =
    listOf(key.packageName, key.activityClass, key.profile.name).joinToString(SEPARATOR)

private fun decode(value: String): AppKey? {
    val parts = value.split(SEPARATOR)
    if (parts.size != PARTS) return null
    val profile = ProfileKind.entries.firstOrNull { it.name == parts[2] } ?: return null
    return AppKey(parts[0], parts[1], profile)
}
