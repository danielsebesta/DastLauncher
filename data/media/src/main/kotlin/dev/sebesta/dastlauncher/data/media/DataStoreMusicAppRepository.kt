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
import dev.sebesta.dastlauncher.core.datastore.isStored
import dev.sebesta.dastlauncher.core.datastore.readableData
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

internal const val MUSIC_APPS_STORE = "music_apps"

internal val Context.musicAppsStore: DataStore<Preferences> by preferencesDataStore(
    name = MUSIC_APPS_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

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

    private val loaded = CompletableDeferred<Unit>()
    private val marked = MutableStateFlow<Set<String>>(emptySet())
    override val markedPackages: StateFlow<Set<String>> = marked.asStateFlow()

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
        scope.launch {
            dataStore.readableData().collect { preferences ->
                marked.value = preferences[MusicAppPackagesKey] ?: emptySet()
                if (preferences.isStored) loaded.complete(Unit)
            }
        }
        source.start { connectionFlow.value = it }
    }

    override suspend fun awaitLoaded() = loaded.await()

    override suspend fun setMarked(entry: AppEntry, marked: Boolean) {
        if (entry.profileKind == ProfileKind.Private) return
        dataStore.edit { preferences ->
            val stored = preferences[MusicAppPackagesKey] ?: emptySet()
            preferences[MusicAppPackagesKey] =
                if (marked) stored + entry.id.packageName else stored - entry.id.packageName
        }
    }

    override suspend fun replaceMarkedPackages(packages: Set<String>) {
        val installed = appIndex.index.value.entries.mapTo(HashSet()) { it.id.packageName }
        dataStore.edit { preferences ->
            preferences[MusicAppPackagesKey] = packages.filterTo(HashSet()) { it in installed }
        }
    }

    override fun dismissSuggestion() {
        val current = connectionFlow.value ?: return
        dismissedConnectionIds.update { it + current.id }
    }

    private companion object {
        val MusicAppPackagesKey = stringSetPreferencesKey("music_app_packages")
    }
}

private fun labelOf(index: AppIndex, packageName: String): String =
    index.entries.firstOrNull { it.id.packageName == packageName && it.profileKind == ProfileKind.Personal }?.label
        ?: index.entries.firstOrNull { it.id.packageName == packageName }?.label
        ?: packageName
