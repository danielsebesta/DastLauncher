package dev.sebesta.dastlauncher.feature.home.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

internal const val RECENTLY_INSTALLED_STORE = "recently_installed"

internal val Context.recentlyInstalledStore: DataStore<Preferences> by preferencesDataStore(
    name = RECENTLY_INSTALLED_STORE,
)

/**
 * The dismissed installs, kept in the preferences Data Store so a dismissal survives the process. A key is the
 * entry identity and its first-install time joined by a separator that cannot appear in a package or class name.
 */
@Singleton
internal class DataStoreRecentlyInstalledDismissalSource internal constructor(
    private val store: DataStore<Preferences>,
) : RecentlyInstalledDismissalSource {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context.recentlyInstalledStore)

    override val dismissed: Flow<Set<RecentlyInstalledKey>> =
        store.data.map { preferences -> preferences[DISMISSED_KEY].orEmpty().mapNotNull(::decode).toSet() }

    override suspend fun dismiss(key: RecentlyInstalledKey) {
        store.edit { preferences ->
            preferences[DISMISSED_KEY] = preferences[DISMISSED_KEY].orEmpty() + encode(key)
        }
    }

    private companion object {
        val DISMISSED_KEY = stringSetPreferencesKey("dismissed_installs")
    }
}

private const val SEPARATOR = "|"
private const val PARTS = 4

private fun encode(key: RecentlyInstalledKey): String =
    listOf(key.id.packageName, key.id.activityName, key.id.profileSerial, key.firstInstallTimeMillis)
        .joinToString(SEPARATOR)

private fun decode(value: String): RecentlyInstalledKey? {
    val parts = value.split(SEPARATOR)
    if (parts.size != PARTS) return null
    val serial = parts[2].toLongOrNull() ?: return null
    val installedAt = parts[3].toLongOrNull() ?: return null
    return RecentlyInstalledKey(AppEntryId(parts[0], parts[1], serial), installedAt)
}
