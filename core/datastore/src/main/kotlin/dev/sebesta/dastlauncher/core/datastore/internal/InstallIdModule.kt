package dev.sebesta.dastlauncher.core.datastore.internal

import android.content.Context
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

@Module
@InstallIn(SingletonComponent::class)
internal interface InstallIdModule {
    @Binds
    fun installIdGuard(guard: StoredInstallIdGuard): InstallIdGuard

    /** Stores are contributed with `@IntoSet` by the module that owns them; see [ResettableStore]. */
    @Multibinds
    fun resettableStores(): Set<ResettableStore>

    companion object {
        @Provides
        @IntoSet
        fun settingsResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(SETTINGS_STORE, context.settingsStore)
    }
}
