package dev.sebesta.dastlauncher.data.apps

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.data.library.LibraryStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
@Suppress("TooManyFunctions")
internal interface AppsModule {
    @Binds
    fun appIndexRepository(repository: PlatformAppIndexRepository): AppIndexRepository

    @Binds
    fun appLauncher(launcher: DefaultAppLauncher): AppLauncher

    @Binds
    fun appShortcuts(shortcuts: LauncherAppsShortcuts): AppShortcuts

    @Binds
    fun shortcutResolver(resolver: LauncherAppsShortcutResolver): ShortcutResolver

    @Binds
    fun labelSections(sections: SystemLabelSections): LabelSections

    @Binds
    fun activityStarter(starter: LauncherAppsActivityStarter): ActivityStarter

    @Binds
    fun launchOrigin(origin: ClipRevealLaunchOrigin): LaunchOrigin

    @Binds
    fun launcherSettingsOpener(opener: AndroidLauncherSettingsOpener): LauncherSettingsOpener

    @Binds
    fun appPlatform(platform: AndroidAppPlatform): AppPlatform

    @Binds
    fun launchMarkStore(store: InMemoryLaunchMarkStore): LaunchMarkStore

    @Binds
    fun privateSpaceActions(actions: AndroidPrivateSpaceActions): PrivateSpaceActions

    @Binds
    fun privateSpaceHidePreference(preference: DefaultPrivateSpaceHidePreference): PrivateSpaceHidePreference

    companion object {
        @Provides
        fun wallClock(): WallClock = WallClock(System::currentTimeMillis)

        /** The user's names and hidden levels. A new value rebuilds the index, so every surface shows the change. */
        @Provides
        @Singleton
        fun appCustomisation(library: LibraryStore): Flow<AppCustomisation> =
            combine(library.customLabels, library.hiddenApps, ::customisationOf)

        @Provides
        @Singleton
        fun appCatalogSnapshotStore(@ApplicationContext context: Context): AppCatalogSnapshotStore =
            FileAppCatalogSnapshotStore(File(context.cacheDir, FileAppCatalogSnapshotStore.FILE_NAME))

        @Provides
        @Singleton
        fun appIconCatalog(snapshotStore: AppCatalogSnapshotStore): AppIconCatalog =
            SnapshotAppIconCatalog(snapshotStore)

        @Provides
        @Singleton
        @AppsScope
        fun appsScope(@DefaultDispatcher dispatcher: CoroutineDispatcher): CoroutineScope =
            CoroutineScope(SupervisorJob() + dispatcher)
    }
}
