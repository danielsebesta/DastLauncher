package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.feature.search.AppActivity
import kotlinx.coroutines.flow.Flow

internal fun interface AppActivitySource {
    fun activity(): Flow<AppActivity>
}
