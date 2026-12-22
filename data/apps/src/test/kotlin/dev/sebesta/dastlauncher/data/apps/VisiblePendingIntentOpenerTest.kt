package dev.sebesta.dastlauncher.data.apps

import android.app.Application
import android.app.PendingIntent
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29, 34, 36])
class VisiblePendingIntentOpenerTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val opener = VisiblePendingIntentOpener(application, ClipRevealLaunchOrigin())

    private fun screen(flags: Int = 0): PendingIntent = PendingIntent.getActivity(
        application,
        0,
        Intent("player").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_IMMUTABLE or flags,
    )

    @Test
    fun `a player screen opens`() {
        assertTrue(opener.open(screen(), SourceBounds(0, 0, 10, 10)))
        assertEquals("player", shadowOf(application).nextStartedActivity.action)
    }

    @Test
    fun `a cancelled screen reports that nothing opened`() {
        val cancelled = screen().apply { cancel() }

        assertFalse(opener.open(cancelled, null))
    }
}
