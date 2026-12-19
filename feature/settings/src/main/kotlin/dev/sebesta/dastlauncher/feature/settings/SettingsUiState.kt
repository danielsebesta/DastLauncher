package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.FontImportResult
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/**
 * What settings shows: the open page, every stored value and whether the first read has arrived.
 *
 * @param isLoading true until the first read; rows are drawn but do not act, so nothing flashes a default and then
 *   changes (settings spec section 3).
 * @param appVersion the version name the About page shows.
 * @param searchQuery what is typed in the root's search field.
 * @param searchResults the settings [searchQuery] finds, best first.
 * @param highlight the row a search result asked the open page to point at, until it has been shown.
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
    /** Whether the system lets DastLauncher read notifications; the Notifications page's access row. */
    val notificationAccessGranted: Boolean = false,
    /** Android 13+ may block notification access behind "Allow restricted settings" for this install. */
    val notificationAccessOutsideStore: Boolean = false,
    /** Whether home hides the badges and previews the system suppressed under Do Not Disturb. */
    val respectDoNotDisturb: Boolean = true,
    /** The scheduled notification summary: its switch and its times (parity N5). */
    val summarySchedule: SummarySchedule = SummarySchedule(),
    val webEngineId: String = WebEngine.Default.id,
    val searchContacts: Boolean = true,
    val searchSuggestions: Boolean = true,
    val searchCalculator: Boolean = true,
    val isHomeApp: Boolean = false,
    /** Android 15+ shows the Private space rows on every device, so they reveal nothing (app index spec rule 48). */
    val privateSpaceSupported: Boolean = false,
    /** The hide-when-locked switch is Android 15's own setting; Android 16+ follows the system's (rule 54). */
    val privateSpaceHideSwitchShown: Boolean = false,
    val appVersion: String = "",
    val selectedIconPacks: List<String> = emptyList(),
    val installedIconPacks: List<InstalledIconPackOption> = emptyList(),
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val searchResults: List<SearchableSetting> = emptyList(),
    val highlight: SearchableSetting? = null,
    /** Why the last picked font file was refused, until its dialog is dismissed (parity C8). */
    val fontImportError: FontImportResult.Rejection? = null,
    /** A preset the Themes page just applied; its reveal plays once, then the page reports it done (parity C14). */
    val themeReveal: ThemeRevealRequest? = null,
)
