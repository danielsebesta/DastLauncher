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

@HiltViewModel
class SearchCommandsViewModel @Inject constructor(
    private val settings: SettingsRepository,
) : ViewModel() {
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

internal fun nextThemePreset(current: AppearanceSettings): ThemePreset {
    val entries = ThemePreset.entries
    val index = entries.indexOfFirst { it.appearance == current }
    return entries[(index + 1).mod(entries.size)]
}
