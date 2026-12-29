package dev.sebesta.dastlauncher.data.icons.coverage

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface IconCoverageModule {
    @Binds
    fun coverageSource(source: ActivePackCoverageSource): IconPackCoverageSource

    @Binds
    fun replacementCatalog(catalog: InstalledPackReplacementCatalog): IconReplacementCatalog
}
