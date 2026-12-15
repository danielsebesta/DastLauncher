package dev.sebesta.dastlauncher.feature.search.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.feature.search.R

/** The name the row and the dialog show for a command, such as "/settings". */
@StringRes
internal fun SearchCommand.titleRes(): Int = when (this) {
    SearchCommand.OpenSettings -> R.string.search_command_settings
    SearchCommand.ToggleRail -> R.string.search_command_rail
    SearchCommand.NextThemeStyle -> R.string.search_command_theme
}

/** What confirming the command does, shown under its name on the row and in the dialog. */
@StringRes
internal fun SearchCommand.descriptionRes(): Int = when (this) {
    SearchCommand.OpenSettings -> R.string.search_command_settings_desc
    SearchCommand.ToggleRail -> R.string.search_command_rail_desc
    SearchCommand.NextThemeStyle -> R.string.search_command_theme_desc
}
