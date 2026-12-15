package dev.sebesta.dastlauncher.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.ThemePreset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Runs the slash commands search hands over after the user confirms them (parity S12). The command set maps to
 * places and switches home already has; nothing here reaches the network, a shell or an arbitrary intent.
 */
@HiltViewModel
class SearchCommandsViewModel @Inject constructor(
    private val settings: SettingsRepository,
) : ViewModel() {

    /**
     * @param openSettings shows DastLauncher's own settings. The host owns the activity, so opening it stays a
     *   callback while the writes go through the settings repository.
     */
    fun onCommand(command: SearchCommand, openSettings: () -> Unit) {
        when (command) {
            SearchCommand.OpenSettings -> openSettings()
            SearchCommand.ToggleRail -> viewModelScope.launch { toggleRail() }
            SearchCommand.NextThemeStyle -> viewModelScope.launch { applyNextThemePreset() }
        }
    }

    private suspend fun toggleRail() {
        settings.setShowRail(!settings.home.first().showRail)
    }

    private suspend fun applyNextThemePreset() {
        settings.setAppearance(nextThemePreset(settings.appearance.first()).appearance)
    }
}

/**
 * The preset after [current] in catalogue order, wrapping at the end. A look no preset produced starts at the
 * first one.
 */
internal fun nextThemePreset(current: AppearanceSettings): ThemePreset {
    val entries = ThemePreset.entries
    val index = entries.indexOfFirst { it.appearance == current }
    return entries[(index + 1).mod(entries.size)]
}
