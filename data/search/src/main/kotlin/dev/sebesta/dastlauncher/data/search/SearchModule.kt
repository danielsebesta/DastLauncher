package dev.sebesta.dastlauncher.data.search

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import dev.sebesta.dastlauncher.data.search.normalize.IcuLatinTransliterator
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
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
    }
}
