package dev.sebesta.dastlauncher.core.common

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface DoNotDisturbModule {
    @Binds
    fun doNotDisturb(source: PlatformDoNotDisturbSource): DoNotDisturbSource
}
