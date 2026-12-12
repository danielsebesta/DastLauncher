package dev.sebesta.dastlauncher.feature.search.data

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** The one place that decides how search opens contacts, copies results and hands chips to other apps. */
@Module
@InstallIn(SingletonComponent::class)
internal interface SearchDataModule {
    @Binds
    fun contactOpener(opener: ViewIntentContactOpener): ContactOpener

    @Binds
    fun resultCopier(copier: ClipboardResultCopier): ResultCopier

    @Binds
    fun chipRunner(runner: IntentChipRunner): ChipRunner

    @Binds
    fun storeSearch(search: MarketStoreSearch): StoreSearch

    @Binds
    fun bannerSource(source: ContactsBannerSource): SearchBannerSource
}
