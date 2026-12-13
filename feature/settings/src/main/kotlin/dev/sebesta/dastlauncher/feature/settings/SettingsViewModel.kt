package dev.sebesta.dastlauncher.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

/**
 * Holds the open page and follows the stored values. A control writes at once; there is no Save button (settings
 * spec rule 26).
 */
@HiltViewModel
class SettingsViewModel @Inject internal constructor(
    private val settings: SettingsRepository,
    private val webEngines: WebEngineRepository,
    private val homeRole: HomeRoleRepository,
    appVersion: AppVersionSource,
) : ViewModel() {
    private val page = MutableStateFlow(SettingsPage.Root)
    private val versionName = appVersion.versionName()

    val uiState: StateFlow<SettingsUiState> = combine(
        page,
        settings.appearance,
        settings.home,
        webEngines.engine,
        homeRole.isHomeApp,
    ) { page, appearance, home, engine, isHomeApp ->
        SettingsUiState(
            page = page,
            appearance = appearance,
            home = home,
            webEngineId = engine.id,
            isHomeApp = isHomeApp,
            appVersion = versionName,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
        initialValue = SettingsUiState(appVersion = versionName),
    )

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.PageOpened -> page.value = event.page

            SettingsEvent.PageClosed -> page.value = SettingsPage.Root

            SettingsEvent.Resumed -> homeRole.refresh()

            // The host opens a system page or the browser; nothing is stored.
            SettingsEvent.OpenHomeSettingsRequested,
            SettingsEvent.OpenAppInfoRequested,
            is SettingsEvent.OpenLinkRequested,
            -> Unit

            else -> saveChoice(event)
        }
    }

    private fun saveChoice(event: SettingsEvent) {
        if (saveHomeChoice(event)) return
        when (event) {
            is SettingsEvent.ThemeSelected -> save { setTheme(event.theme) }
            is SettingsEvent.AccentChanged -> save { setAccent(event.accent) }
            is SettingsEvent.PitchBlackChanged -> save { setPitchBlack(event.on) }
            is SettingsEvent.WallpaperDimChanged -> save { setWallpaperDim(event.percent) }
            is SettingsEvent.IconShapeSelected -> save { setIconShape(event.shape) }
            is SettingsEvent.SystemFontChanged -> save { setUseSystemFont(event.on) }
            is SettingsEvent.WebEngineSelected -> viewModelScope.launch { webEngines.select(event.id) }
            else -> Unit
        }
    }

    /** The Home page choices, including the two usage-based orderings which are stored in one write. */
    private fun saveHomeChoice(event: SettingsEvent): Boolean = when (event) {
        is SettingsEvent.ThumbSideSelected -> {
            save { setThumbSide(event.side) }
            true
        }

        is SettingsEvent.ShowFavouriteLabelsChanged -> {
            save { setShowFavouriteLabels(event.on) }
            true
        }

        is SettingsEvent.ShowRailChanged -> {
            save { setShowRail(event.on) }
            true
        }

        is SettingsEvent.TickPerLetterChanged -> {
            save { setTickPerLetter(event.on) }
            true
        }

        is SettingsEvent.ShowSuggestionsChanged -> {
            save {
                setUsageBasedHomeOrder(
                    showSuggestions = event.on,
                    sortWithinSectionByUsage = uiState.value.home.sortWithinSectionByUsage,
                )
            }
            true
        }

        is SettingsEvent.SortWithinSectionByUsageChanged -> {
            save {
                setUsageBasedHomeOrder(
                    showSuggestions = uiState.value.home.showSuggestions,
                    sortWithinSectionByUsage = event.on,
                )
            }
            true
        }

        else -> false
    }

    private fun save(change: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { settings.change() }
    }
}
