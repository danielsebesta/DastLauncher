package dev.sebesta.dastlauncher.data.usagebreaker

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

internal const val USAGE_BREAKER_STORE = "usage_breaker"

/** The flagged-apps file. A corrupt file becomes an empty one instead of failing every start. */
internal val Context.usageBreakerStore: DataStore<Preferences> by preferencesDataStore(
    name = USAGE_BREAKER_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/**
 * The flagged set in the preferences DataStore, the same storage the settings store uses. Keeping it as a
 * [StateFlow] lets the launch path decide synchronously at tap time; the store is read once at process start.
 */
@Singleton
internal class DataStoreUsageBreakerRepository internal constructor(
    private val dataStore: DataStore<Preferences>,
    @UsageBreakerScope scope: CoroutineScope,
) : UsageBreakerRepository {
    @Inject
    constructor(
        @ApplicationContext context: Context,
        @UsageBreakerScope scope: CoroutineScope,
    ) : this(context.usageBreakerStore, scope)

    override val flaggedApps: StateFlow<Set<AppEntryId>> = dataStore.data
        .map { FlaggedAppsEncoding.decode(it[FlaggedAppsKey] ?: emptySet()) }
        .stateIn(scope, SharingStarted.Eagerly, emptySet())

    override suspend fun setFlagged(entry: AppEntry, flagged: Boolean) {
        // Nothing about Private Space apps is persisted (app index spec rule 56).
        if (entry.profileKind == ProfileKind.Private) return
        dataStore.edit { preferences ->
            val stored = preferences[FlaggedAppsKey] ?: emptySet()
            val encoded = FlaggedAppsEncoding.encode(entry.id)
            val updated = if (flagged) stored + encoded else stored - encoded
            preferences[FlaggedAppsKey] = updated
        }
    }

    private companion object {
        val FlaggedAppsKey = stringSetPreferencesKey("flagged_apps")
    }
}
