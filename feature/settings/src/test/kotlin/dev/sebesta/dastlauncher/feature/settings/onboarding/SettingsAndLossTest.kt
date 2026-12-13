package dev.sebesta.dastlauncher.feature.settings.onboarding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsAndLossTest {
    @Test
    fun finishedLauncherIconOpensSettings() {
        val settings = started(onboardingFinished = true, holdsHomeRole = true)

        assertEquals(OnboardingStep.Settings, settings.step)
        assertEquals(listOf(OnboardingStringId.HomeScreenApp), settings.stringIds)
        val needsAttention = started(
            entry = OnboardingEntry.Home,
            onboardingFinished = true,
            holdsHomeRole = false,
        ).on(OnboardingEvent.OpenLauncherIcon)
        assertEquals(OnboardingStep.Settings, needsAttention.step)
        assertTrue(needsAttention.stringIds.contains(OnboardingStringId.NeedsAttentionNotHome))
        assertTrue(needsAttention.stringIds.contains(OnboardingStringId.HomeScreenApp))
    }

    @Test
    fun homeScreenAppKeepsItsPlaceUntilHomeClosesSettings() {
        val settings = started(entry = OnboardingEntry.Home).on(OnboardingEvent.OpenSettings(SettingsRoute.AppListRow))
        val system = settings.on(OnboardingEvent.OpenHomeScreenApp)
        val returned = system.on(OnboardingEvent.DefaultHomeAppReturned(holdsHomeRole = false))
        val reopened = returned.on(OnboardingEvent.HomePressed).on(OnboardingEvent.OpenSettings(SettingsRoute.HomeMenu))

        assertEquals(OnboardingStep.DefaultHomeApp, system.step)
        assertEquals(SettingsPlace.Home, system.context.settingsPlace)
        assertEquals(OnboardingStep.Settings, returned.step)
        assertEquals(SettingsPlace.Home, returned.context.settingsPlace)
        assertEquals(SettingsPlace.Root, reopened.context.settingsPlace)
    }

    @Test
    fun homeClosesSettingsOpenedOverReadyAndFinishes() {
        val home = grantedReady()
            .on(OnboardingEvent.OpenSettings(SettingsRoute.Gear))
            .on(OnboardingEvent.HomePressed)

        assertEquals(OnboardingStep.Home, home.step)
        assertTrue(home.context.role.onboardingFinished)
        assertEquals(SettingsPlace.Root, home.context.settingsPlace)
    }

    @Test
    fun becomingHomeFromSettingsShowsReadyOnTheWayHome() {
        val settings = started()
            .on(OnboardingEvent.OpenSettings(SettingsRoute.AppListRow))
            .on(OnboardingEvent.OpenHomeScreenApp)
            .on(OnboardingEvent.DefaultHomeAppReturned(holdsHomeRole = true))
        val ready = settings.on(OnboardingEvent.HomePressed)

        assertEquals(OnboardingStep.Settings, settings.step)
        assertTrue(settings.context.role.holdsHomeRole)
        assertFalse(settings.context.role.onboardingFinished)
        assertEquals(OnboardingStep.Ready, ready.step)
    }

    @Test
    fun losingTheRoleReturnsToTheFlowWithoutADialog() {
        val home = started(entry = OnboardingEntry.Home, holdsHomeRole = true, onboardingFinished = true)
        val lost = home.on(OnboardingEvent.Resumed(holdsHomeRole = false))
        val coldStart = started(entry = OnboardingEntry.Home, holdsHomeRole = false, onboardingFinished = true)

        assertEquals(OnboardingStep.Browsing, lost.step)
        assertTrue(lost.context.notHomeCardVisible)
        assertTrue(lost.context.role.onboardingFinished)
        assertNotEquals(OnboardingStep.HomeRoleRequest, lost.step)
        assertTrue(lost.stringIds.contains(OnboardingStringId.NotHomeCard))
        assertEquals(OnboardingStep.Browsing, coldStart.step)
        assertTrue(coldStart.context.notHomeCardVisible)
        val inSettings = home.on(OnboardingEvent.OpenSettings(SettingsRoute.SearchResult))
            .on(OnboardingEvent.Resumed(holdsHomeRole = false))
        assertEquals(OnboardingStep.Settings, inSettings.step)
        assertTrue(inSettings.stringIds.contains(OnboardingStringId.NeedsAttentionNotHome))
        assertTrue(inSettings.stringIds.contains(OnboardingStringId.PrivateSpaceNeedsHome))
    }

    @Test
    fun finishedRoleRequestDoesNotOpenReadyAgain() {
        val settings = started(entry = OnboardingEntry.Home, holdsHomeRole = true, onboardingFinished = true)
            .on(OnboardingEvent.Resumed(holdsHomeRole = false))
            .on(OnboardingEvent.OpenSettings(SettingsRoute.AppListRow))
            .askForHome()
            .roleReturned(holdsHomeRole = true)

        assertEquals(OnboardingStep.Settings, settings.step)
        assertTrue(settings.context.role.holdsHomeRole)
        assertTrue(settings.context.role.onboardingFinished)
    }

    @Test
    fun everySettingsRouteStaysAvailable() {
        val home = started(entry = OnboardingEntry.Home, holdsHomeRole = true, onboardingFinished = true)

        SettingsRoute.entries.forEach { route ->
            assertEquals(OnboardingStep.Settings, home.on(OnboardingEvent.OpenSettings(route)).step)
        }
        assertEquals(OnboardingStringId.SettingsLabel, SettingsRoute.AppListRow.label)
        assertEquals(OnboardingStringId.DastLauncherSettings, SettingsRoute.SearchResult.label)
        assertEquals(OnboardingStringId.SettingsLabel, SettingsRoute.HomeMenu.label)
        assertNull(SettingsRoute.Gear.label)
    }

    private fun grantedReady(): OnboardingState = started().askForHome().roleReturned(holdsHomeRole = true)
}
