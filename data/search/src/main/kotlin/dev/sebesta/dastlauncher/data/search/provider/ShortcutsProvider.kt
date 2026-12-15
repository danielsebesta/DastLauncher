package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.apps.searchableApps
import dev.sebesta.dastlauncher.data.search.settings.SettingPageShortcuts
import dev.sebesta.dastlauncher.data.search.shortcuts.ShortcutSource
import dev.sebesta.dastlauncher.data.search.shortcuts.toSearchEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * The shortcuts of the apps in the index. Reading them needs the home role, so without it there are no rows and no
 * error: the other sources are unaffected (section 6). A package that refuses, or a profile that is gone, gives
 * nothing. Private Space shortcuts are not searched in 1.0 (rule 62). A Settings app shortcut to a page the settings
 * block already offers is left out, so the page is not found twice ([SettingPageShortcuts]).
 */
internal class ShortcutsProvider(
    index: Flow<AppIndex>,
    private val shortcuts: ShortcutSource,
    factory: EntryProviderFactory,
    scope: CoroutineScope,
    private val settingPages: () -> SettingPageShortcuts = { SettingPageShortcuts.None },
) : SearchProvider {
    override val source = SearchSource.Shortcuts

    private val entries: Flow<List<SearchEntry>> = index
        .map(::entriesOf)
        .shareWhileSearching(scope)

    private val delegate: SearchProvider = factory.create(SearchSource.Shortcuts, entries)

    override fun search(query: SearchQuery): Flow<List<SearchResult>> = delegate.search(query)

    private fun entriesOf(index: AppIndex): List<SearchEntry> {
        if (!shortcuts.isHost()) return emptyList()
        val pages = settingPages()
        return index.searchableApps()
            .filter { it.profileKind != ProfileKind.Private }
            .flatMap { app ->
                shortcuts.read(app.id.packageName, app.id.profileSerial)
                    .filterNot { pages.covers(app.id.packageName, it) }
                    .mapNotNull { it.toSearchEntry(app) }
            }
    }
}
