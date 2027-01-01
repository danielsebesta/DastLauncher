package dev.sebesta.dastlauncher.data.usagebreaker

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.isStored
import dev.sebesta.dastlauncher.core.datastore.readableData
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal const val USAGE_BREAKER_STORE = "usage_breaker"

internal val Context.usageBreakerStore: DataStore<Preferences> by preferencesDataStore(
    name = USAGE_BREAKER_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

@Singleton
internal class DataStoreUsageBreakerRepository internal constructor(
    private val dataStore: DataStore<Preferences>,
    @UsageBreakerScope scope: CoroutineScope,
) : UsageBreakerRepository, UsageBreakerPauseSettings {
    @Inject
    constructor(
        @ApplicationContext context: Context,
        @UsageBreakerScope scope: CoroutineScope,
    ) : this(context.usageBreakerStore, scope)

    private val loaded = CompletableDeferred<Unit>()
    private val flagged = MutableStateFlow<Set<AppEntryId>>(emptySet())
    private val pause = MutableStateFlow(UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH)

    override val flaggedApps: StateFlow<Set<AppEntryId>> = flagged.asStateFlow()

    override val pauseLength: StateFlow<Duration> = pause.asStateFlow()

    init {
        scope.launch {
            dataStore.readableData().collect { preferences ->
                flagged.value = FlaggedAppsEncoding.decode(preferences[FlaggedAppsKey] ?: emptySet())
                pause.value = preferences.pauseLength()
                if (preferences.isStored) loaded.complete(Unit)
            }
        }
    }

    override suspend fun awaitLoaded() = loaded.await()

    override suspend fun setFlagged(entry: AppEntry, flagged: Boolean) {
        if (entry.profileKind == ProfileKind.Private) return
        dataStore.edit { preferences ->
            val stored = preferences[FlaggedAppsKey] ?: emptySet()
            val encoded = FlaggedAppsEncoding.encode(entry.id)
            val updated = if (flagged) stored + encoded else stored - encoded
            preferences[FlaggedAppsKey] = updated
        }
    }

    override suspend fun replaceFlagged(ids: Set<AppEntryId>) {
        dataStore.edit { preferences -> preferences[FlaggedAppsKey] = FlaggedAppsEncoding.encode(ids) }
    }

    override suspend fun setPauseLength(length: Duration) {
        val seconds = length.inWholeSeconds.coerceIn(UsageBreakerPauseSettings.PAUSE_LENGTH_RANGE_SECONDS)
        dataStore.edit { preferences -> preferences[PauseSecondsKey] = seconds.toInt() }
    }

    private fun Preferences.pauseLength(): Duration {
        val stored = this[PauseSecondsKey]?.toLong() ?: UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH.inWholeSeconds
        return stored.coerceIn(UsageBreakerPauseSettings.PAUSE_LENGTH_RANGE_SECONDS).seconds
    }

    private companion object {
        val FlaggedAppsKey = stringSetPreferencesKey("flagged_apps")
        val PauseSecondsKey = intPreferencesKey("pause_seconds")
    }
}
