package dev.sebesta.dastlauncher.data.search

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dagger.multibindings.Multibinds
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.search.apps.toSearchEntries
import dev.sebesta.dastlauncher.data.search.normalize.IcuLatinTransliterator
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import dev.sebesta.dastlauncher.data.search.provider.EntryProviderFactory
import dev.sebesta.dastlauncher.data.search.provider.ToolsProvider
import dev.sebesta.dastlauncher.data.search.provider.TypedValueProvider
import dev.sebesta.dastlauncher.data.search.provider.WebSearchProvider
import dev.sebesta.dastlauncher.data.search.tools.Calculator
import dev.sebesta.dastlauncher.data.search.tools.UnitConverter
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.map
import java.util.Locale
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface SearchModule {
    /** Providers are contributed with `@IntoSet`; the set may be empty. */
    @Multibinds
    fun providers(): Set<SearchProvider>

    companion object {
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
        fun toolsProvider(): SearchProvider {
            val locale = Locale.getDefault()
            return ToolsProvider(Calculator(locale), UnitConverter(locale))
        }

        @Provides
        @IntoSet
        fun typedValueProvider(): SearchProvider = TypedValueProvider()

        // Until the settings store lands, only the default engine is enabled (rule 59).
        @Provides
        @IntoSet
        fun webSearchProvider(): SearchProvider = WebSearchProvider { listOf(WebEngine.Defaults.first()) }
    }
}
