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

/**
 * The shortcuts of the apps in the index, and the listed shortcuts (PWAs) beside them. Reading them needs the home
 * role, so without it there are no rows and no error: the other sources are unaffected (section 6). A package that
 * refuses, or a profile that is gone, gives nothing. Private Space shortcuts are not searched in 1.0 (rule 62), and
 * a listed shortcut is never private: the store refuses to keep one. A Settings app shortcut to a page the settings
 * block already offers is left out, so the page is not found twice ([SettingPageShortcuts]).
 *
 * A listed shortcut is read by its stored identity, package and id in its profile, not through an owner's entry:
 * its owner may have no launcher row left, and it is in the alphabetical list all the same, so search finds it under
 * the name that list shows, custom label included. Where the pinned read of the owner's package would give the
 * same shortcut, the listed row replaces it, so a PWA is never found twice. A shortcut of an app the active mode
 * hides is left out too: its row names the app, so the app would appear in search.
 */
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

    /**
     * The profiles a stored key may live in. The store keeps a clone profile as work, so a work key
     * is looked for in the work profile first and then in clone profiles, as home resolves it.
     */
    private fun candidates(key: ShortcutKey, profiles: List<AppProfile>): List<AppProfile> {
        val wanted = when (key.profile) {
            StoredProfileKind.Personal -> listOf(ProfileKind.Personal)
            StoredProfileKind.Work -> listOf(ProfileKind.Work, ProfileKind.Clone)
            StoredProfileKind.Private -> emptyList()
        }
        return wanted.flatMap { kind -> profiles.filter { it.kind == kind } }
    }
}
