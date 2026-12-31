package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.feature.search.AppActivity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal fun interface AppActivitySource {
    fun activity(): Flow<AppActivity>

    companion object {
        val None = AppActivitySource { flowOf(AppActivity()) }
    }
}
