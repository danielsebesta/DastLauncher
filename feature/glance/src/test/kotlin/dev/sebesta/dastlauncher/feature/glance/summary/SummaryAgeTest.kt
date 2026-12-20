package dev.sebesta.dastlauncher.feature.glance.summary

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.glance.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SummaryAgeTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val now = 10 * MINUTE

    @Test
    fun aNotificationUnderAMinuteOldReadsAsJustNow() {
        assertEquals(context.getString(R.string.glance_summary_just_now), relativeTime(context, now - 30_000L, now))
    }

    @Test
    fun aNotificationFromTheFutureReadsAsJustNow() {
        assertEquals(context.getString(R.string.glance_summary_just_now), relativeTime(context, now + MINUTE, now))
    }

    @Test
    fun anOlderNotificationKeepsItsAge() {
        assertNotEquals(
            context.getString(R.string.glance_summary_just_now),
            relativeTime(context, now - 5 * MINUTE, now),
        )
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}
