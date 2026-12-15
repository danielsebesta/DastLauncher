package dev.sebesta.dastlauncher.feature.apppopup.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RowNotificationRelativeTimeTest {
    @Test
    fun aNotificationPostedAfterNowReadsAsJustPosted() {
        val now = 10 * MINUTE

        assertEquals(relativeTime(postedAtMillis = now, nowMillis = now), relativeTime(now + 5 * MINUTE, now))
    }

    @Test
    fun anEarlierNotificationKeepsItsAge() {
        val now = 10 * MINUTE

        val text = relativeTime(postedAtMillis = now - 5 * MINUTE, nowMillis = now)

        assertNotEquals(relativeTime(postedAtMillis = now, nowMillis = now), text)
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}
