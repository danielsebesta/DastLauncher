package dev.sebesta.dastlauncher.data.shortcuts

internal interface PinFavourites {
    suspend fun isPinned(request: PinRequest): Boolean

    suspend fun add(request: PinRequest): Boolean
}
