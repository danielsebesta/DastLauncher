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
import dev.sebesta.dastlauncher.feature.home.data.HomeFavouritesSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import dev.sebesta.dastlauncher.feature.home.data.workProfile
import dev.sebesta.dastlauncher.feature.home.list.ListLayerEvent
import dev.sebesta.dastlauncher.feature.home.list.ListLayerMachine
import dev.sebesta.dastlauncher.feature.home.list.ListLayerState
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
) : ViewModel() {
    private val local = MutableStateFlow(LocalState())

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
        local,
    ) { index, favourites, preferences, isHomeApp, local ->
        when (index.status) {
            AppIndexStatus.Loading -> HomeUiState.Loading
            AppIndexStatus.Unavailable -> HomeUiState.Unavailable
            AppIndexStatus.Ready -> ready(index, favourites, preferences, isHomeApp, local)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
        initialValue = HomeUiState.Loading,
    )

    fun onEvent(event: HomeEvent) {
        layerEventOf(event)?.let { return reduceLayer(it) }
        when (event) {
            is HomeEvent.AppLaunchRequested -> launches.launch(event.app, event.bounds)
            is HomeEvent.WorkAppsPausedChanged -> setWorkPaused(event.paused)
            is HomeEvent.PrivateSpaceLockChanged -> setPrivateSpaceLocked(event.locked)
            HomeEvent.PausedPromptConfirmed -> confirmPausedPrompt()
            HomeEvent.PausedPromptDismissed -> local.update { it.copy(pausedPrompt = null) }
            HomeEvent.Started, HomeEvent.RetryRequested -> appIndex.refresh()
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

    private fun layerEventOf(event: HomeEvent): ListLayerEvent? = when (event) {
        is HomeEvent.RailSelected -> ListLayerEvent.Selected(sectionOf(event.entry))
        is HomeEvent.RailReleased -> ListLayerEvent.Released
        HomeEvent.RailCancelled -> ListLayerEvent.Cancelled
        HomeEvent.ListClosed -> ListLayerEvent.Closed
        HomeEvent.OpenAppListRequested -> ListLayerEvent.OpenedAtFirstSection
        else -> null
    }

    private fun ready(
        index: AppIndex,
        favouriteIds: List<AppEntryId>,
        preferences: HomePreferences,
        isHomeApp: Boolean,
        local: LocalState,
    ): HomeUiState.Ready {
        val entries = index.entries.associateBy { it.id }
        val privateSpace = index.privateSpace?.takeUnless { it.isLocked && it.isHiddenWhenLocked == true }
        return HomeUiState.Ready(
            favourites = favouriteIds.mapNotNull { entries[it] },
            sections = index.sections,
            workApps = index.workProfile()?.let { WorkApps(it.isPaused, canPause = index.canPauseProfiles) },
            privateSpace = privateSpace,
            layer = local.layer.within(index.sections.size),
            preferences = preferences,
            showNotHomeCard = !isHomeApp && !local.notHomeCardDismissed,
            exclusionLimited = !isHomeApp,
            optionsFor = local.optionsFor?.let { id ->
                index.entryOf(id)?.let { AppOptions(it, id in favouriteIds, it.profileKind != ProfileKind.Private) }
            },
            pausedPrompt = local.pausedPrompt?.let { id -> index.entryOf(id)?.takeIf { it.isProfilePaused } },
            message = local.message,
        )
    }

    private fun reduceLayer(event: ListLayerEvent) {
        local.update { it.copy(layer = ListLayerMachine.reduce(it.layer, event)) }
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

    /** Entry 0 is the home entry; the sections follow it. */
    private fun sectionOf(entry: Int): Int? = (entry - 1).takeIf { it >= 0 }

    private data class LocalState(
        val layer: ListLayerState = ListLayerState.Home,
        val optionsFor: AppEntryId? = null,
        val pausedPrompt: AppEntryId? = null,
        val message: HomeMessage? = null,
        /** Rule 5: "Not now" keeps the card away until the next start, not until home is shown again. */
        val notHomeCardDismissed: Boolean = false,
    ) {
        fun afterStop() = LocalState(notHomeCardDismissed = notHomeCardDismissed)
    }
}

/** An app that disappears can leave a section index past the end; show the last section instead. */
private fun ListLayerState.within(sectionCount: Int): ListLayerState {
    if (sectionCount == 0) return ListLayerState.Home
    val last = sectionCount - 1
    return when (this) {
        ListLayerState.Home -> this
        is ListLayerState.Parked -> copy(section = section.coerceAtMost(last))
        is ListLayerState.Scrubbing -> copy(section = section?.coerceAtMost(last), before = before.within(sectionCount))
    }
}
