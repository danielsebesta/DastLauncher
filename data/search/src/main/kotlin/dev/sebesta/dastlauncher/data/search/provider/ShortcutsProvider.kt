package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.isModeHidden
import dev.sebesta.dastlauncher.core.model.modeHiddenExtra
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.apps.searchableApps
import dev.sebesta.dastlauncher.data.search.settings.SettingPageShortcuts
import dev.sebesta.dastlauncher.data.search.shortcuts.ShortcutRecord
import dev.sebesta.dastlauncher.data.search.shortcuts.ShortcutSource
import dev.sebesta.dastlauncher.data.search.shortcuts.toListedSearchEntry
import dev.sebesta.dastlauncher.data.search.shortcuts.toSearchEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

internal class ShortcutsProvider(
    index: Flow<AppIndex>,
    private val shortcuts: ShortcutSource,
    factory: EntryProviderFactory,
    scope: CoroutineScope,
    private val activeMode: Flow<LauncherMode?> = flowOf(null),
    private val settingPages: () -> SettingPageShortcuts = { SettingPageShortcuts.None },
    listedShortcuts: Flow<List<ShortcutKey>> = flowOf(emptyList()),
    customLabels: Flow<List<CustomLabel>> = flowOf(emptyList()),
) : SearchProvider {
    override val source = SearchSource.Shortcuts

    private val entries: Flow<List<SearchEntry>> = combine(
        index,
        listedShortcuts,
        customLabels,
        activeMode,
    ) { appIndex, listed, labels, mode -> entriesOf(appIndex, listed, labels, mode) }
        .shareWhileSearching(scope)

    private val delegate: SearchProvider = factory.create(SearchSource.Shortcuts, entries)

    override fun search(query: SearchQuery): Flow<List<SearchResult>> = delegate.search(query)

    override suspend fun warmUp() = delegate.warmUp()

    private fun entriesOf(
        index: AppIndex,
        listed: List<ShortcutKey>,
        labels: List<CustomLabel>,
        mode: LauncherMode?,
    ): List<SearchEntry> {
        if (!shortcuts.isHost()) return emptyList()
        val reads = mutableMapOf<Pair<String, Long>, List<ShortcutRecord>>()
        fun read(packageName: String, profileSerial: Long): List<ShortcutRecord> =
            reads.getOrPut(packageName to profileSerial) { shortcuts.read(packageName, profileSerial) }
        val pages = settingPages()
        val apps = index.searchableApps()
        val extra = modeHiddenExtra(apps, mode)
        val appEntries = apps
            .filter { it.profileKind != ProfileKind.Private && !it.isModeHidden(extra) }
            .distinctBy { it.id.packageName to it.id.profileSerial }
            .flatMap { app ->
                read(app.id.packageName, app.id.profileSerial)
                    .filterNot { pages.covers(app.id.packageName, it) }
                    .mapNotNull { it.toSearchEntry(app) }
            }
        val listedEntries = listedEntries(index, listed, labels, ::read)
        val listedIds = listedEntries.map { it.id }.toSet()
        return appEntries.filterNot { it.id in listedIds } + listedEntries
    }

    private fun listedEntries(
        index: AppIndex,
        listed: List<ShortcutKey>,
        labels: List<CustomLabel>,
        read: (String, Long) -> List<ShortcutRecord>,
    ): List<SearchEntry> {
        val labelByKey = labels.mapNotNull { label ->
            (label.target as? LibraryTarget.Shortcut)?.let { it.key to label.label }
        }.toMap()
        return listed.distinct().mapNotNull { key ->
            if (key.profile == StoredProfileKind.Private || key.packageName.isBlank() ||
                key.shortcutId.isBlank()
            ) {
                return@mapNotNull null
            }
            candidates(key, index.profiles).firstNotNullOfOrNull { profile ->
                val record = read(key.packageName, profile.serial)
                    .firstOrNull { it.id == key.shortcutId }
                    ?: return@firstNotNullOfOrNull null
                val ownerLabel = index.searchableApps()
                    .firstOrNull {
                        it.id.packageName == key.packageName && it.id.profileSerial == profile.serial
                    }
                    ?.label
                record.toListedSearchEntry(
                    key = key,
                    profileSerial = profile.serial,
                    profileKind = profile.kind,
                    ownerLabel = ownerLabel,
                    customLabel = labelByKey[key],
                    isProfilePaused = profile.isPaused,
                )
            }
        }
    }

    private fun candidates(key: ShortcutKey, profiles: List<AppProfile>): List<AppProfile> {
        val wanted = when (key.profile) {
            StoredProfileKind.Personal -> listOf(ProfileKind.Personal)
            StoredProfileKind.Work -> listOf(ProfileKind.Work, ProfileKind.Clone)
            StoredProfileKind.Private -> emptyList()
        }
        return wanted.flatMap { kind -> profiles.filter { it.kind == kind } }
    }
}
