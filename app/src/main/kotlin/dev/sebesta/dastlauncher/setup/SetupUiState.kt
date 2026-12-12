package dev.sebesta.dastlauncher.setup

sealed interface SetupUiState {
    data object Loading : SetupUiState

    data object HomeRoleMissing : SetupUiState

    data object HomeRoleHeld : SetupUiState
}
