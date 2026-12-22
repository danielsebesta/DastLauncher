package dev.sebesta.dastlauncher.data.media

internal interface DismissedPlayersStore {
    suspend fun read(): Set<String>

    suspend fun write(packages: Set<String>)
}
