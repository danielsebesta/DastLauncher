package dev.sebesta.dastlauncher.data.usage

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object UsageModule {
    @Provides
    @Singleton
    fun usageStore(@ApplicationContext context: Context): UsageStore = DataStoreUsageStore(context.usageStore)

    @Provides
    @IntoSet
    fun usageResettableStore(@ApplicationContext context: Context): ResettableStore =
        ResettableStores.dataStore(USAGE_STORE, context.usageStore)
}
