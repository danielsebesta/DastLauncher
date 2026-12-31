package dev.sebesta.dastlauncher.feature.settings.onboarding.wizard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WizardFlowTest {
    private val everyAccess = AccessKind.entries.map { AccessState(it) }

    private fun WizardState.on(vararg events: WizardEvent) = events.fold(this, WizardFlow::on)

    private fun at(step: WizardStep, origin: WizardOrigin = WizardOrigin.Fresh, isHomeApp: Boolean = false) =
        WizardState(step = step, origin = origin, isHomeApp = isHomeApp, access = everyAccess)

    @Test
    fun aFirstRunVisitsEveryStepInOrder() {
        var state = WizardState(origin = WizardOrigin.Fresh, isHomeApp = true)
        val visited = buildList {
            repeat(WizardStep.entries.size) {
                add(state.step)
                state = state.on(WizardEvent.Continued)
            }
        }

        assertEquals(WizardStep.entries, visited)
        assertTrue(state.isLast)
    }

    @Test
    fun theOriginHasToBeChosen() {
        val state = WizardState(step = WizardStep.Origin)

        assertEquals(WizardStep.Origin, state.on(WizardEvent.Continued).step)
        assertEquals(
            WizardStep.Gestures,
            state.on(WizardEvent.OriginChosen(WizardOrigin.OtherLauncher), WizardEvent.Continued).step,
        )
    }

    @Test
    fun theHomeStepCannotBePassedWithoutBeingHome() {
        val state = at(WizardStep.HomeApp)

        assertFalse(state.canContinue)
        assertEquals(WizardStep.HomeApp, state.on(WizardEvent.Continued, WizardEvent.Continued).step)
        assertEquals(WizardStep.HomeApp, state.on(WizardEvent.HomeDeclined, WizardEvent.Continued).step)
        assertEquals(WizardStep.Access, state.on(WizardEvent.HomeChecked(true), WizardEvent.Continued).step)
    }

    @Test
    fun tryingFirstPassesTheHomeStepAndKeepsTheGuideOpen() {
        val trying = at(WizardStep.HomeApp).on(WizardEvent.HomePutOff)

        assertEquals(WizardStep.Access, trying.step)
        assertTrue(trying.progress.triesFirst)
        assertEquals(WizardStep.Access, trying.on(WizardEvent.HomeChecked(false)).step)
    }

    @Test
    fun becomingTheHomeAppEndsTheTrial() {
        val home = at(WizardStep.HomeApp).on(WizardEvent.HomePutOff, WizardEvent.HomeChecked(true))

        assertFalse(home.triesFirst)
        assertEquals(WizardStep.HomeApp, home.on(WizardEvent.HomeChecked(false)).step)
    }

    @Test
    fun twoRefusalsLeadToTheSystemSettings() {
        val once = at(WizardStep.HomeApp).on(WizardEvent.HomeDeclined)

        assertFalse(once.opensHomeSettings)
        assertTrue(once.on(WizardEvent.HomeDeclined).opensHomeSettings)
        assertFalse(once.on(WizardEvent.HomeDeclined, WizardEvent.HomeChecked(true)).opensHomeSettings)
    }

    @Test
    fun losingTheHomeRoleLaterLeadsBackToIt() {
        val state = at(WizardStep.Favourites, isHomeApp = true)

        assertEquals(WizardStep.HomeApp, state.on(WizardEvent.HomeChecked(false)).step)
        assertEquals(WizardStep.Look, at(WizardStep.Look).on(WizardEvent.HomeChecked(false)).step)
    }

    @Test
    fun everyAccessNeedsAGrantOrAClearNo() {
        var state = at(WizardStep.Access, isHomeApp = true)
        assertFalse(state.canContinue)

        state = state.on(WizardEvent.AccessChecked(setOf(AccessKind.Notifications)))
        AccessKind.entries.drop(1).dropLast(1).forEach { state = state.on(WizardEvent.AccessPutOff(it)) }
        assertFalse(state.canContinue)
        assertEquals(WizardStep.Access, state.on(WizardEvent.Continued).step)

        state = state.on(WizardEvent.AccessPutOff(AccessKind.Bluetooth))
        assertEquals(WizardStep.Favourites, state.on(WizardEvent.Continued).step)
    }

    @Test
    fun aWantedAccessBlocksUntilItIsReallyGranted() {
        val settledRest = AccessKind.entries.drop(1).fold(at(WizardStep.Access, isHomeApp = true)) { state, kind ->
            state.on(WizardEvent.AccessPutOff(kind))
        }
        val wanted = settledRest.on(WizardEvent.AccessWanted(AccessKind.Notifications))

        assertTrue(wanted.access.first().waiting)
        assertFalse(wanted.canContinue)
        assertFalse(wanted.on(WizardEvent.AccessChecked(emptySet())).canContinue)
        assertTrue(wanted.on(WizardEvent.AccessChecked(setOf(AccessKind.Notifications))).canContinue)
        assertTrue(wanted.on(WizardEvent.AccessPutOff(AccessKind.Notifications)).canContinue)
    }

    @Test
    fun anAccessTakenAwayOpensTheQuestionAgain() {
        val granted = at(WizardStep.Access, isHomeApp = true)
            .on(WizardEvent.AccessWanted(AccessKind.Usage), WizardEvent.AccessChecked(AccessKind.entries.toSet()))
        assertTrue(granted.canContinue)

        assertFalse(granted.on(WizardEvent.AccessChecked(emptySet())).canContinue)
    }

    @Test
    fun aRestoredBackupSkipsWhatItAlreadyHolds() {
        val restored = WizardState(step = WizardStep.Origin, isHomeApp = true).on(WizardEvent.BackupRestored)

        assertEquals(WizardStep.Gestures, restored.step)
        assertEquals(restored, restored.on(WizardEvent.BackupRestored))
        assertFalse(WizardStep.Look in restored.steps)
        assertFalse(WizardStep.Favourites in restored.steps)
        assertEquals(WizardStep.HomeApp, restored.on(WizardEvent.Continued).step)
    }

    @Test
    fun aRevisitIsNeverALockedDoor() {
        val revisit = WizardState(step = WizardStep.HomeApp, origin = WizardOrigin.Fresh, revisit = true)

        assertTrue(revisit.canContinue)
        assertFalse(WizardStep.Favourites in revisit.steps)
        assertTrue(WizardStep.Favourites in revisit.copy(origin = WizardOrigin.OtherLauncher).steps)
        assertEquals(
            WizardStep.Access,
            revisit.copy(step = WizardStep.Access).on(WizardEvent.HomeChecked(false)).step,
        )
    }

    @Test
    fun backStopsAtTheFirstStep() {
        val state = WizardState(step = WizardStep.Origin)

        assertEquals(WizardStep.Welcome, state.on(WizardEvent.WentBack, WizardEvent.WentBack).step)
    }

    @Test
    fun theProgressKeepsTheDecisions() {
        val state = at(WizardStep.Access).on(WizardEvent.AccessPutOff(AccessKind.Calendar))

        assertEquals(WizardStep.Access, state.progress.step)
        assertEquals(AccessDecision.NotNow, state.progress.decisions[AccessKind.Calendar])
        assertEquals(AccessDecision.Undecided, state.progress.decisions[AccessKind.Usage])
    }
}
