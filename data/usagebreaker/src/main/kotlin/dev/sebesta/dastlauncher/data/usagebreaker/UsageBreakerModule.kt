package dev.sebesta.dastlauncher.data.usagebreaker

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface UsageBreakerModule {
    @Binds
    @Singleton
    fun usageBreakerRepository(repository: DataStoreUsageBreakerRepository): UsageBreakerRepository

    @Binds
    @Singleton
    fun usageBreakerPauseSettings(repository: DataStoreUsageBreakerRepository): UsageBreakerPauseSettings

    companion object {
        @Provides
        @Singleton
        @UsageBreakerScope
        fun usageBreakerScope(@DefaultDispatcher dispatcher: CoroutineDispatcher): CoroutineScope =
            CoroutineScope(SupervisorJob() + dispatcher)

        @Provides
        @IntoSet
        fun usageBreakerResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.dataStore(USAGE_BREAKER_STORE, context.usageBreakerStore)
    }
}
