package dev.sebesta.dastlauncher.feature.home.gesture

import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.gestures.HomePressSituation
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomePressDeciderTest {
    private var nowMs = 0L

    private val decider = HomePressDecider(clock = { nowMs })

    private fun advance(ms: Long) {
        nowMs += ms
    }

    private fun atRest() = decider.onHomePressed(
        HomePressSituation.HomeAtRestAlreadyInFront,
        GestureBindings.Defaults,
    )

    @Test
    fun homeIsNotSettledUntilTheWindowHasBeenRestartedAnd1500MsHavePassed() {
        val window = HomeSettleWindow { nowMs }

        assertFalse(window.isSettled())

        window.reset()
        advance(1499)
        assertFalse(window.isSettled())

        advance(1)
        assertTrue(window.isSettled())
    }

    @Test
    fun aPressWithin1500MsOfComingToTheFrontRunsNoBinding() {
        decider.onUnsettled()
        advance(1499)

        assertEquals(HomePressDecision.ShowHomeAtRest, atRest())
    }

    @Test
    fun aPressAfter1500MsIdleAtRestRunsTheBinding() {
        decider.onUnsettled()
        advance(1500)

        assertEquals(HomePressDecision.Run(HomeEvent.OpenSearchRequested), atRest())
    }

    @Test
    fun aTouchEndingRestartsTheWindow() {
        decider.onUnsettled()
        advance(5000)

        decider.onUnsettled()
        advance(1499)

        assertEquals(HomePressDecision.ShowHomeAtRest, atRest())
    }

    @Test
    fun everyPressRestartsTheWindowSoAPressWithin1500MsOfItRunsNoBinding() {
        decider.onUnsettled()
        advance(5000)
        assertEquals(HomePressDecision.Run(HomeEvent.OpenSearchRequested), atRest())

        advance(1499)

        assertEquals(HomePressDecision.ShowHomeAtRest, atRest())
    }

    @Test
    fun aPressWithHomeNotSettledStillRunsNoBindingOnTheSecondPress1500MsLater() {
        decider.onUnsettled()
        advance(1000)
        assertEquals(HomePressDecision.ShowHomeAtRest, atRest())

        advance(1500)

        assertEquals(HomePressDecision.Run(HomeEvent.OpenSearchRequested), atRest())
    }

    @Test
    fun anOpenOverlayClosesWithoutRunningTheBinding() {
        decider.onUnsettled()
        advance(5000)

        assertEquals(
            HomePressDecision.CloseOverlays,
            decider.onHomePressed(HomePressSituation.OverlayOpen, GestureBindings.Defaults),
        )
    }

    @Test
    fun returningFromElsewhereShowsHomeAtRestWithoutRunningTheBinding() {
        decider.onUnsettled()
        advance(5000)

        assertEquals(
            HomePressDecision.ShowHomeAtRest,
            decider.onHomePressed(HomePressSituation.ReturningFromElsewhere, GestureBindings.Defaults),
        )
    }

    @Test
    fun settingsOpenReturnsToHomeClosingSettings() {
        assertEquals(
            HomePressDecision.CloseSettings,
            decider.onHomePressed(HomePressSituation.SettingsOrOnboardingOpen, GestureBindings.Defaults),
        )
    }

    @Test
    fun eachHomeBindingProducesTheSameEventAsTheGestureDispatcher() {
        val app = GestureAction.OpenApp("preview.maps", "Main", BoundAppProfile.Personal)
        val cases = mapOf(
            GestureAction.OpenSearch to HomeEvent.OpenSearchRequested,
            GestureAction.OpenAppList to HomeEvent.OpenAppListRequested,
            GestureAction.OpenWidgetPage to HomeEvent.AddWidgetRequested,
            GestureAction.OpenHomeMenu to HomeEvent.HomeMenuRequested,
            GestureAction.NotificationShade to HomeEvent.NotificationShadeRequested,
            GestureAction.QuickSettings to HomeEvent.QuickSettingsRequested,
            GestureAction.LockScreen to HomeEvent.LockScreenRequested,
            GestureAction.OpenSettings to HomeEvent.OpenSettingsRequested,
            app to HomeEvent.BoundAppRequested(app),
        )
        decider.onUnsettled()
        for ((action, event) in cases) {
            advance(5000)
            val decision = decider.onHomePressed(
                HomePressSituation.HomeAtRestAlreadyInFront,
                GestureBindings(homeWhileHome = action),
            )
            assertEquals(action.toString(), HomePressDecision.Run(event), decision)
        }
    }

    @Test
    fun aNothingBindingNeverRuns() {
        decider.onUnsettled()
        advance(5000)

        assertEquals(
            HomePressDecision.ShowHomeAtRest,
            decider.onHomePressed(
                HomePressSituation.HomeAtRestAlreadyInFront,
                GestureBindings.AllNothing,
            ),
        )
    }
}
