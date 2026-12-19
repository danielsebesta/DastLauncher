package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.UndoTracker
import dev.sebesta.dastlauncher.core.model.pendingUndoTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UndoSnackbarPolicyTest {
    @Test
    fun `no accessibility service keeps the model window and snackbar timeout`() {
        val plan = UndoSnackbarPolicy.plan(accessibilityEnabled = false, touchExplorationEnabled = false)
        assertEquals(UndoTracker.DEFAULT_WINDOW_MS, plan.windowMs)
        assertEquals(UndoSnackbarDismissal.SnackbarTimeout, plan.dismissal)
        assertFalse(plan.extendedForAccessibility)
    }

    @Test
    fun `an accessibility service extends the window and owns the timer`() {
        for (plan in listOf(
            UndoSnackbarPolicy.plan(accessibilityEnabled = true, touchExplorationEnabled = false),
            UndoSnackbarPolicy.plan(accessibilityEnabled = false, touchExplorationEnabled = true),
            UndoSnackbarPolicy.plan(accessibilityEnabled = true, touchExplorationEnabled = true),
        )) {
            assertEquals(UndoSnackbarPolicy.ACCESSIBILITY_WINDOW_MS, plan.windowMs)
            assertEquals(UndoSnackbarDismissal.OwnTimer, plan.dismissal)
            assertTrue(plan.extendedForAccessibility)
            // Inside the model ceiling, so the tracker accepts it as an offer window.
            assertTrue(plan.windowMs in 1..UndoTracker.MAX_WINDOW_MS)
            pendingUndoTracker(windowMs = plan.windowMs)
        }
    }

    @Test
    fun `rebuilding after rotation never extends the offer`() {
        val plan = UndoSnackbarPolicy.plan(accessibilityEnabled = true, touchExplorationEnabled = true)
        assertEquals(20_000, UndoSnackbarPolicy.remainingMs(plan, offeredAtElapsedMs = 1_000, nowElapsedMs = 11_000))
        assertEquals(0, UndoSnackbarPolicy.remainingMs(plan, offeredAtElapsedMs = 1_000, nowElapsedMs = 99_000))
        assertEquals(
            plan.windowMs,
            UndoSnackbarPolicy.remainingMs(plan, offeredAtElapsedMs = 5_000, nowElapsedMs = 1_000),
        )
    }
}
