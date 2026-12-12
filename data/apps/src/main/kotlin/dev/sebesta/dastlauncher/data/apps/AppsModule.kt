package dev.sebesta.dastlauncher.data.apps

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface AppsModule {
    @Binds
    fun appIndexRepository(repository: PlatformAppIndexRepository): AppIndexRepository

    @Binds
    fun appLauncher(launcher: DefaultAppLauncher): AppLauncher

    @Binds
    fun activityStarter(starter: LauncherAppsActivityStarter): ActivityStarter

    @Binds
    fun launcherSettingsOpener(opener: AndroidLauncherSettingsOpener): LauncherSettingsOpener

    @Binds
    fun appPlatform(platform: AndroidAppPlatform): AppPlatform

    @Binds
    fun launchMarkStore(store: InMemoryLaunchMarkStore): LaunchMarkStore

    companion object {
        @Provides
        fun wallClock(): WallClock = WallClock(System::currentTimeMillis)

        @Provides
        @Singleton
        @AppsScope
        fun appsScope(@DefaultDispatcher dispatcher: CoroutineDispatcher): CoroutineScope =
            CoroutineScope(SupervisorJob() + dispatcher)
    }
}
