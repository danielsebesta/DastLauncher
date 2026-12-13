package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings

/**
 * What settings shows: the open page, every stored value and whether the first read has arrived.
 *
 * @param isLoading true until the first read; rows are drawn but do not act, so nothing flashes a default and then
 *   changes (settings spec section 3).
 * @param appVersion the version name the About page shows.
 */
@Immutable
data class SettingsUiState(
    val page: SettingsPage = SettingsPage.Root,
    val appearance: AppearanceSettings = AppearanceSettings(),
    val home: HomeSettings = HomeSettings(),
    val webEngineId: String = WebEngine.Default.id,
    val isHomeApp: Boolean = false,
    val appVersion: String = "",
    val isLoading: Boolean = true,
)
