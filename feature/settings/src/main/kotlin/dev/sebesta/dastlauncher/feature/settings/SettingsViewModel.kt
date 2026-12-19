package dev.sebesta.dastlauncher.feature.settings

import android.os.Build
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.data.notifications.InstallSource
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.search.preferences.SearchOptionPreferences
import dev.sebesta.dastlauncher.data.settings.CustomFontStore
import dev.sebesta.dastlauncher.data.settings.FontImportResult
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.feature.glance.MutableGlancePreferences
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.search.SettingsSearch
import dev.sebesta.dastlauncher.feature.settings.search.SettingsStrings
import dev.sebesta.dastlauncher.feature.settings.search.rowShownIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

/**
 * Holds the open page and follows the stored values. A control writes at once; there is no Save button (settings
 * spec rule 26).
 */
@Suppress("TooManyFunctions")
@HiltViewModel
class SettingsViewModel @Inject internal constructor(
    private val settings: SettingsRepository,
    private val webEngines: WebEngineRepository,
    private val searchOptions: SearchOptionPreferences,
    private val homeRole: HomeRoleRepository,
    private val appIndex: AppIndexRepository,
    private val lockStatus: LockServiceStatus,
    private val notificationAccess: NotificationAccess,
    private val installSource: InstallSource,
    private val launcherSettings: LauncherSettingsStore,
    appVersion: AppVersionSource,
    private val iconPackSettings: GlobalIconPackSettings,
    private val strings: SettingsStrings,
    private val glancePreferences: MutableGlancePreferences,
    private val customFonts: CustomFontStore,
    deviceSdk: DeviceSdk = DeviceSdk { 0 },
    private val savedState: SavedStateHandle,
) : ViewModel() {
    suspend fun loadIconPackPreview(packageName: String) = iconPackSettings.previewIcon(packageName)

    // The open page and the typed query survive process death: settings reopen where they were left.
    private val page = MutableStateFlow(
        savedState.get<String>(PAGE_KEY)
            ?.let { name -> SettingsPage.entries.firstOrNull { it.name == name } }
            ?: SettingsPage.Root,
    )
    private val lockServiceEnabled = MutableStateFlow(lockStatus.isEnabled())
    private val versionName = appVersion.versionName()

    // App index spec rules 48 and 54: the Private space rows exist on Android 15+; the hide switch is Android 15's
    // own setting, while Android 16+ follows the system's.
    private val sdkInt = deviceSdk.sdkInt()
    private val query = MutableStateFlow(savedState.get<String>(QUERY_KEY).orEmpty())
    private val highlight = MutableStateFlow<SearchableSetting?>(null)
    private val fontImportError = MutableStateFlow<FontImportResult.Rejection?>(null)
    private val themeReveal = MutableStateFlow<ThemeRevealRequest?>(null)
    private var themeRevealSequence = 0
    private val search = combine(query, highlight) { text, target ->
        SearchState(text, SettingsSearch.search(text, strings), target)
    }

    private val iconPackPickerState = combine(
        iconPackSettings.selectedPackages,
        iconPackSettings.installedPacks,
    ) { selected, installed -> IconPackPickerState(selected, installed) }

    private val notificationsState = combine(
        notificationAccess.granted,
        launcherSettings.respectDoNotDisturb,
        settings.summarySchedule,
    ) { granted, respectDnd, schedule -> NotificationsState(granted, respectDnd, schedule) }
    private val searchOptionsState = combine(
        searchOptions.contacts,
        searchOptions.emptyFieldSuggestions,
        searchOptions.calculator,
    ) { contacts, suggestions, calculator -> Triple(contacts, suggestions, calculator) }
    private val accessOutsideStore = installSource.isOutsideStore()

    val uiState: StateFlow<SettingsUiState> = combine(
        combine(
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
                privateSpaceSupported = sdkInt >= Build.VERSION_CODES.VANILLA_ICE_CREAM,
                privateSpaceHideSwitchShown = sdkInt == Build.VERSION_CODES.VANILLA_ICE_CREAM,
                appVersion = versionName,
                isLoading = false,
            )
        },
        settings.gestures,
        appIndex.index,
        lockServiceEnabled,
        iconPackPickerState,
    ) { base, gestures, index, lockEnabled, packState ->
        base.copy(
            gestures = gestures,
            gestureAppOptions = index.toGestureAppOptions(),
            lockServiceEnabled = lockEnabled,
            selectedIconPacks = packState.selected,
            installedIconPacks = packState.installed,
        )
    }.combine(notificationsState) { base, notifications ->
        base.copy(
            notificationAccessGranted = notifications.granted,
            notificationAccessOutsideStore = accessOutsideStore,
            respectDoNotDisturb = notifications.respectDoNotDisturb,
            summarySchedule = notifications.summarySchedule,
        )
    }.combine(searchOptionsState) { base, (contacts, suggestions, calculator) ->
        base.copy(searchContacts = contacts, searchSuggestions = suggestions, searchCalculator = calculator)
    }.combine(search) { base, found ->
        base.copy(
            searchQuery = found.query,
            searchResults = found.results.filter { !it.requiresAndroid15 || base.privateSpaceSupported },
            highlight = found.highlight,
        )
    }.combine(fontImportError) { base, error ->
        base.copy(fontImportError = error)
    }.combine(themeReveal) { base, reveal ->
        base.copy(themeReveal = reveal)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
        initialValue = SettingsUiState(appVersion = versionName),
    )

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.PageOpened,
            SettingsEvent.PageClosed,
            is SettingsEvent.SearchQueryChanged,
            is SettingsEvent.SearchResultOpened,
            SettingsEvent.HighlightShown,
            -> navigate(event)

            SettingsEvent.Resumed -> {
                homeRole.refresh()
                lockServiceEnabled.value = lockStatus.isEnabled()
                notificationAccess.refresh()
            }

            // The host opens a system page, the browser or the document picker; nothing is stored here.
            SettingsEvent.OpenHomeSettingsRequested,
            SettingsEvent.OpenAppInfoRequested,
            SettingsEvent.OpenAccessibilitySettingsRequested,
            SettingsEvent.FontFilePickRequested,
            is SettingsEvent.OpenLinkRequested,
            -> Unit

            else -> saveChoice(event)
        }
    }

    /** Where settings are and what they point at; nothing here is stored. */
    private fun navigate(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.PageOpened -> openPage(event.page)

            is SettingsEvent.SearchResultOpened -> {
                openPage(event.entry.page)
                highlight.value = event.entry.rowShownIn(uiState.value)
            }

            is SettingsEvent.SearchQueryChanged -> {
                query.value = event.query
                savedState[QUERY_KEY] = event.query
            }

            SettingsEvent.HighlightShown -> highlight.value = null

            SettingsEvent.PageClosed -> {
                highlight.value = null
                themeReveal.value = null
                page.value = SettingsPage.Root
                savedState[PAGE_KEY] = SettingsPage.Root.name
            }

            else -> Unit
        }
    }

    private fun openPage(opened: SettingsPage) {
        highlight.value = null
        page.value = opened
        savedState[PAGE_KEY] = opened.name
        if (opened == SettingsPage.IconPacks) {
            viewModelScope.launch { iconPackSettings.refreshCatalog() }
        }
    }

    private fun saveChoice(event: SettingsEvent) {
        if (saveHomeChoice(event)) return
        if (saveAppearanceChoice(event)) return
        if (saveFontChoice(event)) return
        if (saveNotificationsChoice(event)) return
        if (saveSearchChoice(event)) return
        when (event) {
            is SettingsEvent.IconSourcePresetSelected -> viewModelScope.launch { applyIconSourcePreset(event.preset) }

            is SettingsEvent.IconPackSelected -> viewModelScope.launch {
                iconPackSettings.select(event.packageName)
                settings.setMaterialSymbolsDefault(false)
            }

            is SettingsEvent.WebEngineSelected -> viewModelScope.launch { webEngines.select(event.id) }

            is SettingsEvent.GestureActionSelected,
            SettingsEvent.GesturesResetRequested,
            -> saveGestureChoice(event)

            // The glance tap targets live in the glance preferences store the header reads, not in
            // SettingsRepository, so they write through it directly.
            is SettingsEvent.ClockTapActionSelected -> viewModelScope.launch {
                glancePreferences.setClockTapAction(event.action)
            }

            is SettingsEvent.DateTapActionSelected -> viewModelScope.launch {
                glancePreferences.setDateTapAction(event.action)
            }

            SettingsEvent.ThemeRevealFinished -> themeReveal.value = null

            else -> Unit
        }
    }

    private fun saveAppearanceChoice(event: SettingsEvent): Boolean = when (event) {
        is SettingsEvent.ThemeSelected -> {
            save { setTheme(event.theme) }
            true
        }

        is SettingsEvent.AccentChanged -> {
            save { setAccent(event.accent) }
            true
        }

        is SettingsEvent.PitchBlackChanged -> {
            save { setPitchBlack(event.on) }
            true
        }

        is SettingsEvent.WallpaperDimChanged -> {
            save { setWallpaperDim(event.percent) }
            true
        }

        is SettingsEvent.IconShapeSelected -> {
            save { setIconShape(event.shape) }
            true
        }

        is SettingsEvent.FontSelected -> {
            save {
                setFont(event.font)
                setCustomFont(null)
            }
            true
        }

        is SettingsEvent.FontSizeSelected -> {
            save { setFontSize(event.size) }
            true
        }

        is SettingsEvent.ThemePresetSelected -> {
            // The reveal starts once the flow reports the whole preset, so no state shows the request
            // with the old appearance still in it (parity C14).
            viewModelScope.launch {
                settings.setAppearance(event.preset.appearance)
                settings.appearance.first { it == event.preset.appearance }
                themeRevealSequence += 1
                themeReveal.value = ThemeRevealRequest(event.preset, themeRevealSequence)
            }
            true
        }

        is SettingsEvent.IconTweaksChanged -> {
            save { setIconTweaks(event.tweaks) }
            true
        }

        is SettingsEvent.ThemedIconsChanged -> {
            save { setThemedIcons(event.on) }
            true
        }

        is SettingsEvent.UnknownAppIconFallbackSelected -> {
            save { setUnknownAppIconFallback(event.fallback) }
            true
        }

        else -> false
    }

    /** The picked font file's lifecycle: import, remove and the picker/import error surface (parity C8). */
    private fun saveFontChoice(event: SettingsEvent): Boolean = when (event) {
        is SettingsEvent.CustomFontRemoved -> {
            save { setCustomFont(null) }
            true
        }

        is SettingsEvent.FontFileChosen -> {
            viewModelScope.launch {
                when (val result = customFonts.import(event.uri)) {
                    is FontImportResult.Installed -> settings.setCustomFont(result.font)
                    is FontImportResult.Rejected -> fontImportError.value = result.reason
                }
            }
            true
        }

        SettingsEvent.FontImportErrorDismissed -> {
            fontImportError.value = null
            true
        }

        SettingsEvent.FontPickerUnavailable -> {
            fontImportError.value = FontImportResult.Rejection.Unreadable
            true
        }

        else -> false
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

        is SettingsEvent.HideStatusBarChanged -> {
            save { setHideStatusBar(event.on) }
            true
        }

        is SettingsEvent.HomeRotationSelected -> {
            save { setHomeRotation(event.rotation) }
            true
        }

        is SettingsEvent.DastButtonChanged -> {
            save { setDastButton(event.button) }
            true
        }

        is SettingsEvent.PrivateSpaceHideWhenLockedChanged -> {
            save { setPrivateSpaceHideWhenLocked(event.on) }
            true
        }

        else -> false
    }

    /** The Notifications page choices; the access row itself only opens system pages. */
    private fun saveSearchChoice(event: SettingsEvent): Boolean {
        val write: suspend () -> Unit = when (event) {
            is SettingsEvent.SearchContactsChanged -> ({ searchOptions.setContacts(event.enabled) })
            is SettingsEvent.SearchSuggestionsChanged -> ({ searchOptions.setEmptyFieldSuggestions(event.enabled) })
            is SettingsEvent.SearchCalculatorChanged -> ({ searchOptions.setCalculator(event.enabled) })
            else -> return false
        }
        viewModelScope.launch { write() }
        return true
    }

    private fun saveNotificationsChoice(event: SettingsEvent): Boolean = when (event) {
        is SettingsEvent.RespectDoNotDisturbChanged -> {
            viewModelScope.launch { launcherSettings.setRespectDoNotDisturb(event.on) }
            true
        }

        is SettingsEvent.SummaryScheduleChanged -> {
            save { setSummarySchedule(event.schedule) }
            true
        }

        else -> false
    }

    private fun saveGestureChoice(event: SettingsEvent) {
        viewModelScope.launch {
            val bindings = when (event) {
                is SettingsEvent.GestureActionSelected ->
                    settings.gestures.first().with(event.gesture, event.action)

                SettingsEvent.GesturesResetRequested -> GestureBindings.Defaults

                else -> return@launch
            }
            settings.setGestures(bindings)
        }
    }

    private fun save(change: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { settings.change() }
    }

    /** Symbols are an independent source; its glyphs are monochrome and leave the themed switch unchanged. */
    private suspend fun applyIconSourcePreset(preset: IconSourcePreset) {
        when (preset) {
            IconSourcePreset.System -> {
                iconPackSettings.select(null)
                settings.setMaterialSymbolsDefault(false)
                settings.setThemedIcons(false)
            }

            IconSourcePreset.MaterialYou -> {
                iconPackSettings.select(null)
                settings.setMaterialSymbolsDefault(false)
                settings.setThemedIcons(true)
            }

            IconSourcePreset.MaterialSymbols -> {
                iconPackSettings.select(null)
                settings.setMaterialSymbolsDefault(true)
            }
        }
    }
}

private data class SearchState(
    val query: String,
    val results: List<SearchableSetting>,
    val highlight: SearchableSetting?,
)

private data class IconPackPickerState(
    val selected: List<String>,
    val installed: List<dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption>,
)

private const val PAGE_KEY = "settings.page"
private const val QUERY_KEY = "settings.query"

private data class NotificationsState(
    val granted: Boolean,
    val respectDoNotDisturb: Boolean,
    val summarySchedule: SummarySchedule,
)
