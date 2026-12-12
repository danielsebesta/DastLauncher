package dev.sebesta.dastlauncher.data.usage

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object UsageModule {
    @Provides
    @Singleton
    fun usageStore(): UsageStore = InMemoryUsageStore()
}
