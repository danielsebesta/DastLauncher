package dev.sebesta.dastlauncher.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.gestures.HomePressSituation
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerRepository
import dev.sebesta.dastlauncher.feature.home.data.HomeFavouritesSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import dev.sebesta.dastlauncher.feature.home.data.workProfile
import dev.sebesta.dastlauncher.feature.home.gesture.HomePressDecider
import dev.sebesta.dastlauncher.feature.home.gesture.HomePressDecision
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

@HiltViewModel
class HomeViewModel @Inject internal constructor(
    private val appIndex: AppIndexRepository,
    private val favouritesSource: HomeFavouritesSource,
    preferencesSource: HomePreferencesSource,
    homeRoleRepository: HomeRoleRepository,
    appLauncher: AppLauncher,
    rowNotifications: RowNotificationsSource,
    private val notificationAccess: NotificationAccess,
    usageBreakerRepository: UsageBreakerRepository,
) : ViewModel() {
    private val local = MutableStateFlow(LocalState())

    /** Local pending state, row notifications and listener access travel together to the screen. */
    private val notices = combine(local, rowNotifications.rows, notificationAccess.granted) { local, rows, granted ->
        NoticeState(local, rows, granted)
    }

    // The gestures spec rule 13 settle, on the monotonic clock: home must sit idle and at rest for 1500 ms before
    // a Home press may run its binding (decision D3). Gesture bindings are not persisted yet, so the defaults rule.
    private val homePress = HomePressDecider(clock = { System.nanoTime() / NANOS_PER_MS })
    private var inForeground = false
    private var columnAtRest = true
    private var searchCovered = false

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

    val uiState: StateFlow<HomeUiState> = combine(
        appIndex.index,
        favouritesSource.favourites,
        preferencesSource.preferences,
        homeRoleRepository.isHomeApp,
        notices,
    ) { index, favourites, preferences, isHomeApp, notice ->
        when (index.status) {
            AppIndexStatus.Loading -> HomeUiState.Loading
            AppIndexStatus.Unavailable -> HomeUiState.Unavailable
            AppIndexStatus.Ready -> ready(index, favourites, preferences, isHomeApp, notice)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
        initialValue = HomeUiState.Loading,
    )

    fun onEvent(event: HomeEvent) {
        if (onForegroundEvent(event)) return
        when (event) {
            is HomeEvent.AppLaunchRequested -> launches.launch(event.app, event.bounds)

            is HomeEvent.WorkAppsPausedChanged -> setWorkPaused(event.paused)

            is HomeEvent.PrivateSpaceLockChanged -> setPrivateSpaceLocked(event.locked)

            HomeEvent.PausedPromptConfirmed -> confirmPausedPrompt()

            HomeEvent.PausedPromptDismissed -> {
                homePress.onUnsettled()
                local.update { it.copy(pausedPrompt = null) }
            }

            HomeEvent.RetryRequested -> appIndex.refresh()

            HomeEvent.HomePressed -> onHomePressed()

            HomeEvent.NotificationShadeUnavailable ->
                local.update { it.copy(message = HomeMessage.NotificationShadeUnavailable) }

            HomeEvent.NotHomeCardDismissed -> local.update { it.copy(notHomeCardDismissed = true) }

            HomeEvent.MessageShown -> local.update { it.copy(message = null) }

            else -> if (!onBreakerEvent(event)) onSheetEvent(event)
        }
    }

    private fun onBreakerEvent(event: HomeEvent): Boolean = when (event) {
        HomeEvent.UsageBreakerOpenAnyway -> {
            homePress.onUnsettled()
            confirmBreakerPause()
            true
        }

        HomeEvent.UsageBreakerNotNow -> {
            homePress.onUnsettled()
            local.update { it.copy(breakerPause = null) }
            true
        }

        else -> false
    }

    /** Foreground, touch and rest changes only feed the Home-press settle (gestures spec rule 13.3). */
    private fun onForegroundEvent(event: HomeEvent): Boolean = when (event) {
        HomeEvent.Started -> {
            inForeground = true
            homePress.onUnsettled()
            start()
            true
        }

        HomeEvent.Stopped -> {
            inForeground = false
            homePress.onUnsettled()
            local.update { it.afterStop() }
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

        is HomeEvent.SearchCoveredChanged -> {
            searchCovered = event.covered
            if (!event.covered) homePress.onUnsettled()
            true
        }

        else -> false
    }

    private fun onSheetEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.AppOptionsRequested -> local.update { it.copy(optionsFor = event.app.id) }

            HomeEvent.AppOptionsDismissed -> {
                homePress.onUnsettled()
                local.update { it.copy(optionsFor = null) }
            }

            is HomeEvent.FavouriteChanged -> {
                local.update { it.copy(optionsFor = null) }
                viewModelScope.launch { favouritesSource.setFavourite(event.app.id, event.favourite) }
            }

            is HomeEvent.AppInfoRequested -> {
                local.update { it.copy(optionsFor = null) }
                launches.openAppInfo(event.app)
            }

            else -> Unit
        }
    }

    /** Re-reads notification access and asks the system to rebind the listener (notifications spec rule 7). */
    private fun start() {
        appIndex.refresh()
        notificationAccess.refresh()
        notificationAccess.rebind()
    }

    private fun ready(
        index: AppIndex,
        favouriteIds: List<AppEntryId>,
        preferences: HomePreferences,
        isHomeApp: Boolean,
        notice: NoticeState,
    ): HomeUiState.Ready {
        val local = notice.local
        val entries = index.entries.associateBy { it.id }
        val privateSpace = index.privateSpace?.takeUnless { it.isLocked && it.isHiddenWhenLocked == true }
        return HomeUiState.Ready(
            favourites = favouriteIds.mapNotNull { entries[it] },
            sections = index.sections,
            workApps = index.workProfile()?.let { WorkApps(it.isPaused, canPause = index.canPauseProfiles) },
            privateSpace = privateSpace,
            preferences = preferences,
            notifications = if (notice.accessGranted) notice.notifications else emptyMap(),
            notificationAccessGranted = notice.accessGranted,
            showNotHomeCard = !isHomeApp && !local.notHomeCardDismissed,
            optionsFor = local.optionsFor?.let { id ->
                index.entryOf(id)?.let { AppOptions(it, id in favouriteIds, it.profileKind != ProfileKind.Private) }
            },
            pausedPrompt = local.pausedPrompt?.let { id -> index.entryOf(id)?.takeIf { it.isProfilePaused } },
            breakerPause = local.breakerPause?.let { pending ->
                index.entryOf(pending.entry.id)?.let { BreakerPause(it.label) }
            },
            message = local.message,
            restRequests = local.restRequests,
            searchRequests = local.searchRequests,
        )
    }

    private fun setWorkPaused(paused: Boolean) {
        val profile = appIndex.index.value.workProfile() ?: return
        viewModelScope.launch { appIndex.setProfilePaused(profile.serial, paused) }
    }

    private fun setPrivateSpaceLocked(locked: Boolean) {
        val space = appIndex.index.value.privateSpace ?: return
        viewModelScope.launch { appIndex.setProfilePaused(space.serial, locked) }
    }

    private fun confirmBreakerPause() {
        val pending = local.value.breakerPause ?: return
        local.update { it.copy(breakerPause = null) }
        launches.launchNow(pending.entry, pending.bounds)
    }

    private fun confirmPausedPrompt() {
        val id = local.value.pausedPrompt ?: return
        homePress.onUnsettled()
        local.update { it.copy(pausedPrompt = null) }
        launches.resumeAndLaunch(id)
    }

    private data class NoticeState(
        val local: LocalState,
        val notifications: Map<NotificationAppKey, AppNotifications>,
        val accessGranted: Boolean,
    )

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
        val state = local.value
        val overlayOpen = state.optionsFor != null || state.pausedPrompt != null || state.breakerPause != null ||
            searchCovered || !columnAtRest
        val situation = when {
            overlayOpen -> HomePressSituation.OverlayOpen
            !inForeground -> HomePressSituation.ReturningFromElsewhere
            else -> HomePressSituation.HomeAtRestAlreadyInFront
        }
        when (val decision = homePress.onHomePressed(situation, GestureBindings.Defaults)) {
            HomePressDecision.CloseSettings, HomePressDecision.CloseOverlays ->
                local.update { it.copy(optionsFor = null, pausedPrompt = null, restRequests = it.restRequests + 1) }

            HomePressDecision.ShowHomeAtRest ->
                local.update { it.copy(restRequests = it.restRequests + 1) }

            is HomePressDecision.Run ->
                if (decision.action == GestureAction.OpenSearch) {
                    local.update { it.copy(searchRequests = it.searchRequests + 1) }
                }
        }
    }
    private data class LocalState(
        val optionsFor: AppEntryId? = null,
        val pausedPrompt: AppEntryId? = null,
        val breakerPause: PendingBreakerPause? = null,
        val message: HomeMessage? = null,
        /** Rule 5: "Not now" keeps the card away until the next start, not until home is shown again. */
        val notHomeCardDismissed: Boolean = false,
        val restRequests: Int = 0,
        val searchRequests: Int = 0,
    ) {
        fun afterStop() = LocalState(
            notHomeCardDismissed = notHomeCardDismissed,
            restRequests = restRequests + 1,
            searchRequests = searchRequests,
        )
    }
}

private const val NANOS_PER_MS = 1_000_000L
