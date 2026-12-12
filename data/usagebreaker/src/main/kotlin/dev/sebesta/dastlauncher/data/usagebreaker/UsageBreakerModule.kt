package dev.sebesta.dastlauncher.data.usagebreaker

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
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

    companion object {
        @Provides
        @Singleton
        @UsageBreakerScope
        fun usageBreakerScope(@DefaultDispatcher dispatcher: CoroutineDispatcher): CoroutineScope =
            CoroutineScope(SupervisorJob() + dispatcher)
    }
}
