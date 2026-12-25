package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.command.SearchCommand

enum class SearchSource(val minTextLength: Int, val blockCap: Int?, val isStreaming: Boolean = false) {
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

    val mayFollow: Boolean get() = this in FOLLOWERS

    val ranksByUsage: Boolean get() = this != Calendar && this != Files

    private companion object {
        val FOLLOWERS = setOf(Shortcuts, Settings, Contacts, Calendar, Files)
    }
}
