package dev.sebesta.dastlauncher.data.settings

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Where the stored settings live: the preferences store that `core:datastore` provides. */
@Module
@InstallIn(SingletonComponent::class)
internal interface SettingsModule {
    @Binds
    fun settingsRepository(repository: PreferencesSettingsRepository): SettingsRepository
}
