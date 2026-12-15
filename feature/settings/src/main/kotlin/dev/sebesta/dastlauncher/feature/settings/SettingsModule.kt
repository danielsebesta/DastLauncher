package dev.sebesta.dastlauncher.feature.settings

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.sebesta.dastlauncher.feature.settings.search.ResourceSettingsStrings
import dev.sebesta.dastlauncher.feature.settings.search.SettingsStrings

@Module
@InstallIn(SingletonComponent::class)
internal interface SettingsModule {
    @Binds
    fun globalIconPackSettings(settings: DataGlobalIconPackSettings): GlobalIconPackSettings

    @Binds
    fun appVersionSource(source: PackageAppVersionSource): AppVersionSource

    @Binds
    fun lockServiceStatus(source: AndroidLockServiceStatus): LockServiceStatus

    @Binds
    fun settingsStrings(source: ResourceSettingsStrings): SettingsStrings

    @Binds
    fun deviceSdk(source: SystemDeviceSdk): DeviceSdk
}
