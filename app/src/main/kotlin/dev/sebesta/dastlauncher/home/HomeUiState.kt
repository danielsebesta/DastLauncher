package dev.sebesta.dastlauncher.home

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data object HomeRoleMissing : HomeUiState

    data object HomeRoleHeld : HomeUiState
}
