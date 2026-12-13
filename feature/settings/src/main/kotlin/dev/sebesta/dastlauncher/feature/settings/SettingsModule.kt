package dev.sebesta.dastlauncher.feature.settings

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface SettingsModule {
    @Binds
    fun globalIconPackSettings(settings: DataGlobalIconPackSettings): GlobalIconPackSettings

    @Binds
    fun appVersionSource(source: PackageAppVersionSource): AppVersionSource

    @Binds
    fun lockServiceStatus(source: AndroidLockServiceStatus): LockServiceStatus
}
