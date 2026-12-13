package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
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
    val gestures: GestureBindings = GestureBindings.Defaults,
    /** The apps the gestures page's app picker may bind, in index order. */
    val gestureAppOptions: List<GestureAppOption> = emptyList(),
    /** Whether the lock service is allowed in the system accessibility settings, read on every resume. */
    val lockServiceEnabled: Boolean = false,
    val webEngineId: String = WebEngine.Default.id,
    val isHomeApp: Boolean = false,
    val appVersion: String = "",
    val selectedIconPacks: List<String> = emptyList(),
    val installedIconPacks: List<InstalledIconPackOption> = emptyList(),
    val isLoading: Boolean = true,
)
