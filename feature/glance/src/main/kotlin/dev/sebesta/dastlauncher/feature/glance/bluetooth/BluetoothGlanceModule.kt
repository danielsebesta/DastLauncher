package dev.sebesta.dastlauncher.feature.glance.bluetooth

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface BluetoothGlanceModule {
    @Binds
    @Singleton
    fun preferences(preferences: DataStoreBluetoothGlancePreferences): BluetoothGlancePreferences

    @Binds
    @Singleton
    fun mutablePreferences(preferences: DataStoreBluetoothGlancePreferences): MutableBluetoothGlancePreferences

    companion object {
        @Provides
        @Singleton
        fun source(
            platform: AndroidBluetoothPlatform,
            @DefaultDispatcher dispatcher: CoroutineDispatcher,
        ): BluetoothGlanceSource = TrackedBluetoothGlanceSource(platform, dispatcher)
    }
}
