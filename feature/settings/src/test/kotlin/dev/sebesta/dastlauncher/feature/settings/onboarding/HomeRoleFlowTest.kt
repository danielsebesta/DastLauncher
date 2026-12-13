package dev.sebesta.dastlauncher.feature.settings.onboarding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeRoleFlowTest {
    @Test
    fun setAsHomeOpensTheRoleRequestWhenTheDialogIsAvailable() {
        val asking = started().askForHome()

        assertEquals(OnboardingStep.HomeRoleRequest, asking.step)
        assertEquals(emptyList<OnboardingStringId>(), asking.stringIds)
    }

    @Test
    fun unavailableRoleDialogOpensTheDefaultHomeScreen() {
        val asking = started().askForHome(roleDialogAvailable = false)

        assertEquals(OnboardingStep.DefaultHomeApp, asking.step)
        assertTrue(asking.stringIds.isEmpty())
        assertEquals(0, asking.context.role.consecutiveDeclines)
    }

    @Test
    fun grantedRoleOpensReady() {
        val ready = started().askForHome().roleReturned(holdsHomeRole = true)

        assertEquals(OnboardingStep.Ready, ready.step)
        assertEquals(readyCopy, ready.stringIds)
        assertTrue(ready.context.role.holdsHomeRole)
        assertFalse(ready.context.role.onboardingFinished)
        assertEquals(0, ready.context.role.consecutiveDeclines)
    }

    @Test
    fun deniedOrDismissedRoleStaysOnWelcomeAndCounts() {
        val welcome = started().askForHome().roleReturned(holdsHomeRole = false)

        assertEquals(OnboardingStep.Welcome, welcome.step)
        assertEquals(1, welcome.context.role.consecutiveDeclines)
        assertEquals(welcomeCopy + OnboardingStringId.LaterFromSettingsHome, welcome.stringIds)
        assertFalse(welcome.context.role.holdsHomeRole)
    }

    @Test
    fun twoDeclinesSendTheNextPressToTheDefaultHomeScreen() {
        val twice = started().askForHome().roleReturned(
            holdsHomeRole = false,
        ).askForHome().roleReturned(holdsHomeRole = false)

        assertEquals(OnboardingStep.Welcome, twice.step)
        assertEquals(2, twice.context.role.consecutiveDeclines)
        assertEquals(OnboardingStep.DefaultHomeApp, twice.askForHome().step)
    }

    @Test
    fun leavingTheDefaultHomeScreenWithoutTheRoleDoesNotAddADecline() {
        val declinedTwice = started()
            .askForHome()
            .roleReturned(holdsHomeRole = false)
            .askForHome()
            .roleReturned(holdsHomeRole = false)
        val fallback = declinedTwice.askForHome()
        val welcome = fallback.on(OnboardingEvent.DefaultHomeAppReturned(holdsHomeRole = false))

        assertEquals(OnboardingStep.Welcome, welcome.step)
        assertEquals(2, welcome.context.role.consecutiveDeclines)
        assertEquals(OnboardingStep.DefaultHomeApp, welcome.askForHome().step)
    }

    @Test
    fun grantFromTheFallbackOpensReadyAndClearsTheDeclineCount() {
        val ready = started()
            .askForHome()
            .roleReturned(holdsHomeRole = false)
            .askForHome()
            .roleReturned(holdsHomeRole = false)
            .askForHome()
            .on(OnboardingEvent.DefaultHomeAppReturned(holdsHomeRole = true))
        val lost = ready.on(OnboardingEvent.StartEmpty).on(OnboardingEvent.Resumed(holdsHomeRole = false))

        assertEquals(OnboardingStep.Ready, ready.step)
        assertEquals(0, ready.context.role.consecutiveDeclines)
        assertEquals(OnboardingStep.HomeRoleRequest, lost.askForHome().step)
    }

    @Test
    fun resumeDuringTheRoleRequestKeepsTheRequest() {
        val asking = started().askForHome()

        assertEquals(asking, asking.on(OnboardingEvent.Resumed(holdsHomeRole = false)))
        assertEquals(asking, asking.on(OnboardingEvent.Resumed(holdsHomeRole = true)))
    }

    @Test
    fun setAsHomeFromTheCardUsesTheSameRequest() {
        val asking = started().on(OnboardingEvent.LookAroundFirst).askForHome()

        assertEquals(OnboardingStep.HomeRoleRequest, asking.step)
        val handoff = asking as OnboardingState.Handoff
        assertEquals(OnboardingStep.Browsing, handoff.returnStep)
        assertEquals(RoleAttempt.SetAsHome, handoff.attempt)
    }

    @Test
    fun resumeThatFindsTheRoleOpensReady() {
        val ready = started().on(OnboardingEvent.Resumed(holdsHomeRole = true))

        assertEquals(OnboardingStep.Ready, ready.step)
        assertTrue(ready.context.role.holdsHomeRole)
    }
}
