package dev.sebesta.dastlauncher.feature.search.data

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.data.search.ContactPhotoOpener
import dev.sebesta.dastlauncher.data.search.ContactsPermission
import dev.sebesta.dastlauncher.feature.search.SearchTextMemory
import dev.sebesta.dastlauncher.feature.search.ui.ContactPhotoLoader
import kotlinx.coroutines.CoroutineDispatcher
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

        @Provides
        @Singleton
        fun contactPhotoLoader(
            @ApplicationContext context: Context,
            photoOpener: ContactPhotoOpener,
            permission: ContactsPermission,
            @IoDispatcher dispatcher: CoroutineDispatcher,
        ): ContactPhotoLoader = ContactPhotoLoader.create(
            context = context,
            photoOpener = photoOpener,
            dispatcher = dispatcher,
            hasPermission = { permission.granted.value },
        )
    }
}
