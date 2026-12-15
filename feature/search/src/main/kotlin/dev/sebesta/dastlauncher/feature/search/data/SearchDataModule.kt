package dev.sebesta.dastlauncher.feature.search.data

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.sebesta.dastlauncher.feature.search.SearchTextMemory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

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

    @Binds
    fun launcherSettingsOpener(opener: IntentLauncherSettingsOpener): LauncherSettingsOpener

    @Binds
    fun privateSpaceSettingsOpener(opener: AndroidPrivateSpaceSettingsOpener): PrivateSpaceSettingsOpener

    @Binds
    fun systemSettingsOpener(opener: IntentSystemSettingsOpener): SystemSettingsOpener

    @Binds
    fun appSettingsOpener(opener: IntentAppSettingsOpener): AppSettingsOpener

    @Binds
    fun swipeUpSearch(search: SettingsSwipeUpSearch): SwipeUpSearch

    companion object {
        /** Rule 5: the text kept for the next open lives in memory, so every search shares this one instance. */
        @Provides
        @Singleton
        fun searchTextMemory(): SearchTextMemory = SearchTextMemory()

        /** The opener's own scope for work that outlives the tap, such as the Private Space unlock. */
        @Provides
        @Singleton
        @SearchOpenerScope
        fun searchOpenerScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }
}
