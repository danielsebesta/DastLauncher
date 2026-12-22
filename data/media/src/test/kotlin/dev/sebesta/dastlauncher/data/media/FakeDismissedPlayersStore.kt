package dev.sebesta.dastlauncher.data.media

internal class FakeDismissedPlayersStore(var players: Set<String> = emptySet()) : DismissedPlayersStore {
    override suspend fun read(): Set<String> = players

    override suspend fun write(packages: Set<String>) {
        players = packages
    }
}
