package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.FontImportResult
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.feature.glance.steps.StepsState
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Immutable
data class SettingsUiState(
    val page: SettingsPage = SettingsPage.Root,
    val appearance: AppearanceSettings = AppearanceSettings(),
    val sampleApps: List<AppEntry> = emptyList(),
    val canUndoAppearance: Boolean = false,
    val home: HomeSettings = HomeSettings(),
    val gestures: GestureBindings = GestureBindings.Defaults,
    val gestureAppOptions: List<GestureAppOption> = emptyList(),
    val railLetters: List<String> = emptyList(),
    val hiddenAppCount: Int = 0,
    val lockServiceEnabled: Boolean = false,
    val notificationAccessGranted: Boolean = false,
    val notificationAccessOutsideStore: Boolean = false,
    val respectDoNotDisturb: Boolean = true,
    val noticeApps: List<NoticeOptions> = emptyList(),
    val summarySchedule: SummarySchedule = SummarySchedule(),
    val webEngineId: String = WebEngine.Default.id,
    val searchContacts: Boolean = true,
    val searchSuggestions: Boolean = true,
    val searchCalculator: Boolean = true,
    val isHomeApp: Boolean = false,
    val privateSpaceSupported: Boolean = false,
    val privateSpaceHideSwitchShown: Boolean = false,
    val appVersion: String = "",
    val selectedIconPacks: List<String> = emptyList(),
    val installedIconPacks: List<InstalledIconPackOption> = emptyList(),
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val searchResults: List<SearchableSetting> = emptyList(),
    val highlight: SearchableSetting? = null,
    val fontImportError: FontImportResult.Rejection? = null,
    val steps: StepsState = StepsState(),
    val nextEvent: Boolean = false,
    val batteryPercentage: Boolean = false,
) {
    fun withSteps(steps: StepsState): SettingsUiState = copy(
        steps = steps,
        searchResults = if (steps.available) searchResults else searchResults - SearchableSetting.Steps,
    )
}
