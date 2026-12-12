package dev.sebesta.dastlauncher.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val homeRoleRepository: HomeRoleRepository,
) : ViewModel() {
    val uiState: StateFlow<SetupUiState> = homeRoleRepository.isHomeApp
        .map { isHomeApp -> if (isHomeApp) SetupUiState.HomeRoleHeld else SetupUiState.HomeRoleMissing }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(),
            initialValue = SetupUiState.Loading,
        )

    fun refreshHomeRole() {
        homeRoleRepository.refresh()
    }
}
