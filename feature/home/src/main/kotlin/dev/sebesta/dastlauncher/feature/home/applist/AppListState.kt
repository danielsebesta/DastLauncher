package dev.sebesta.dastlauncher.feature.home.applist

/**
 * Whether the A–Z list is open over home (design brief sections 1 and 5). Home at rest shows only the header, the
 * favourites and the action button; the list opens behind the solid scrim.
 *
 * @property hasLeftTop the column has scrolled away from its start since the list opened, so coming back to the
 *   start closes the list again.
 */
internal data class AppListState(val open: Boolean = false, val hasLeftTop: Boolean = false) {
    companion object {
        val Closed = AppListState()
    }
}
