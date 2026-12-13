package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.os.Process
import android.os.UserHandle
import android.service.notification.StatusBarNotification
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Reads a notification the system delivered into the facts the inbox stores. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StatusBarNotificationMapperTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val mapper = StatusBarNotificationMapper(context)

    @Test
    fun `title and body arrive as the row's text`() {
        val mapped = mapped(notification(title = "Anna", body = "On my way"))

        assertEquals("Anna", mapped.content.title)
        assertEquals("On my way", mapped.content.body)
    }

    @Test
    fun `messaging lines arrive as conversation lines`() {
        val mapped = mapped(
            notificationWith { builder ->
                builder.addExtras(
                    Bundle().apply {
                        putParcelableArray(
                            Notification.EXTRA_MESSAGES,
                            arrayOf<Parcelable>(message("Anna", "On my way"), message("Anna", "Two minutes")),
                        )
                    },
                )
            },
        )

        assertEquals(
            listOf("Anna" to "On my way", "Anna" to "Two minutes"),
            mapped.content.messages.map { it.sender to it.text },
        )
    }

    @Test
    fun `the newest posted notification carries its post time`() {
        val mapped = mapped(notification(title = "Anna"), postTime = 4_200L)

        assertEquals(4_200L, mapped.postedAtMillis)
        assertTrue(mapped.key.endsWith("|1|null|10000"))
    }

    @Test
    fun `an ongoing notification is marked ongoing`() {
        val mapped = mapped(notificationWith { it.setOngoing(true) })

        assertTrue(mapped.flags.ongoingEvent)
    }

    @Test
    fun `a group summary is marked as one`() {
        val mapped = mapped(
            notificationWith {
                it.setGroup("chat")
                it.setGroupSummary(true)
            },
        )

        assertEquals("chat", mapped.flags.group?.key)
        assertTrue(mapped.flags.group?.summary == true)
    }

    @Test
    fun `a secret notification keeps its visibility`() {
        val mapped = mapped(notificationWith { it.setVisibility(Notification.VISIBILITY_SECRET) })

        assertTrue(mapped.flags.secret)
    }

    @Test
    fun `a media notification is marked as media`() {
        val mapped = mapped(
            notificationWith {
                it.addExtras(Bundle().apply { putString(Notification.EXTRA_MEDIA_SESSION, "session") })
            },
        )

        assertTrue(mapped.flags.mediaSession)
    }

    @Test
    fun `progress arrives with its maximum`() {
        val mapped = mapped(
            notificationWith { it.setProgress(100, 40, false) },
        )

        assertEquals(40, mapped.content.progress?.current)
        assertEquals(100, mapped.content.progress?.max)
        assertFalse(mapped.content.progress?.indeterminate == true)
    }

    @Test
    fun `a notification without progress has none`() {
        assertNull(mapped(notification(title = "Anna")).content.progress)
    }

    @Test
    fun `the profile is the poster's own`() {
        val mapped = mapped(notification(title = "Anna"))

        assertEquals(ProfileKind.PERSONAL, mapped.app.profile.kind)
        assertNotNull(mapped.app.profile.id)
    }

    @Test
    fun `an app without a label falls back to its package name`() {
        assertEquals("com.example.chat", mapped(notification(title = "Anna")).app.label)
    }

    @Test
    fun `the ranking facts are the ones the listener read`() {
        val mapped = mapper.map(
            notification = statusBar(notification(title = "Anna")),
            importance = NotificationImportance.LOW,
            matchesInterruptionFilter = false,
        )

        assertEquals(NotificationImportance.LOW, mapped.ranking.importance)
        assertFalse(mapped.ranking.matchesInterruptionFilter)
    }

    private fun mapped(notification: Notification, postTime: Long = 1_000L) =
        mapper.map(statusBar(notification, postTime), NotificationImportance.DEFAULT, matchesInterruptionFilter = true)

    private fun notification(title: String = "", body: String = "") = notificationWith { builder ->
        builder.setContentTitle(title)
        builder.setContentText(body)
        builder.setStyle(Notification.BigTextStyle().bigText(body))
    }

    private fun notificationWith(build: (Notification.Builder) -> Unit): Notification {
        val builder = Notification.Builder(context, CHANNEL)
        build(builder)
        return builder.build()
    }

    private fun message(sender: String, text: String): Bundle = Bundle().apply {
        putCharSequence("sender", sender)
        putCharSequence("text", text)
        putLong("time", 1_000L)
    }

    private fun statusBar(
        notification: Notification,
        postTime: Long = 1_000L,
        user: UserHandle = Process.myUserHandle(),
    ) = StatusBarNotification(
        PACKAGE_NAME,
        PACKAGE_NAME,
        1,
        null,
        10_000,
        10_000,
        0,
        notification,
        user,
        postTime,
    )

    private companion object {
        const val CHANNEL = "messages"
        const val PACKAGE_NAME = "com.example.chat"
    }
}
