package dev.sebesta.dastlauncher.feature.home.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal const val RAIL_TEACH_MAX_SHOWINGS = 3

internal interface RailTeachStore {
    val timesShown: Flow<Int>

    fun recordShown()
}

internal object IdleRailTeachStore : RailTeachStore {
    override val timesShown: Flow<Int> = flowOf(RAIL_TEACH_MAX_SHOWINGS)

    override fun recordShown() = Unit
}
