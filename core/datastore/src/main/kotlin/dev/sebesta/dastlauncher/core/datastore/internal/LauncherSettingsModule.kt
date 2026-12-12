package dev.sebesta.dastlauncher.core.datastore.internal

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore

@Module
@InstallIn(SingletonComponent::class)
internal interface LauncherSettingsModule {
    @Binds
    fun launcherSettingsStore(store: DataStoreLauncherSettingsStore): LauncherSettingsStore

    @Binds
    fun homeSettingsStore(store: DataStoreHomeSettingsStore): HomeSettingsStore
}
