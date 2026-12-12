package dev.sebesta.dastlauncher.feature.search.data

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** The one place that decides how search starts apps, copies results and hands chips to other apps. */
@Module
@InstallIn(SingletonComponent::class)
internal interface SearchDataModule {
    @Binds
    fun appStarter(starter: LauncherAppsAppStarter): AppStarter

    @Binds
    fun resultCopier(copier: ClipboardResultCopier): ResultCopier

    @Binds
    fun chipRunner(runner: IntentChipRunner): ChipRunner

    @Binds
    fun bannerSource(source: NoBannerSource): SearchBannerSource
}
