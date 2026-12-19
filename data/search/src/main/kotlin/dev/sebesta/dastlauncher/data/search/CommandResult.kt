package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.command.SearchCommand

data class CommandResult(val command: SearchCommand, val exact: Boolean = true) : SearchResult {
    override val source: SearchSource get() = SearchSource.Commands
    override val id: String get() = "command:${command.id}"
}
