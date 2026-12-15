package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.content.Context
import android.os.ParcelFormatException
import android.os.Process
import android.service.notification.StatusBarNotification
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.notifications.inbox.AppTarget
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationContent
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationRanking
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The rebuild reads every active notification on a worker with no handler, so a notification whose content cannot be
 * read (a `Parcelable` extra of a class this build cannot load, a profile the system refuses to describe) must cost
 * its own row only instead of killing the process and every other row with it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ActiveNotificationMappingTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val mapper = StatusBarNotificationMapper(context, FakeAppIndexRepository())

    @Test
    fun `a notification that throws while it is read is dropped and the rest survive`() {
        val unreadable = statusBar(id = 1)
        val readable = statusBar(id = 2)

        val records = listOf(unreadable, readable).mapActiveOrSkippingFailures { posted ->
            if (posted.id == unreadable.id) throw ParcelFormatException("unreadable extras") else record(posted)
        }

        assertEquals(listOf(record(readable)), records)
    }

    @Test
    fun `a snapshot of only unreadable notifications is empty instead of fatal`() {
        val records = listOf(statusBar(id = 1), statusBar(id = 2)).mapActiveOrSkippingFailures {
            throw ParcelFormatException("unreadable extras")
        }

        assertEquals(emptyList<IncomingNotification>(), records)
    }

    @Test
    fun `a readable notification still maps`() {
        val posted = statusBar(id = 3)

        val records = listOf(posted).mapActiveOrSkippingFailures {
            mapper.map(it, NotificationImportance.DEFAULT, matchesInterruptionFilter = true)
        }

        assertEquals(posted.key, records.single().key)
        assertEquals(1_000L, records.single().postedAtMillis)
    }

    private fun record(posted: StatusBarNotification): IncomingNotification = IncomingNotification(
        key = posted.key,
        app = AppTarget("com.example.chat", "Chat", ProfileRef(id = "0", kind = ProfileKind.PERSONAL)),
        postedAtMillis = posted.postTime,
        content = NotificationContent(),
        ranking = NotificationRanking(NotificationImportance.DEFAULT),
    )

    private fun statusBar(id: Int): StatusBarNotification = StatusBarNotification(
        PACKAGE_NAME,
        PACKAGE_NAME,
        id,
        null,
        10_000,
        10_000,
        0,
        Notification.Builder(context, CHANNEL).build(),
        Process.myUserHandle(),
        1_000L,
    )

    private companion object {
        const val CHANNEL = "messages"
        const val PACKAGE_NAME = "com.example.chat"
    }
}
