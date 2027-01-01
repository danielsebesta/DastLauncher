package dev.sebesta.dastlauncher.core.datastore.internal

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dagger.multibindings.Multibinds
import dev.sebesta.dastlauncher.core.datastore.InstallIdGuard
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import dev.sebesta.dastlauncher.core.datastore.SettingsDataStore
import dev.sebesta.dastlauncher.core.datastore.SettingsDefaultsReset
import dev.sebesta.dastlauncher.core.datastore.StoredDataCheck

@Module
@InstallIn(SingletonComponent::class)
internal interface InstallIdModule {
    @Binds
    fun installIdGuard(guard: StoredInstallIdGuard): InstallIdGuard

    @Binds
    fun settingsDefaultsReset(reset: RegistrySettingsDefaultsReset): SettingsDefaultsReset

    @Binds
    fun storedDataCheck(registry: InstallResetRegistry): StoredDataCheck

    @Multibinds
    fun resettableStores(): Set<ResettableStore>

    companion object {
        @Provides
        @IntoSet
        fun settingsResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(SETTINGS_STORE, context.settingsStore)

        @Provides
        @SettingsDataStore
        fun settingsDataStore(@ApplicationContext context: Context): DataStore<Preferences> = context.settingsStore
    }
}
