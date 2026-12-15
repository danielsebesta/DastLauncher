package dev.sebesta.dastlauncher.data.shortcuts

/** The favourites a pin request is checked against and added to. */
internal interface PinFavourites {
    /** True when the shortcut is already a favourite or a folder member. Always false for Private Space. */
    suspend fun isPinned(request: PinRequest): Boolean

    /** Appends the shortcut to the end of favourites. False when it is refused or already there. */
    suspend fun add(request: PinRequest): Boolean
}
