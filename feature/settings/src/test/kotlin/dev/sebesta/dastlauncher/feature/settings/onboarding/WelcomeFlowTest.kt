package dev.sebesta.dastlauncher.feature.settings.onboarding

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WelcomeFlowTest {
    @Test
    fun launcherIconOpensWelcomeBeforeTheRoleIsHeld() {
        val welcome = started()

        assertEquals(OnboardingStep.Welcome, welcome.step)
        assertEquals(ThumbSide.Right, welcome.context.thumbSide)
        assertFalse(welcome.context.role.holdsHomeRole)
        assertFalse(welcome.context.role.onboardingFinished)
        assertEquals(welcomeCopy, welcome.stringIds)
    }

    @Test
    fun thumbSideStartsOnTheRightAndCanMoveToTheLeft() {
        val left = started().on(OnboardingEvent.ChooseThumbSide(ThumbSide.Left))

        assertEquals(ThumbSide.Left, left.context.thumbSide)
        assertEquals(ThumbSide.Left, left.on(OnboardingEvent.LookAroundFirst).context.thumbSide)
    }

    @Test
    fun lookAroundFirstShowsHomeWithTheNotHomeCard() {
        val browsing = started().on(OnboardingEvent.LookAroundFirst)

        assertEquals(OnboardingStep.Browsing, browsing.step)
        assertTrue(browsing.context.notHomeCardVisible)
        assertFalse(browsing.context.role.onboardingFinished)
        assertEquals(
            listOf(
                OnboardingStringId.NotHomeCard,
                OnboardingStringId.NotNow,
                OnboardingStringId.ShortcutsWhenHome,
                OnboardingStringId.SetAsHome,
            ),
            browsing.stringIds,
        )
        assertTrue(
            browsing.availableCapabilities.containsAll(
                listOf(
                    HomeCapability.AppList,
                    HomeCapability.Rail,
                    HomeCapability.Launching,
                    HomeCapability.Favourites,
                    HomeCapability.Folders,
                    HomeCapability.Hiding,
                    HomeCapability.Renaming,
                    HomeCapability.Search,
                    HomeCapability.WorkProfileStatus,
                    HomeCapability.Previews,
                    HomeCapability.MediaControls,
                    HomeCapability.Widgets,
                    HomeCapability.Settings,
                    HomeCapability.Backup,
                ),
            ),
        )
        assertFalse(browsing.availableCapabilities.contains(HomeCapability.AppShortcuts))
        assertFalse(browsing.availableCapabilities.contains(HomeCapability.ShortcutSearch))
        assertFalse(browsing.availableCapabilities.contains(HomeCapability.PinRequests))
        assertFalse(browsing.availableCapabilities.contains(HomeCapability.WorkProfilePause))
        assertFalse(browsing.availableCapabilities.contains(HomeCapability.PrivateSpace))
    }

    @Test
    fun notNowHidesTheCardUntilTheNextStart() {
        val hidden = started(entry = OnboardingEntry.Home).on(OnboardingEvent.NotNow)

        assertFalse(hidden.context.notHomeCardVisible)
        assertFalse(hidden.stringIds.contains(OnboardingStringId.NotHomeCard))
        assertEquals(hidden, hidden.on(OnboardingEvent.Resumed(holdsHomeRole = false)))
        assertTrue(started(entry = OnboardingEntry.Home).context.notHomeCardVisible)
    }

    @Test
    fun homeOnWelcomeClosesItOntoTheCard() {
        val browsing = started().on(OnboardingEvent.HomePressed)

        assertEquals(OnboardingStep.Browsing, browsing.step)
        assertTrue(browsing.context.notHomeCardVisible)
        assertFalse(browsing.context.role.onboardingFinished)
    }

    @Test
    fun welcomeDoesNotRequestAPermission() {
        val welcome = started()

        assertEquals(
            setOf(
                OnboardingStep.Welcome,
                OnboardingStep.HomeRoleRequest,
                OnboardingStep.DefaultHomeApp,
                OnboardingStep.Browsing,
                OnboardingStep.Settings,
            ),
            setOf(
                welcome.step,
                welcome.askForHome().step,
                welcome.askForHome(roleDialogAvailable = false).step,
                welcome.on(OnboardingEvent.LookAroundFirst).step,
                welcome.on(OnboardingEvent.HomePressed).step,
                welcome.on(OnboardingEvent.OpenSettings(SettingsRoute.AppListRow)).step,
            ),
        )
    }

    @Test
    fun launcherIconReturnsToWelcomeWhileOnboardingIsUnfinished() {
        val browsing = started(entry = OnboardingEntry.Home)

        assertEquals(OnboardingStep.Welcome, browsing.on(OnboardingEvent.OpenLauncherIcon).step)
    }
}
