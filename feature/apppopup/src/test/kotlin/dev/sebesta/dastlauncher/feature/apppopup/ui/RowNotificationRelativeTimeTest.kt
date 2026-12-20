package dev.sebesta.dastlauncher.feature.apppopup.ui

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RowNotificationRelativeTimeTest {
    @Test
    fun aNotificationPostedAfterNowReadsAsJustNow() {
        val now = 10 * MINUTE

        assertNull(relativeTime(postedAtMillis = now + 5 * MINUTE, nowMillis = now))
    }

    @Test
    fun aNotificationUnderAMinuteOldReadsAsJustNow() {
        val now = 10 * MINUTE

        assertNull(relativeTime(postedAtMillis = now - 30_000L, nowMillis = now))
    }

    @Test
    fun anEarlierNotificationKeepsItsAge() {
        val now = 10 * MINUTE

        assertNotNull(relativeTime(postedAtMillis = now - 5 * MINUTE, nowMillis = now))
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}
