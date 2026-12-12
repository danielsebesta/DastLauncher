package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowApplication

/** The calendar permission as the header itself reads it, grant by grant and denial by denial. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB")
internal class AndroidCalendarAccessTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val shadow: ShadowApplication =
        shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>())

    @Test
    fun withoutThePermissionThePromptShowsUntilItIsDismissed() {
        shadow.denyPermissions(CalendarAccess.PERMISSION)
        val access = AndroidCalendarAccess(context)

        assertFalse(access.granted)
        assertTrue(access.promptVisible)

        access.dismissPrompt()

        assertFalse(access.promptVisible)
    }

    @Test
    fun grantingThePermissionHidesThePromptAndBringingItBackShowsItAgain() {
        shadow.grantPermissions(CalendarAccess.PERMISSION)
        val access = AndroidCalendarAccess(context)

        assertTrue(access.granted)
        assertFalse(access.promptVisible)

        shadow.denyPermissions(CalendarAccess.PERMISSION)
        access.refresh()

        assertFalse(access.granted)
        assertTrue(access.promptVisible)
    }

    @Test
    fun aDismissalDoesNotSurviveAGrant() {
        shadow.denyPermissions(CalendarAccess.PERMISSION)
        val access = AndroidCalendarAccess(context)
        access.dismissPrompt()

        shadow.grantPermissions(CalendarAccess.PERMISSION)
        access.refresh()
        shadow.denyPermissions(CalendarAccess.PERMISSION)
        access.refresh()

        assertTrue(access.promptVisible)
    }
}
