package dev.sebesta.dastlauncher.feature.home

/*
 * The accessibility facts the undo window is decided from, read at offer time (wiring A4):
 * TalkBack can start mid-session, so the plan is never cached at view-model construction, and
 * the one pending slot must survive the service starting. The Android reader is
 * [AndroidUndoAccessibility]; tests fake this seam with a fixed plan.
 */

/** Decides the snackbar plan for one offer, from the accessibility state right now. */
fun interface UndoAccessibility {
    fun plan(): UndoSnackbarPlan
}

/** No accessibility service wired (previews and tests): the plain 10 s window. */
object IdleUndoAccessibility : UndoAccessibility {
    override fun plan(): UndoSnackbarPlan =
        UndoSnackbarPolicy.plan(accessibilityEnabled = false, touchExplorationEnabled = false)
}
