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
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.search.apps.toSearchEntries
import dev.sebesta.dastlauncher.data.search.contacts.AndroidContactSource
import dev.sebesta.dastlauncher.data.search.contacts.AndroidContactsPermission
import dev.sebesta.dastlauncher.data.search.contacts.ContactSource
import dev.sebesta.dastlauncher.data.search.normalize.IcuLatinTransliterator
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import dev.sebesta.dastlauncher.data.search.provider.ContactsProvider
import dev.sebesta.dastlauncher.data.search.provider.EntryProviderFactory
import dev.sebesta.dastlauncher.data.search.provider.ShortcutsProvider
import dev.sebesta.dastlauncher.data.search.provider.ToolsProvider
import dev.sebesta.dastlauncher.data.search.provider.TypedValueProvider
import dev.sebesta.dastlauncher.data.search.provider.WebSearchProvider
import dev.sebesta.dastlauncher.data.search.shortcuts.AndroidShortcutSource
import dev.sebesta.dastlauncher.data.search.shortcuts.LauncherAppsShortcutLauncher
import dev.sebesta.dastlauncher.data.search.shortcuts.ShortcutSource
import dev.sebesta.dastlauncher.data.search.tools.Calculator
import dev.sebesta.dastlauncher.data.search.tools.UnitConverter
import dev.sebesta.dastlauncher.data.search.web.DataStoreWebEngineRepository
import dev.sebesta.dastlauncher.data.search.web.WEB_ENGINE_STORE
import dev.sebesta.dastlauncher.data.search.web.webEngineStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.map
import java.util.Locale
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface SearchModule {
    /** Providers are contributed with `@IntoSet`; the set may be empty. */
    @Multibinds
    fun providers(): Set<SearchProvider>

    @Binds
    fun contactsPermission(permission: AndroidContactsPermission): ContactsPermission

    @Binds
    fun contactSource(source: AndroidContactSource): ContactSource

    @Binds
    fun shortcutSource(source: AndroidShortcutSource): ShortcutSource

    @Binds
    fun shortcutLauncher(launcher: LauncherAppsShortcutLauncher): ShortcutLauncher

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
        ): SearchEngine = DefaultSearchEngine(providers, normalizer)

        @Provides
        @IntoSet
        fun appsProvider(index: AppIndexRepository, factory: EntryProviderFactory): SearchProvider =
            factory.create(SearchSource.Apps, index.index.map { it.toSearchEntries() })

        @Provides
        @IntoSet
        fun contactsProvider(
            permission: ContactsPermission,
            contacts: ContactSource,
            factory: EntryProviderFactory,
            @SearchScope scope: CoroutineScope,
        ): SearchProvider = ContactsProvider(permission, contacts, factory, scope)

        @Provides
        @IntoSet
        fun shortcutsProvider(
            index: AppIndexRepository,
            shortcuts: ShortcutSource,
            factory: EntryProviderFactory,
            @SearchScope scope: CoroutineScope,
        ): SearchProvider = ShortcutsProvider(index.index, shortcuts, factory, scope)

        @Provides
        @IntoSet
        fun toolsProvider(): SearchProvider {
            val locale = Locale.getDefault()
            return ToolsProvider(Calculator(locale), UnitConverter(locale))
        }

        @Provides
        @IntoSet
        fun typedValueProvider(): SearchProvider = TypedValueProvider()

        @Provides
        @Singleton
        fun webEngineRepository(@ApplicationContext context: Context): WebEngineRepository =
            DataStoreWebEngineRepository(context.webEngineStore)

        @Provides
        @IntoSet
        fun webEngineResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(WEB_ENGINE_STORE, context.webEngineStore)

        // Only the chosen engine is enabled until engines can be enabled one by one (rule 59).
        @Provides
        @IntoSet
        fun webSearchProvider(engines: WebEngineRepository): SearchProvider =
            WebSearchProvider(engines.engine.map { listOf(it) })
    }
}
