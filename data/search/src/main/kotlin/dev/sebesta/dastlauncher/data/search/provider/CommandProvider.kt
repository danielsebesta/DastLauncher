package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.CommandResult
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.command.SearchCommandParser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * The slash commands of parity S12: the command the whole text names, or, for a lone "/" or a partial name, every
 * command that name could still become, so "/" shows what exists instead of "No results".
 */
internal class CommandProvider : SearchProvider {
    override val source: SearchSource = SearchSource.Commands

    override fun search(query: SearchQuery): Flow<List<SearchResult>> {
        val command = SearchCommandParser.parse(query.text)
        val results = if (command != null) {
            listOf(CommandResult(command))
        } else {
            SearchCommandParser.complete(query.text).map { CommandResult(it, exact = false) }
        }
        return flowOf(results)
    }
}
