package dev.sebesta.dastlauncher.feature.settings

import android.os.Build
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.notifications.InstallSource
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationRules
import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.search.preferences.SearchOptionPreferences
import dev.sebesta.dastlauncher.data.settings.CustomFontStore
import dev.sebesta.dastlauncher.data.settings.FontImportResult
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.feature.glance.MutableGlancePreferences
import dev.sebesta.dastlauncher.feature.settings.hiddenapps.belongsOnHiddenAppsPage
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.search.SettingsSearch
import dev.sebesta.dastlauncher.feature.settings.search.SettingsStrings
import dev.sebesta.dastlauncher.feature.settings.search.rowShownIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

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
    private val notificationRules: NotificationRules = NotificationRules.Empty,
    library: LibraryStore? = null,
) : ViewModel() {
    suspend fun loadIconPackPreview(packageName: String) = iconPackSettings.previewIcon(packageName)

    private val page = MutableStateFlow(
        savedState.get<String>(PAGE_KEY)
            ?.let { name -> SettingsPage.entries.firstOrNull { it.name == name } }
            ?: SettingsPage.Root,
    )
    private val lockServiceEnabled = MutableStateFlow(lockStatus.isEnabled())
    private val versionName = appVersion.versionName()

    private val sdkInt = deviceSdk.sdkInt()
    private val query = MutableStateFlow(savedState.get<String>(QUERY_KEY).orEmpty())
    private val highlight = MutableStateFlow<SearchableSetting?>(null)
    private val fontImportError = MutableStateFlow<FontImportResult.Rejection?>(null)
    private val search = combine(query, highlight) { text, target ->
        SearchState(text, SettingsSearch.search(text, strings), target)
    }

    private val appearanceEdits = AppearanceEdits(settings, iconPackSettings)

    private val indexedApps = combine(
        appIndex.index,
        library?.favourites?.onStart { emit(emptyList()) } ?: flowOf(emptyList()),
    ) { index, favourites -> index to index.appearanceSample(favourites) }

    private val iconPackPickerState = combine(
        iconPackSettings.selectedPackages,
        iconPackSettings.installedPacks,
    ) { selected, installed -> IconPackPickerState(selected, installed) }

    private val notificationsState = combine(
        notificationAccess.granted,
        launcherSettings.respectDoNotDisturb,
        settings.summarySchedule,
        notificationRules.apps,
    ) { granted, respectDnd, schedule, apps -> NotificationsState(granted, respectDnd, schedule, apps) }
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
        indexedApps,
        lockServiceEnabled,
        iconPackPickerState,
    ) { base, gestures, (index, sample), lockEnabled, packState ->
        base.copy(
            gestures = gestures,
            gestureAppOptions = index.toGestureAppOptions(),
            sampleApps = sample,
            railLetters = index.sections.map { it.label },
            hiddenAppCount = index.entries.count { it.belongsOnHiddenAppsPage() },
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
            noticeApps = notifications.apps,
        )
    }.combine(searchOptionsState) { base, (contacts, suggestions, calculator) ->
        base.copy(searchContacts = contacts, searchSuggestions = suggestions, searchCalculator = calculator)
    }.combine(search) { base, found ->
        base.copy(
            searchQuery = found.query,
            searchResults = found.results.filter { !it.requiresAndroid15 || base.privateSpaceSupported },
            highlight = found.highlight,
        )
    }.combine(appearanceEdits.last) { base, edit ->
        base.copy(canUndoAppearance = edit?.availableIn(base) == true)
    }.combine(fontImportError) { base, error ->
        base.copy(fontImportError = error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
        initialValue = SettingsUiState(appVersion = versionName),
    )

    private val saves = PendingSaves(viewModelScope)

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

            SettingsEvent.OpenHomeSettingsRequested,
            SettingsEvent.OpenAppInfoRequested,
            SettingsEvent.OpenAccessibilitySettingsRequested,
            SettingsEvent.FontFilePickRequested,
            is SettingsEvent.OpenLinkRequested,
            -> Unit

            else -> saves.track { saveChoice(event) }
        }
    }

    suspend fun awaitSaves() = saves.await()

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
                val parent = page.value.parent
                highlight.value = null
                page.value = parent
                savedState[PAGE_KEY] = parent.name
            }

            else -> Unit
        }
    }

    private fun openPage(opened: SettingsPage) {
        highlight.value = null
        page.value = opened
        savedState[PAGE_KEY] = opened.name
        if (opened == SettingsPage.Icons) {
            viewModelScope.launch { iconPackSettings.refreshCatalog() }
        }
    }

    private fun saveChoice(event: SettingsEvent) {
        if (saveHomeChoice(event) || saveRailChoice(event)) return
        if (saveAppearanceChoice(event)) return
        if (saveFontChoice(event)) return
        if (saveNotificationsChoice(event)) return
        if (saveSearchChoice(event)) return
        when (event) {
            is SettingsEvent.IconSourcePresetSelected -> editAppearance(SettingsPage.Icons) {
                applyIconSourcePreset(event.preset)
            }

            is SettingsEvent.IconPackSelected -> editAppearance(SettingsPage.Icons) {
                iconPackSettings.select(event.packageName)
                setOriginalIcons(false)
            }

            is SettingsEvent.WebEngineSelected -> viewModelScope.launch { webEngines.select(event.id) }

            is SettingsEvent.GestureActionSelected,
            SettingsEvent.GesturesResetRequested,
            -> saveGestureChoice(event)

            is SettingsEvent.ClockTapActionSelected -> viewModelScope.launch {
                glancePreferences.setClockTapAction(event.action)
            }

            is SettingsEvent.DateTapActionSelected -> viewModelScope.launch {
                glancePreferences.setDateTapAction(event.action)
            }

            else -> Unit
        }
    }

    private fun editAppearance(page: SettingsPage, change: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { appearanceEdits.change(page, change) }
    }

    private fun saveAppearanceChoice(event: SettingsEvent): Boolean = when (event) {
        SettingsEvent.UndoAppearance -> {
            viewModelScope.launch { appearanceEdits.undo() }
            true
        }

        is SettingsEvent.ListDensitySelected -> {
            editAppearance(SettingsPage.Theme) { setListDensity(event.density) }
            true
        }

        is SettingsEvent.ThemeSelected -> {
            editAppearance(SettingsPage.Theme) { setTheme(event.theme) }
            true
        }

        is SettingsEvent.PitchBlackChanged -> {
            editAppearance(SettingsPage.Theme) { setPitchBlack(event.on) }
            true
        }

        is SettingsEvent.WallpaperDimChanged -> {
            editAppearance(SettingsPage.Theme) { setWallpaperDim(event.percent) }
            true
        }

        is SettingsEvent.IconShapeSelected -> {
            editAppearance(SettingsPage.Icons) { setIconShape(event.shape) }
            true
        }

        is SettingsEvent.FontSelected -> {
            editAppearance(SettingsPage.Text) {
                setFont(event.font)
                setCustomFontActive(false)
            }
            true
        }

        is SettingsEvent.FontSizeSelected -> {
            editAppearance(SettingsPage.Text) { setFontSize(event.size) }
            true
        }

        is SettingsEvent.IconTweaksChanged -> {
            editAppearance(SettingsPage.Icons) { setIconTweaks(event.tweaks) }
            true
        }

        else -> false
    }

    private fun saveFontChoice(event: SettingsEvent): Boolean = when (event) {
        SettingsEvent.CustomFontSelected -> {
            editAppearance(SettingsPage.Text) { setCustomFontActive(true) }
            true
        }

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

    private fun saveRailChoice(event: SettingsEvent): Boolean = when (event) {
        is SettingsEvent.ShowRailChanged -> {
            save { setShowRail(event.on) }
            true
        }

        is SettingsEvent.RailLookChanged -> {
            save { setRailLook(event.look) }
            true
        }

        is SettingsEvent.ShowRailLettersOnHomeChanged -> {
            save { setShowRailLettersOnHome(event.on) }
            true
        }

        is SettingsEvent.TickPerLetterChanged -> {
            save { setTickPerLetter(event.on) }
            true
        }

        else -> false
    }

    private fun saveHomeChoice(event: SettingsEvent): Boolean = when (event) {
        is SettingsEvent.ThumbSideSelected -> {
            save { setThumbSide(event.side) }
            true
        }

        is SettingsEvent.ShowFavouriteLabelsChanged -> {
            save { setShowFavouriteLabels(event.on) }
            true
        }

        is SettingsEvent.ShowSuggestionsChanged -> {
            save { setShowSuggestions(event.on) }
            true
        }

        is SettingsEvent.SortWithinSectionByUsageChanged -> {
            save { setSortWithinSectionByUsage(event.on) }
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

        is SettingsEvent.NotificationRuleChanged -> {
            viewModelScope.launch { notificationRules.change(event.change) }
            true
        }

        is SettingsEvent.SummaryScheduleChanged -> {
            save { setSummarySchedule(event.schedule) }
            true
        }

        else -> false
    }

    private fun saveGestureChoice(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.GestureActionSelected -> save { setGesture(event.gesture, event.action) }
            SettingsEvent.GesturesResetRequested -> save { setGestures(GestureBindings.Defaults) }
            else -> Unit
        }
    }

    private fun save(change: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { settings.change() }
    }

    private suspend fun applyIconSourcePreset(preset: IconSourcePreset) {
        when (preset) {
            IconSourcePreset.MaterialYou -> {
                iconPackSettings.select(null)
                settings.setOriginalIcons(false)
            }

            IconSourcePreset.Original -> {
                iconPackSettings.select(null)
                settings.setOriginalIcons(true)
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
    val apps: List<NoticeOptions>,
)
