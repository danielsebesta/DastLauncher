package dev.sebesta.dastlauncher.core.datastore.internal

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.sebesta.dastlauncher.core.datastore.InstallIdGuard

@Module
@InstallIn(SingletonComponent::class)
internal interface InstallIdModule {
    @Binds
    fun installIdGuard(guard: StoredInstallIdGuard): InstallIdGuard
}
