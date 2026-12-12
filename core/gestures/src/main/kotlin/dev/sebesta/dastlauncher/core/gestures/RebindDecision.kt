package dev.sebesta.dastlauncher.core.gestures

/** Result of trying to change one binding without locking the user out of search. */
sealed interface RebindDecision {
    data class Allowed(val bindings: GestureBindings) : RebindDecision

    data object Refused : RebindDecision
}
