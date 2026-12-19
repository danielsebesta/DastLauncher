package dev.sebesta.dastlauncher.core.gestures

sealed interface GestureOutcome {
    data object None : GestureOutcome

    data class Recognized(val gesture: ConfigurableGesture) : GestureOutcome
}
