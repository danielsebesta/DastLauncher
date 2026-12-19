package dev.sebesta.dastlauncher.feature.home

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.gestures.HomePressSituation
import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeTriggers
import dev.sebesta.dastlauncher.core.model.NfcTapResult
import dev.sebesta.dastlauncher.core.model.PendingUndoAction
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.model.UndoAnnouncementKind
import dev.sebesta.dastlauncher.core.model.undoRefusalOrNull
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.AppShortcuts
import dev.sebesta.dastlauncher.data.apps.LabelSections
import dev.sebesta.dastlauncher.data.apps.PrivateSpaceActions
import dev.sebesta.dastlauncher.data.apps.ResolvedShortcut
import dev.sebesta.dastlauncher.data.apps.ShortcutResolver
import dev.sebesta.dastlauncher.data.apps.ShortcutStartResult
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.apps.storedProfile
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackCatalog
import dev.sebesta.dastlauncher.data.icons.ThemedIconGlyph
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
import dev.sebesta.dastlauncher.data.media.MediaPlaybackRepository
import dev.sebesta.dastlauncher.data.media.MusicAppRepository
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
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
import dev.sebesta.dastlauncher.feature.home.data.LibraryUndoRestore
import dev.sebesta.dastlauncher.feature.home.data.RAIL_TEACH_MAX_SHOWINGS
import dev.sebesta.dastlauncher.feature.home.data.RailTeachStore
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import dev.sebesta.dastlauncher.feature.home.data.dastLauncherSection
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import dev.sebesta.dastlauncher.feature.home.data.favouriteRemovedAction
import dev.sebesta.dastlauncher.feature.home.data.favouriteRows
import dev.sebesta.dastlauncher.feature.home.data.homeListSections
import dev.sebesta.dastlauncher.feature.home.data.homeShortcuts
import dev.sebesta.dastlauncher.feature.home.data.pinnedShortcutIds
import dev.sebesta.dastlauncher.feature.home.data.toFolderDeletedAction
import dev.sebesta.dastlauncher.feature.home.data.workProfile
import dev.sebesta.dastlauncher.feature.home.gesture.HomePressDecider
import dev.sebesta.dastlauncher.feature.home.gesture.HomePressDecision
import dev.sebesta.dastlauncher.feature.home.gesture.dispatchHomeBoundGesture
import dev.sebesta.dastlauncher.feature.home.gesture.findBoundApp
import dev.sebesta.dastlauncher.feature.home.modes.ModeAnnouncementTracker
import dev.sebesta.dastlauncher.feature.home.modes.isHeldModeTagRediscovery
import dev.sebesta.dastlauncher.feature.home.modes.modeChangeForgetsReturnPosition
import dev.sebesta.dastlauncher.feature.home.modes.modeFavouriteEntries
import dev.sebesta.dastlauncher.feature.home.modes.modeHiddenExtra
import dev.sebesta.dastlauncher.feature.home.modes.selectedSwitcherModeId
import dev.sebesta.dastlauncher.feature.home.modes.spliceModeFavourites
import dev.sebesta.dastlauncher.feature.home.modes.withoutModeHidden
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
import dev.sebesta.dastlauncher.feature.home.ui.favouriteRowKey
import dev.sebesta.dastlauncher.feature.mediacard.MusicAppSuggestionEvent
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
import kotlinx.coroutines.yield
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
    private val recentlyInstalledHolder: RecentlyInstalledHolder,
    private val mediaPlayback: MediaPlaybackRepository,
    private val suggestedAppsHolder: SuggestedAppsHolder,
    private val settings: SettingsRepository,
    private val iconChoices: PerAppIconChoiceRepository = IdleIconChoices,
    private val iconPacks: InstalledIconPackCatalog = IdleIconPacks,
    private val privateSpaceActions: PrivateSpaceActions = PrivateSpaceActions.None,
    private val railTeachStore: RailTeachStore = IdleRailTeachStore,
    private val dastButtonDevice: DastButtonDevice = IdleDastButtonDevice,
    /** Resolves listed and pinned shortcuts by package, id and profile (app-popup rule 28). */
    private val shortcutResolver: ShortcutResolver = IdleShortcutResolver,
    /** The index's own collation, so a listed shortcut files and sorts beside the apps. */
    private val labelSections: LabelSections = IdleLabelSections,
    /** Runs the content derivation below, so ~500 entries are not re-sorted and re-sectioned on the main thread. */
    @DefaultDispatcher private val derivationDispatcher: CoroutineDispatcher,
    /** Read at each undo offer, never cached: TalkBack can start mid-session (wiring A4). */
    private val undoAccessibility: UndoAccessibility = IdleUndoAccessibility,
    /** The user's modes (Room, codec boundary: Private Space never stored). */
    private val modesStore: ModesStore = IdleModesStore,
    /** The manual mode pin; null is Automatic and the pin is never backed up (D10). */
    private val modesOverride: ModesOverrideStore = IdleModesOverrideStore,
) : ViewModel() {
    private val local = MutableStateFlow(LocalState())
    private val storedIconChoices = MutableStateFlow<Map<AppEntryId, PerAppIconChoice>>(emptyMap())
    private val listedPacks = MutableStateFlow(ListedPacks())
    private val mediaPresenter = MediaCardPresenter()

    /**
     * Rises when the resolver's cache was dropped for a reason its own change flow does not name (the
     * home role or the profile set changed), so the shortcut rows re-resolve instead of keeping an
     * "unavailable" answer the system would no longer give.
     */
    private val resolverEpoch = MutableStateFlow(0)

    /** The appearance a shortcut icon is drawn under: themed switch, tweaks and icon shape. */
    private val appearance = MutableStateFlow(AppearanceSettings())

    /**
     * Shortcut row icons already resolved, in memory only: a work shortcut's picture must not
     * outlive its profile, and nothing here is written to disk. Dropped per package when the
     * resolver reports its shortcuts changed, and whole when the resolver cache is dropped or the
     * icon appearance changes, so a row never keeps a picture the system or the settings replaced.
     */
    private val shortcutIconCache = ConcurrentHashMap<ShortcutIconCacheKey, ShortcutRowIcon>()

    /** The last stable derivation and the exact inputs it was derived from; see [stableContent]. */
    private var stableCache: StableContent? = null
    private val stableCacheLock = Any()

    /*
     * Modes on home (D5-D10). The resolved snapshot is applied only after the
     * undo coordinator has committed any pending undo for a mode-id change,
     * so the overlay never renders over a snapshot whose positions refer to
     * the pre-mode list. Null until the first resolve: home stays Loading
     * rather than flashing the un-overlaid favourites and mode-hidden apps.
     * The NFC-active mode is memory only; a reboot returns to schedule/manual.
     */
    private val modeSnapshot = MutableStateFlow<ModeSnapshot?>(null)
    private val nfcActiveModeId = MutableStateFlow<String?>(null)
    private val modeTick = MutableStateFlow(0)
    private val modeAnnouncements = ModeAnnouncementTracker()

    // Held-tag guard mirroring the lifecycle machine, plus a tag tapped before the first modes
    // resolve: both memory-only, the tag id is never stored or logged.
    private var lastModeTagId: String? = null
    private var lastModeTagAtMs: Long = 0L
    private var pendingModeTagId: String? = null
    private var modeAnnouncementSequence = 0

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

    /*
     * The one undo slot (queue points 71-72/82, wiring A4): folder delete, hide, favourite remove
     * and shortcut removal all offer through this coordinator, so no two snapshots can restore
     * positions into a list the other changed. [pendingUndoKind] mirrors what the slot holds for
     * the message funnel and the app sheet's Undo button; the coordinator stays the authority on
     * the deadline and on commit-exactly-once. Shortcut restore and commit both re-report the
     * complete pinned set (rule 51), which is why a removal no longer reports at write time when
     * its offer is accepted.
     */
    private var pendingUndoKind: UndoAnnouncementKind? = null

    private val undoCoordinator = UndoCoordinator(
        port = LibraryUndoRestore(library),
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

    /**
     * Every snackbar message goes through here, so a plain message replacing an undo offer
     * commits that offer instead of silently dropping its snapshot. An [HomeMessage.Undoable]
     * itself is set by the offer paths, which have already committed whatever it replaced.
     */
    private fun showMessage(message: HomeMessage, transform: (LocalState) -> LocalState = { it }) {
        if (message !is HomeMessage.Undoable && pendingUndoKind != null) dismissPendingUndo()
        local.update { transform(it).copy(message = message) }
    }

    /** Commits the pending undo now: swipe, timeout, replacement, lock, home-role loss, stop. */
    private fun dismissPendingUndo() {
        if (pendingUndoKind == null) return
        pendingUndoKind = null
        clearVisibilityNotice()
        viewModelScope.launch { undoCoordinator.dismiss() }
    }

    /** The app sheet's visibility notice announces a hide; it must not outlive that hide's undo. */
    private fun clearVisibilityNotice() {
        if (local.value.sheet.notice is OptionsNotice.VisibilityChanged) sheet.setNotice(null)
    }

    /**
     * Offers a model action whose write has already landed. True when the snackbar now offers
     * Undo; false when the offer was refused (Private Space, invalid snapshot), in which case any
     * earlier pending undo and its message stand untouched and the caller keeps its plain flow.
     */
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

    /** The shortcut shape of the same slot; [transform] runs with the message either way. */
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

    /** Undo tapped, in the snackbar or the app sheet: one restore path for both surfaces. */
    private fun undoTapped() {
        if (pendingUndoKind == null) return
        pendingUndoKind = null
        clearVisibilityNotice()
        viewModelScope.launch {
            when (val outcome = undoCoordinator.undo()) {
                is UndoTapOutcome.Restored ->
                    showMessage(HomeMessage.UndoRestored(outcome.announcementKind, outcome.label))

                is UndoTapOutcome.RestoreFailed -> showMessage(HomeMessage.UndoFailed)

                // A late tap committed instead of restoring; nothing to announce either way.
                UndoTapOutcome.Expired, UndoTapOutcome.NothingPending ->
                    local.update {
                        if (it.message is HomeMessage.Undoable) it.copy(message = null) else it
                    }
            }
        }
    }

    /** The keys name rows on screen; the store is told which stored rows those are. */
    private fun moveFavourite(movedKey: String, anchorKey: String) {
        val rows = (uiState.value as? HomeUiState.Ready)?.favouriteRows ?: return
        libraryWrites.move(rows[movedKey] ?: return, rows[anchorKey] ?: return)
    }

    /** Capture, write, then offer only on success: a favourite row back at its old slot. */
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

    /**
     * Capture, write, then offer only on success. A snapshot the slot would refuse — a private
     * member, which can only be a stale row — is known before the write, and the confirmation
     * the user already gave in the sheet stands with no snackbar after it.
     */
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
            settings.appearance.collect { next ->
                val current = appearance.value
                if (next.themedIcons != current.themedIcons ||
                    next.iconTweaks != current.iconTweaks ||
                    next.iconShape != current.iconShape
                ) {
                    shortcutIconCache.clear()
                }
                appearance.value = next
            }
        }
        viewModelScope.launch {
            shortcutResolver.changes.collect { packageName ->
                shortcutIconCache.keys.removeAll { it.key.packageName == packageName }
            }
        }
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
        // A cached "unavailable" must not outlive the home role or the profile set that caused it:
        // either changing drops the resolver cache and re-resolves the rows (app-popup rule 50).
        viewModelScope.launch {
            var first = true
            homeRoleRepository.isHomeApp.distinctUntilChanged().collect { isHomeApp ->
                if (first) {
                    first = false
                } else {
                    // Losing the home role ends any undo offer with the surface that made it.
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

    /**
     * Resolves the active mode whenever modes, the pin, the NFC state or the
     * clock tick change — home start and the boundary alarm tick, never
     * polling. Order on a mode-id change is the spec's: undo commits first
     * (D7, id change only; activation-only moves no row), then the overlay
     * applies, then TalkBack hears it once.
     */
    private suspend fun collectModes() {
        combine(
            modesStore.modes,
            modesOverride.manualModeId,
            nfcActiveModeId,
            modeTick,
        ) { modes, manualModeId, nfcId, _ -> ModeInputs(modes, manualModeId, nfcId) }
            .collect { inputs ->
                val now = LocalDateTime.now()
                val active = LauncherModes.active(
                    modes = inputs.modes.take(LauncherMode.MAX_MODES),
                    manualModeId = inputs.manualModeId,
                    tappedNfcTagId = inputs.modes
                        .firstOrNull { it.id == inputs.nfcActiveModeId }?.nfcTagId,
                    day = now.dayOfWeek.value,
                    minute = now.hour * MINUTES_PER_HOUR + now.minute,
                )
                val previous = modeSnapshot.value
                undoCoordinator.onModeChanged(active)
                if (modeChangeForgetsReturnPosition(previous?.active, active)) {
                    // The coordinator committed the pending undo; mirror it so
                    // no stale Undo snackbar or sheet notice outlives the mode.
                    pendingUndoKind = null
                    clearVisibilityNotice()
                    local.update {
                        if (it.message is HomeMessage.Undoable) it.copy(message = null) else it
                    }
                    // Return-to-position forget (queue item 17) belongs exactly here, after the undo
                    // commit and before the snapshot below publishes the overlay: the remembered launch
                    // position refers to the pre-mode rows. The #436 coordinator is not in this base
                    // yet, so this is the insertion point, not a call - when it lands, add its field
                    // beside the other coordinators and one line here:
                    //     returnPositions.invalidate()
                    // (ReturnPositionCoordinator.invalidate, the same forget search and a profile
                    // change already use there.) Do not yank the column to rest here: forgetting only
                    // means a later return restores nothing and home settles as it normally does.
                }
                modeSnapshot.value = ModeSnapshot(inputs.modes, inputs.manualModeId, active)
                // A tag tapped while home was still Loading resolves now that modes exist, exactly as
                // the lifecycle controller resolved it then; without this the overlay and the
                // wallpaper would disagree until the next tap, which would then invert them.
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

    /** Switcher, boundary and NFC events (D8-D10, D13). */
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

            is HomeEvent.ModeChosen -> {
                val modes = modeSnapshot.value?.modes.orEmpty()
                // An id naming no mode is ignored, never pinned blindly.
                if (event.modeId != null && modes.none { it.id == event.modeId }) return
                // Choosing Automatic or a pin ends any NFC activation, so
                // unpinning later cannot resurrect a stale tag tap.
                nfcActiveModeId.value = null
                local.update { it.copy(modeSwitcherOpen = false, homeMenuOpen = false) }
                viewModelScope.launch { modesOverride.setManualModeId(event.modeId) }
            }

            HomeEvent.ModeBoundaryReached -> {
                // A boundary (or clock/timezone change, which the host reports the same way) ends any
                // NFC activation and re-derives from pin + schedule (D13), mirroring the lifecycle
                // machine that owns the alarm and wallpaper. A manual pin is stored separately and
                // survives, so re-resolving still honours it.
                nfcActiveModeId.value = null
                modeTick.update { it + 1 }
            }

            is HomeEvent.ModeNfcTagTapped -> onModeNfcTap(event.tagId)

            else -> Unit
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
            is NfcTapResult.Activate -> nfcActiveModeId.value = result.modeId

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

    /** The representative icon of an installed pack, for the icon picker's rows. */
    suspend fun loadIconPackPreview(packageName: String) = iconPacks.previewIcon(packageName)

    /** A shortcut's own icon for the Row popup and the App sheet, from the shortcut repository's memory cache. */
    suspend fun loadShortcutIcon(app: AppEntry, shortcutId: String, sizePx: Int) =
        rowPopupData.shortcuts.icon(app, shortcutId, sizePx)

    /**
     * A shortcut row's own icon at [sizePx], unbadged (the row draws its profile badge), or null for
     * the letter plate. With themed icons on, the picture is the themed glyph an app row would get:
     * the monochrome layer when the icon has one, else a glyph cut out of the colour icon when
     * derived glyphs are on, else the colour icon itself, never tinted as if it were monochrome.
     * The density asked of the system is the one that makes a row icon [sizePx] across, so the
     * bitmap is neither upscaled nor needlessly large. Resolved icons are cached in memory; see
     * [shortcutIconCache] for what drops them.
     */
    suspend fun loadShortcutRowIcon(shortcut: HomeShortcut, sizePx: Int): ShortcutRowIcon? {
        if (sizePx <= 0) return null
        val current = appearance.value
        val cacheKey = ShortcutIconCacheKey(
            key = shortcut.key,
            sizePx = sizePx,
            themedIcons = current.themedIcons,
            deriveGlyph = current.iconTweaks.deriveGlyph,
            contrastPercent = current.iconTweaks.contrastPercent,
            iconShape = current.iconShape,
        )
        shortcutIconCache[cacheKey]?.let { return it }
        val densityDpi = (sizePx * DENSITY_DPI_PER_ROW_ICON).toInt().coerceAtLeast(1)
        val drawable = shortcutResolver.icon(
            shortcut.key,
            appIndex.index.value.profiles,
            densityDpi,
        ) ?: return null
        val resolved = withContext(derivationDispatcher) {
            val glyph = if (current.themedIcons) {
                ThemedIconGlyph.of(drawable, sizePx, current.iconShape, current.iconTweaks)
            } else {
                null
            }
            if (glyph != null) {
                ShortcutRowIcon(glyph, themed = true)
            } else {
                val bitmap = createBitmap(sizePx, sizePx)
                drawable.setBounds(0, 0, sizePx, sizePx)
                drawable.draw(Canvas(bitmap))
                ShortcutRowIcon(bitmap, themed = false)
            }
        }
        if (shortcutIconCache.size >= MAX_CACHED_SHORTCUT_ICONS) shortcutIconCache.clear()
        shortcutIconCache[cacheKey] = resolved
        return resolved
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
        // A lock drops the open sheet's shortcuts at once (rule 64). An unlock opens the section expanded (rule 52).
        viewModelScope.launch {
            var unlocked = false
            var lockSeen = false
            appIndex.index.collect { index ->
                val nowUnlocked = index.privateSpace?.isLocked == false
                if (nowUnlocked && !unlocked) local.update { it.copy(privateExpanded = true) }
                // Locking Private Space commits any pending undo: its snapshot names rows the
                // locked surface no longer shows, and must not be restorable from behind the lock.
                if (lockSeen && index.privateSpace?.isLocked == true && unlocked) dismissPendingUndo()
                if (index.privateSpace != null) lockSeen = true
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
        shortcutMember = { id -> lastShortcuts.values.firstOrNull { it.stableKey == id } },
        launchShortcut = { shortcut -> launchShortcut(shortcut, bounds = null) },
        onDeleteFolder = ::deleteFolderWithUndo,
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

    /** Last resolved shortcut rows, for folder-sheet members that are in no other row. */
    @Volatile
    private var lastShortcuts: Map<ShortcutKey, HomeShortcut> = emptyMap()

    private val libraryRows = combine(
        library.favourites,
        homeFolders.folders,
        library.listedShortcuts,
        library.customLabels,
        ::LibraryRows,
    ).distinctUntilChanged()

    /**
     * Every stored shortcut that has a row, resolved off the main thread: favourites, folder members
     * and the listed registry, distinct by stored key. A resolver change for any package, or an epoch
     * rise after an invalidation, re-resolves the same keys; the cache makes unchanged ones cheap.
     * While the index is not ready there are no profiles to ask in, so there are no shortcut rows,
     * exactly as there are no app rows.
     */
    private val shortcutRows = combine(
        appIndex.index,
        libraryRows,
        shortcutResolver.changes.onStart { emit("") },
        resolverEpoch,
    ) { index, rows, _, _ ->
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
                )
            }
        }
    }.onEach { lastShortcuts = it }.flowOn(derivationDispatcher)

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
            // No overlay resolved yet: Loading, never a flash of the
            // un-overlaid home with mode-hidden apps visible.
            snapshot == null -> HomeUiState.Loading

            index.status == AppIndexStatus.Loading -> HomeUiState.Loading

            index.status == AppIndexStatus.Unavailable -> HomeUiState.Unavailable

            else -> ready(index, rows, snapshot, preferences, isHomeApp, notice)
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
                rowLaunchAtMs = monotonicMs()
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
            // The snackbar is gone — timed out, swiped or dismissed — so its Undo commits now
            // instead of the snapshot being silently dropped. An Undo tap never lands here: the
            // screen reports it as UndoTapped and the restored announcement replaces the message.
            if (local.value.message is HomeMessage.Undoable) dismissPendingUndo()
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
            // Re-evaluate the schedule on arrival (no polling), and speak a
            // mode change that happened while home was hidden, once.
            modeTick.update { it + 1 }
            modeAnnouncements.onForeground()?.let(::announceMode)
            homePress.onUnsettled()
            start()
            true
        }

        HomeEvent.Stopped -> {
            // A snapshot must not outlive the surface that offered it.
            dismissPendingUndo()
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

            is HomeEvent.RemoveFavourite -> removeFavouriteWithUndo(event.app)

            is HomeEvent.Hide -> sheet.hide(event.app, event.level)

            is HomeEvent.Rename -> sheet.rename(event.app, event.label)

            is HomeEvent.ChangeAppIcon -> changeIcon(event)

            // A column drag under a mode overlay would move underlying rows
            // by overlaid positions, so it is refused and springs back; the
            // Edit favourites sheet is the honest path to the underlying list.
            is HomeEvent.Reorder ->
                if (modeSnapshot.value?.active?.mode == null) {
                    moveFavourite(event.movedKey, event.anchorKey)
                }

            is HomeEvent.EditFavouritesMove -> moveFavourite(event.movedKey, event.anchorKey)

            HomeEvent.OptionsUndone ->
                // The sheet's Undo answers only its own hide; anything else pending is the
                // snackbar's to offer, and an unpin notice has no undo at all.
                if (pendingUndoKind == UndoAnnouncementKind.AppHidden) undoTapped()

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

    /**
     * A tap on a shortcut row (app-popup rules 16, 27 and 50): a paused profile is explained, never
     * started; a disabled shortcut shows its app's message; a missing one says so; a refusal offers
     * the home role. Only a start that the system accepted closes the sheets and keeps the column.
     */
    private fun launchShortcut(shortcut: HomeShortcut, bounds: SourceBounds?) {
        if (shortcut.isProfilePaused) {
            showMessage(HomeMessage.ShortcutPaused(shortcut.label))
            return
        }
        viewModelScope.launch {
            when (val result = shortcutResolver.start(shortcut.key, appIndex.index.value.profiles, bounds)) {
                ShortcutStartResult.Started -> {
                    rowPopups.close()
                    sheet.close()
                    folders.close()
                    local.update { it.copy(shortcutSheet = null) }
                    rowLaunchAtMs = monotonicMs()
                }

                is ShortcutStartResult.Disabled ->
                    showMessage(HomeMessage.ShortcutDisabled(result.message))

                ShortcutStartResult.Missing ->
                    showMessage(HomeMessage.ShortcutUnavailable(shortcut.label))

                ShortcutStartResult.Refused -> showMessage(HomeMessage.ShortcutRefused)
            }
        }
    }

    /** One Shortcut sheet action (app-popup rule 27). Rename and Folder are pages of the sheet itself. */
    private fun onShortcutSheetAction(action: ShortcutSheetActionName) {
        val open = local.value.shortcutSheet ?: return
        when (action) {
            ShortcutSheetActionName.Rename, ShortcutSheetActionName.Folder -> Unit

            ShortcutSheetActionName.OpenOwnerSheet -> {
                // The row as home last resolved it carries the owning entry; without one the action
                // was not offered, so there is nothing to open.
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

    /**
     * A removal and its Undo (app-popup rules 14, 27 and 28): the snapshot is taken before the
     * write and offered into the one undo slot, whose restore puts back the listed record, the
     * favourite and folder positions and the custom label. The complete pinned set is reported
     * when the slot resolves — restore or commit, exactly once (rule 51) — or at once here when
     * there is no snapshot to offer or the offer is refused, keeping the plain message.
     */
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
            // Folder membership is part of the pinned set, so it is reported whole (rule 51).
            if (changed) reportShortcutPinned(open.key)
        }
    }

    /** Reports the complete pinned set of [key]'s package and profile, when the pins are wired. */
    private suspend fun reportShortcutPinned(key: ShortcutKey) {
        val pins = shortcutPins ?: return
        val profileKind = currentShortcut(key)?.profileKind
            ?: appIndex.index.value.profiles.firstOrNull { profile ->
                profile.kind.storedProfile() == key.profile
            }?.kind
            ?: return
        pins.reportPinnedSet(key, profileKind, appIndex.index.value.profiles)
    }

    /**
     * The shortcut row as the current state shows it, wherever it sits. The sheet's actions read the
     * label and the listed flag from here rather than from the tap that opened the sheet, so a rename
     * or a removal elsewhere cannot leave them stale.
     */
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

            // Column actions: dismiss the menu; HomeContent jumps / returns to favourites.
            HomeEvent.OpenAppListRequested -> local.update { it.copy(homeMenuOpen = false) }

            HomeEvent.EditFavouritesRequested -> {
                rowPopups.close()
                sheet.close()
                local.update {
                    it.copy(editingFavourites = true, homeMenuOpen = false, folderSheet = null, shortcutSheet = null)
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
        // The expensive half (favourites, sections over every entry, suggestions, recents) depends only on
        // the index, the library and a few stored lists. A notification, a sheet, a message or a counter
        // changing must not re-derive it: the combine above emits for all of those alike.
        val stable = stableContent(index, rows, preferences, local, snapshot.active.mode)
        val activeMode = snapshot.active.mode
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
                // The sheet toggle reads and writes the underlying rows, even
                // while the block shows the mode's list.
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
            underlyingFavouriteItems = stable.underlyingFavouriteItems,
            favouriteRows = stable.favouriteRows,
            modeSwitcher = ModeSwitcherState(
                modes = snapshot.modes.map { ModeOption(it.id, it.name) },
                manualModeId = selectedSwitcherModeId(snapshot.modes, snapshot.manualModeId),
                activeModeId = activeMode?.id,
                activeModeName = activeMode?.name,
                activeActivation = snapshot.active.activation,
                open = local.modeSwitcherOpen,
            ),
            modeAnnouncement = local.modeAnnouncement,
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
        mode: LauncherMode?,
    ): StableContent = synchronized(stableCacheLock) {
        val firstRunAtMillis = appIndex.firstRunAtMillis
        stableCache?.takeIf {
            it.matches(index, rows.library, rows.shortcuts, preferences, local, firstRunAtMillis, mode)
        }
            ?: deriveStableContent(index, rows, preferences, local, firstRunAtMillis, mode)
                .also { stableCache = it }
    }

    private fun deriveStableContent(
        index: AppIndex,
        rows: ContentRows,
        preferences: HomePreferences,
        local: LocalState,
        firstRunAtMillis: Long,
        mode: LauncherMode?,
    ): StableContent {
        // AppIndex.entries flat-maps every section on each read; read it once for all four consumers.
        val entries = index.entries
        // Lossless overlay (D5/D6): stored rows are never rewritten. The block shows the mode's apps
        // spliced into the user's app slots, folder and shortcut rows stay, and the list hides
        // mode-hidden apps additively. Suggestions and recents honour the same hidden set, so a
        // mode-hidden app cannot resurface above the block.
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
        val recentApps = recentApps(entries, modeApps, local, firstRunAtMillis).withoutModeHidden(hiddenExtra)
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
            dismissedRecentlyInstalled = local.dismissedRecentlyInstalled,
            firstRunAtMillis = firstRunAtMillis,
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
                // Only read when the usage sort is on; building the score map otherwise is pure waste.
                scores = if (preferences.sortWithinSectionByUsage) {
                    launchScores(local.launchHistory)
                } else {
                    emptyMap()
                },
                modeHiddenExtra = hiddenExtra,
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
        val shortcuts: Map<ShortcutKey, HomeShortcut>,
        val sortWithinSectionByUsage: Boolean,
        val showSuggestions: Boolean,
        val privateSpaceHideWhenLocked: Boolean,
        val launchHistory: List<LaunchHistoryEntry>,
        val dismissedSuggestions: Set<AppKey>,
        val dismissedRecentlyInstalled: Set<RecentlyInstalledKey>,
        val firstRunAtMillis: Long,
        val mode: LauncherMode?,
        val entries: List<AppEntry>,
        val favouriteItems: List<HomeFavourite>,
        val underlyingFavouriteItems: List<HomeFavourite>,
        val favouriteRows: Map<String, FavouriteItem>,
        val favourites: List<AppEntry>,
        val sections: List<HomeSection>,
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
            shortcuts: Map<ShortcutKey, HomeShortcut>,
            preferences: HomePreferences,
            local: LocalState,
            firstRunAtMillis: Long,
            mode: LauncherMode?,
        ): Boolean = this.index === index &&
            this.library === library &&
            this.shortcuts === shortcuts &&
            sortWithinSectionByUsage == preferences.sortWithinSectionByUsage &&
            showSuggestions == preferences.showSuggestions &&
            privateSpaceHideWhenLocked == preferences.privateSpaceHideWhenLocked &&
            launchHistory === local.launchHistory &&
            dismissedSuggestions === local.dismissedSuggestions &&
            dismissedRecentlyInstalled === local.dismissedRecentlyInstalled &&
            this.firstRunAtMillis == firstRunAtMillis &&
            this.mode == mode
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
    private data class LibraryRows(
        val favourites: List<FavouriteItem>,
        val folders: List<Folder>,
        val listedShortcuts: List<ShortcutKey>,
        val customLabels: List<CustomLabel>,
    )

    /** The marked music packages, the flagged entries and the popup-content overrides the sheet draws from. */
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

    /** Modes, pin and the resolved active mode, applied after the undo commit. */
    private data class ModeSnapshot(
        val modes: List<LauncherMode>,
        val manualModeId: String?,
        val active: ActiveMode,
    )

    private data class ModeInputs(
        val modes: List<LauncherMode>,
        val manualModeId: String?,
        val nfcActiveModeId: String?,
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
        pinnedShortcutIds = pinnedShortcutIds(
            this,
            rows.library.favourites,
            rows.library.folders,
            rows.library.listedShortcuts,
        ),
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
                        shortcutSheet = null,
                        modeSwitcherOpen = false,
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
        /** The Shortcut sheet's shortcut and where it was opened from; null while it is closed. */
        val shortcutSheet: OpenShortcutSheet? = null,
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
        /** The mode switcher radio sheet is open over home. */
        val modeSwitcherOpen: Boolean = false,
        /** The last mode announcement for the live region; kept across a stop. */
        val modeAnnouncement: ModeAnnouncement? = null,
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
                shortcutSheet != null ||
                rowPopup != null ||
                pausedPrompt != null ||
                breakerPause != null ||
                modeSwitcherOpen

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
            modeAnnouncement = modeAnnouncement,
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

/** The open Shortcut sheet: which shortcut, and where it was opened from. */
private data class OpenShortcutSheet(
    val key: ShortcutKey,
    val origin: ShortcutSheetOriginState,
)

/**
 * No resolver wired (previews and tests that do not exercise shortcuts): every shortcut is
 * unavailable rather than guessed at, and nothing starts.
 */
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
    ): Drawable? = null

    override suspend fun start(
        key: ShortcutKey,
        profiles: List<AppProfile>,
        sourceBounds: SourceBounds?,
    ): ShortcutStartResult = ShortcutStartResult.Refused

    override fun invalidateAll() = Unit
}

/** No collation wired: labels file under their first letter, "#" last, as the index files symbols. */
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

/** No modes wired (previews and tests that do not exercise modes): automatic, no rows. */
private object IdleModesStore : ModesStore {
    override val modes: Flow<List<LauncherMode>> = flowOf(emptyList())

    override suspend fun replaceAll(next: List<LauncherMode>): List<LauncherMode> = next
}

private object IdleModesOverrideStore : ModesOverrideStore {
    override val manualModeId: Flow<String?> = flowOf(null)

    override suspend fun setManualModeId(modeId: String?) = Unit
}

// A 40 dp row icon at 160 dpi is 40 px, so the density that renders it at a given pixel size is
// four times that size.
private const val DENSITY_DPI_PER_ROW_ICON = 4f

// Listed and pinned shortcuts are a handful of rows; the cap only stops a pathological registry
// from holding bitmaps without bound. Clearing whole is fine: rows re-ask and the resolver caches.
private const val MAX_CACHED_SHORTCUT_ICONS = 256

/** What a cached shortcut icon was resolved under; any of it changing is a different picture. */
private data class ShortcutIconCacheKey(
    val key: ShortcutKey,
    val sizePx: Int,
    val themedIcons: Boolean,
    val deriveGlyph: Boolean,
    val contrastPercent: Int,
    val iconShape: AppIconShape,
)
