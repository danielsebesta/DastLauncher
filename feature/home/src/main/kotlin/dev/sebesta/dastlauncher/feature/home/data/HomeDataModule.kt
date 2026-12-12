package dev.sebesta.dastlauncher.feature.home.data

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * The one place that decides where home gets its favourites, settings and launches. Apps come from the app index
 * ([dev.sebesta.dastlauncher.data.apps.AppIndexRepository], bound by `:data:apps`).
 */
@Module
@InstallIn(SingletonComponent::class)
internal interface HomeDataModule {
    @Binds
    fun homeFavouritesSource(source: InMemoryHomeFavouritesSource): HomeFavouritesSource

    @Binds
    fun homePreferencesSource(source: InMemoryHomePreferencesSource): HomePreferencesSource

    @Binds
    fun appLauncher(launcher: LauncherAppsAppLauncher): AppLauncher
}
