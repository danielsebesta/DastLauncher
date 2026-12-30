package dev.sebesta.dastlauncher.data.icons.coverage

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.flow.Flow

interface IconPackCoverageSource {
    fun coverageOf(apps: Flow<List<AppEntryId>>): Flow<IconPackCoverage>
}
