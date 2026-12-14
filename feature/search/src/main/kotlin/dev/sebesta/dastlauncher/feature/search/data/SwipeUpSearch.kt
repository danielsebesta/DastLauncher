package dev.sebesta.dastlauncher.feature.search.data

import kotlinx.coroutines.flow.Flow

/**
 * Whether a swipe up on the home screen opens search. This is the existing swipe-up gesture binding: on is
 * Open search, off is Nothing.
 */
internal interface SwipeUpSearch {
    val opensSearch: Flow<Boolean>

    suspend fun setOpensSearch(on: Boolean)
}
