package dev.sebesta.dastlauncher.feature.home

fun interface UndoAccessibility {
    fun plan(): UndoSnackbarPlan
}

object IdleUndoAccessibility : UndoAccessibility {
    override fun plan(): UndoSnackbarPlan =
        UndoSnackbarPolicy.plan(accessibilityEnabled = false, touchExplorationEnabled = false)
}
