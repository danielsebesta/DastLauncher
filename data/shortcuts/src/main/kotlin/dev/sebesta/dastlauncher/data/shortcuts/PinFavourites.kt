package dev.sebesta.dastlauncher.data.shortcuts

/** The favourites a pin request is checked against and added to. */
internal interface PinFavourites {
    /** True when the shortcut is already a favourite or a folder member. Always false for Private Space. */
    suspend fun isPinned(request: PinRequest): Boolean

    /** Lists the shortcut and appends it to the end of favourites. False when it is refused. */
    suspend fun add(request: PinRequest): Boolean
}
