package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.command.SearchCommand

/** A recognised slash command (parity S12); the host runs it once the user confirms. */
data class CommandResult(val command: SearchCommand) : SearchResult {
    override val source: SearchSource get() = SearchSource.Commands
    override val id: String get() = "command:${command.id}"
}
