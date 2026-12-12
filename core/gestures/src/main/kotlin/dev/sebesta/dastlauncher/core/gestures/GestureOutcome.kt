package dev.sebesta.dastlauncher.core.gestures

/** What a finished (or mid-gesture long-press) touch resolved to. Look up the action in [GestureBindings]. */
sealed interface GestureOutcome {
    data object None : GestureOutcome

    data class Recognized(val gesture: ConfigurableGesture) : GestureOutcome
}
