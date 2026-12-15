package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.command.SearchCommand

/**
 * A slash command (parity S12); the host runs it once the user confirms.
 *
 * @property exact whether the text names this command in full. A lone "/" or a partial name lists the commands it
 *   could still become, and only an exact name is the best match.
 */
data class CommandResult(val command: SearchCommand, val exact: Boolean = true) : SearchResult {
    override val source: SearchSource get() = SearchSource.Commands
    override val id: String get() = "command:${command.id}"
}
