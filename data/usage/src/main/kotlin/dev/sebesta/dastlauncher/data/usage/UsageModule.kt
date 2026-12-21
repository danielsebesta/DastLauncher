package dev.sebesta.dastlauncher.data.usage

import android.content.Context
import android.content.Intent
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
    @Singleton
    fun usageStatsReader(@ApplicationContext context: Context): UsageStatsReader = AndroidUsageStatsReader(context)

    @Provides
    @Singleton
    fun resumedApps(@ApplicationContext context: Context, reader: UsageStatsReader): ResumedApps =
        AndroidResumedApps(context, reader)

    @Provides
    @Singleton
    fun resolveActivity(@ApplicationContext context: Context): (Intent) -> Boolean =
        { intent -> context.packageManager.resolveActivity(intent, 0) != null }

    @Provides
    @Singleton
    @JvmSuppressWildcards
    fun screenTime(reader: UsageStatsReader, resolveActivity: (Intent) -> Boolean): ScreenTime =
        AndroidScreenTime(reader, resolveActivity)

    @Provides
    @IntoSet
    fun usageResettableStore(@ApplicationContext context: Context): ResettableStore =
        ResettableStores.dataStore(USAGE_STORE, context.usageStore)
}
