package dev.sebesta.dastlauncher.data.settings

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.datastore.ResettableStore

/** Where the stored settings live: the preferences store that `core:datastore` provides. */
@Module
@InstallIn(SingletonComponent::class)
internal interface SettingsModule {
    @Binds
    fun settingsRepository(repository: PreferencesSettingsRepository): SettingsRepository

    @Binds
    fun modesOverrideStore(store: DataStoreModesOverrideStore): ModesOverrideStore

    @Binds
    fun customFontStore(store: AndroidCustomFontStore): CustomFontStore

    @Binds
    @IntoSet
    fun customFontsResettableStore(store: CustomFontsResettableStore): ResettableStore
}
