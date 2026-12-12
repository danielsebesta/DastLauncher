package dev.sebesta.dastlauncher.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.feature.home.data.HomeFavouritesSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import dev.sebesta.dastlauncher.feature.home.data.workProfile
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
) : ViewModel() {
    private val local = MutableStateFlow(LocalState())

    /** Local pending state, row notifications and listener access travel together to the screen. */
    private val notices = combine(local, rowNotifications.rows, notificationAccess.granted) { local, rows, granted ->
        NoticeState(local, rows, granted)
    }

    private val launches = LaunchCoordinator(
        appIndex = appIndex,
        launcher = appLauncher,
        scope = viewModelScope,
        onUnavailable = { entry -> local.update { it.copy(message = HomeMessage.AppUnavailable(entry.label)) } },
        onPausedAppTapped = { id -> local.update { it.copy(pausedPrompt = id) } },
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
        when (event) {
            is HomeEvent.AppLaunchRequested -> launches.launch(event.app, event.bounds)
            is HomeEvent.WorkAppsPausedChanged -> setWorkPaused(event.paused)
            is HomeEvent.PrivateSpaceLockChanged -> setPrivateSpaceLocked(event.locked)
            HomeEvent.PausedPromptConfirmed -> confirmPausedPrompt()
            HomeEvent.PausedPromptDismissed -> local.update { it.copy(pausedPrompt = null) }
            HomeEvent.Started -> start()
            HomeEvent.RetryRequested -> appIndex.refresh()
            HomeEvent.HomePressed -> local.update { it.copy(restRequests = it.restRequests + 1) }
            HomeEvent.Stopped -> local.update { it.afterStop() }
            HomeEvent.NotHomeCardDismissed -> local.update { it.copy(notHomeCardDismissed = true) }
            HomeEvent.MessageShown -> local.update { it.copy(message = null) }
            else -> onSheetEvent(event)
        }
    }

    private fun onSheetEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.AppOptionsRequested -> local.update { it.copy(optionsFor = event.app.id) }
            HomeEvent.AppOptionsDismissed -> local.update { it.copy(optionsFor = null) }
            is HomeEvent.FavouriteChanged -> changeFavourite(event)
            is HomeEvent.AppInfoRequested -> openAppInfo(event.app)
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
            message = local.message,
            restRequests = local.restRequests,
        )
    }

    private fun openAppInfo(app: AppEntry) {
        local.update { it.copy(optionsFor = null) }
        launches.openAppInfo(app)
    }

    private fun changeFavourite(event: HomeEvent.FavouriteChanged) {
        local.update { it.copy(optionsFor = null) }
        viewModelScope.launch { favouritesSource.setFavourite(event.app.id, event.favourite) }
    }

    private fun setWorkPaused(paused: Boolean) {
        val profile = appIndex.index.value.workProfile() ?: return
        viewModelScope.launch { appIndex.setProfilePaused(profile.serial, paused) }
    }

    private fun setPrivateSpaceLocked(locked: Boolean) {
        val space = appIndex.index.value.privateSpace ?: return
        viewModelScope.launch { appIndex.setProfilePaused(space.serial, locked) }
    }

    private fun confirmPausedPrompt() {
        val id = local.value.pausedPrompt ?: return
        local.update { it.copy(pausedPrompt = null) }
        launches.resumeAndLaunch(id)
    }

    private data class NoticeState(
        val local: LocalState,
        val notifications: Map<NotificationAppKey, AppNotifications>,
        val accessGranted: Boolean,
    )

    private data class LocalState(
        val optionsFor: AppEntryId? = null,
        val pausedPrompt: AppEntryId? = null,
        val message: HomeMessage? = null,
        /** Rule 5: "Not now" keeps the card away until the next start, not until home is shown again. */
        val notHomeCardDismissed: Boolean = false,
        val restRequests: Int = 0,
    ) {
        fun afterStop() = LocalState(notHomeCardDismissed = notHomeCardDismissed, restRequests = restRequests + 1)
    }
}
