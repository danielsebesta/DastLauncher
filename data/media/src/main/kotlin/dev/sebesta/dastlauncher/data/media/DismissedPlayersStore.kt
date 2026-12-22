package dev.sebesta.dastlauncher.data.media

internal interface DismissedPlayersStore {
    suspend fun read(): Set<String>

    suspend fun change(added: Set<String>, removed: Set<String>): Boolean
}
