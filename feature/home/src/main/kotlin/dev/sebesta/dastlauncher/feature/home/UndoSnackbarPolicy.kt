package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.UndoTracker

enum class UndoSnackbarDismissal {
    SnackbarTimeout,

    OwnTimer,
}

data class UndoSnackbarPlan(
    val windowMs: Long,
    val dismissal: UndoSnackbarDismissal,
    val extendedForAccessibility: Boolean,
)

object UndoSnackbarPolicy {
    const val ACCESSIBILITY_WINDOW_MS: Long = 30_000

    fun plan(accessibilityEnabled: Boolean, touchExplorationEnabled: Boolean): UndoSnackbarPlan =
        if (accessibilityEnabled || touchExplorationEnabled) {
            UndoSnackbarPlan(
                windowMs = ACCESSIBILITY_WINDOW_MS,
                dismissal = UndoSnackbarDismissal.OwnTimer,
                extendedForAccessibility = true,
            )
        } else {
            UndoSnackbarPlan(
                windowMs = UndoTracker.DEFAULT_WINDOW_MS,
                dismissal = UndoSnackbarDismissal.SnackbarTimeout,
                extendedForAccessibility = false,
            )
        }

    fun remainingMs(plan: UndoSnackbarPlan, offeredAtElapsedMs: Long, nowElapsedMs: Long): Long =
        (plan.windowMs - (nowElapsedMs - offeredAtElapsedMs)).coerceIn(0, plan.windowMs)
}
