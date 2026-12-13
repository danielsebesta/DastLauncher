package dev.sebesta.dastlauncher.data.notifications.inbox

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The pure home-visibility rules: a notification the system suppressed under the current interruption filter is
 * hidden from home only while the filter actually hides filtered notifications and respecting it is on.
 */
class NotificationVisibilityTest {
    @Test
    fun aSuppressedNotificationIsHiddenFromHomeWhileARestrictiveFilterIsOn() {
        val suppressed = sampleNotification(
            ranking = NotificationRanking(NotificationImportance.HIGH, matchesInterruptionFilter = false),
        )

        assertFalse(suppressed.showsOnHome(NotificationSettings(), InterruptionFilter.PRIORITY))
        assertFalse(suppressed.countsForBadge(NotificationSettings(), InterruptionFilter.NONE))
        assertFalse(suppressed.showsOnHome(NotificationSettings(), InterruptionFilter.ALARMS))
    }

    @Test
    fun aNotificationMatchingTheFilterShowsOnHome() {
        val allowed = sampleNotification(
            ranking = NotificationRanking(NotificationImportance.HIGH, matchesInterruptionFilter = true),
        )

        assertTrue(allowed.showsOnHome(NotificationSettings(), InterruptionFilter.PRIORITY))
        assertTrue(allowed.countsForBadge(NotificationSettings(), InterruptionFilter.PRIORITY))
    }

    @Test
    fun turningRespectOffShowsASuppressedNotificationAgain() {
        val suppressed = sampleNotification(
            ranking = NotificationRanking(NotificationImportance.HIGH, matchesInterruptionFilter = false),
        )
        val settings = NotificationSettings(respectDoNotDisturb = false)

        assertTrue(suppressed.showsOnHome(settings, InterruptionFilter.PRIORITY))
        assertTrue(suppressed.countsForBadge(settings, InterruptionFilter.PRIORITY))
    }

    @Test
    fun withNoRestrictiveFilterNothingIsHiddenByDoNotDisturb() {
        val suppressed = sampleNotification(
            ranking = NotificationRanking(NotificationImportance.HIGH, matchesInterruptionFilter = false),
        )

        assertTrue(suppressed.showsOnHome(NotificationSettings(), InterruptionFilter.ALL))
        assertTrue(suppressed.countsForBadge(NotificationSettings(), InterruptionFilter.ALL))
    }
}
