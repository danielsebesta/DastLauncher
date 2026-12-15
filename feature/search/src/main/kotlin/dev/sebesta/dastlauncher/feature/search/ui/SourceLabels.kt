package dev.sebesta.dastlauncher.feature.search.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.feature.search.R

/** The name of a source's block and of its filter chip. Typed values and web search are chips, not blocks. */
@StringRes
internal fun SearchSource.labelRes(): Int = when (this) {
    SearchSource.Commands -> R.string.search_source_commands
    SearchSource.Apps -> R.string.search_source_apps
    SearchSource.Tools -> R.string.search_source_tools
    SearchSource.Shortcuts -> R.string.search_source_shortcuts
    SearchSource.Settings -> R.string.search_source_settings
    SearchSource.Contacts -> R.string.search_source_contacts
    SearchSource.Calendar -> R.string.search_source_calendar
    SearchSource.Files -> R.string.search_source_files
    SearchSource.TypedValues, SearchSource.Web -> error("$this has no block, so it has no heading")
}
