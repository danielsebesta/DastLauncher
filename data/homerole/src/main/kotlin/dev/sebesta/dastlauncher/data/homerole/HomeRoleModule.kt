package dev.sebesta.dastlauncher.data.homerole

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface HomeRoleModule {
    @Binds
    fun homeRoleRepository(repository: RoleManagerHomeRoleRepository): HomeRoleRepository
}
