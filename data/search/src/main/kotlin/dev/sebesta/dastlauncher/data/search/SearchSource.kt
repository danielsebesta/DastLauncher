package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.command.SearchCommand

/**
 * Where results come from, in the fixed order of their blocks, nearest the field first (rule 9). [TypedValues] and
 * [Web] are not blocks: their results are chips beside the field.
 *
 * @property minTextLength fewest characters of the compact text that a source is asked about
 * @property blockCap rows shown before "Show all", or null for sources that are not blocks
 * @property isStreaming whether the source may answer later than the frame of the keystroke
 */
enum class SearchSource(val minTextLength: Int, val blockCap: Int?, val isStreaming: Boolean = false) {
    // Slash commands (parity S12) sit nearest the field: a query that names one means the command, not a search.
    // A lone "/" lists every command, so the block is never capped below the command set.
    Commands(minTextLength = 1, blockCap = SearchCommand.entries.size),
    Apps(minTextLength = 1, blockCap = 6),
    Tools(minTextLength = 1, blockCap = 4),
    Shortcuts(minTextLength = 2, blockCap = 3),
    Settings(minTextLength = 2, blockCap = 2),
    Contacts(minTextLength = 2, blockCap = 3, isStreaming = true),
    Calendar(minTextLength = 2, blockCap = 3, isStreaming = true),
    Files(minTextLength = 3, blockCap = 3, isStreaming = true),
    TypedValues(minTextLength = 1, blockCap = null),
    Web(minTextLength = 1, blockCap = null),
    ;

    val isBlock: Boolean get() = blockCap != null

    /** Whether rows of this source are ordered by usage; calendar and files order by time instead (rule 27). */
    val ranksByUsage: Boolean get() = this != Calendar && this != Files
}
