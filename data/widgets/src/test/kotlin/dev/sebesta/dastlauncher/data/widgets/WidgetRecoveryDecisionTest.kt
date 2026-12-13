package dev.sebesta.dastlauncher.data.widgets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetRecoveryDecisionTest {
    @Test
    fun restoreReinstallAndMissingProvider() {
        assertRecovery(
            "restored provider installed",
            observed(installed = true, binding = WidgetBindingState.Unbound),
            WidgetRecovery.SetUp,
        )
        assertRecovery(
            "restored provider missing",
            observed(installed = false, binding = WidgetBindingState.Unbound),
            WidgetRecovery.AppNotInstalled,
        )
        assertRecovery(
            "reinstalled provider",
            observed(installed = true, binding = WidgetBindingState.Unbound),
            WidgetRecovery.SetUp,
        )
        assertRecovery(
            "provider uninstalled",
            observed(installed = false, binding = WidgetBindingState.Finished),
            WidgetRecovery.WidgetUnavailable,
        )
        assertRecovery(
            "stale id whose component is gone",
            observed(installed = false, binding = WidgetBindingState.Stale),
            WidgetRecovery.WidgetUnavailable,
        )
    }

    @Test
    fun updateCrashAndLiveWidget() {
        assertRecovery(
            "provider updating",
            observed(installed = false, binding = WidgetBindingState.Finished).copy(
                providerUpdating = true,
                providerCrashed = true,
            ),
            WidgetRecovery.Updating,
        )
        assertRecovery(
            "update does not apply to a restored slot",
            observed(installed = false, binding = WidgetBindingState.Unbound).copy(providerUpdating = true),
            WidgetRecovery.AppNotInstalled,
        )
        assertRecovery(
            "provider crashed",
            observed(installed = true, binding = WidgetBindingState.Finished).copy(providerCrashed = true),
            WidgetRecovery.CouldNotLoad,
        )
        assertRecovery(
            "uninstall wins over a stale crash flag",
            observed(installed = false, binding = WidgetBindingState.Finished).copy(providerCrashed = true),
            WidgetRecovery.WidgetUnavailable,
        )
        assertRecovery(
            "bound widget",
            observed(installed = true, binding = WidgetBindingState.Finished),
            WidgetRecovery.Show,
        )
    }

    @Test
    fun staleIdRebindsOnlyWhenAllowed() {
        assertRecovery(
            "stale id rebound",
            observed(installed = true, binding = WidgetBindingState.Stale).copy(rebindAllowed = true),
            WidgetRecovery.SilentRebind,
        )
        assertRecovery(
            "stale id needs configuration",
            observed(installed = true, binding = WidgetBindingState.Stale).copy(
                rebindAllowed = true,
                configurationRequired = true,
            ),
            WidgetRecovery.SetUp,
        )
        assertRecovery(
            "stale id denied",
            observed(installed = true, binding = WidgetBindingState.Stale).copy(rebindAllowed = false),
            WidgetRecovery.SetUp,
        )
        assertRecovery(
            "stale id without a bind result",
            observed(installed = true, binding = WidgetBindingState.Stale),
            WidgetRecovery.SetUp,
        )
        assertRecovery(
            "update wins over a stale id",
            observed(installed = true, binding = WidgetBindingState.Stale).copy(
                providerUpdating = true,
                rebindAllowed = true,
            ),
            WidgetRecovery.Updating,
        )
    }

    @Test
    fun interruptedBindingWaitsOrIsSwept() {
        assertRecovery(
            "configuration still in flight",
            observed(installed = true, binding = WidgetBindingState.Interrupted),
            WidgetRecovery.AwaitConfiguration,
        )
        assertRecovery(
            "abandoned configuration",
            observed(installed = false, binding = WidgetBindingState.Interrupted).copy(
                configurationAbandoned = true,
            ),
            WidgetRecovery.SweepInterruptedBinding,
        )
    }

    @Test
    fun privateSpaceIsExcluded() {
        val decision = WidgetRecoveryDecision.from(
            sample(WidgetProfileKind.PrivateSpace),
            WidgetObservation(providerInstalled = true, binding = WidgetBindingState.Finished),
        )

        assertEquals(WidgetRecovery.Excluded, decision.recovery)
        assertFalse(decision.workProfilePaused)
    }

    @Test
    fun pausedWorkProfileOverlaysTheSlot() {
        val paused = WidgetObservation(
            providerInstalled = true,
            binding = WidgetBindingState.Finished,
            workProfilePaused = true,
        )
        val decision = WidgetRecoveryDecision.from(sample(WidgetProfileKind.Work), paused)

        assertEquals(WidgetRecovery.Show, decision.recovery)
        assertTrue(decision.workProfilePaused)
        assertFalse(WidgetRecoveryDecision.from(sample(), paused).workProfilePaused)

        val missing = paused.copy(providerInstalled = false, binding = WidgetBindingState.Unbound)
        val placeholder = WidgetRecoveryDecision.from(sample(WidgetProfileKind.Work), missing)
        assertEquals(WidgetRecovery.AppNotInstalled, placeholder.recovery)
        assertTrue(placeholder.workProfilePaused)
    }

    @Test
    fun placeholderNamesMatchTheSpec() {
        assertEquals("Set up", WidgetRecovery.SetUp.title)
        assertEquals(listOf(WidgetRecoveryAction.SetUp, WidgetRecoveryAction.Remove), WidgetRecovery.SetUp.actions)
        assertEquals("App not installed", WidgetRecovery.AppNotInstalled.title)
        assertEquals(listOf(WidgetRecoveryAction.Remove), WidgetRecovery.AppNotInstalled.actions)
        assertEquals("Widget unavailable", WidgetRecovery.WidgetUnavailable.title)
        assertEquals(
            listOf(WidgetRecoveryAction.Replace, WidgetRecoveryAction.Remove),
            WidgetRecovery.WidgetUnavailable.actions,
        )
        assertEquals("Widget couldn't load", WidgetRecovery.CouldNotLoad.title)
        assertEquals(
            listOf(WidgetRecoveryAction.Reload, WidgetRecoveryAction.Remove),
            WidgetRecovery.CouldNotLoad.actions,
        )
        assertEquals("Updating widget…", WidgetRecovery.Updating.title)
        assertNull(WidgetRecovery.Show.title)
        assertTrue(WidgetRecovery.Show.actions.isEmpty())
        assertNull(WidgetRecovery.SilentRebind.title)
        assertNull(WidgetRecovery.AwaitConfiguration.title)
        assertNull(WidgetRecovery.SweepInterruptedBinding.title)
    }
}

private fun observed(installed: Boolean, binding: WidgetBindingState): WidgetObservation = WidgetObservation(
    providerInstalled = installed,
    binding = binding,
)
