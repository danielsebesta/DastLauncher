package dev.sebesta.dastlauncher.feature.home.data

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * The one place that decides where home gets its data. Binding the app index and the favourites storage here is
 * the whole change needed to leave the interim sources behind.
 */
@Module
@InstallIn(SingletonComponent::class)
internal interface HomeDataModule {
    @Binds
    fun homeAppsSource(source: LauncherAppsHomeAppsSource): HomeAppsSource

    @Binds
    fun homePreferencesSource(source: InMemoryHomePreferencesSource): HomePreferencesSource

    @Binds
    fun appLauncher(launcher: LauncherAppsAppLauncher): AppLauncher
}
