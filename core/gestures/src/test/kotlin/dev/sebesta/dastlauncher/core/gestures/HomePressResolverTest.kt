package dev.sebesta.dastlauncher.core.gestures

import org.junit.Assert.assertEquals
import org.junit.Test

class HomePressResolverTest {
    private val resolver = HomePressResolver()

    @Test
    fun `settings open returns to home and closes settings`() {
        assertEquals(
            HomePressResult.ReturnToHomeClosingSettings,
            resolver.onHomePressed(HomePressSituation.SettingsOrOnboardingOpen, 0L),
        )
    }

    @Test
    fun `overlay open closes overlays and runs no binding`() {
        assertEquals(
            HomePressResult.CloseOverlaysToHome,
            resolver.onHomePressed(HomePressSituation.OverlayOpen, 0L),
        )
    }

    @Test
    fun `home at rest already in front runs the binding`() {
        assertEquals(
            HomePressResult.RunHomeWhileHomeBinding,
            resolver.onHomePressed(HomePressSituation.HomeAtRestAlreadyInFront, 0L),
        )
    }

    @Test
    fun `returning from elsewhere shows home and runs no binding`() {
        assertEquals(
            HomePressResult.ShowHomeAtRest,
            resolver.onHomePressed(HomePressSituation.ReturningFromElsewhere, 0L),
        )
    }

    @Test
    fun `a second press within 500 ms of a binding is ignored`() {
        resolver.onHomePressed(HomePressSituation.HomeAtRestAlreadyInFront, 1_000L)
        assertEquals(
            HomePressResult.IgnoredWithinDebounce,
            resolver.onHomePressed(HomePressSituation.HomeAtRestAlreadyInFront, 1_400L),
        )
        assertEquals(
            HomePressResult.RunHomeWhileHomeBinding,
            resolver.onHomePressed(HomePressSituation.HomeAtRestAlreadyInFront, 1_600L),
        )
    }

    @Test
    fun `a press that closes an overlay is not swallowed by the binding debounce`() {
        resolver.onHomePressed(HomePressSituation.HomeAtRestAlreadyInFront, 1_000L)
        assertEquals(
            HomePressResult.CloseOverlaysToHome,
            resolver.onHomePressed(HomePressSituation.OverlayOpen, 1_200L),
        )
    }

    @Test
    fun `closing an overlay does not start the binding debounce`() {
        resolver.onHomePressed(HomePressSituation.OverlayOpen, 1_000L)
        assertEquals(
            HomePressResult.RunHomeWhileHomeBinding,
            resolver.onHomePressed(HomePressSituation.HomeAtRestAlreadyInFront, 1_100L),
        )
    }
}
