package dev.sebesta.dastlauncher.feature.home

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.gestures.HomePressSituation
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.AppShortcuts
import dev.sebesta.dastlauncher.data.apps.PrivateSpaceActions
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackCatalog
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import dev.sebesta.dastlauncher.data.library.PopupContentOverride
import dev.sebesta.dastlauncher.data.media.MediaPlaybackRepository
import dev.sebesta.dastlauncher.data.media.MusicAppRepository
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.usage.ScreenTime
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerRepository
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonCoordinator
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonDevice
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastLocal
import dev.sebesta.dastlauncher.feature.home.dastbutton.IdleDastButtonDevice
import dev.sebesta.dastlauncher.feature.home.dastbutton.resolveDastButton
import dev.sebesta.dastlauncher.feature.home.data.DASTLAUNCHER_SECTION_RECENT_MAX
import dev.sebesta.dastlauncher.feature.home.data.DastLauncherSection
import dev.sebesta.dastlauncher.feature.home.data.HomeFolderSource
import dev.sebesta.dastlauncher.feature.home.data.HomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.IdleRailTeachStore
import dev.sebesta.dastlauncher.feature.home.data.RAIL_TEACH_MAX_SHOWINGS
import dev.sebesta.dastlauncher.feature.home.data.RailTeachStore
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import dev.sebesta.dastlauncher.feature.home.data.dastLauncherSection
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import dev.sebesta.dastlauncher.feature.home.data.favouriteItems
import dev.sebesta.dastlauncher.feature.home.data.homeSections
import dev.sebesta.dastlauncher.feature.home.data.pinnedShortcutIds
import dev.sebesta.dastlauncher.feature.home.data.workProfile
import dev.sebesta.dastlauncher.feature.home.gesture.HomePressDecider
import dev.sebesta.dastlauncher.feature.home.gesture.HomePressDecision
import dev.sebesta.dastlauncher.feature.home.gesture.dispatchHomeBoundGesture
import dev.sebesta.dastlauncher.feature.home.gesture.findBoundApp
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupData
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupModel
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupSession
import dev.sebesta.dastlauncher.feature.home.popup.toHomeRowPopup
import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RECENTLY_INSTALLED_MAX_SHOWN
import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledHolder
import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledKey
import dev.sebesta.dastlauncher.feature.home.suggestions.SuggestedAppsHolder
import dev.sebesta.dastlauncher.feature.home.suggestions.launchScores
import dev.sebesta.dastlauncher.feature.home.suggestions.suggestedApps
import dev.sebesta.dastlauncher.feature.mediacard.MusicAppSuggestionEvent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

@HiltViewModel
@Suppress("TooManyFunctions", "LargeClass")
class HomeViewModel @Inject internal constructor(
    private val appIndex: AppIndexRepository,
    private val library: HomeLibrarySource,
    homeFolders: HomeFolderSource,
    preferencesSource: HomePreferencesSource,
    homeRoleRepository: HomeRoleRepository,
    private val appLauncher: AppLauncher,
    private val rowNotifications: RowNotificationsSource,
    private val notificationAccess: NotificationAccess,
    private val usageBreakerRepository: UsageBreakerRepository,
    pauseSettings: UsageBreakerPauseSettings = IdlePauseSettings,
    private val musicApps: MusicAppRepository = IdleMusicApps,
    private val screenTime: ScreenTime = IdleScreenTime,
    appShortcuts: AppShortcuts,
    private val rowPopupData: RowPopupData,
    private val shortcutPins: ShortcutPins? = null,
    private val recentlyInstalledHolder: RecentlyInstalledHolder,
    private val mediaPlayback: MediaPlaybackRepository,
    private val suggestedAppsHolder: SuggestedAppsHolder,
    private val settings: SettingsRepository,
    private val iconChoices: PerAppIconChoiceRepository = IdleIconChoices,
    private val iconPacks: InstalledIconPackCatalog = IdleIconPacks,
    private val privateSpaceActions: PrivateSpaceActions = PrivateSpaceActions.None,
    private val railTeachStore: RailTeachStore = IdleRailTeachStore,
    private val dastButtonDevice: DastButtonDevice = IdleDastButtonDevice,
    /** Runs the content derivation below, so ~500 entries are not re-sorted and re-sectioned on the main thread. */
    @DefaultDispatcher private val derivationDispatcher: CoroutineDispatcher,
) : ViewModel() {
    private val local = MutableStateFlow(LocalState())
    private val storedIconChoices = MutableStateFlow<Map<AppEntryId, PerAppIconChoice>>(emptyMap())
    private val listedPacks = MutableStateFlow(ListedPacks())
    private val mediaPresenter = MediaCardPresenter()

    /** The last stable derivation and the exact inputs it was derived from; see [stableContent]. */
    private var stableCache: StableContent? = null
    private val stableCacheLock = Any()

    private val rowPopups = RowPopupModel(
        data = rowPopupData,
        scope = viewModelScope,
        publish = { change -> local.update { it.copy(rowPopup = change(it.rowPopup)) } },
        onEmpty = { app ->
            local.update { it.copy(popupFallbacks = it.popupFallbacks + 1) }
            sheet.open(app)
        },
    )

    /** The app sheet reads cards only for its current entry and only while notification access is granted. */
    private val sheetNotificationCards = combine(
        local.map { it.sheet.entry },
        notificationAccess.granted,
    ) { entry, granted -> entry.takeIf { granted } }
        .distinctUntilChanged()
        .flatMapLatest { entry ->
            if (entry == null) {
                flowOf(emptyList())
            } else {
                rowPopupData.notifications.notifications(entry.packageName, entry.profileSerial)
            }
        }
        // The same cards again must not re-derive the whole home state through [notices] below.
        .distinctUntilChanged()

    /** Local pending state, row notifications and listener access travel together to the screen. */
    private val notices = combine(
        combine(
            local,
            rowNotifications.rows,
            notificationAccess.granted,
            storedIconChoices,
            listedPacks,
        ) { localState, rows, granted, choices, packs ->
            NoticeState(localState, rows, granted, choices, packs)
        },
        sheetNotificationCards,
    ) { state, cards -> state.copy(sheetNotifications = cards) }
        .distinctUntilChanged()

    // The gestures spec rule 13 settle, on the monotonic clock: home must sit idle and at rest for 1500 ms before
    // a Home press may run its binding (decision D3). The bindings are the stored ones, followed live.
    private val homePress = HomePressDecider(clock = ::monotonicMs)

    /** The stored bindings home runs; the defaults rule until the first read lands. */
    private val currentGestures = MutableStateFlow(GestureBindings.Defaults)
    private var inForeground = false
    private var columnAtRest = true
    private var appListOpen = false
    private var searchCovered = false

    /**
     * When the user last opened an app from a row, on the monotonic clock in milliseconds. Home stopping soon after
     * means that app came to the front, and the column keeps its place for the way back (spec rule 10).
     */
    private var rowLaunchAtMs: Long? = null

    /** Home stopped behind an app opened from a row and kept the column; the Home press that brings it back must not
     *  undo that (spec rule 10). Cleared by that press or by the first touch. */
    private var columnKeptForReturn = false
    private var startedAtMs = 0L

    private val libraryWrites = LibraryController(library, viewModelScope)

    init {
        viewModelScope.launch { appIndex.index.collect(rowPopups::onIndex) }
        viewModelScope.launch { settings.gestures.collect { currentGestures.value = it } }
        // The dismissals travel through LocalState so the five-way combine below stays as it is.
        viewModelScope.launch {
            recentlyInstalledHolder.dismissed.collect { dismissed ->
                local.update { it.copy(dismissedRecentlyInstalled = dismissed) }
            }
        }
        // Launch history and suggestion dismissals travel through LocalState for the same reason (parity H5, L6).
        viewModelScope.launch {
            suggestedAppsHolder.rankedHistory.collect { history ->
                local.update { it.copy(launchHistory = history) }
            }
        }
        viewModelScope.launch {
            suggestedAppsHolder.dismissed.collect { dismissed ->
                local.update { it.copy(dismissedSuggestions = dismissed) }
            }
        }
        // The hint's count travels through LocalState for the same reason (parity O4).
        viewModelScope.launch {
            railTeachStore.timesShown.collect { shown ->
                local.update { it.copy(railTeachTimesShown = shown) }
            }
        }
        viewModelScope.launch { iconChoices.choices.collect { storedIconChoices.value = it } }
        viewModelScope.launch {
            iconPacks.installedIconPacks.collect { packs ->
                val names = buildMap {
                    for (pack in packs) {
                        val drawable = iconPacks.previewDrawableName(pack.packageName)
                        if (!drawable.isNullOrBlank()) put(pack.packageName, drawable)
                    }
                }
                listedPacks.value = ListedPacks(packs, names)
            }
        }
        viewModelScope.launch { iconPacks.refreshCatalog() }
    }

    /** The representative icon of an installed pack, for the icon picker's rows. */
    suspend fun loadIconPackPreview(packageName: String) = iconPacks.previewIcon(packageName)

    /** A shortcut's own icon for the Row popup and the App sheet, from the shortcut repository's memory cache. */
    suspend fun loadShortcutIcon(app: AppEntry, shortcutId: String, sizePx: Int) =
        rowPopupData.shortcuts.icon(app, shortcutId, sizePx)

    private val launches = LaunchCoordinator(
        appIndex = appIndex,
        launcher = appLauncher,
        usageBreaker = usageBreakerRepository,
        scope = viewModelScope,
        onUnavailable = { entry -> local.update { it.copy(message = HomeMessage.AppUnavailable(entry.label)) } },
        onPausedAppTapped = { id -> local.update { it.copy(pausedPrompt = id) } },
        onBreakerPause = { entry, bounds ->
            local.update { it.copy(breakerPause = PendingBreakerPause(entry, bounds)) }
        },
    )

    private val sheet = AppSheetCoordinator(
        appIndex = appIndex,
        writes = libraryWrites,
        shortcuts = appShortcuts,
        pins = shortcutPins,
        screenTime = screenTime,
        launcher = appLauncher,
        isHomeApp = homeRoleRepository.isHomeApp,
        scope = viewModelScope,
        change = { transform -> local.update { it.copy(sheet = transform(it.sheet)) } },
    )

    private val dast = DastButtonCoordinator(
        device = dastButtonDevice,
        settings = settings,
        shortcuts = rowPopupData.shortcuts,
        entries = { appIndex.index.value.entries },
        scope = viewModelScope,
        current = { local.value.dast },
        change = { transform -> local.update { it.copy(dast = transform(it.dast)) } },
        host = object : DastButtonCoordinator.Host {
            override fun showMessage(message: HomeMessage) {
                local.update { it.copy(message = message) }
            }

            override fun launch(app: AppEntry) {
                launches.launch(app, bounds = null)
            }

            override fun closeOtherSheets() {
                rowPopups.close()
                sheet.close()
                local.update { it.copy(homeMenuOpen = false, cornerActionsOpen = false, folderSheet = null) }
            }

            override fun unsettle() {
                homePress.onUnsettled()
            }
        },
    ).also { it.start() }

    init {
        // A lock drops the open sheet's shortcuts at once (rule 64). An unlock opens the section expanded (rule 52).
        viewModelScope.launch {
            var unlocked = false
            appIndex.index.collect { index ->
                val nowUnlocked = index.privateSpace?.isLocked == false
                if (nowUnlocked && !unlocked) local.update { it.copy(privateExpanded = true) }
                unlocked = nowUnlocked
                val open = local.value.sheet.entry ?: return@collect
                if (index.status == AppIndexStatus.Ready && index.entryOf(open) == null) sheet.close()
            }
        }
    }

    private val folders: FolderCoordinator = FolderCoordinator(
        appIndex = appIndex,
        writes = FolderController(
            source = homeFolders,
            scope = viewModelScope,
            index = { appIndex.index.value },
            onGone = { id -> folders.gone(id) },
        ),
        launches = launches,
        appSheet = sheet,
        openFolder = { local.value.folderSheet },
        show = { id -> local.update { it.copy(folderSheet = id) } },
    )

    private val libraryRows = combine(library.favourites, homeFolders.folders, ::LibraryRows)
        .distinctUntilChanged()

    /**
     * The app sheet's switches and the popup-content overrides, read live so a toggle flips its row without a
     * reopen.
     */
    private val sheetSwitches = combine(
        musicApps.markedPackages,
        usageBreakerRepository.flaggedApps,
        library.popupContent,
    ) { marked, flagged, popup -> SheetSwitches(marked, flagged, popup) }
        .distinctUntilChanged()

    private val contentRows = combine(libraryRows, sheetSwitches, ::ContentRows)

    private val content = combine(
        appIndex.index,
        contentRows,
        preferencesSource.preferences,
        homeRoleRepository.isHomeApp,
        notices,
    ) { index, rows, preferences, isHomeApp, notice ->
        when (index.status) {
            AppIndexStatus.Loading -> HomeUiState.Loading
            AppIndexStatus.Unavailable -> HomeUiState.Unavailable
            AppIndexStatus.Ready -> ready(index, rows, preferences, isHomeApp, notice)
        }
    }.flowOn(derivationDispatcher)

    // WhileSubscribed like uiState itself: eagerly, the playback stream (and its position ticks) stayed
    // collected for the view model's whole life, even with home long gone from the screen.
    private val mediaCard =
        mediaPlayback.card
            .map { mediaPresenter.present(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
                initialValue = null,
            )

    val uiState: StateFlow<HomeUiState> =
        combine(content, mediaCard, currentGestures, musicApps.suggestion, pauseSettings.pauseLength) {
                state,
                card,
                gestures,
                suggestion,
                pauseLength,
            ->
            (state as? HomeUiState.Ready)?.copy(
                mediaCard = card,
                gestures = gestures,
                musicSuggestion = suggestion,
                breakerPauseLength = pauseLength,
            ) ?: state
        }
            // The copy above and the StateFlow equality check over the whole Ready state run here, not on
            // the main thread, on every media position tick.
            .flowOn(derivationDispatcher)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
                initialValue = HomeUiState.Loading,
            )

    fun onEvent(event: HomeEvent) {
        if (onForegroundEvent(event)) return
        if (onLibraryEvent(event)) return
        val handledByGesture = dispatchHomeBoundGesture(
            event = event,
            entries = appIndex.index.value.entries,
            onLockScreen = { local.update { it.copy(lockRequests = it.lockRequests + 1) } },
            onLaunch = { launches.launch(it, bounds = null) },
        )
        if (handledByGesture) return
        when (event) {
            is HomeEvent.AppOptionsRequestedById ->
                appIndex.index.value.entryOf(event.appId)?.let { onSheetEvent(HomeEvent.AppOptionsRequested(it)) }

            is HomeEvent.AppLaunchRequested -> {
                rowPopups.close()
                sheet.close()
                folders.close()
                rowLaunchAtMs = monotonicMs()
                launches.launch(event.app, event.bounds)
            }

            is HomeFolderEvent -> folders.onEvent(event)

            is HomeBlockEvent -> onBlockEvent(event)

            is HomeEvent.WorkAppsPausedChanged -> setWorkPaused(event.paused)

            is HomeEvent.PrivateSpaceLockChanged, is HomeEvent.PrivateSpaceExpandedChanged ->
                onPrivateSpaceEvent(event)

            HomeEvent.RetryRequested -> appIndex.refresh()

            HomeEvent.HomePressed -> onHomePressed()

            else -> onRoutedEvent(event)
        }
    }

    /** The prompts, the Dast Button, the notices and cards, and last the sheets each get their own events. */
    private fun onRoutedEvent(event: HomeEvent) {
        if (onPromptEvent(event) || dast.onEvent(event) || onNoticeAndCardEvent(event)) return
        onSheetEvent(event)
    }

    /**
     * The transient notices and the cards above the favourites: a refused shade or camera, the snackbar asking to be
     * cleared once shown, dismissing the not-home or recently installed card, media transport, and the preview
     * under a favourite row opening its notification or being dismissed.
     */
    private fun onNoticeAndCardEvent(event: HomeEvent): Boolean = when (event) {
        HomeEvent.ScreenLockUnavailable -> {
            local.update { it.copy(message = HomeMessage.ScreenLockUnavailable) }
            true
        }

        HomeEvent.NotificationShadeUnavailable -> {
            local.update { it.copy(message = HomeMessage.NotificationShadeUnavailable) }
            true
        }

        HomeEvent.QuickSettingsUnavailable -> {
            local.update { it.copy(message = HomeMessage.QuickSettingsUnavailable) }
            true
        }

        HomeEvent.CameraUnavailable -> {
            local.update { it.copy(message = HomeMessage.CameraUnavailable) }
            true
        }

        HomeEvent.MessageShown -> {
            local.update { it.copy(message = null) }
            true
        }

        HomeEvent.NotHomeCardDismissed -> {
            local.update { it.copy(notHomeCardDismissed = true) }
            true
        }

        is HomeEvent.RecentlyInstalledDismissed -> {
            viewModelScope.launch { recentlyInstalledHolder.dismiss(event.app) }
            true
        }

        is HomeEvent.SuggestionDismissed -> {
            viewModelScope.launch { suggestedAppsHolder.dismiss(event.app) }
            true
        }

        HomeEvent.RailTeachDismissed -> {
            onRailTeachDismissed()
            true
        }

        is HomeEvent.MusicSuggestionEvent,
        is HomeEvent.MediaCardAction,
        -> onMediaCardEvent(event)

        // The notification's own intent fires first; only without one, or when it refuses, does the app itself
        // open, exactly as a tap on the row would (notifications spec rule 17).
        is HomeEvent.NotificationPreviewTapped,
        is HomeEvent.NotificationPreviewDismissed,
        -> onNotificationPreview(event)

        else -> false
    }

    private fun onMediaCardEvent(event: HomeEvent): Boolean = when (event) {
        is HomeEvent.MusicSuggestionEvent -> {
            onMusicSuggestionEvent(event.event)
            true
        }

        is HomeEvent.MediaCardAction -> {
            mediaPlayback.onCardEvent(event.action)
            true
        }

        else -> false
    }

    private fun onNotificationPreview(event: HomeEvent): Boolean = when (event) {
        is HomeEvent.NotificationPreviewTapped -> {
            if (!rowNotifications.open(event.key)) {
                launches.launch(event.app, event.bounds)
            }
            true
        }

        is HomeEvent.NotificationPreviewDismissed -> {
            rowNotifications.dismiss(event.key)
            true
        }

        else -> false
    }

    /**
     * Whether the rail teach hint may show this start (parity O4): the rail is on, its stored showings are
     * below the maximum and it was not dismissed yet. The count is null until the store answers, which
     * counts as spent so a slow read cannot flash the hint.
     */
    private fun railTeachEligible(showRail: Boolean, local: LocalState): Boolean =
        showRail &&
            !local.railTeachDismissed &&
            (local.railTeachTimesShown ?: Int.MAX_VALUE) < RAIL_TEACH_MAX_SHOWINGS

    /**
     * One showing of the rail teach hint is over, whether the user touched the rail or the loops ran out
     * (parity O4): latch it for this start and count it against the stored maximum. The first event of a
     * start wins, so the gesture path and the loops finishing cannot count twice.
     */
    private fun onRailTeachDismissed() {
        if (local.value.railTeachDismissed) return
        local.update { it.copy(railTeachDismissed = true) }
        railTeachStore.recordShown()
    }

    /** The paused-profile prompt and the usage-breaker pause: each ends in a confirm or a dismissal. */
    private fun onPromptEvent(event: HomeEvent): Boolean = when (event) {
        HomeEvent.PausedPromptConfirmed -> {
            homePress.onUnsettled()
            local.value.pausedPrompt?.let { id ->
                local.update { it.copy(pausedPrompt = null) }
                launches.resumeAndLaunch(id)
            }
            true
        }

        HomeEvent.PausedPromptDismissed -> {
            homePress.onUnsettled()
            local.update { it.copy(pausedPrompt = null) }
            true
        }

        HomeEvent.UsageBreakerOpenAnyway -> {
            homePress.onUnsettled()
            local.value.breakerPause?.let { pending ->
                local.update { it.copy(breakerPause = null) }
                launches.launchNow(pending.entry, pending.bounds)
            }
            true
        }

        HomeEvent.UsageBreakerNotNow -> {
            homePress.onUnsettled()
            local.update { it.copy(breakerPause = null) }
            true
        }

        else -> false
    }

    /**
     * Foreground, touch, rest and list changes only feed the Home-press settle (gestures spec rule 13.3); an open
     * list counts as an overlay, so a Home press closes it first.
     */
    private fun onForegroundEvent(event: HomeEvent): Boolean = when (event) {
        HomeEvent.Started -> {
            inForeground = true
            startedAtMs = monotonicMs()
            homePress.onUnsettled()
            start()
            true
        }

        HomeEvent.Stopped -> {
            rowPopups.close()
            inForeground = false
            homePress.onUnsettled()
            sheet.cancelOpening()
            val keepColumn = rowLaunchAtMs?.let { monotonicMs() - it <= LAUNCH_STOP_WINDOW_MS } == true
            rowLaunchAtMs = null
            columnKeptForReturn = keepColumn
            local.update { it.afterStop(returnToRest = !keepColumn) }
            true
        }

        HomeEvent.TouchEnded -> {
            columnKeptForReturn = false
            homePress.onUnsettled()
            true
        }

        is HomeEvent.ColumnAtRestChanged -> {
            columnAtRest = event.atRest
            if (event.atRest) homePress.onUnsettled()
            true
        }

        is HomeEvent.AppListOpenChanged -> {
            appListOpen = event.open
            if (!event.open) homePress.onUnsettled()
            true
        }

        is HomeEvent.SearchCoveredChanged -> {
            searchCovered = event.covered
            if (!event.covered) homePress.onUnsettled()
            true
        }

        else -> false
    }

    /**
     * The events that write to the library. The sheet stays open: it shows the change at once, because the index
     * carries it back from the store.
     */
    private fun onLibraryEvent(event: HomeEvent): Boolean {
        when (event) {
            is HomeEvent.AddFavourite -> libraryWrites.addFavourite(event.app)
            is HomeEvent.RemoveFavourite -> libraryWrites.removeFavourite(event.app)
            is HomeEvent.Hide -> sheet.hide(event.app, event.level)
            is HomeEvent.Rename -> sheet.rename(event.app, event.label)
            is HomeEvent.ChangeAppIcon -> changeIcon(event)
            is HomeEvent.Reorder -> libraryWrites.move(event.fromIndex, event.toIndex)
            HomeEvent.OptionsUndone -> sheet.undo()
            else -> return false
        }
        return true
    }

    private fun onSheetEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.AppOptionsRequested -> {
                rowPopups.close()
                sheet.open(event.app)
            }

            is HomeEvent.RowPopupRequested -> rowPopups.open(event.app, event.bounds)

            HomeEvent.RowPopupDismissed -> rowPopups.close()

            is HomeEvent.RowPopupEvent -> rowPopups.onEvent(event.event)

            is HomeEvent.AppSheetNotificationEvent -> onAppSheetNotificationEvent(event.event)

            HomeEvent.AppOptionsDismissed -> {
                homePress.onUnsettled()
                sheet.close()
            }

            HomeEvent.HomeMenuRequested,
            HomeEvent.HomeMenuDismissed,
            HomeEvent.OpenAppListRequested,
            HomeEvent.EditFavouritesRequested,
            HomeEvent.EditFavouritesDismissed,
            -> onHomeMenuEvent(event)

            HomeEvent.CornerActionsRequested,
            HomeEvent.CornerActionsDismissed,
            -> onCornerActionsEvent(event)

            is HomeEvent.AppInfoRequested -> {
                sheet.close()
                launches.openAppInfo(event.app)
            }

            is HomeEvent.ShortcutLaunchRequested,
            is HomeEvent.SetShortcutPinned,
            is HomeEvent.SetMusicApp,
            is HomeEvent.SetPauseBeforeOpening,
            is HomeEvent.SetPopupContent,
            is HomeEvent.UninstallRequested,
            -> onSheetAppAction(event)

            HomeEvent.OptionsNoticeDismissed -> sheet.setNotice(null)

            else -> Unit
        }
    }

    /** The sheet's per-app actions: launch a shortcut, pin one, mark the music app or the pause gate, uninstall. */
    private fun onSheetAppAction(event: HomeEvent) {
        when (event) {
            is HomeEvent.ShortcutLaunchRequested -> sheet.startShortcut(event.app, event.shortcutId)

            is HomeEvent.SetShortcutPinned ->
                sheet.setShortcutPinned(event.app, event.shortcutId, event.pinned)

            is HomeEvent.SetMusicApp -> viewModelScope.launch { musicApps.setMarked(event.app, event.marked) }

            is HomeEvent.SetPauseBeforeOpening ->
                viewModelScope.launch { usageBreakerRepository.setFlagged(event.app, event.enabled) }

            is HomeEvent.SetPopupContent ->
                libraryWrites.setPopupContent(event.app, event.hidden.mapTo(mutableSetOf(), ::toStoredBlock))

            is HomeEvent.UninstallRequested -> sheet.uninstall(event.app)

            else -> Unit
        }
    }

    private fun onHomeMenuEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.HomeMenuRequested -> {
                rowPopups.close()
                sheet.close()
                local.update { it.copy(homeMenuOpen = true, folderSheet = null) }
            }

            HomeEvent.HomeMenuDismissed -> {
                homePress.onUnsettled()
                local.update { it.copy(homeMenuOpen = false) }
            }

            // Column actions: dismiss the menu; HomeContent jumps / returns to favourites.
            HomeEvent.OpenAppListRequested -> local.update { it.copy(homeMenuOpen = false) }

            HomeEvent.EditFavouritesRequested -> {
                rowPopups.close()
                sheet.close()
                local.update { it.copy(editingFavourites = true, homeMenuOpen = false, folderSheet = null) }
            }

            HomeEvent.EditFavouritesDismissed -> {
                homePress.onUnsettled()
                local.update { it.copy(editingFavourites = false) }
            }

            else -> Unit
        }
    }

    private fun onCornerActionsEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.CornerActionsRequested -> {
                rowPopups.close()
                sheet.close()
                local.update {
                    it.copy(cornerActionsOpen = true, homeMenuOpen = false, folderSheet = null)
                }
            }

            HomeEvent.CornerActionsDismissed -> {
                homePress.onUnsettled()
                local.update { it.copy(cornerActionsOpen = false) }
            }

            else -> Unit
        }
    }

    private fun onBlockEvent(event: HomeBlockEvent) {
        when (event) {
            HomeBlockEvent.MoveRequested -> {
                rowPopups.close()
                sheet.close()
                local.update { it.copy(movingBlock = true, homeMenuOpen = false, folderSheet = null) }
            }

            HomeBlockEvent.Done -> {
                homePress.onUnsettled()
                local.update { it.copy(movingBlock = false) }
            }

            is HomeBlockEvent.Moved -> viewModelScope.launch { settings.setHomeBlockOffset(event.offsetDp) }

            HomeBlockEvent.Reset -> viewModelScope.launch { settings.setHomeBlockOffset(0) }
        }
    }

    private fun onAppSheetNotificationEvent(event: AppPopupEvent) {
        when (event) {
            is AppPopupEvent.OpenNotification -> {
                rowPopupData.notifications.open(event.key)
                sheet.close()
            }

            is AppPopupEvent.NotificationAction -> {
                rowPopupData.notifications.perform(event.key, event.actionId)
                sheet.close()
            }

            is AppPopupEvent.ReplyNotification -> {
                sheet.setSendingReply(event.key, sending = true)
                viewModelScope.launch {
                    yield()
                    val sent = rowPopupData.notifications.reply(event.key, event.actionId, event.text)
                    sheet.setSendingReply(event.key, sending = false)
                    if (sent) {
                        sheet.close()
                    } else {
                        sheet.setNotice(OptionsNotice.ReplyFailed)
                    }
                }
            }

            is AppPopupEvent.DismissNotification -> rowPopupData.notifications.dismiss(event.key)

            is AppPopupEvent.ClearNotifications -> rowPopupData.notifications.dismissAll(event.keys)

            else -> Unit
        }
    }

    /** Open launches the suggested app through the usual path; dismiss hides it for this connection (parity M3). */
    private fun onMusicSuggestionEvent(event: MusicAppSuggestionEvent) {
        when (event) {
            is MusicAppSuggestionEvent.Open -> openMusicSuggestion(event.packageName)
            MusicAppSuggestionEvent.Dismiss -> musicApps.dismissSuggestion()
        }
    }

    private fun openMusicSuggestion(packageName: String) {
        val entries = appIndex.index.value.entries
        val entry = entries.firstOrNull {
            it.id.packageName == packageName && it.profileKind == ProfileKind.Personal
        } ?: entries.firstOrNull {
            it.id.packageName == packageName && it.profileKind != ProfileKind.Private
        } ?: return
        launches.launch(entry, bounds = null)
    }

    /** The system's per-app usage screen for [app]'s package, or null when the device has none (parity P8). */
    fun screenTimeIntent(app: AppEntry): Intent? = screenTime.screenTimeScreen(app.id.packageName)

    /** The system's usage-access settings page, where the Screen time row's grant affordance lands. */
    fun usageAccessIntent(): Intent = screenTime.usageAccessSettings()

    /** Re-reads notification access and asks the system to rebind the listener (notifications spec rule 7). */
    private fun start() {
        appIndex.refresh()
        notificationAccess.refresh()
        notificationAccess.rebind()
        mediaPlayback.refresh()
        dast.refresh()
    }

    private fun ready(
        index: AppIndex,
        rows: ContentRows,
        preferences: HomePreferences,
        isHomeApp: Boolean,
        notice: NoticeState,
    ): HomeUiState.Ready {
        val local = notice.local
        // The expensive half (favourites, sections over every entry, suggestions, recents) depends only on
        // the index, the library and a few stored lists. A notification, a sheet, a message or a counter
        // changing must not re-derive it: the combine above emits for all of those alike.
        val stable = stableContent(index, rows, preferences, local)
        return HomeUiState.Ready(
            favouriteItems = stable.favouriteItems,
            sections = stable.sections,
            suggestedApps = stable.suggestedApps,
            workApps = stable.workApps,
            privateSpace = stable.privateSpace,
            privateSection = PrivateSectionState(local.privateExpanded, privateSpaceActions.offersSettings),
            preferences = preferences,
            notifications = if (notice.accessGranted) notice.notifications else emptyMap(),
            notificationAccessGranted = notice.accessGranted,
            showNotHomeCard = !isHomeApp && !local.notHomeCardDismissed,
            recentlyInstalled = stable.recentlyInstalled,
            dastLauncherSection = stable.dastLauncherSection,
            optionsFor = openOptions(
                index = index,
                favourites = stable.favourites,
                isHomeApp = isHomeApp,
                local = local,
                rows = rows,
                notice = notice,
                suggestedIds = stable.suggestedIds,
            ),
            homeMenuOpen = local.homeMenuOpen,
            cornerActionsOpen = local.cornerActionsOpen,
            dastButton = dastButtonOf(stable.entries, preferences, local),
            dastChooserOpen = local.dast.chooserOpen && preferences.dastButton.enabled,
            movingBlock = local.movingBlock,
            editingFavourites = local.editingFavourites,
            folderSheet = local.folderSheet?.let { id ->
                rows.library.folders.firstOrNull { it.id == id }
                    ?.let { index.toFolderSheet(it, RowNotifications(notice.notifications)) }
            },
            rowPopup = local.rowPopup?.let {
                index.rowPopupOf(it, isHomeApp, preferences.thumbSide, rows.switches.popupContent)
            },
            pausedPrompt = local.pausedPrompt?.let { id -> index.entryOf(id)?.takeIf { it.isProfilePaused } },
            breakerPause = local.breakerPause?.let { pending ->
                index.entryOf(pending.entry.id)?.let { BreakerPause(it.label) }
            },
            message = local.message,
            restRequests = local.restRequests,
            popupFallbacks = local.popupFallbacks,
            searchRequests = local.searchRequests,
            lockRequests = local.lockRequests,
            railTeach = railTeachEligible(preferences.showRail, local),
        )
    }

    /**
     * The part of [ready] that only the index, the library rows, three preference switches and the stored
     * history/dismissal lists can change, memoised on those inputs' identity. The flows above hand the same
     * instances back until their own value changes (`LocalState.copy` shares the lists it does not touch),
     * so an emission caused by a notification, a sheet or a counter reuses the derivation — and, just as
     * importantly, the very same list instances, so the rows below can skip recomposing. A genuinely new
     * instance of any input simply derives again, exactly as before.
     */
    private fun stableContent(
        index: AppIndex,
        rows: ContentRows,
        preferences: HomePreferences,
        local: LocalState,
    ): StableContent = synchronized(stableCacheLock) {
        val firstRunAtMillis = appIndex.firstRunAtMillis
        stableCache?.takeIf { it.matches(index, rows.library, preferences, local, firstRunAtMillis) }
            ?: deriveStableContent(index, rows, preferences, local, firstRunAtMillis)
                .also { stableCache = it }
    }

    private fun deriveStableContent(
        index: AppIndex,
        rows: ContentRows,
        preferences: HomePreferences,
        local: LocalState,
        firstRunAtMillis: Long,
    ): StableContent {
        // AppIndex.entries flat-maps every section on each read; read it once for all four consumers.
        val entries = index.entries
        val favouriteItems = index.favouriteItems(rows.library.favourites, rows.library.folders)
        val favourites = favouriteItems.filterIsInstance<HomeFavourite.App>().map { it.entry }
        val recentApps = recentApps(entries, favourites, local, firstRunAtMillis)
        val suggestions = suggestionsOf(entries, favouriteItems, local, preferences)
        return StableContent(
            index = index,
            library = rows.library,
            sortWithinSectionByUsage = preferences.sortWithinSectionByUsage,
            showSuggestions = preferences.showSuggestions,
            privateSpaceHideWhenLocked = preferences.privateSpaceHideWhenLocked,
            launchHistory = local.launchHistory,
            dismissedSuggestions = local.dismissedSuggestions,
            dismissedRecentlyInstalled = local.dismissedRecentlyInstalled,
            firstRunAtMillis = firstRunAtMillis,
            entries = entries,
            favouriteItems = favouriteItems,
            favourites = favourites,
            sections = index.homeSections(
                sortByUsage = preferences.sortWithinSectionByUsage,
                // Only read when the usage sort is on; building the score map otherwise is pure waste.
                scores = if (preferences.sortWithinSectionByUsage) {
                    launchScores(local.launchHistory)
                } else {
                    emptyMap()
                },
            ),
            suggestedApps = suggestions,
            suggestedIds = suggestions.mapTo(mutableSetOf()) { it.id },
            recentlyInstalled = recentApps.take(RECENTLY_INSTALLED_MAX_SHOWN),
            dastLauncherSection = dastLauncherSection(recentApps),
            workApps = index.workProfile()?.let { WorkApps(it.isPaused, canPause = index.canPauseProfiles) },
            privateSpace = index.privateSpace?.takeUnless { space ->
                space.isLocked && space.hiddenWhenLocked(preferences.privateSpaceHideWhenLocked)
            },
        )
    }

    /** One [deriveStableContent] result with the inputs it came from, compared by identity. */
    private class StableContent(
        val index: AppIndex,
        val library: LibraryRows,
        val sortWithinSectionByUsage: Boolean,
        val showSuggestions: Boolean,
        val privateSpaceHideWhenLocked: Boolean,
        val launchHistory: List<LaunchHistoryEntry>,
        val dismissedSuggestions: Set<AppKey>,
        val dismissedRecentlyInstalled: Set<RecentlyInstalledKey>,
        val firstRunAtMillis: Long,
        val entries: List<AppEntry>,
        val favouriteItems: List<HomeFavourite>,
        val favourites: List<AppEntry>,
        val sections: List<AppSection>,
        val suggestedApps: List<AppEntry>,
        val suggestedIds: Set<AppEntryId>,
        val recentlyInstalled: List<AppEntry>,
        val dastLauncherSection: DastLauncherSection,
        val workApps: WorkApps?,
        val privateSpace: PrivateSpace?,
    ) {
        fun matches(
            index: AppIndex,
            library: LibraryRows,
            preferences: HomePreferences,
            local: LocalState,
            firstRunAtMillis: Long,
        ): Boolean = this.index === index &&
            this.library === library &&
            sortWithinSectionByUsage == preferences.sortWithinSectionByUsage &&
            showSuggestions == preferences.showSuggestions &&
            privateSpaceHideWhenLocked == preferences.privateSpaceHideWhenLocked &&
            launchHistory === local.launchHistory &&
            dismissedSuggestions === local.dismissedSuggestions &&
            dismissedRecentlyInstalled === local.dismissedRecentlyInstalled &&
            this.firstRunAtMillis == firstRunAtMillis
    }

    /**
     * Read once: the suggested rows themselves and the App sheet's "Don't suggest this app" row must agree on what
     * is a suggestion right now (parity H5).
     */
    private fun suggestionsOf(
        entries: List<AppEntry>,
        favouriteItems: List<HomeFavourite>,
        local: LocalState,
        preferences: HomePreferences,
    ) = suggestedApps(
        entries = entries,
        history = local.launchHistory,
        favouriteItems = favouriteItems,
        dismissedKeys = local.dismissedSuggestions,
        enabled = preferences.showSuggestions,
    )

    private fun openOptions(
        index: AppIndex,
        favourites: List<AppEntry>,
        isHomeApp: Boolean,
        local: LocalState,
        rows: ContentRows,
        notice: NoticeState,
        suggestedIds: Set<AppEntryId>,
    ): AppOptions? = local.sheet.entry?.let { id ->
        index.entryOf(id)?.let { entry ->
            AppOptions(
                entry,
                entry.toOpenSheet(favourites, isHomeApp, local, rows, notice, suggestedIds),
                local.sheet.notice,
            )
        }
    }

    /** One read feeds both the card (its own cap) and the wider "DastLauncher" section rows. */
    private fun recentApps(
        entries: List<AppEntry>,
        favourites: List<AppEntry>,
        local: LocalState,
        firstRunAtMillis: Long,
    ) = recentlyInstalledHolder.visibleApps(
        entries = entries,
        favouriteIds = favourites.map { it.id }.toSet(),
        dismissedKeys = local.dismissedRecentlyInstalled,
        firstRunAtMillis = firstRunAtMillis,
        maxShown = DASTLAUNCHER_SECTION_RECENT_MAX,
    )

    /** The Dast Button as this device can run it now (parity L7, X5); null while the user turned it off. */
    private fun dastButtonOf(
        entries: List<AppEntry>,
        preferences: HomePreferences,
        local: LocalState,
    ): DastButtonState? = resolveDastButton(
        preferences.dastButton,
        local.dast.capabilities,
        local.dast.torch,
        entries,
    )

    private fun setWorkPaused(paused: Boolean) {
        val profile = appIndex.index.value.workProfile() ?: return
        viewModelScope.launch { appIndex.setProfilePaused(profile.serial, paused) }
    }

    private fun onPrivateSpaceEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.PrivateSpaceLockChanged -> setPrivateSpaceLocked(event.locked)
            is HomeEvent.PrivateSpaceExpandedChanged -> local.update { it.copy(privateExpanded = event.expanded) }
            else -> Unit
        }
    }

    private fun setPrivateSpaceLocked(locked: Boolean) {
        val space = appIndex.index.value.privateSpace ?: return
        if (!locked) local.update { it.copy(privateExpanded = true) }
        viewModelScope.launch { appIndex.setProfilePaused(space.serial, locked) }
    }

    /** "Install apps" on the unlocked header. [host] is the activity showing home: an IntentSender starts from one. */
    fun installPrivateApps(host: Context) {
        val space = appIndex.index.value.privateSpace?.takeUnless { it.isLocked } ?: return
        privateSpaceActions.installApps(host, space.serial)
    }

    /** "Settings" on the unlocked header, Android 16+. */
    fun openPrivateSpaceSettings(host: Context) {
        if (!privateSpaceActions.offersSettings) return
        if (appIndex.index.value.privateSpace?.isLocked != false) return
        privateSpaceActions.openSettings(host)
    }

    /** The favourites rows and the folders they point to, read together so a row never meets a stale folder. */
    private data class LibraryRows(val favourites: List<FavouriteItem>, val folders: List<Folder>)

    /** The marked music packages, the flagged entries and the popup-content overrides the sheet draws from. */
    private data class SheetSwitches(
        val musicPackages: Set<String>,
        val flagged: Set<AppEntryId>,
        val popupContent: List<PopupContentOverride>,
    )

    private data class ContentRows(val library: LibraryRows, val switches: SheetSwitches)

    private data class NoticeState(
        val local: LocalState,
        val notifications: Map<NotificationAppKey, AppNotifications>,
        val accessGranted: Boolean,
        val iconChoices: Map<AppEntryId, PerAppIconChoice> = emptyMap(),
        val iconPacks: ListedPacks = ListedPacks(),
        val sheetNotifications: List<RowNotification> = emptyList(),
    )

    private fun AppEntry.toOpenSheet(
        favourites: List<AppEntry>,
        isHomeApp: Boolean,
        local: LocalState,
        rows: ContentRows,
        notice: NoticeState,
        suggestedIds: Set<AppEntryId>,
    ) = toSheetContent(
        isFavourite = favourites.any { it.id == id },
        isHomeApp = isHomeApp,
        shortcuts = local.sheet.shortcuts,
        folders = rows.library.folders.toSummaries(this),
        iconPicker = iconPickerModel(
            this,
            notice.iconChoices,
            notice.iconPacks.packs,
            notice.iconPacks.drawableNames,
        ),
        pinnedShortcutIds = pinnedShortcutIds(this, rows.library.favourites, rows.library.folders),
        screenTime = local.sheet.screenTime,
        sendingReplyKeys = local.sheet.sendingReplyKeys,
        isMusicApp = id.packageName in rows.switches.musicPackages,
        pauseBeforeOpening = id in rows.switches.flagged,
        popupContent = rows.switches.popupContent.choiceFor(this),
        isSuggestion = id in suggestedIds,
    ).copy(activeNotifications = notice.sheetNotifications)

    private fun changeIcon(event: HomeEvent.ChangeAppIcon) {
        val app = event.app
        if (!app.allowsIconChange()) return
        viewModelScope.launch {
            when (val choice = event.choice) {
                PerAppIconChoice.Automatic -> iconChoices.clearChoice(app.id)
                else -> iconChoices.setChoice(app.id, choice)
            }
        }
    }

    /** A flagged launch waiting for its pause; [entry] is resolved again when it opens. */
    private data class PendingBreakerPause(
        val entry: AppEntry,
        val bounds: SourceBounds?,
    )

    /**
     * Home pressed while home is showing (gestures spec rule 13): a sheet open or the column scrolled away first
     * returns home to rest and runs no binding; only a settled home at rest runs the binding, which by default
     * opens search. Coming back from another app never runs it: the start unsettled home, and the press unsettles
     * it again either way (rule 14).
     */
    private fun onHomePressed() {
        // The press that returns from the app opened out of the list arrives just before or just after the start.
        val returningToKeptColumn = columnKeptForReturn &&
            (!inForeground || monotonicMs() - startedAtMs <= RETURN_PRESS_WINDOW_MS)
        columnKeptForReturn = false
        if (returningToKeptColumn) {
            homePress.onUnsettled()
            return
        }
        val state = local.value
        val overlayOpen = state.coversHome || searchCovered || !columnAtRest || appListOpen
        val situation = when {
            overlayOpen -> HomePressSituation.OverlayOpen
            !inForeground -> HomePressSituation.ReturningFromElsewhere
            else -> HomePressSituation.HomeAtRestAlreadyInFront
        }
        when (val decision = homePress.onHomePressed(situation, currentGestures.value)) {
            HomePressDecision.CloseSettings, HomePressDecision.CloseOverlays -> {
                rowPopups.close()
                sheet.cancelOpening()
                local.update {
                    it.copy(
                        sheet = SheetState(),
                        homeMenuOpen = false,
                        cornerActionsOpen = false,
                        dast = it.dast.closed(),
                        folderSheet = null,
                        pausedPrompt = null,
                        movingBlock = false,
                        editingFavourites = false,
                        restRequests = it.restRequests + 1,
                    )
                }
            }

            HomePressDecision.ShowHomeAtRest ->
                local.update { it.copy(restRequests = it.restRequests + 1) }

            is HomePressDecision.Run -> runBoundHomeAction(
                action = decision.action,
                entries = appIndex.index.value.entries,
                launch = { id -> appLauncher.launch(id) },
                onOpenSearch = { local.update { it.copy(searchRequests = it.searchRequests + 1) } },
                onLockScreen = { local.update { it.copy(lockRequests = it.lockRequests + 1) } },
            )
        }
    }

    private fun AppIndex.rowPopupOf(
        session: RowPopupSession,
        isHomeApp: Boolean,
        thumbSide: ThumbSide,
        popupContent: List<PopupContentOverride>,
    ) = entryOf(session.app)?.let {
        session.toHomeRowPopup(it, isHomeApp, thumbSide, popupContent.choiceFor(it))
    }

    private data class LocalState(
        val sheet: SheetState = SheetState(),
        /** Empty-space long-press home menu (gestures r17–20). */
        val homeMenuOpen: Boolean = false,
        /** The quick-action sheet (parity X5). */
        val cornerActionsOpen: Boolean = false,
        /** The Dast Button's torch, menu and picker (parity L7, X5). */
        val dast: DastLocal = DastLocal(),
        /** The clock and favourites are being moved. */
        val movingBlock: Boolean = false,
        /** The Edit favourites sheet is open. */
        val editingFavourites: Boolean = false,
        /** The folder whose Folder sheet is open; the App sheet of one of its apps can sit on top. */
        val folderSheet: Long? = null,
        val rowPopup: RowPopupSession? = null,
        val pausedPrompt: AppEntryId? = null,
        val breakerPause: PendingBreakerPause? = null,
        val message: HomeMessage? = null,
        /** Rule 5: "Not now" keeps the card away until the next start, not until home is shown again. */
        val notHomeCardDismissed: Boolean = false,
        val restRequests: Int = 0,
        val searchRequests: Int = 0,
        /** Rises each time a row swipe found nothing for the Row popup and opened the App sheet instead. */
        val popupFallbacks: Int = 0,
        /** Rises each time a settled Home press runs its Lock screen binding; the route locks or reports. */
        val lockRequests: Int = 0,
        /** Installs dismissed from the recently installed card, as stored; kept across a stop like the card above. */
        val dismissedRecentlyInstalled: Set<RecentlyInstalledKey> = emptySet(),
        /** Every recorded launch, decayed, highest first; feeds the suggestions and the usage sort (parity H5, L6). */
        val launchHistory: List<LaunchHistoryEntry> = emptyList(),
        /** Suggestions dismissed by the user, as stored; kept across a stop like the history above. */
        val dismissedSuggestions: Set<AppKey> = emptySet(),
        /** The private section's apps. Memory only; a stop or an unlock opens it again. */
        val privateExpanded: Boolean = true,
        /**
         * The rail teach hint's finished showings, as stored; kept across a stop like the dismissals
         * above. Null until the store answers, so a stale zero cannot flash the hint for a spent budget.
         */
        val railTeachTimesShown: Int? = null,
        /** The rail teach hint already played or was touched away this start; it may return on the next. */
        val railTeachDismissed: Boolean = false,
    ) {
        /** A sheet, popup or prompt over home: a Home press closes it before it runs any binding. */
        val coversHome: Boolean
            get() = sheet.entry != null ||
                homeMenuOpen ||
                cornerActionsOpen ||
                dast.coversHome ||
                movingBlock ||
                editingFavourites ||
                folderSheet != null ||
                rowPopup != null ||
                pausedPrompt != null ||
                breakerPause != null

        fun afterStop(returnToRest: Boolean = true) = LocalState(
            notHomeCardDismissed = notHomeCardDismissed,
            restRequests = if (returnToRest) restRequests + 1 else restRequests,
            searchRequests = searchRequests,
            popupFallbacks = popupFallbacks,
            lockRequests = lockRequests,
            dismissedRecentlyInstalled = dismissedRecentlyInstalled,
            launchHistory = launchHistory,
            dismissedSuggestions = dismissedSuggestions,
            railTeachTimesShown = railTeachTimesShown,
            dast = dast.afterStop(),
        )
    }
}

/**
 * App index spec rule 54: on Android 16+ the system's own flag decides and DastLauncher's switch is ignored; on
 * Android 15 the index's flag is only the placeholder the settings store was meant to fill, so the stored switch
 * decides here instead.
 */
private fun PrivateSpace.hiddenWhenLocked(ownSetting: Boolean): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
        isHiddenWhenLocked == true
    } else {
        ownSetting || isHiddenWhenLocked == true
    }

/**
 * Runs the binding a settled Home press resolved to, as far as home itself can: search and lock raise
 * their counters for the route to carry out, a bound app launches when it is still installed in its
 * profile, and every other action is left to the surface that owns it.
 */
private fun runBoundHomeAction(
    action: GestureAction,
    entries: List<AppEntry>,
    launch: (AppEntryId) -> Boolean,
    onOpenSearch: () -> Unit,
    onLockScreen: () -> Unit,
) {
    when (action) {
        GestureAction.OpenSearch -> onOpenSearch()

        GestureAction.LockScreen -> onLockScreen()

        is GestureAction.OpenApp -> {
            val entry = findBoundApp(entries, action)
            if (entry != null) launch(entry.id)
        }

        else -> Unit
    }
}

private const val NANOS_PER_MS = 1_000_000L

// An app opened from a row reaches the front well within this; a later stop (screen off, a notification) is not it.
private const val LAUNCH_STOP_WINDOW_MS = 5_000L

// The Home press that brings home back is delivered around its start; a later one is the user pressing Home again.
private const val RETURN_PRESS_WINDOW_MS = 1_000L

private fun monotonicMs(): Long = System.nanoTime() / NANOS_PER_MS
