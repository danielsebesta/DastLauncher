package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.UndoTracker

data class UndoSnackbarPlan(
    val windowMs: Long,
    val extendedForAccessibility: Boolean,
)

object UndoSnackbarPolicy {
    const val ACCESSIBILITY_WINDOW_MS: Long = 30_000

    fun plan(accessibilityEnabled: Boolean, touchExplorationEnabled: Boolean): UndoSnackbarPlan =
        if (accessibilityEnabled || touchExplorationEnabled) {
            UndoSnackbarPlan(
                windowMs = ACCESSIBILITY_WINDOW_MS,
                extendedForAccessibility = true,
            )
        } else {
            UndoSnackbarPlan(
                windowMs = UndoTracker.DEFAULT_WINDOW_MS,
                extendedForAccessibility = false,
            )
        }
}
