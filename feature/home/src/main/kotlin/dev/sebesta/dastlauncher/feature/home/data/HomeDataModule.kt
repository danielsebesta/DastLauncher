package dev.sebesta.dastlauncher.feature.home.data

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * The one place that decides where home gets its favourites, folders, settings and launches. Apps come from the app
 * index ([dev.sebesta.dastlauncher.data.apps.AppIndexRepository], bound by `:data:apps`); favourites, folders, names
 * and hidden levels are persisted by `:data:library`.
 */
@Module
@InstallIn(SingletonComponent::class)
internal interface HomeDataModule {
    @Binds
    fun homeLibrarySource(source: LibraryHomeSource): HomeLibrarySource

    @Binds
    fun homeFolderSource(source: LibraryFolderSource): HomeFolderSource

    @Binds
    fun homePreferencesSource(source: InMemoryHomePreferencesSource): HomePreferencesSource
}
