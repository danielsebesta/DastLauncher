package dev.sebesta.dastlauncher.feature.home

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.core.common.DoNotDisturbSource
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.gestures.HomePressSituation
import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeBackground
import dev.sebesta.dastlauncher.core.model.ModeTriggers
import dev.sebesta.dastlauncher.core.model.NfcTapResult
import dev.sebesta.dastlauncher.core.model.PendingUndoAction
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.model.UndoAnnouncementKind
import dev.sebesta.dastlauncher.core.model.automation
import dev.sebesta.dastlauncher.core.model.selectedManualModeId
import dev.sebesta.dastlauncher.core.model.toModeEntryOrNull
import dev.sebesta.dastlauncher.core.model.undoRefusalOrNull
import dev.sebesta.dastlauncher.core.ui.modes.ModePreviewSource
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.AppShortcuts
import dev.sebesta.dastlauncher.data.apps.LabelSections
import dev.sebesta.dastlauncher.data.apps.PrivateSpaceActions
import dev.sebesta.dastlauncher.data.apps.ResolvedShortcut
import dev.sebesta.dastlauncher.data.apps.ShortcutIconSource
import dev.sebesta.dastlauncher.data.apps.ShortcutResolver
import dev.sebesta.dastlauncher.data.apps.ShortcutStartResult
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.apps.storedProfile
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackCatalog
import dev.sebesta.dastlauncher.data.icons.ShortcutPicture
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.library.PopupContentOverride
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ShortcutSnapshot
import dev.sebesta.dastlauncher.data.library.withDoNotDisturb
import dev.sebesta.dastlauncher.data.media.MediaPlaybackRepository
import dev.sebesta.dastlauncher.data.media.MusicAppRepository
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.chooseNoMode
import dev.sebesta.dastlauncher.data.usage.ResumedApps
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
import dev.sebesta.dastlauncher.feature.home.data.HomeFolderSource
import dev.sebesta.dastlauncher.feature.home.data.HomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.LibraryUndoRestore
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import dev.sebesta.dastlauncher.feature.home.data.favouriteRemovedAction
import dev.sebesta.dastlauncher.feature.home.data.favouriteRows
import dev.sebesta.dastlauncher.feature.home.data.homeListSections
import dev.sebesta.dastlauncher.feature.home.data.homeShortcuts
import dev.sebesta.dastlauncher.feature.home.data.iconChoiceId
import dev.sebesta.dastlauncher.feature.home.data.starredShortcutIds
import dev.sebesta.dastlauncher.feature.home.data.toFolderDeletedAction
import dev.sebesta.dastlauncher.feature.home.data.undoModeEntry
import dev.sebesta.dastlauncher.feature.home.data.workProfile
import dev.sebesta.dastlauncher.feature.home.gesture.HomePressDecider
import dev.sebesta.dastlauncher.feature.home.gesture.HomePressDecision
import dev.sebesta.dastlauncher.feature.home.gesture.dispatchHomeBoundGesture
import dev.sebesta.dastlauncher.feature.home.modes.ModeAnnouncementTracker
import dev.sebesta.dastlauncher.feature.home.modes.endsAt
import dev.sebesta.dastlauncher.feature.home.modes.isHeldModeTagRediscovery
import dev.sebesta.dastlauncher.feature.home.modes.isLeftBy
import dev.sebesta.dastlauncher.feature.home.modes.modeChangeForgetsReturnPosition
import dev.sebesta.dastlauncher.feature.home.modes.modeFavouriteEntries
import dev.sebesta.dastlauncher.feature.home.modes.modeHiddenExtra
import dev.sebesta.dastlauncher.feature.home.modes.spliceModeFavourites
import dev.sebesta.dastlauncher.feature.home.modes.withoutModeHidden
import dev.sebesta.dastlauncher.feature.home.popup.NotificationCommands
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupData
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupModel
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupSession
import dev.sebesta.dastlauncher.feature.home.popup.opensApp
import dev.sebesta.dastlauncher.feature.home.popup.toHomeRowPopup
import dev.sebesta.dastlauncher.feature.home.returning.ClosingApp
import dev.sebesta.dastlauncher.feature.home.returning.LaunchReturnPolicy
import dev.sebesta.dastlauncher.feature.home.returning.LaunchedApp
import dev.sebesta.dastlauncher.feature.home.returning.ReturnLayer
import dev.sebesta.dastlauncher.feature.home.suggestions.SuggestedAppsHolder
import dev.sebesta.dastlauncher.feature.home.suggestions.launchScores
import dev.sebesta.dastlauncher.feature.home.suggestions.suggestedApps
import dev.sebesta.dastlauncher.feature.home.ui.favouriteRowKey
import dev.sebesta.dastlauncher.feature.mediacard.MusicAppSuggestionEvent
import dev.sebesta.dastlauncher.feature.usagebreaker.PauseReason
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Normalizer
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

@HiltViewModel
@Suppress("TooManyFunctions", "LargeClass")
class HomeViewModel @Inject internal constructor(
    private val appIndex: AppIndexRepository,
    private val library: HomeLibrarySource,
    private val homeFolders: HomeFolderSource,
    preferencesSource: HomePreferencesSource,
    private val homeRoleRepository: HomeRoleRepository,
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
    private val mediaPlayback: MediaPlaybackRepository,
    private val suggestedAppsHolder: SuggestedAppsHolder,
    private val settings: SettingsRepository,
    private val iconChoices: PerAppIconChoiceRepository = IdleIconChoices,
    private val iconPacks: InstalledIconPackCatalog = IdleIconPacks,
    private val privateSpaceActions: PrivateSpaceActions = PrivateSpaceActions.None,
    private val dastButtonDevice: DastButtonDevice = IdleDastButtonDevice,
    private val shortcutResolver: ShortcutResolver = IdleShortcutResolver,
    private val labelSections: LabelSections = IdleLabelSections,
    @DefaultDispatcher private val derivationDispatcher: CoroutineDispatcher,
    private val undoAccessibility: UndoAccessibility = IdleUndoAccessibility,
    private val modesStore: ModesStore = IdleModesStore,
    private val modesOverride: ModesOverrideStore = IdleModesOverrideStore,
    private val doNotDisturb: DoNotDisturbSource = DoNotDisturbSource.AlwaysOff,
    private val returnPolicy: LaunchReturnPolicy = LaunchReturnPolicy(
        resumedApps = ResumedApps.None,
        elapsedClock = ::monotonicMs,
        wallClock = System::currentTimeMillis,
    ),
) : ViewModel() {
    private val local = MutableStateFlow(LocalState())
    private val storedIconChoices = MutableStateFlow<Map<AppEntryId, PerAppIconChoice>>(emptyMap())
    private val listedPacks = MutableStateFlow(ListedPacks())
    private val mediaPresenter = MediaCardPresenter()

    private val resolverEpoch = MutableStateFlow(0)

    private val mutableShortcutLook = MutableStateFlow(ShortcutLook(AppearanceSettings()))
    val shortcutLook: StateFlow<ShortcutLook> = mutableShortcutLook

    private val shortcutIconCache = ConcurrentHashMap<ShortcutIconCacheKey, ShortcutRowIcon>()

    private var stableCache: StableContent? = null
    private val stableCacheLock = Any()

    private val modeSnapshot = MutableStateFlow<ModeSnapshot?>(null)
    private val nfcActiveModeId = MutableStateFlow<String?>(null)
    private val modeTick = MutableStateFlow(0)
    private val modeAnnouncements = ModeAnnouncementTracker()

    private var lastModeTagId: String? = null
    private var lastModeTagAtMs: Long = 0L
    private var pendingModeTagId: String? = null
    private var modeAnnouncementSequence = 0

    private val rowPopups = RowPopupModel(
        data = rowPopupData,
        scope = viewModelScope,
        publish = { change -> local.update { it.copy(rowPopup = change(it.rowPopup)) } },
        onLaunch = { app ->
            folders.close()
            launches.launch(app, bounds = null)
        },
        onGone = ::sayUnavailable,
    )

    private val sheetCommands = NotificationCommands(
        source = rowPopupData.notifications,
        scope = viewModelScope,
        onReply = { key, status -> if (sheetShows(key)) sheet.setReply(key, status) },
        onPerformed = { key, actionId -> if (actionId == null || sheetShows(key)) sheet.setPerformed(key, actionId) },
    )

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
        .distinctUntilChanged()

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

    private val homePress = HomePressDecider(clock = ::monotonicMs)

    private val currentGestures = MutableStateFlow(GestureBindings.Defaults)
    private var inForeground = false
    private var columnAtRest = true
    private var appListOpen = false
    private var searchCovered = false

    private val libraryWrites = LibraryController(library, viewModelScope)

    private var pendingUndoKind: UndoAnnouncementKind? = null

    private val undoCoordinator = UndoCoordinator(
        port = LibraryUndoRestore(library, restoreSuggestion = suggestedAppsHolder::restore),
        shortcutPort = object : ShortcutUndoPort {
            override suspend fun restore(
                key: ShortcutKey,
                snapshot: ShortcutSnapshot,
            ): Boolean {
                val restored = library.restoreShortcut(snapshot)
                if (restored) reportShortcutPinned(key)
                return restored
            }

            override suspend fun committed(
                key: ShortcutKey,
                snapshot: ShortcutSnapshot,
            ) {
                reportShortcutPinned(key)
            }
        },
        clockMs = ::monotonicMs,
    )

    private fun showMessage(message: HomeMessage, transform: (LocalState) -> LocalState = { it }) {
        if (message !is HomeMessage.Undoable && pendingUndoKind != null) dismissPendingUndo()
        local.update { transform(it).copy(message = message) }
    }

    private fun sayUnavailable(entry: AppEntry) {
        if (entry.profileKind != ProfileKind.Private) showMessage(HomeMessage.AppUnavailable(entry.label))
    }

    private fun dismissPendingUndo() {
        if (pendingUndoKind == null) return
        pendingUndoKind = null
        clearVisibilityNotice()
        viewModelScope.launch { undoCoordinator.dismiss() }
    }

    private fun clearVisibilityNotice() {
        if (local.value.sheet.notice is OptionsNotice.VisibilityChanged) sheet.setNotice(null)
    }

    private suspend fun offerUndo(action: PendingUndoAction, label: String): Boolean =
        when (val outcome = undoCoordinator.offer(action, label, undoAccessibility.plan())) {
            is UndoOfferOutcome.Offered -> {
                pendingUndoKind = outcome.announcementKind
                if (outcome.announcementKind != UndoAnnouncementKind.AppHidden) clearVisibilityNotice()
                local.update { it.copy(message = outcome.toUndoableMessage()) }
                true
            }

            is UndoOfferOutcome.Refused -> false
        }

    private suspend fun offerShortcutUndo(
        key: ShortcutKey,
        snapshot: ShortcutSnapshot,
        removal: ShortcutRemovalKind,
        label: String,
        transform: (LocalState) -> LocalState,
    ): Boolean = when (
        val outcome = undoCoordinator.offerShortcut(key, snapshot, removal, label, undoAccessibility.plan())
    ) {
        is UndoOfferOutcome.Offered -> {
            pendingUndoKind = outcome.announcementKind
            clearVisibilityNotice()
            local.update { transform(it).copy(message = outcome.toUndoableMessage()) }
            true
        }

        is UndoOfferOutcome.Refused -> false
    }

    private fun UndoOfferOutcome.Offered.toUndoableMessage(): HomeMessage.Undoable =
        HomeMessage.Undoable(
            kind = announcementKind,
            label = label,
            plan = plan,
            deadlineElapsedMs = monotonicMs() + remainingMs,
            shortcutRemoval = shortcutRemoval,
        )

    private fun undoTapped() {
        if (pendingUndoKind == null) return
        pendingUndoKind = null
        clearVisibilityNotice()
        viewModelScope.launch {
            when (val outcome = undoCoordinator.undo()) {
                is UndoTapOutcome.Restored ->
                    showMessage(HomeMessage.UndoRestored(outcome.announcementKind, outcome.label))

                is UndoTapOutcome.RestoreFailed -> showMessage(HomeMessage.UndoFailed)

                UndoTapOutcome.Expired, UndoTapOutcome.NothingPending ->
                    local.update {
                        if (it.message is HomeMessage.Undoable) it.copy(message = null) else it
                    }
            }
        }
    }

    private fun moveFavourite(movedKey: String, anchorKey: String) {
        val rows = (uiState.value as? HomeUiState.Ready)?.favouriteRows ?: return
        libraryWrites.move(rows[movedKey] ?: return, rows[anchorKey] ?: return)
    }

    private fun removeFavouriteWithUndo(app: AppEntry) {
        viewModelScope.launch {
            val action = favouriteRemovedAction(
                app,
                library.favourites.first(),
                homeFolders.folders.first(),
            )
            if (!library.removeFavourite(app)) return@launch
            val offered = action?.let { offerUndo(it, app.label) } ?: false
            if (!offered) {
                showMessage(
                    HomeMessage.Announcement(UndoAnnouncementKind.FavouriteRemoved, app.label),
                )
            }
        }
    }

    private fun deleteFolderWithUndo(folderId: Long) {
        viewModelScope.launch {
            val folder = homeFolders.folders.first().firstOrNull { it.id == folderId }
            val action = folder?.toFolderDeletedAction(library.favourites.first())
            val deleted = folders.deleteNow(folderId)
            val offerable = action?.takeIf { it.undoRefusalOrNull() == null }
            if (deleted && folder != null && offerable != null) {
                offerUndo(offerable, folder.name)
            }
        }
    }

    init {
        viewModelScope.launch { appIndex.index.collect(rowPopups::onIndex) }
        viewModelScope.launch { settings.gestures.collect { currentGestures.value = it } }
        viewModelScope.launch {
            settings.appearance.map(::ShortcutLook).distinctUntilChanged().collect { look ->
                shortcutIconCache.clear()
                mutableShortcutLook.value = look
            }
        }
        viewModelScope.launch {
            shortcutResolver.changes.collect { packageName ->
                shortcutIconCache.keys.removeAll { it.key.packageName == packageName }
            }
        }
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
        viewModelScope.launch { collectModes() }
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
        viewModelScope.launch {
            var first = true
            homeRoleRepository.isHomeApp.distinctUntilChanged().collect { isHomeApp ->
                if (first) {
                    first = false
                } else {
                    if (!isHomeApp) dismissPendingUndo()
                    invalidateShortcuts()
                }
            }
        }
        viewModelScope.launch {
            var first = true
            appIndex.index
                .map { index -> index.profiles.map { profile -> profile.serial to profile.kind } }
                .distinctUntilChanged()
                .collect {
                    if (first) first = false else invalidateShortcuts()
                }
        }
    }

    private suspend fun collectModes() {
        combine(
            modesStore.modes.withDoNotDisturb(doNotDisturb.doNotDisturbOn),
            modesOverride.manualModeId,
            nfcActiveModeId,
            modesOverride.timerEndsAt,
            modeTick,
        ) { under, manualModeId, nfcId, timerEndsAt, _ ->
            ModeInputs(under.modes, manualModeId, nfcId, under.doNotDisturbOn, timerEndsAt)
        }
            .collect { inputs ->
                val now = LocalDateTime.now()
                val active = LauncherModes.active(
                    modes = inputs.modes.take(LauncherMode.MAX_MODES),
                    manualModeId = inputs.manualModeId,
                    tappedNfcTagId = inputs.modes
                        .firstOrNull { it.id == inputs.nfcActiveModeId }?.nfcTagId,
                    day = now.dayOfWeek.value,
                    minute = now.hour * MINUTES_PER_HOUR + now.minute,
                    doNotDisturbOn = inputs.doNotDisturbOn,
                )
                val previous = modeSnapshot.value
                undoCoordinator.onModeChanged(active)
                if (modeChangeForgetsReturnPosition(previous?.active, active)) {
                    pendingUndoKind = null
                    clearVisibilityNotice()
                    local.update {
                        if (it.message is HomeMessage.Undoable) it.copy(message = null) else it
                    }
                }
                if (previous?.active != active) local.update { it.copy(pendingModeChoice = null) }
                modeSnapshot.value =
                    ModeSnapshot(
                        inputs.modes,
                        inputs.manualModeId,
                        active,
                        active.endsAt(inputs.modes, now, inputs.timerEndsAt),
                        inputs.doNotDisturbOn,
                    )
                pendingModeTagId?.let { tagId ->
                    pendingModeTagId = null
                    onModeNfcTap(tagId, heldGuardAlreadyApplied = true)
                }
                modeAnnouncements.onApplied(active, foreground = inForeground)
                    ?.let(::announceMode)
            }
    }

    private fun announceMode(active: ActiveMode) {
        modeAnnouncementSequence++
        val announcement = ModeAnnouncement(modeAnnouncementSequence, active.mode?.name)
        local.update { it.copy(modeAnnouncement = announcement) }
    }

    private fun onModeEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.ModeSwitcherRequested -> {
                rowPopups.close()
                sheet.close()
                local.update {
                    it.copy(
                        modeSwitcherOpen = true,
                        homeMenuOpen = false,
                        folderSheet = null,
                        shortcutSheet = null,
                    )
                }
            }

            HomeEvent.ModeSwitcherDismissed -> {
                homePress.onUnsettled()
                local.update { it.copy(modeSwitcherOpen = false) }
            }

            is HomeEvent.ModeChosen -> onModeChosen(event)

            HomeEvent.ModeBoundaryReached -> {
                nfcActiveModeId.value = null
                modeTick.update { it + 1 }
            }

            is HomeEvent.ModeNfcTagTapped -> onModeNfcTap(event.tagId)

            else -> Unit
        }
    }

    private fun onModeChosen(choice: HomeEvent.ModeChosen) {
        val snapshot = modeSnapshot.value
        val modes = snapshot?.modes.orEmpty()
        if (choice.modeId != selectedManualModeId(modes, choice.modeId)) return
        val leaves = snapshot?.active?.isLeftBy(
            chosenModeId = choice.modeId,
            modes = modes,
            now = LocalDateTime.now(),
            doNotDisturbOn = snapshot.doNotDisturbOn,
        ) == true
        local.update {
            it.copy(
                modeSwitcherOpen = false,
                homeMenuOpen = false,
                pendingModeChoice = choice.takeIf { leaves },
            )
        }
        if (!leaves) applyModeChoice(choice)
    }

    private fun applyModeChoice(choice: HomeEvent.ModeChosen) {
        nfcActiveModeId.value = null
        viewModelScope.launch {
            val duration = choice.duration
            val modeId = choice.modeId
            if (duration != null && modeId != null) {
                modesOverride.startTimer(modeId, duration)
            } else if (modeId == LauncherModes.NO_MODE) {
                modesOverride.chooseNoMode(modeSnapshot.value?.modes.orEmpty())
            } else {
                modesOverride.setManualModeId(modeId)
            }
        }
    }

    private fun onModeNfcTap(tagId: String, heldGuardAlreadyApplied: Boolean = false) {
        if (!heldGuardAlreadyApplied) {
            val nowMs = monotonicMs()
            if (isHeldModeTagRediscovery(lastModeTagId, lastModeTagAtMs, tagId, nowMs)) return
            lastModeTagId = tagId
            lastModeTagAtMs = nowMs
        }
        val snapshot = modeSnapshot.value
        if (snapshot == null) {
            pendingModeTagId = tagId
            return
        }
        when (
            val result = ModeTriggers.onNfcTap(
                modes = snapshot.modes,
                manualModeId = snapshot.manualModeId,
                nfcActiveModeId = nfcActiveModeId.value,
                tappedTagId = tagId,
            )
        ) {
            is NfcTapResult.Activate -> {
                nfcActiveModeId.value = result.modeId
                if (snapshot.manualModeId == LauncherModes.NO_MODE) {
                    viewModelScope.launch { modesOverride.setManualModeId(null) }
                }
            }

            NfcTapResult.ReturnToAutomatic -> nfcActiveModeId.value = null

            is NfcTapResult.KeptManualPin -> showMessage(
                HomeMessage.ModeNotice(
                    HomeMessage.ModeNotice.Kind.KeptManualPin,
                    snapshot.modes.firstOrNull { it.id == result.modeId }?.name,
                ),
            )

            NfcTapResult.UnknownTag -> showMessage(
                HomeMessage.ModeNotice(HomeMessage.ModeNotice.Kind.UnknownTag),
            )
        }
    }

    private fun invalidateShortcuts() {
        shortcutResolver.invalidateAll()
        shortcutIconCache.clear()
        resolverEpoch.update { it + 1 }
    }

    suspend fun loadIconPackPreview(packageName: String) = iconPacks.previewIcon(packageName)

    suspend fun loadShortcutIcon(app: AppEntry, shortcutId: String, sizePx: Int) =
        rowPopupData.shortcuts.icon(app, shortcutId, sizePx)

    suspend fun loadShortcutRowIcon(shortcut: HomeShortcut, sizePx: Int): ShortcutRowIcon? {
        if (sizePx <= 0) return null
        val look = shortcutLook.value
        val cacheKey = ShortcutIconCacheKey(
            key = shortcut.key,
            sizePx = sizePx,
            look = look,
        )
        shortcutIconCache[cacheKey]?.let { return it }
        val densityDpi = (sizePx * DENSITY_DPI_PER_ROW_ICON).toInt().coerceAtLeast(1)
        val source = shortcutResolver.icon(
            shortcut.key,
            appIndex.index.value.profiles,
            densityDpi,
        ) ?: return null
        val resolved = withContext(derivationDispatcher) {
            ShortcutPicture.of(
                drawable = source.drawable,
                maskable = source.maskable,
                sizePx = sizePx,
                shape = look.shape,
                tweaks = look.tweaks,
                ownColours = look.ownColours,
            )?.let { ShortcutRowIcon(it.bitmap, it.themed, it.needsPlate, it.maskable) }
        }
        return resolved?.also { icon ->
            if (shortcutIconCache.size >= MAX_CACHED_SHORTCUT_ICONS) shortcutIconCache.clear()
            shortcutIconCache[cacheKey] = icon
        }
    }

    private val launches = LaunchCoordinator(
        appIndex = appIndex,
        launcher = appLauncher,
        usageBreaker = usageBreakerRepository,
        scope = viewModelScope,
        onUnavailable = { entry -> showMessage(HomeMessage.AppUnavailable(entry.label)) },
        onPausedAppTapped = { id -> local.update { it.copy(pausedPrompt = id) } },
        onBreakerPause = { entry, bounds ->
            local.update { it.copy(breakerPause = PendingBreakerPause(entry, bounds)) }
        },
        onStarted = { entry -> returnPolicy.onLaunched(entry.id.launchedApp(), shownLayer()) },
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
        background = derivationDispatcher,
        change = { transform -> local.update { it.copy(sheet = transform(it.sheet)) } },
        onUndoable = { action, label -> viewModelScope.launch { offerUndo(action, label) } },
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
                this@HomeViewModel.showMessage(message)
            }

            override fun launch(app: AppEntry) {
                launches.launch(app, bounds = null)
            }

            override fun closeOtherSheets() {
                rowPopups.close()
                sheet.close()
                local.update {
                    it.copy(
                        homeMenuOpen = false,
                        cornerActionsOpen = false,
                        folderSheet = null,
                        shortcutSheet = null,
                        modeSwitcherOpen = false,
                    )
                }
            }

            override fun unsettle() {
                homePress.onUnsettled()
            }
        },
    ).also { it.start() }

    init {
        viewModelScope.launch {
            var unlocked = false
            var lockSeen = false
            var known: AppIndex? = null
            appIndex.index.collect { index ->
                val before = known
                known = index
                val nowUnlocked = index.privateSpace?.isLocked == false
                if (nowUnlocked && !unlocked) local.update { it.copy(privateExpanded = true) }
                if (lockSeen && index.privateSpace?.isLocked == true && unlocked) dismissPendingUndo()
                if (index.privateSpace != null) lockSeen = true
                unlocked = nowUnlocked
                val open = local.value.sheet.entry ?: return@collect
                if (index.status == AppIndexStatus.Ready && index.entryOf(open) == null) {
                    sheet.close()
                    before?.entryOf(open)?.let(::sayUnavailable)
                }
            }
        }
    }

    private val folders: FolderCoordinator = FolderCoordinator(
        appIndex = appIndex,
        writes = FolderController(
            source = homeFolders,
            scope = viewModelScope,
            onGone = { id -> folders.gone(id) },
        ),
        launches = launches,
        appSheet = sheet,
        openFolder = { local.value.folderSheet },
        show = { id -> local.update { it.copy(folderSheet = id) } },
        shortcutMember = { id -> lastShortcuts.values.firstOrNull { it.stableKey == id } },
        launchShortcut = { shortcut -> launchShortcut(shortcut, bounds = null, from = ReturnLayer.Folder) },
        onDeleteFolder = ::deleteFolderWithUndo,
        onLaunchingMember = {
            rowPopups.close()
        },
        memberPopup = MemberPopupCalls(
            open = { app, row -> rowPopups.open(app, row) },
            fold = { rowPopups.close() },
        ),
        openShortcutSheet = { shortcut, folderId ->
            local.update {
                it.copy(
                    folderSheet = null,
                    shortcutSheet = OpenShortcutSheet(
                        shortcut.key,
                        ShortcutSheetOriginState.Folder(folderId),
                    ),
                )
            }
        },
    )

    @Volatile
    private var lastShortcuts: Map<ShortcutKey, HomeShortcut> = emptyMap()

    private val libraryRows = combine(
        library.favourites,
        homeFolders.folders,
        library.listedShortcuts,
        library.customLabels,
        ::LibraryRows,
    ).distinctUntilChanged()

    private val shortcutRows = combine(
        appIndex.index,
        libraryRows,
        storedIconChoices,
        shortcutResolver.changes.onStart { emit("") },
        resolverEpoch,
    ) { index, rows, iconChoices, _, _ ->
        if (index.status != AppIndexStatus.Ready) {
            emptyMap()
        } else {
            val keys = (
                rows.favourites.filterIsInstance<FavouriteItem.Shortcut>().map { it.key } +
                    rows.folders.flatMap { folder -> folder.members }
                        .filterIsInstance<FolderMember.Shortcut>().map { it.key } +
                    rows.listedShortcuts
                ).distinct()
            if (keys.isEmpty()) {
                emptyMap()
            } else {
                index.homeShortcuts(
                    resolved = shortcutResolver.resolve(keys, index.profiles),
                    customLabels = rows.customLabels,
                    listed = rows.listedShortcuts,
                    iconChoices = iconChoices,
                )
            }
        }
    }.onEach { shortcuts ->
        lastShortcuts = shortcuts
        local.update { if (it.shortcutSheet?.key in shortcuts.keys) it else it.copy(shortcutSheet = null) }
    }.flowOn(derivationDispatcher)

    private val sheetSwitches = combine(
        musicApps.markedPackages,
        usageBreakerRepository.flaggedApps,
        library.popupContent,
    ) { marked, flagged, popup -> SheetSwitches(marked, flagged, popup) }
        .distinctUntilChanged()

    private val contentRows = combine(
        libraryRows,
        sheetSwitches,
        shortcutRows,
        modeSnapshot,
        ::ContentRows,
    )

    private val content = combine(
        appIndex.index,
        contentRows,
        preferencesSource.preferences,
        homeRoleRepository.isHomeApp,
        notices,
    ) { index, rows, preferences, isHomeApp, notice ->
        val snapshot = rows.modeSnapshot
        when {
            snapshot == null -> HomeUiState.Loading
            index.status == AppIndexStatus.Loading -> HomeUiState.Loading
            index.status == AppIndexStatus.Unavailable -> HomeUiState.Unavailable
            else -> ready(index, rows, snapshot, preferences, isHomeApp, notice)
        }
    }.flowOn(derivationDispatcher)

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
            .flowOn(derivationDispatcher)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
                initialValue = HomeUiState.Loading,
            )

    @Suppress("CyclomaticComplexMethod")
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
                local.update { it.copy(shortcutSheet = null) }
                launches.launch(event.app, event.bounds)
            }

            is HomeEvent.ShortcutRowLaunchRequested -> launchShortcut(event.shortcut, event.bounds)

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

    private fun onRoutedEvent(event: HomeEvent) {
        if (onPromptEvent(event) || dast.onEvent(event) || onNoticeAndCardEvent(event)) return
        onSheetEvent(event)
    }

    private fun onNoticeAndCardEvent(event: HomeEvent): Boolean = when (event) {
        HomeEvent.ScreenLockUnavailable -> {
            showMessage(HomeMessage.ScreenLockUnavailable)
            true
        }

        HomeEvent.NotificationShadeUnavailable -> {
            showMessage(HomeMessage.NotificationShadeUnavailable)
            true
        }

        HomeEvent.QuickSettingsUnavailable -> {
            showMessage(HomeMessage.QuickSettingsUnavailable)
            true
        }

        HomeEvent.CameraUnavailable -> {
            showMessage(HomeMessage.CameraUnavailable)
            true
        }

        HomeEvent.MessageShown -> {
            if (local.value.message is HomeMessage.Undoable) dismissPendingUndo()
            local.update { it.copy(message = null) }
            true
        }

        HomeEvent.NotHomeCardDismissed -> {
            local.update { it.copy(notHomeCardDismissed = true) }
            true
        }

        is HomeEvent.SuggestionDismissed -> {
            viewModelScope.launch {
                val entry = event.app.undoModeEntry()
                if (suggestedAppsHolder.dismiss(event.app) && entry != null) {
                    offerUndo(PendingUndoAction.SuggestionDismissed(entry), event.app.label)
                }
            }
            true
        }

        is HomeEvent.MusicSuggestionEvent,
        is HomeEvent.MediaCardAction,
        -> onMediaCardEvent(event)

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
            mediaPlayback.onCardEvent(event.action, event.bounds)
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
            local.value.pendingModeChoice?.let { choice ->
                local.update { it.copy(pendingModeChoice = null) }
                applyModeChoice(choice)
            }
            local.value.breakerPause?.let { pending ->
                local.update { it.copy(breakerPause = null) }
                launches.launchNow(pending.entry, pending.bounds)
            }
            true
        }

        HomeEvent.UsageBreakerNotNow -> {
            homePress.onUnsettled()
            local.update { it.copy(breakerPause = null, pendingModeChoice = null) }
            true
        }

        else -> false
    }

    private fun onStarted() {
        inForeground = true
        modeTick.update { it + 1 }
        modeAnnouncements.onForeground()?.let(::announceMode)
        homePress.onUnsettled()
        start()
    }

    private fun onArrived() {
        val wasAway = returnPolicy.isAway
        val layer = returnPolicy.onResumed()
        if (wasAway && !layer.isKept && local.value.folderSheet != null) {
            local.update { it.afterStop(keepPlace = false) }
        }
    }

    private fun onStopped() {
        dismissPendingUndo()
        rowPopups.close()
        inForeground = false
        homePress.onUnsettled()
        sheet.cancelOpening()
        if (searchCovered) returnPolicy.forget()
        val keepPlace = returnPolicy.onLeft()
        local.update { it.afterStop(keepPlace = keepPlace) }
    }

    private fun onForegroundEvent(event: HomeEvent): Boolean = when (event) {
        HomeEvent.Started -> {
            onStarted()
            true
        }

        HomeEvent.Resumed -> {
            onArrived()
            true
        }

        HomeEvent.Stopped -> {
            onStopped()
            true
        }

        HomeEvent.ScreenTurnedOff -> {
            returnPolicy.forget()
            dismissPendingUndo()
            rowPopups.close()
            sheet.cancelOpening()
            local.update { it.afterStop(keepPlace = false) }
            true
        }

        HomeEvent.TouchEnded -> {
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

    private fun onLibraryEvent(event: HomeEvent): Boolean {
        when (event) {
            is HomeEvent.AddFavourite -> libraryWrites.addFavourite(event.app)

            is HomeEvent.RemoveFavourite -> removeFavouriteWithUndo(event.app)

            is HomeEvent.UntickFavourite -> libraryWrites.removeFavourite(event.app)

            is HomeEvent.Hide -> sheet.hide(event.app, event.level)

            is HomeEvent.Rename -> sheet.rename(event.app, event.label)

            is HomeEvent.ChangeAppIcon -> changeIcon(event)

            is HomeEvent.Reorder ->
                if (modeSnapshot.value?.active?.mode == null || local.value.editingFavourites) {
                    moveFavourite(event.movedKey, event.anchorKey)
                }

            HomeEvent.OptionsUndone -> when {
                local.value.sheet.notice == OptionsNotice.ShortcutUnpinned -> sheet.undoShortcutRemoval()
                pendingUndoKind == UndoAnnouncementKind.AppHidden -> undoTapped()
            }

            else -> return false
        }
        return true
    }

    @Suppress("CyclomaticComplexMethod", "LongMethod")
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

            is HomeEvent.ShortcutOptionsRequested -> {
                rowPopups.close()
                sheet.close()
                local.update {
                    it.copy(shortcutSheet = OpenShortcutSheet(event.shortcut.key, event.origin))
                }
            }

            HomeEvent.ShortcutOptionsDismissed -> {
                homePress.onUnsettled()
                local.update { it.copy(shortcutSheet = null) }
            }

            is HomeEvent.ShortcutSheetActionChosen -> onShortcutSheetAction(event.action)

            is HomeEvent.ShortcutRename -> local.value.shortcutSheet?.let { open ->
                viewModelScope.launch { library.renameShortcut(open.key, event.label) }
            }

            is HomeEvent.ShortcutChangeIcon -> local.value.shortcutSheet?.let { open ->
                changeShortcutIcon(open.key, event.choice)
            }

            is HomeEvent.ShortcutFolderMembershipChanged -> onShortcutFolderMembership(event)

            is HomeEvent.ShortcutFolderCreated -> local.value.shortcutSheet?.let { open ->
                if (event.name.isNotBlank()) {
                    viewModelScope.launch {
                        if (homeFolders.createFolder(event.name, open.key)) reportShortcutPinned(open.key)
                    }
                }
            }

            HomeEvent.UndoTapped -> undoTapped()

            HomeEvent.HomeMenuRequested,
            HomeEvent.HomeMenuDismissed,
            HomeEvent.OpenAppListRequested,
            HomeEvent.EditFavouritesRequested,
            HomeEvent.EditFavouritesDismissed,
            -> onHomeMenuEvent(event)

            HomeEvent.ModeSwitcherRequested,
            HomeEvent.ModeSwitcherDismissed,
            is HomeEvent.ModeChosen,
            HomeEvent.ModeBoundaryReached,
            is HomeEvent.ModeNfcTagTapped,
            -> onModeEvent(event)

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

    private fun launchShortcut(
        shortcut: HomeShortcut,
        bounds: SourceBounds?,
        from: ReturnLayer = shownLayer(),
    ) {
        if (shortcut.isProfilePaused) {
            showMessage(HomeMessage.ShortcutPaused(shortcut.label))
            return
        }
        viewModelScope.launch {
            when (val result = shortcutResolver.start(shortcut.key, appIndex.index.value.profiles, bounds)) {
                ShortcutStartResult.Started -> {
                    rowPopups.close()
                    sheet.close()
                    if (from != ReturnLayer.Folder) folders.close()
                    local.update { it.copy(shortcutSheet = null) }
                    returnPolicy.onLaunched(shortcut.launchedApp(), from)
                }

                is ShortcutStartResult.Disabled ->
                    showMessage(HomeMessage.ShortcutDisabled(result.message))

                ShortcutStartResult.Missing ->
                    showMessage(HomeMessage.ShortcutUnavailable(shortcut.label))

                ShortcutStartResult.Refused -> showMessage(HomeMessage.ShortcutRefused)
            }
        }
    }

    private fun onShortcutSheetAction(action: ShortcutSheetActionName) {
        val open = local.value.shortcutSheet ?: return
        when (action) {
            ShortcutSheetActionName.OpenOwnerSheet -> {
                val owner = currentShortcut(open.key)?.ownerEntry ?: return
                local.update { it.copy(shortcutSheet = null, folderSheet = null) }
                sheet.open(owner)
            }

            ShortcutSheetActionName.AddToFavourites -> viewModelScope.launch {
                if (library.addShortcutFavourite(open.key)) {
                    reportShortcutPinned(open.key)
                    val label = currentShortcut(open.key)?.label ?: open.key.packageName
                    showMessage(HomeMessage.ShortcutAddedToFavourites(label)) {
                        it.copy(shortcutSheet = null)
                    }
                }
            }

            ShortcutSheetActionName.RemoveFromFolder -> {
                val folderId = (open.origin as? ShortcutSheetOriginState.Folder)?.folderId ?: return
                removeShortcut(open.key, Removal.FromFolder(folderId))
            }

            ShortcutSheetActionName.RemoveFromFavourites ->
                removeShortcut(open.key, Removal.FromFavourites)

            ShortcutSheetActionName.RemoveFromList -> removeShortcut(open.key, Removal.FromList)
        }
    }

    private sealed interface Removal {
        data object FromFavourites : Removal
        data object FromList : Removal
        data class FromFolder(val folderId: Long) : Removal
    }

    @Suppress("CyclomaticComplexMethod")
    private fun removeShortcut(key: ShortcutKey, removal: Removal) {
        val shortcut = currentShortcut(key)
        viewModelScope.launch {
            val snapshot = library.snapshotShortcut(key)
            val removed = when (removal) {
                Removal.FromFavourites -> library.removeShortcutFavourite(key)
                Removal.FromList -> library.removeListedShortcut(key)
                is Removal.FromFolder -> homeFolders.removeMember(removal.folderId, key)
            }
            if (!removed) return@launch
            val label = shortcut?.label ?: key.packageName
            val offered = snapshot?.let { taken ->
                offerShortcutUndo(
                    key = key,
                    snapshot = taken,
                    removal = when (removal) {
                        Removal.FromFavourites ->
                            ShortcutRemovalKind.FromFavourites(listed = shortcut?.isListed == true)

                        Removal.FromList -> ShortcutRemovalKind.FromList

                        is Removal.FromFolder -> ShortcutRemovalKind.FromFolder
                    },
                    label = label,
                ) { it.copy(shortcutSheet = null) }
            } ?: false
            if (!offered) {
                reportShortcutPinned(key)
                showMessage(
                    when (removal) {
                        Removal.FromFavourites -> HomeMessage.ShortcutRemovedFromFavourites(
                            label,
                            listed = shortcut?.isListed == true,
                        )

                        Removal.FromList -> HomeMessage.ShortcutRemovedFromList(label)

                        is Removal.FromFolder -> HomeMessage.ShortcutRemovedFromFolder(label)
                    },
                ) { it.copy(shortcutSheet = null) }
            }
        }
    }

    private fun onShortcutFolderMembership(event: HomeEvent.ShortcutFolderMembershipChanged) {
        val open = local.value.shortcutSheet ?: return
        viewModelScope.launch {
            val changed = if (event.member) {
                homeFolders.addMember(event.folderId, open.key)
            } else {
                homeFolders.removeMember(event.folderId, open.key)
            }
            if (changed) reportShortcutPinned(open.key)
        }
    }

    private suspend fun reportShortcutPinned(key: ShortcutKey) {
        val pins = shortcutPins ?: return
        val profileKind = currentShortcut(key)?.profileKind
            ?: appIndex.index.value.profiles.firstOrNull { profile ->
                profile.kind.storedProfile() == key.profile
            }?.kind
            ?: return
        pins.reportPinnedSet(key, profileKind, appIndex.index.value.profiles)
    }

    private fun currentShortcut(key: ShortcutKey): HomeShortcut? {
        val ready = uiState.value as? HomeUiState.Ready ?: return null
        ready.shortcutSheet?.shortcut?.takeIf { it.key == key }?.let { return it }
        ready.favouriteItems.filterIsInstance<HomeFavourite.Shortcut>()
            .firstOrNull { it.shortcut.key == key }?.let { return it.shortcut }
        return ready.sections.asSequence()
            .flatMap { section -> section.rows.asSequence() }
            .filterIsInstance<HomeListRow.Shortcut>()
            .firstOrNull { it.shortcut.key == key }?.shortcut
    }

    private fun onHomeMenuEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.HomeMenuRequested -> {
                rowPopups.close()
                sheet.close()
                local.update { it.copy(homeMenuOpen = true, folderSheet = null, shortcutSheet = null) }
            }

            HomeEvent.HomeMenuDismissed -> {
                homePress.onUnsettled()
                local.update { it.copy(homeMenuOpen = false) }
            }

            HomeEvent.OpenAppListRequested -> local.update { it.copy(homeMenuOpen = false) }

            HomeEvent.EditFavouritesRequested -> {
                rowPopups.close()
                sheet.close()
                local.update {
                    it.copy(
                        editingFavourites = true,
                        homeMenuOpen = false,
                        folderSheet = null,
                        shortcutSheet = null,
                        restRequests = it.restRequests + 1,
                    )
                }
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
                    it.copy(cornerActionsOpen = true, homeMenuOpen = false, folderSheet = null, shortcutSheet = null)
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
                local.update {
                    it.copy(movingBlock = true, homeMenuOpen = false, folderSheet = null, shortcutSheet = null)
                }
            }

            HomeBlockEvent.Done -> {
                homePress.onUnsettled()
                local.update { it.copy(movingBlock = false) }
            }

            is HomeBlockEvent.Moved -> viewModelScope.launch { settings.setHomeBlockOffset(event.offsetDp) }

            HomeBlockEvent.Reset -> viewModelScope.launch {
                settings.setHomeBlockOffset(LauncherSettingsStore.DEFAULT_HOME_BLOCK_OFFSET_DP)
            }
        }
    }

    private fun sheetCards(): List<RowNotification> =
        (uiState.value as? HomeUiState.Ready)?.optionsFor?.content?.activeNotifications.orEmpty()

    private fun sheetShows(key: String): Boolean = sheetCards().any { it.key == key }

    private fun onAppSheetNotificationEvent(event: AppPopupEvent) {
        when (event) {
            is AppPopupEvent.Snooze -> rowPopupData.notifications.snooze(event.key, event.duration)

            is AppPopupEvent.RuleChanged -> rowPopupData.notifications.changeRule(event.change)

            is AppPopupEvent.OpenNotification -> {
                val app = (uiState.value as? HomeUiState.Ready)?.optionsFor?.app
                if (!rowPopupData.notifications.open(event.key) && app != null) launches.launch(app, bounds = null)
                sheet.close()
            }

            is AppPopupEvent.NotificationAction -> {
                when {
                    !sheetCommands.perform(event) -> sheet.setNotice(OptionsNotice.ActionFailed)
                    sheetCards().opensApp(event) -> sheet.close()
                }
            }

            is AppPopupEvent.ReplyNotification -> sheetCommands.reply(event)

            is AppPopupEvent.DismissNotification -> rowPopupData.notifications.dismiss(event.key)

            is AppPopupEvent.ClearNotifications -> rowPopupData.notifications.dismissAll(event.keys)

            else -> Unit
        }
    }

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

    fun screenTimeIntent(app: AppEntry): Intent? = screenTime.screenTimeScreen(app.id.packageName)

    fun usageAccessIntent(): Intent = screenTime.usageAccessSettings()

    private fun start() {
        appIndex.refresh()
        notificationAccess.refresh()
        notificationAccess.rebind()
        mediaPlayback.refresh()
        dast.refresh()
    }

    @Suppress("LongMethod")
    private fun ready(
        index: AppIndex,
        rows: ContentRows,
        snapshot: ModeSnapshot,
        preferences: HomePreferences,
        isHomeApp: Boolean,
        notice: NoticeState,
    ): HomeUiState.Ready {
        val local = notice.local
        val stable = stableContent(index, rows, preferences, local, snapshot.active.mode)
        val activeMode = snapshot.active.mode
        return HomeUiState.Ready(
            favouriteItems = stable.shownFavourites(editing = local.editingFavourites),
            sections = stable.sections,
            suggestedApps = stable.suggestedApps,
            workApps = stable.workApps,
            privateSpace = stable.privateSpace,
            privateSection = PrivateSectionState(local.privateExpanded, privateSpaceActions.offersSettings),
            preferences = preferences,
            notifications = if (notice.accessGranted) notice.notifications else emptyMap(),
            notificationAccessGranted = notice.accessGranted,
            showNotHomeCard = !isHomeApp && !local.notHomeCardDismissed,
            optionsFor = openOptions(
                index = index,
                favourites = stable.favourites,
                isHomeApp = isHomeApp,
                local = local,
                rows = rows,
                notice = notice,
                suggestedIds = stable.suggestedIds,
            ),
            shortcutSheet = local.shortcutSheet?.let { open ->
                rows.shortcuts[open.key]?.let { shortcut ->
                    ShortcutSheetState(
                        shortcut = shortcut,
                        isFavourite = rows.library.favourites.any {
                            it is FavouriteItem.Shortcut && it.key == open.key
                        },
                        origin = open.origin,
                        folders = rows.library.folders.map { folder ->
                            ShortcutFolderOption(
                                id = folder.id,
                                name = folder.name,
                                isMember = folder.members.any {
                                    it is FolderMember.Shortcut && it.key == open.key
                                },
                            )
                        },
                        iconPicker = shortcutIconPickerModel(
                            key = shortcut.key,
                            profiles = index.profiles,
                            choices = notice.iconChoices,
                            packs = notice.iconPacks.packs,
                            drawableNames = notice.iconPacks.drawableNames,
                        ),
                    )
                }
            },
            homeMenuOpen = local.homeMenuOpen,
            cornerActionsOpen = local.cornerActionsOpen,
            dastButton = dastButtonOf(stable.entries, preferences, local),
            dastChooserOpen = local.dast.chooserOpen && preferences.dastButton.enabled,
            movingBlock = local.movingBlock,
            editingFavourites = local.editingFavourites,
            folderSheet = local.folderSheet?.let { id ->
                rows.library.folders.firstOrNull { it.id == id }
                    ?.let { index.toFolderSheet(it, RowNotifications(notice.notifications), rows.shortcuts) }
            },
            folderApps = index.appsForFolder(local.folderSheet),
            rowPopup = local.rowPopup?.let {
                index.rowPopupOf(it, isHomeApp, preferences.thumbSide, rows.switches.popupContent)
            },
            pausedPrompt = local.pausedPrompt?.let { id -> index.entryOf(id)?.takeIf { it.isProfilePaused } },
            breakerPause = local.pauseIn(index, activeMode),
            message = local.message,
            restRequests = local.restRequests,
            homePressRequest = local.homePressRequest,
            lockRequests = local.lockRequests,
            underlyingFavouriteItems = stable.underlyingFavouriteItems,
            favouriteRows = stable.favouriteRows,
            modeSwitcher = ModeSwitcherState(
                modes = snapshot.modes.map { mode ->
                    ModeOption(mode.id, mode.name, mode.takeIf { local.modeSwitcherOpen })
                },
                previewSource = stable.previewSource(local.modeSwitcherOpen, preferences),
                automation = snapshot.modes.automation(),
                manualModeId = selectedManualModeId(snapshot.modes, snapshot.manualModeId),
                background = activeMode.backgroundOrWallpaper(),
                activeModeId = activeMode?.id,
                activeModeName = activeMode?.name,
                activeActivation = snapshot.active.activation,
                activeEndsAt = snapshot.endsAt,
                open = local.modeSwitcherOpen,
            ),
            modeAnnouncement = local.modeAnnouncement,
        )
    }

    private fun stableContent(
        index: AppIndex,
        rows: ContentRows,
        preferences: HomePreferences,
        local: LocalState,
        mode: LauncherMode?,
    ): StableContent = synchronized(stableCacheLock) {
        stableCache?.takeIf {
            it.matches(index, rows.library, rows.shortcuts, preferences, local, mode)
        }
            ?: deriveStableContent(index, rows, preferences, local, mode)
                .also { stableCache = it }
    }

    private fun deriveStableContent(
        index: AppIndex,
        rows: ContentRows,
        preferences: HomePreferences,
        local: LocalState,
        mode: LauncherMode?,
    ): StableContent {
        val entries = index.entries
        val shownRows = index.favouriteRows(rows.library.favourites, rows.library.folders, rows.shortcuts)
        val underlyingFavouriteItems = shownRows.map { it.first }
        val favourites = underlyingFavouriteItems.filterIsInstance<HomeFavourite.App>().map { it.entry }
        val modeApps = modeFavouriteEntries(entries, favourites, mode)
        val favouriteItems = if (mode == null) {
            underlyingFavouriteItems
        } else {
            spliceModeFavourites(underlyingFavouriteItems, modeApps.map(HomeFavourite::App)) { it is HomeFavourite.App }
        }
        val hiddenExtra = modeHiddenExtra(entries, mode)
        val suggestions = suggestionsOf(entries, favouriteItems, local, preferences).withoutModeHidden(hiddenExtra)
        return StableContent(
            index = index,
            library = rows.library,
            shortcuts = rows.shortcuts,
            sortWithinSectionByUsage = preferences.sortWithinSectionByUsage,
            showSuggestions = preferences.showSuggestions,
            privateSpaceHideWhenLocked = preferences.privateSpaceHideWhenLocked,
            launchHistory = local.launchHistory,
            dismissedSuggestions = local.dismissedSuggestions,
            mode = mode,
            entries = entries,
            favouriteItems = favouriteItems,
            underlyingFavouriteItems = underlyingFavouriteItems,
            favouriteRows = shownRows.associate { (favourite, row) -> favouriteRowKey(favourite) to row },
            favourites = favourites,
            sections = index.homeListSections(
                listedShortcuts = rows.library.listedShortcuts.mapNotNull { rows.shortcuts[it] },
                labelSections = labelSections,
                sortByUsage = preferences.sortWithinSectionByUsage,
                scores = if (preferences.sortWithinSectionByUsage) {
                    launchScores(local.launchHistory)
                } else {
                    emptyMap()
                },
                modeHiddenExtra = hiddenExtra,
            ),
            suggestedApps = suggestions,
            suggestedIds = suggestions.mapTo(mutableSetOf()) { it.id },
            workApps = index.workProfile()?.let { WorkApps(it.isPaused, canPause = index.canPauseProfiles) },
            privateSpace = index.privateSpace?.takeUnless { space ->
                space.isLocked && space.hiddenWhenLocked(preferences.privateSpaceHideWhenLocked)
            },
        )
    }

    private class StableContent(
        val index: AppIndex,
        val library: LibraryRows,
        val shortcuts: Map<ShortcutKey, HomeShortcut>,
        val sortWithinSectionByUsage: Boolean,
        val showSuggestions: Boolean,
        val privateSpaceHideWhenLocked: Boolean,
        val launchHistory: List<LaunchHistoryEntry>,
        val dismissedSuggestions: Set<AppKey>,
        val mode: LauncherMode?,
        val entries: List<AppEntry>,
        val favouriteItems: List<HomeFavourite>,
        val underlyingFavouriteItems: List<HomeFavourite>,
        val favouriteRows: Map<String, FavouriteItem>,
        val favourites: List<AppEntry>,
        val sections: List<HomeSection>,
        val suggestedApps: List<AppEntry>,
        val suggestedIds: Set<AppEntryId>,
        val workApps: WorkApps?,
        val privateSpace: PrivateSpace?,
    ) {
        fun previewSource(open: Boolean, preferences: HomePreferences): ModePreviewSource? =
            if (open) {
                ModePreviewSource(
                    entries = entries,
                    favourites = favourites.mapNotNull { it.toModeEntryOrNull() },
                    showLabels = preferences.showFavouriteLabels,
                    dimPercent = preferences.homeDimPercent,
                )
            } else {
                null
            }

        fun shownFavourites(editing: Boolean): List<HomeFavourite> =
            if (editing) underlyingFavouriteItems else favouriteItems

        fun matches(
            index: AppIndex,
            library: LibraryRows,
            shortcuts: Map<ShortcutKey, HomeShortcut>,
            preferences: HomePreferences,
            local: LocalState,
            mode: LauncherMode?,
        ): Boolean = this.index === index &&
            this.library === library &&
            this.shortcuts === shortcuts &&
            sortWithinSectionByUsage == preferences.sortWithinSectionByUsage &&
            showSuggestions == preferences.showSuggestions &&
            privateSpaceHideWhenLocked == preferences.privateSpaceHideWhenLocked &&
            launchHistory === local.launchHistory &&
            dismissedSuggestions === local.dismissedSuggestions &&
            this.mode == mode
    }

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

    fun installPrivateApps(host: Context) {
        val space = appIndex.index.value.privateSpace?.takeUnless { it.isLocked } ?: return
        privateSpaceActions.installApps(host, space.serial)
    }

    fun openPrivateSpaceSettings(host: Context) {
        if (!privateSpaceActions.offersSettings) return
        if (appIndex.index.value.privateSpace?.isLocked != false) return
        privateSpaceActions.openSettings(host)
    }

    private data class LibraryRows(
        val favourites: List<FavouriteItem>,
        val folders: List<Folder>,
        val listedShortcuts: List<ShortcutKey>,
        val customLabels: List<CustomLabel>,
    )

    private data class SheetSwitches(
        val musicPackages: Set<String>,
        val flagged: Set<AppEntryId>,
        val popupContent: List<PopupContentOverride>,
    )

    private data class ContentRows(
        val library: LibraryRows,
        val switches: SheetSwitches,
        val shortcuts: Map<ShortcutKey, HomeShortcut>,
        val modeSnapshot: ModeSnapshot?,
    )

    private data class ModeSnapshot(
        val modes: List<LauncherMode>,
        val manualModeId: String?,
        val active: ActiveMode,
        val endsAt: Long?,
        val doNotDisturbOn: Boolean,
    )

    private data class ModeInputs(
        val modes: List<LauncherMode>,
        val manualModeId: String?,
        val nfcActiveModeId: String?,
        val doNotDisturbOn: Boolean,
        val timerEndsAt: Long?,
    )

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
        pinnedShortcutIds = starredShortcutIds(
            this,
            rows.library.favourites,
            rows.library.folders,
            rows.library.listedShortcuts,
        ),
        screenTime = local.sheet.screenTime,
        replies = local.sheet.replies,
        isMusicApp = id.packageName in rows.switches.musicPackages,
        pauseBeforeOpening = id in rows.switches.flagged,
        popupContent = rows.switches.popupContent.choiceFor(this),
        isSuggestion = id in suggestedIds,
    ).copy(activeNotifications = notice.sheetNotifications, performed = local.sheet.performed)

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

    private fun changeShortcutIcon(key: ShortcutKey, choice: PerAppIconChoice) {
        val id = key.iconChoiceId(appIndex.index.value.profiles) ?: return
        viewModelScope.launch {
            when (choice) {
                PerAppIconChoice.Automatic -> iconChoices.clearChoice(id)
                else -> iconChoices.setChoice(id, choice)
            }
        }
    }

    private data class PendingBreakerPause(
        val entry: AppEntry,
        val bounds: SourceBounds?,
    )

    private fun shownLayer(): ReturnLayer = when {
        local.value.folderSheet != null -> ReturnLayer.Folder
        appListOpen -> ReturnLayer.AppList
        columnAtRest -> ReturnLayer.Home
        else -> ReturnLayer.ScrolledHome
    }

    private fun AppEntryId.launchedApp() = LaunchedApp(packageName, profileSerial, activityName)

    private fun HomeShortcut.launchedApp() = LaunchedApp(key.packageName, ownerEntry?.id?.profileSerial)

    private fun hasOwnIcon(app: ClosingApp): Boolean =
        appIndex.index.value.entryOf(AppEntryId(app.packageName, app.activityName, app.profileSerial)) != null

    val isAtRest: Boolean
        get() = !local.value.coversHome && !searchCovered && columnAtRest && !appListOpen

    internal fun returnLayer(): ReturnLayer = returnPolicy.layer

    internal fun onHomePressed(closing: ClosingApp? = null) {
        if (returnPolicy.onHomeIntent(closing, ::hasOwnIcon).isKept) return
        val situation = when {
            !isAtRest -> HomePressSituation.OverlayOpen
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
                        shortcutSheet = null,
                        modeSwitcherOpen = false,
                        breakerPause = null,
                        pendingModeChoice = null,
                        restRequests = it.restRequests + 1,
                    )
                }
            }

            HomePressDecision.ShowHomeAtRest ->
                local.update { it.copy(restRequests = it.restRequests + 1) }

            is HomePressDecision.Run -> runHomePressEvent(decision.event)
        }
    }

    private fun runHomePressEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.BoundAppRequested, HomeEvent.LockScreenRequested, HomeEvent.HomeMenuRequested -> onEvent(event)

            else -> local.update {
                it.copy(homePressRequest = HomePressRequest(it.homePressRequest.sequence + 1, event))
            }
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
        val homeMenuOpen: Boolean = false,
        val cornerActionsOpen: Boolean = false,
        val dast: DastLocal = DastLocal(),
        val movingBlock: Boolean = false,
        val editingFavourites: Boolean = false,
        val folderSheet: Long? = null,
        val shortcutSheet: OpenShortcutSheet? = null,
        val rowPopup: RowPopupSession? = null,
        val pausedPrompt: AppEntryId? = null,
        val breakerPause: PendingBreakerPause? = null,
        val pendingModeChoice: HomeEvent.ModeChosen? = null,
        val message: HomeMessage? = null,
        val notHomeCardDismissed: Boolean = false,
        val restRequests: Int = 0,
        val homePressRequest: HomePressRequest = HomePressRequest(),
        val lockRequests: Int = 0,
        val launchHistory: List<LaunchHistoryEntry> = emptyList(),
        val dismissedSuggestions: Set<AppKey> = emptySet(),
        val privateExpanded: Boolean = true,
        val modeSwitcherOpen: Boolean = false,
        val modeAnnouncement: ModeAnnouncement? = null,
    ) {
        val coversHome: Boolean
            get() = sheet.entry != null ||
                homeMenuOpen ||
                cornerActionsOpen ||
                dast.coversHome ||
                movingBlock ||
                editingFavourites ||
                folderSheet != null ||
                shortcutSheet != null ||
                rowPopup != null ||
                pausedPrompt != null ||
                breakerPause != null ||
                pendingModeChoice != null ||
                modeSwitcherOpen

        fun pauseIn(index: AppIndex, activeMode: LauncherMode?): BreakerPause? =
            if (pendingModeChoice != null && activeMode != null) {
                BreakerPause(activeMode.name, PauseReason.LeaveMode)
            } else {
                breakerPause?.let { pending -> index.entryOf(pending.entry.id)?.let { BreakerPause(it.label) } }
            }

        fun afterStop(keepPlace: Boolean = false) = LocalState(
            folderSheet = if (keepPlace) folderSheet else null,
            notHomeCardDismissed = notHomeCardDismissed,
            restRequests = if (keepPlace) restRequests else restRequests + 1,
            homePressRequest = homePressRequest,
            lockRequests = lockRequests,
            launchHistory = launchHistory,
            dismissedSuggestions = dismissedSuggestions,
            modeAnnouncement = modeAnnouncement,
            dast = dast.afterStop(),
        )
    }
}

private fun PrivateSpace.hiddenWhenLocked(ownSetting: Boolean): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
        isHiddenWhenLocked == true
    } else {
        ownSetting || isHiddenWhenLocked == true
    }

private fun LauncherMode?.backgroundOrWallpaper() = this?.background ?: ModeBackground.Wallpaper

private const val NANOS_PER_MS = 1_000_000L

private fun monotonicMs(): Long = System.nanoTime() / NANOS_PER_MS

private data class OpenShortcutSheet(
    val key: ShortcutKey,
    val origin: ShortcutSheetOriginState,
)

private object IdleShortcutResolver : ShortcutResolver {
    override val changes: Flow<String> = emptyFlow()

    override suspend fun resolve(
        keys: Collection<ShortcutKey>,
        profiles: List<AppProfile>,
    ): Map<ShortcutKey, ResolvedShortcut> = keys.associateWith { key ->
        ResolvedShortcut(
            key = key,
            label = key.packageName,
            ownerLabel = null,
            activityName = null,
            profileKind = ProfileKind.Personal,
            profileSerial = null,
            state = ResolvedShortcut.State.Unavailable,
        )
    }

    override suspend fun icon(
        key: ShortcutKey,
        profiles: List<AppProfile>,
        densityDpi: Int,
    ): ShortcutIconSource? = null

    override suspend fun start(
        key: ShortcutKey,
        profiles: List<AppProfile>,
        sourceBounds: SourceBounds?,
    ): ShortcutStartResult = ShortcutStartResult.Refused

    override fun invalidateAll() = Unit
}

private object IdleLabelSections : LabelSections {
    override fun sectionOf(label: String): String {
        val firstLetter = label.firstOrNull()?.takeIf(Char::isLetter) ?: return "#"
        val decomposed = Normalizer.normalize(firstLetter.toString(), Normalizer.Form.NFD)
        return decomposed.firstOrNull(Char::isLetter)?.uppercaseChar()?.toString() ?: "#"
    }

    override fun compare(first: String, second: String): Int {
        val bySection = sectionOrder(sectionOf(first)).compareTo(sectionOrder(sectionOf(second)))
        return if (bySection != 0) bySection else first.compareTo(second, ignoreCase = true)
    }

    private fun sectionOrder(section: String): Int = if (section == "#") Int.MAX_VALUE else section.first().code
}

private const val MINUTES_PER_HOUR = 60

private object IdleModesStore : ModesStore {
    override val modes: Flow<List<LauncherMode>> = flowOf(emptyList())

    override suspend fun replaceAll(next: List<LauncherMode>): List<LauncherMode> = next
}

private object IdleModesOverrideStore : ModesOverrideStore {
    override val manualModeId: Flow<String?> = flowOf(null)

    override suspend fun setManualModeId(modeId: String?) = Unit
}

private const val DENSITY_DPI_PER_ROW_ICON = 4f

private const val MAX_CACHED_SHORTCUT_ICONS = 256

private data class ShortcutIconCacheKey(
    val key: ShortcutKey,
    val sizePx: Int,
    val look: ShortcutLook,
)
