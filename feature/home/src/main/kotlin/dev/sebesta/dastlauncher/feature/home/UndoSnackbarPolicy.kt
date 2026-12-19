package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.UndoTracker

/*
 * How long the undo snackbar stays, and who dismisses it (queue points
 * 71-72/82, wiring in undo-home-wiring/SPEC.md).
 *
 * The model window is 10 s (UndoTracker.DEFAULT_WINDOW_MS), the long
 * snackbar duration. That is enough to read and tap one-handed, but not
 * enough to explore to the action with TalkBack swipe navigation, and
 * Material's own accessibility extension of action snackbars is a
 * platform behaviour this code must not silently depend on: if the
 * snackbar outlives the tracker window, Undo would commit instead of
 * restoring under a user who is still exploring, which reads as the
 * launcher ignoring them.
 *
 * So the window and the snackbar are decided together, here, from facts
 * the Android layer reads once when the offer is made:
 * - No accessibility service: 10 s, SnackbarDuration.Long dismisses, and
 *   its timeout is the expire() call.
 * - An accessibility service is on (TalkBack, Switch Access, voice
 *   access): the offer is made with the extended window — per offer, since
 *   the service can start mid-session and the one pending slot must survive
 *   it — and the snackbar is Indefinite with our own dismissal at the same
 *   deadline,
 *   so the visible offer and the undoable window can never disagree.
 *   Indefinite without our own timer would keep a snapshot of the user's
 *   folders alive past its welcome, so the timer is not optional.
 *
 * Pure logic: the caller passes the two booleans from AccessibilityManager
 * (isEnabled, isTouchExplorationEnabled) and applies the plan. Reduced
 * motion does not change timing; it only snaps the snackbar's enter/exit
 * through the existing motion scheme, so it is not an input here.
 */

/** Who ends the snackbar, so the caller wires exactly one dismissal path. */
enum class UndoSnackbarDismissal {
    /** SnackbarDuration.Long: its result timeout calls expire(). */
    SnackbarTimeout,

    /** SnackbarDuration.Indefinite plus a caller timer at [UndoSnackbarPlan.windowMs] calling expire(). */
    OwnTimer,
}

data class UndoSnackbarPlan(
    /** Offer the undo with this window; the snackbar lives exactly this long. */
    val windowMs: Long,
    val dismissal: UndoSnackbarDismissal,
    /** True when the window was extended for accessibility; for tests and honest UI copy. */
    val extendedForAccessibility: Boolean,
)

object UndoSnackbarPolicy {
    /**
     * 30 s with an accessibility service: three times the visual window,
     * inside the model's one-minute ceiling, long enough to hear the
     * announcement, swipe to Undo and activate it at 200% font.
     */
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

    /**
     * The remaining window for a snackbar rebuilt after a configuration
     * change, never a fresh one, so rotation cannot extend an offer past
     * the deadline the user was promised. Zero or less means do not show
     * it; expire() commits instead. The coordinator's remainingMs() is the
     * authority once an offer is held; this is the same arithmetic for a
     * caller that only has the plan and the offer time.
     */
    fun remainingMs(plan: UndoSnackbarPlan, offeredAtElapsedMs: Long, nowElapsedMs: Long): Long =
        (plan.windowMs - (nowElapsedMs - offeredAtElapsedMs)).coerceIn(0, plan.windowMs)
}
