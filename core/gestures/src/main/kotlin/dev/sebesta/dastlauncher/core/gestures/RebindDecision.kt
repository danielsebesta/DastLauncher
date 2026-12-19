package dev.sebesta.dastlauncher.core.gestures

sealed interface RebindDecision {
    data class Allowed(val bindings: GestureBindings) : RebindDecision

    data object Refused : RebindDecision
}
