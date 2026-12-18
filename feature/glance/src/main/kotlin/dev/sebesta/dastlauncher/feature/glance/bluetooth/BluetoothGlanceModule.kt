package dev.sebesta.dastlauncher.feature.glance.bluetooth

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface BluetoothGlanceModule {
    @Binds
    @Singleton
    fun source(source: AndroidBluetoothGlanceSource): BluetoothGlanceSource

    @Binds
    @Singleton
    fun preferences(preferences: DataStoreBluetoothGlancePreferences): BluetoothGlancePreferences

    @Binds
    @Singleton
    fun mutablePreferences(preferences: DataStoreBluetoothGlancePreferences): MutableBluetoothGlancePreferences
}
