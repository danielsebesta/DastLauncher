package dev.sebesta.dastlauncher.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRoleRepository: HomeRoleRepository,
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = homeRoleRepository.isHomeApp
        .map { isHomeApp -> if (isHomeApp) HomeUiState.HomeRoleHeld else HomeUiState.HomeRoleMissing }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
            initialValue = HomeUiState.Loading,
        )

    fun refreshHomeRole() {
        homeRoleRepository.refresh()
    }
}
