package dev.sebesta.dastlauncher.feature.glance.steps

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface StepsModule {
    @Binds
    fun preferences(preferences: DataStoreStepsPreferences): StepsPreferences

    @Binds
    fun source(source: HealthConnectStepsSource): StepsSource
}
