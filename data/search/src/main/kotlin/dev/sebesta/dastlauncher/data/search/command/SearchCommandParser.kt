package dev.sebesta.dastlauncher.data.search.command

import java.util.Locale

/**
 * Parses the text in the field into a [SearchCommand], or null when it is not one (parity S12).
 *
 * A command is the whole text: a leading "/" followed by a name. Matching ignores case and everything that is not
 * a letter or a digit, so "/SETTINGS", "/set tings" and "/theme-style" all count, while "/settings now" and "settings"
 * do not. An unrecognised name is not a command: the text then searches as usual.
 */
object SearchCommandParser {
    private val BY_NAME: Map<String, SearchCommand> = SearchCommand.entries
        .flatMap { command -> (listOf(command.id) + command.aliases).map { normalize(it) to command } }
        .toMap()

    fun parse(text: String): SearchCommand? {
        val trimmed = text.trim()
        if (!trimmed.startsWith("/")) return null
        return BY_NAME[normalize(trimmed.substring(1))]
    }

    /**
     * The commands a slash text that names none yet could still become, in declaration order: a lone "/" lists all
     * of them, "/se" lists those with a name or alias that starts with "se". Text without a leading "/" completes to
     * nothing, and so does a name with a space after a word ("/settings now").
     */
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
