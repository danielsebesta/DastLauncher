package dev.sebesta.dastlauncher.data.search.command

import java.util.Locale

object SearchCommandParser {
    private val BY_NAME: Map<String, SearchCommand> = SearchCommand.entries
        .flatMap { command -> (listOf(command.id) + command.aliases).map { normalize(it) to command } }
        .toMap()

    fun parse(text: String): SearchCommand? {
        val trimmed = text.trim()
        if (!trimmed.startsWith("/")) return null
        return BY_NAME[normalize(trimmed.substring(1))]
    }

    fun complete(text: String): List<SearchCommand> {
        val trimmed = text.trim()
        if (!trimmed.startsWith("/")) return emptyList()
        val typed = trimmed.substring(1).trim()
        if (typed.any(Char::isWhitespace)) return emptyList()
        val prefix = normalize(typed)
        return SearchCommand.entries.filter { command ->
            (listOf(command.id) + command.aliases).any { normalize(it).startsWith(prefix) }
        }
    }

    private fun normalize(name: String): String =
        name.filter(Char::isLetterOrDigit).lowercase(Locale.ROOT)
}
