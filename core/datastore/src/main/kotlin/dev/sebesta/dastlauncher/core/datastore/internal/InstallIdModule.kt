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

@Module
@InstallIn(SingletonComponent::class)
internal interface InstallIdModule {
    @Binds
    fun installIdGuard(guard: StoredInstallIdGuard): InstallIdGuard

    @Binds
    fun settingsDefaultsReset(reset: RegistrySettingsDefaultsReset): SettingsDefaultsReset

    /** Stores are contributed with `@IntoSet` by the module that owns them; see [ResettableStore]. */
    @Multibinds
    fun resettableStores(): Set<ResettableStore>

    companion object {
        @Provides
        @IntoSet
        fun settingsResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(SETTINGS_STORE, context.settingsStore)

        /** The one settings file: the install check and the settings repository must share one open store. */
        @Provides
        @SettingsDataStore
        fun settingsDataStore(@ApplicationContext context: Context): DataStore<Preferences> = context.settingsStore
    }
}
