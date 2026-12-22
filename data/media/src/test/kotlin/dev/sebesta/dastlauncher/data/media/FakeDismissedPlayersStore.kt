package dev.sebesta.dastlauncher.data.media

internal class FakeDismissedPlayersStore(var players: Set<String> = emptySet()) : DismissedPlayersStore {
    var failing = false

    override suspend fun read(): Set<String> = if (failing) emptySet() else players

    override suspend fun change(added: Set<String>, removed: Set<String>): Boolean {
        if (failing) return false
        players = players - removed + added
        return true
    }
}
