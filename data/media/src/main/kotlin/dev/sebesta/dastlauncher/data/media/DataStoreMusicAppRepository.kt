package dev.sebesta.dastlauncher.data.media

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
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

internal const val MUSIC_APPS_STORE = "music_apps"

/** The marked music-app packages file. A corrupt file becomes an empty one instead of failing every start. */
internal val Context.musicAppsStore: DataStore<Preferences> by preferencesDataStore(
    name = MUSIC_APPS_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/**
 * The marked music apps in the preferences DataStore, plus the headphone-connection suggestion (parity row M3).
 * The suggestion combines the marked set, the latest connection and the per-connection dismissals, so it appears at
 * most once per connection; the label is resolved from the app index, never persisted.
 */
@Singleton
internal class DataStoreMusicAppRepository internal constructor(
    private val dataStore: DataStore<Preferences>,
    private val appIndex: AppIndexRepository,
    private val source: HeadphoneConnectionSource,
    @MediaScope scope: CoroutineScope,
) : MusicAppRepository, MusicAppPackageWriter {
    @Inject
    constructor(
        @ApplicationContext context: Context,
        appIndex: AppIndexRepository,
        source: HeadphoneConnectionSource,
        @MediaScope scope: CoroutineScope,
    ) : this(context.musicAppsStore, appIndex, source, scope)

    override val markedPackages: StateFlow<Set<String>> = dataStore.data
        .map { it[MusicAppPackagesKey] ?: emptySet() }
        .stateIn(scope, SharingStarted.Eagerly, emptySet())

    private val connectionFlow = MutableStateFlow<HeadphoneConnection?>(null)
    override val connection: StateFlow<HeadphoneConnection?> = connectionFlow

    private val dismissedConnectionIds = MutableStateFlow<Set<Long>>(emptySet())

    override val suggestion: StateFlow<MusicAppSuggestion?> =
        combine(markedPackages, connectionFlow, dismissedConnectionIds, appIndex.index) {
                marked,
                connected,
                dismissed,
                index,
            ->
            val current = connected ?: return@combine null
            if (current.id in dismissed) return@combine null
            val packageName = marked.minOrNull() ?: return@combine null
            MusicAppSuggestion(
                packageName = packageName,
                appLabel = labelOf(index, packageName),
                connection = current,
            )
        }.stateIn(scope, SharingStarted.Eagerly, null)

    init {
        source.start { connectionFlow.value = it }
    }

    override suspend fun setMarked(entry: AppEntry, marked: Boolean) {
        // Nothing about Private Space apps is persisted (app index spec rule 56).
        if (entry.profileKind == ProfileKind.Private) return
        dataStore.edit { preferences ->
            val stored = preferences[MusicAppPackagesKey] ?: emptySet()
            preferences[MusicAppPackagesKey] =
                if (marked) stored + entry.id.packageName else stored - entry.id.packageName
        }
    }

    /**
     * The index never holds Private Space entries, so keeping only indexed packages is also what keeps them out
     * of the store; a backup from another phone may name apps this one does not have, and those are dropped.
     */
    override suspend fun replaceMarkedPackages(packages: Set<String>) {
        val installed = appIndex.index.value.entries.mapTo(HashSet()) { it.id.packageName }
        dataStore.edit { preferences ->
            preferences[MusicAppPackagesKey] = packages.filterTo(HashSet()) { it in installed }
        }
    }

    override suspend fun toggleMarked(entry: AppEntry): Boolean {
        val nowMarked = entry.id.packageName !in markedPackages.value
        setMarked(entry, nowMarked)
        return nowMarked
    }

    override fun isMarked(id: AppEntryId): Boolean = id.packageName in markedPackages.value

    override fun dismissSuggestion() {
        val current = connectionFlow.value ?: return
        dismissedConnectionIds.update { it + current.id }
    }

    private companion object {
        val MusicAppPackagesKey = stringSetPreferencesKey("music_app_packages")
    }
}

/** The label a marked package shows in the suggestion; private entries are never consulted. */
private fun labelOf(index: AppIndex, packageName: String): String =
    index.entries.firstOrNull { it.id.packageName == packageName && it.profileKind == ProfileKind.Personal }?.label
        ?: index.entries.firstOrNull { it.id.packageName == packageName }?.label
        ?: packageName
