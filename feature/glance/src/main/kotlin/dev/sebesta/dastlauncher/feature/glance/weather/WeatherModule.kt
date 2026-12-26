package dev.sebesta.dastlauncher.feature.glance.weather

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface WeatherModule {
    @Binds
    @Singleton
    fun preferences(preferences: DataStoreWeatherPreferences): WeatherPreferences
}
