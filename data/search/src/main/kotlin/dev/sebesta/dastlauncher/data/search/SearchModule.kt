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
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.search.apps.activeModeForSearch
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
    /** Providers are contributed with `@IntoSet`; the set may be empty. */
    @Multibinds
    fun providers(): Set<SearchProvider>

    /**
     * One instance for the whole graph: the search screen's contacts banner and [ContactsProvider] both watch this,
     * so a grant read by one has to be seen by the other (rule 68).
     */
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
        ): SearchProvider = factory.create(
            SearchSource.Apps,
            // Shared like contacts and shortcuts: without this every keystroke re-collects the index,
            // rebuilds the entry list and re-normalises every app name and package. The active mode
            // rides the same flow: its hidden apps enter as hidden-as-never and are dropped before
            // matching, like user-hidden ones (see activeModeForSearch for the NFC/boundary limits).
            combine(
                index.index,
                activeModeForSearch(modesStore.modes, modesOverride.manualModeId),
            ) { appIndex, mode ->
                appIndex.toSearchEntries(mode) +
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
        ): SearchProvider {
            // Read on the first search, off the main thread, and once per language: the pages a device answers do
            // not change, but their names follow the per-app language the device is set to.
            val settingPages = LocaleKeyed(context) { it.settingPageShortcuts(normalizer) }
            return ShortcutsProvider(
                index = index.index,
                shortcuts = shortcuts,
                factory = factory,
                scope = scope,
                activeMode = activeModeForSearch(modesStore.modes, modesOverride.manualModeId),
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
        ): SearchProvider = ToolsProvider(context.currentNumberTools(), options.calculator)

        @Provides
        @IntoSet
        fun typedValueProvider(): SearchProvider = TypedValueProvider()

        // Slash commands (parity S12): a query that names one gets a row that asks before it runs.
        @Provides
        @IntoSet
        fun commandProvider(): SearchProvider = CommandProvider()

        /**
         * The device settings screens this device answers, and DastLauncher's own settings: the one settings result no
         * setting can turn off (search spec rule 11, settings spec rule 13). The entries are rebuilt when the
         * per-app language changes, so the rows are always in the language the device is set to.
         */
        @Provides
        @IntoSet
        fun settingsProvider(
            @ApplicationContext context: Context,
            factory: EntryProviderFactory,
        ): SearchProvider = factory.create(SearchSource.Settings, context.settingsEntriesFlow())

        // Only the chosen engine is enabled until engines can be enabled one by one (rule 59). Its last value is kept
        // so the chip is ready in the frame of the keystroke (rule 69).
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
