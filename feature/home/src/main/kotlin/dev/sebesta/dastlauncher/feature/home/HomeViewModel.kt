package dev.sebesta.dastlauncher.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.feature.home.data.AppLauncher
import dev.sebesta.dastlauncher.feature.home.data.HomeApp
import dev.sebesta.dastlauncher.feature.home.data.HomeAppsSnapshot
import dev.sebesta.dastlauncher.feature.home.data.HomeAppsSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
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
    private val appsSource: HomeAppsSource,
    preferencesSource: HomePreferencesSource,
    homeRoleRepository: HomeRoleRepository,
    private val appLauncher: AppLauncher,
) : ViewModel() {
    private val local = MutableStateFlow(LocalState())

    val uiState: StateFlow<HomeUiState> = combine(
        appsSource.snapshot,
        preferencesSource.preferences,
        homeRoleRepository.isHomeApp,
        local,
    ) { snapshot, preferences, isHomeApp, local ->
        when (snapshot) {
            HomeAppsSnapshot.Loading -> HomeUiState.Loading
            HomeAppsSnapshot.Failed -> HomeUiState.Failed
            is HomeAppsSnapshot.Loaded -> ready(snapshot, preferences, isHomeApp, local)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
        initialValue = HomeUiState.Loading,
    )

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.RailSelected -> reduceLayer(ListLayerEvent.Selected(sectionOf(event.entry)))
            is HomeEvent.RailReleased -> reduceLayer(ListLayerEvent.Released)
            HomeEvent.RailCancelled -> reduceLayer(ListLayerEvent.Cancelled)
            HomeEvent.ListClosed -> reduceLayer(ListLayerEvent.Closed)
            HomeEvent.OpenAppListRequested -> reduceLayer(ListLayerEvent.OpenedAtFirstSection)
            is HomeEvent.AppLaunchRequested -> launch(event)
            is HomeEvent.AppOptionsRequested -> local.update { it.copy(optionsFor = event.app) }
            HomeEvent.AppOptionsDismissed -> local.update { it.copy(optionsFor = null) }
            is HomeEvent.FavouriteChanged -> changeFavourite(event)
            is HomeEvent.AppInfoRequested -> openAppInfo(event.app)
            HomeEvent.Started, HomeEvent.RetryRequested -> refresh()
            HomeEvent.Stopped -> local.update { LocalState() }
            HomeEvent.MessageShown -> local.update { it.copy(message = null) }
        }
    }

    private fun ready(
        snapshot: HomeAppsSnapshot.Loaded,
        preferences: HomePreferences,
        isHomeApp: Boolean,
        local: LocalState,
    ) = HomeUiState.Ready(
        favourites = snapshot.favourites,
        sections = snapshot.sections,
        layer = local.layer.within(snapshot.sections.size),
        preferences = preferences,
        exclusionLimited = !isHomeApp,
        optionsFor = local.optionsFor,
        message = local.message,
    )

    private fun reduceLayer(event: ListLayerEvent) {
        local.update { it.copy(layer = ListLayerMachine.reduce(it.layer, event)) }
    }

    private fun refresh() {
        viewModelScope.launch { appsSource.refresh() }
    }

    private fun launch(event: HomeEvent.AppLaunchRequested) {
        if (appLauncher.launch(event.app.key, event.bounds)) return
        local.update { it.copy(message = HomeMessage.AppUnavailable(event.app.label)) }
        refresh()
    }

    private fun openAppInfo(app: HomeApp) {
        local.update { it.copy(optionsFor = null) }
        appLauncher.openAppInfo(app.key, sourceBounds = null)
    }

    private fun changeFavourite(event: HomeEvent.FavouriteChanged) {
        local.update { it.copy(optionsFor = null) }
        viewModelScope.launch { appsSource.setFavourite(event.app.key, event.favourite) }
    }

    /** Entry 0 is the home entry; the sections follow it. */
    private fun sectionOf(entry: Int): Int? = (entry - 1).takeIf { it >= 0 }

    private data class LocalState(
        val layer: ListLayerState = ListLayerState.Home,
        val optionsFor: HomeApp? = null,
        val message: HomeMessage? = null,
    )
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
