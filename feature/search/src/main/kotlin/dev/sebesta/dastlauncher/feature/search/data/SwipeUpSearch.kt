package dev.sebesta.dastlauncher.feature.search.data

import kotlinx.coroutines.flow.Flow

internal interface SwipeUpSearch {
    val opensSearch: Flow<Boolean>

    suspend fun setOpensSearch(on: Boolean)
}
