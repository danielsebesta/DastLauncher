package dev.sebesta.dastlauncher.feature.glance.summary.digest

import android.app.AlarmManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowAlarmManager

/**
 * The scheduled summary's alarm as the platform sees it: one inexact alarm that needs no permission (the digest is
 * minutes-tolerant, so `SCHEDULE_EXACT_ALARM` is never requested), replaced rather than stacked, and gone on cancel.
 */
@RunWith(RobolectricTestRunner::class)
internal class AndroidSummaryAlarmsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val alarms = AndroidSummaryAlarms(context)

    @Test
    fun `arming schedules one inexact alarm that may run while the device idles`() {
        val triggerAt = 1_800_000_000_000L

        alarms.setAt(triggerAt)

        val scheduled = shadowOf(alarmManager).scheduledAlarms.single()
        assertEquals(triggerAt, scheduled.triggerAtMs)
        assertTrue("the digest may fire late, never exactly", scheduled.isAllowWhileIdle)
        assertEquals(
            "an inexact alarm, so no SCHEDULE_EXACT_ALARM permission is needed",
            ShadowAlarmManager.WINDOW_HEURISTIC,
            scheduled.windowLengthMs,
        )
        val intent = shadowOf(scheduled.operation).savedIntent
        assertNotNull(intent)
        assertEquals(SummaryDigestIntents.ACTION_FIRE, intent?.action)
        assertEquals(context.packageName, intent?.`package`)
    }

    @Test
    fun `arming again replaces the pending alarm instead of stacking a second`() {
        alarms.setAt(1_800_000_000_000L)
        alarms.setAt(1_800_000_100_000L)

        val scheduled = shadowOf(alarmManager).scheduledAlarms
        assertEquals("one alarm, never two", 1, scheduled.size)
        assertEquals(1_800_000_100_000L, scheduled.single().triggerAtMs)
    }

    @Test
    fun `cancelling leaves no pending alarm`() {
        alarms.setAt(1_800_000_000_000L)

        alarms.cancel()

        assertTrue(shadowOf(alarmManager).scheduledAlarms.isEmpty())
    }

    @Test
    fun `a cancelled alarm can be armed again`() {
        alarms.setAt(1_800_000_000_000L)
        alarms.cancel()

        alarms.setAt(1_800_000_200_000L)

        assertEquals(1_800_000_200_000L, shadowOf(alarmManager).scheduledAlarms.single().triggerAtMs)
    }
}
