package dev.sebesta.dastlauncher.pin

sealed interface PinRequestUiEvent {
    data object Add : PinRequestUiEvent

    data object Cancel : PinRequestUiEvent

    data object Close : PinRequestUiEvent
}
