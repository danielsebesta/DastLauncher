package dev.sebesta.dastlauncher.feature.home.data

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import dev.sebesta.dastlauncher.feature.home.AndroidUndoAccessibility
import dev.sebesta.dastlauncher.feature.home.UndoAccessibility
import dev.sebesta.dastlauncher.feature.home.dastbutton.AndroidDastButtonDevice
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonDevice
import javax.inject.Singleton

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
    fun homePreferencesSource(source: StoredHomePreferencesSource): HomePreferencesSource

    @Binds
    fun recentlyInstalledDismissalSource(
        source: DataStoreRecentlyInstalledDismissalSource,
    ): RecentlyInstalledDismissalSource

    @Binds
    fun suggestionDismissalSource(
        source: DataStoreSuggestionDismissalSource,
    ): SuggestionDismissalSource

    @Binds
    fun railTeachStore(source: SharedPreferencesRailTeachStore): RailTeachStore

    @Binds
    fun dastButtonDevice(device: AndroidDastButtonDevice): DastButtonDevice

    @Binds
    fun undoAccessibility(accessibility: AndroidUndoAccessibility): UndoAccessibility

    companion object {
        @Provides
        @IntoSet
        @Singleton
        fun recentlyInstalledResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(RECENTLY_INSTALLED_STORE, context.recentlyInstalledStore)

        @Provides
        @IntoSet
        @Singleton
        fun suggestedAppsResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(SUGGESTED_APPS_STORE, context.suggestedAppsStore)
    }
}
