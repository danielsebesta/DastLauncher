package dev.sebesta.dastlauncher.feature.home.gesture

import android.content.Context
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** The shade call's failure paths (gestures spec rule 41 and criterion 15): a refusal is reported, never thrown. */
@RunWith(RobolectricTestRunner::class)
class NotificationShadeOpenerTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    @Test
    fun aSuccessfulCallOpensTheShade() {
        var called = false
        val opener = AndroidNotificationShadeOpener(context) {
            called = true
            true
        }

        assertTrue(opener.open())
        assertTrue(called)
    }

    @Test
    fun aCallThatRefusesReportsFailure() {
        val opener = AndroidNotificationShadeOpener(context) { false }

        assertFalse(opener.open())
    }

    @Test
    fun aCallThatThrowsReportsFailureInsteadOfThrowing() {
        val opener = AndroidNotificationShadeOpener(context) { throw NoSuchMethodException("expandNotificationsPanel") }

        assertFalse(opener.open())
    }
}
