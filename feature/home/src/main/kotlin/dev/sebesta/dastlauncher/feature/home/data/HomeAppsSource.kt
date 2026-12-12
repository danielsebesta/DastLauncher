package dev.sebesta.dastlauncher.feature.home.data

import kotlinx.coroutines.flow.Flow

/**
 * The seam between this feature and the app index and favourites storage.
 *
 * Replace the binding in HomeDataModule to wire the real index; nothing else in this module changes.
 */
interface HomeAppsSource {
    val snapshot: Flow<HomeAppsSnapshot>

    /** Reads the installed apps again. Called whenever home comes to the foreground. */
    suspend fun refresh()

    suspend fun setFavourite(key: AppKey, favourite: Boolean)
}
