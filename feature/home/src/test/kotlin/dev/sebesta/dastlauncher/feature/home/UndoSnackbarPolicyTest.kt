package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.UndoTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UndoSnackbarPolicyTest {
    @Test
    fun `no accessibility service keeps the model window`() {
        val plan = UndoSnackbarPolicy.plan(accessibilityEnabled = false, touchExplorationEnabled = false)
        assertEquals(UndoTracker.DEFAULT_WINDOW_MS, plan.windowMs)
        assertFalse(plan.extendedForAccessibility)
    }

    @Test
    fun `an accessibility service extends the window`() {
        for (plan in listOf(
            UndoSnackbarPolicy.plan(accessibilityEnabled = true, touchExplorationEnabled = false),
            UndoSnackbarPolicy.plan(accessibilityEnabled = false, touchExplorationEnabled = true),
            UndoSnackbarPolicy.plan(accessibilityEnabled = true, touchExplorationEnabled = true),
        )) {
            assertEquals(UndoSnackbarPolicy.ACCESSIBILITY_WINDOW_MS, plan.windowMs)
            assertTrue(plan.extendedForAccessibility)
            assertTrue(plan.windowMs in 1..UndoTracker.MAX_WINDOW_MS)
        }
    }
}
