package dev.sebesta.dastlauncher.data.search

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dagger.multibindings.Multibinds
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.core.common.DoNotDisturbSource
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.library.LaunchHistory
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.search.apps.activeModeForSearch
import dev.sebesta.dastlauncher.data.search.apps.appStandings
import dev.sebesta.dastlauncher.data.search.apps.privateSpaceSearchEntry
import dev.sebesta.dastlauncher.data.search.apps.toSearchEntries
import dev.sebesta.dastlauncher.data.search.contacts.AndroidContactSource
import dev.sebesta.dastlauncher.data.search.contacts.AndroidContactsPermission
import dev.sebesta.dastlauncher.data.search.contacts.ContactSource
import dev.sebesta.dastlauncher.data.search.normalize.IcuLatinTransliterator
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import dev.sebesta.dastlauncher.data.search.preferences.DataStoreSearchPreferences
import dev.sebesta.dastlauncher.data.search.preferences.SearchOptionPreferences
import dev.sebesta.dastlauncher.data.search.preferences.SearchPreferences
import dev.sebesta.dastlauncher.data.search.provider.CommandProvider
import dev.sebesta.dastlauncher.data.search.provider.ContactsProvider
import dev.sebesta.dastlauncher.data.search.provider.EntryProviderFactory
import dev.sebesta.dastlauncher.data.search.provider.ShortcutsProvider
import dev.sebesta.dastlauncher.data.search.provider.ToolsProvider
import dev.sebesta.dastlauncher.data.search.provider.TypedValueProvider
import dev.sebesta.dastlauncher.data.search.provider.WebSearchProvider
import dev.sebesta.dastlauncher.data.search.provider.shareWhileSearching
import dev.sebesta.dastlauncher.data.search.settings.LocaleKeyed
import dev.sebesta.dastlauncher.data.search.settings.settingPageShortcuts
import dev.sebesta.dastlauncher.data.search.settings.settingsEntriesFlow
import dev.sebesta.dastlauncher.data.search.shortcuts.AndroidShortcutSource
import dev.sebesta.dastlauncher.data.search.shortcuts.LauncherAppsShortcutLauncher
import dev.sebesta.dastlauncher.data.search.shortcuts.ShortcutSource
import dev.sebesta.dastlauncher.data.search.tools.DatedTimeZoneConverter
import dev.sebesta.dastlauncher.data.search.tools.TimeZoneConverter
import dev.sebesta.dastlauncher.data.search.tools.currentClockFormat
import dev.sebesta.dastlauncher.data.search.tools.currentNumberTools
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface SearchModule {
    @Multibinds
    fun providers(): Set<SearchProvider>

    @Binds
    @Singleton
    fun contactsPermission(permission: AndroidContactsPermission): ContactsPermission

    @Binds
    fun contactSource(source: AndroidContactSource): ContactSource

    @Binds
    fun contactPhotoOpener(source: AndroidContactSource): ContactPhotoOpener

    @Binds
    fun shortcutSource(source: AndroidShortcutSource): ShortcutSource

    @Binds
    fun shortcutLauncher(launcher: LauncherAppsShortcutLauncher): ShortcutLauncher

    @Binds
    fun searchPreferences(preferences: DataStoreSearchPreferences): SearchPreferences

    @Binds
    fun searchOptionPreferences(preferences: DataStoreSearchPreferences): SearchOptionPreferences

    companion object {
        @Provides
        @Singleton
        @SearchScope
        fun searchScope(@IoDispatcher dispatcher: CoroutineDispatcher): CoroutineScope =
            CoroutineScope(SupervisorJob() + dispatcher)

        @Provides
        @Singleton
        fun textNormalizer(): TextNormalizer = TextNormalizer(IcuLatinTransliterator.createOrNull())

        @Provides
        @Singleton
        fun searchEngine(
            providers: Set<@JvmSuppressWildcards SearchProvider>,
            normalizer: TextNormalizer,
            @DefaultDispatcher dispatcher: CoroutineDispatcher,
        ): SearchEngine = DefaultSearchEngine(providers, normalizer, dispatcher = dispatcher)

        @Provides
        @IntoSet
        fun appsProvider(
            @ApplicationContext context: Context,
            index: AppIndexRepository,
            factory: EntryProviderFactory,
            @SearchScope scope: CoroutineScope,
            modesStore: ModesStore,
            modesOverride: ModesOverrideStore,
            doNotDisturb: DoNotDisturbSource,
            history: LaunchHistory,
            library: LibraryStore,
        ): SearchProvider = factory.create(
            SearchSource.Apps,
            combine(
                index.index,
                activeModeForSearch(modesStore.modes, modesOverride.manualModeId, doNotDisturb.doNotDisturbOn),
                appStandings(history.ranked(), library.favourites, library.folders),
            ) { appIndex, mode, standings ->
                appIndex.toSearchEntries(mode, standings) +
                    listOfNotNull(appIndex.privateSpaceSearchEntry(context))
            }.shareWhileSearching(scope),
        )

        @Provides
        @IntoSet
        fun contactsProvider(
            permission: ContactsPermission,
            contacts: ContactSource,
            factory: EntryProviderFactory,
            @SearchScope scope: CoroutineScope,
            options: SearchOptionPreferences,
        ): SearchProvider = ContactsProvider(permission, contacts, factory, scope, options.contacts)

        @Provides
        @IntoSet
        fun shortcutsProvider(
            @ApplicationContext context: Context,
            index: AppIndexRepository,
            shortcuts: ShortcutSource,
            library: LibraryStore,
            factory: EntryProviderFactory,
            normalizer: TextNormalizer,
            @SearchScope scope: CoroutineScope,
            modesStore: ModesStore,
            modesOverride: ModesOverrideStore,
            doNotDisturb: DoNotDisturbSource,
        ): SearchProvider {
            val settingPages = LocaleKeyed(context) { it.settingPageShortcuts(normalizer) }
            return ShortcutsProvider(
                index = index.index,
                shortcuts = shortcuts,
                factory = factory,
                scope = scope,
                activeMode = activeModeForSearch(
                    modesStore.modes,
                    modesOverride.manualModeId,
                    doNotDisturb.doNotDisturbOn,
                ),
                settingPages = { settingPages.get() },
                listedShortcuts = library.listedShortcuts,
                customLabels = library.customLabels,
            )
        }

        @Provides
        @IntoSet
        fun toolsProvider(
            @ApplicationContext context: Context,
            options: SearchOptionPreferences,
        ): SearchProvider = ToolsProvider(
            tools = context.currentNumberTools(),
            calculatorOn = options.calculator,
            timeZones = TimeZoneConverter(clockFormat = context.currentClockFormat()),
            datedTimeZones = DatedTimeZoneConverter(clockFormat = context.currentClockFormat()),
        )

        @Provides
        @IntoSet
        fun typedValueProvider(): SearchProvider = TypedValueProvider()

        @Provides
        @IntoSet
        fun commandProvider(): SearchProvider = CommandProvider()

        @Provides
        @IntoSet
        fun settingsProvider(
            @ApplicationContext context: Context,
            factory: EntryProviderFactory,
        ): SearchProvider = factory.create(SearchSource.Settings, context.settingsEntriesFlow())

        @Provides
        @IntoSet
        fun webSearchProvider(engines: WebEngineRepository, @SearchScope scope: CoroutineScope): SearchProvider =
            WebSearchProvider(
                engines.engine
                    .map { listOf(it) }
                    .stateIn(scope, SharingStarted.Eagerly, listOf(WebEngine.Default)),
            )
    }
}
