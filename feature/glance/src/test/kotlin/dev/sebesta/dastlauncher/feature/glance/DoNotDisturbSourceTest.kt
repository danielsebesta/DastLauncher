package dev.sebesta.dastlauncher.feature.glance

import android.app.NotificationManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The system filter as the header reads it: every restrictive filter is Do Not Disturb on. */
class DoNotDisturbSourceTest {
    @Test
    fun theAllFilterIsDoNotDisturbOff() {
        assertFalse(interruptionFilterMeansDoNotDisturbOn(NotificationManager.INTERRUPTION_FILTER_ALL))
    }

    @Test
    fun everyRestrictiveFilterIsDoNotDisturbOn() {
        assertTrue(interruptionFilterMeansDoNotDisturbOn(NotificationManager.INTERRUPTION_FILTER_PRIORITY))
        assertTrue(interruptionFilterMeansDoNotDisturbOn(NotificationManager.INTERRUPTION_FILTER_NONE))
        assertTrue(interruptionFilterMeansDoNotDisturbOn(NotificationManager.INTERRUPTION_FILTER_ALARMS))
        assertTrue(interruptionFilterMeansDoNotDisturbOn(NotificationManager.INTERRUPTION_FILTER_UNKNOWN))
    }
}
