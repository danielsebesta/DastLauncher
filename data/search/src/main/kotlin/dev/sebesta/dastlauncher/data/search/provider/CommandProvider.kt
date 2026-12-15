package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.CommandResult
import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.command.SearchCommandParser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** The slash commands of parity S12: at most one row, and only when the whole text names a command. */
internal class CommandProvider : SearchProvider {
    override val source: SearchSource = SearchSource.Commands

    override fun search(query: SearchQuery): Flow<List<SearchResult>> {
        val command = SearchCommandParser.parse(query.text)
        return flowOf(if (command == null) emptyList() else listOf(CommandResult(command)))
    }
}
