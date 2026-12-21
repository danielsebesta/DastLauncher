package dev.sebesta.dastlauncher.feature.search.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.feature.search.R

@StringRes
internal fun SearchCommand.titleRes(): Int = when (this) {
    SearchCommand.OpenSettings -> R.string.search_command_settings
    SearchCommand.ToggleRail -> R.string.search_command_rail
}

@StringRes
internal fun SearchCommand.descriptionRes(): Int = when (this) {
    SearchCommand.OpenSettings -> R.string.search_command_settings_desc
    SearchCommand.ToggleRail -> R.string.search_command_rail_desc
}
