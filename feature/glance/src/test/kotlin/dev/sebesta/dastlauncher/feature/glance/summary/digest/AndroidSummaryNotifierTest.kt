package dev.sebesta.dastlauncher.feature.glance.summary.digest

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.glance.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** The scheduled summary's notification: two numbers, a quiet channel, and nothing else. */
@RunWith(RobolectricTestRunner::class)
internal class AndroidSummaryNotifierTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val manager = context.getSystemService(NotificationManager::class.java)

    @Test
    fun theSummarySaysHowManyNotificationsFromHowManyApps() {
        AndroidSummaryNotifier(context).post(DigestCounts(notifications = 12, apps = 4))

        val posted = shadowOf(manager).allNotifications.single()
        assertEquals(
            context.resources.getQuantityString(
                R.plurals.glance_summary_apps,
                4,
                context.resources.getQuantityString(R.plurals.glance_summary_notifications, 12, 12),
                4,
            ),
            posted.extras.getCharSequence(Notification.EXTRA_TEXT).toString(),
        )
    }

    @Test
    fun theSummaryCarriesNoContentAndNoAppName() {
        AndroidSummaryNotifier(context).post(DigestCounts(notifications = 3, apps = 1))

        val posted = shadowOf(manager).allNotifications.single()
        val printed = listOf(
            posted.extras.getCharSequence(Notification.EXTRA_TEXT),
            posted.extras.getCharSequence(Notification.EXTRA_TITLE),
            posted.extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)?.joinToString(),
        ).joinToString(" ")

        listOf("Chat", "Alice", "@", "http").forEach { leak ->
            assertFalse("the summary says $leak", printed.contains(leak))
        }
    }

    @Test
    fun theChannelIsQuietAndPostsNoBadge() {
        AndroidSummaryNotifier(context).post(DigestCounts(notifications = 1, apps = 1))

        val channel = manager.getNotificationChannel(AndroidSummaryNotifier.CHANNEL_ID)

        assertEquals(NotificationManager.IMPORTANCE_LOW, channel.importance)
        assertFalse(channel.canShowBadge())
    }
}
