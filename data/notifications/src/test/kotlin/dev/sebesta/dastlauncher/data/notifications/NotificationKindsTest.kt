package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.app.Person
import android.content.Context
import android.os.Bundle
import android.service.notification.StatusBarNotification
import android.widget.RemoteViews
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.core.model.NotificationActionKind
import dev.sebesta.dastlauncher.core.model.NotificationPictureKind
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationStore
import dev.sebesta.dastlauncher.data.notifications.model.SheetChronometer
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NotificationKindsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val apps = AppNotificationFixtures(context)
    private val mapper = testMapper(context)
    private val store = NotificationStore("dev.sebesta.dastlauncher")

    @Test
    fun `an incoming call can be answered and declined once each`() {
        val answer = apps.pendingIntent()
        val decline = apps.pendingIntent()
        val entry = card {
            setStyle(Notification.CallStyle.forIncomingCall(AppNotificationFixtures.ALICE, decline, answer))
            setFullScreenIntent(apps.pendingIntent(), true)
            addAction(Notification.Action.Builder(null, "Answer", answer).build())
        }

        assertEquals("Alice", entry.title)
        assertEquals(NotificationPictureKind.Caller, entry.avatar?.kind)
        assertEquals(
            listOf(NotificationActionKind.AnswerCall, NotificationActionKind.DeclineCall),
            entry.actions.map { it.kind },
        )
    }

    @Test
    fun `a call stands above newer cards`() {
        val call = post(id = 1) {
            setStyle(
                Notification.CallStyle.forIncomingCall(
                    AppNotificationFixtures.ALICE,
                    apps.pendingIntent(),
                    apps.pendingIntent(),
                ),
            )
            setFullScreenIntent(apps.pendingIntent(), true)
        }

        assertEquals(listOf("Alice", "Newer"), titles(call, post(id = 2) { setContentTitle("Newer") }))
    }

    @Test
    fun `a call on a quiet channel still stands on top`() {
        val call = post(id = 1) {
            setStyle(Notification.CallStyle.forOngoingCall(AppNotificationFixtures.ALICE, apps.pendingIntent()))
            setFullScreenIntent(apps.pendingIntent(), true)
        }
        store.post(
            mapper.map(
                call,
                NotificationImportance.LOW,
                matchesInterruptionFilter = true,
                hints = NotificationHints(),
            ),
        )

        assertEquals(listOf("Alice", "Newer"), titles(post(id = 2) { setContentTitle("Newer") }))
    }

    @Test
    fun `an ongoing call ticks up and can be hung up but not dismissed`() {
        val entry = card(ongoing = true) {
            setStyle(Notification.CallStyle.forOngoingCall(AppNotificationFixtures.ALICE, apps.pendingIntent()))
            setFullScreenIntent(apps.pendingIntent(), true)
            setWhen(5_000L)
            setUsesChronometer(true)
        }

        assertEquals(listOf(NotificationActionKind.HangUpCall), entry.actions.map { it.kind })
        assertEquals(SheetChronometer(baseMillis = 5_000L, countsDown = false), entry.chronometer)
        assertFalse(entry.clearable)
    }

    @Test
    fun `a timer counts down`() {
        val entry = card {
            setContentTitle("Timer")
            setWhen(90_000L)
            setUsesChronometer(true)
            setChronometerCountDown(true)
        }

        assertEquals(SheetChronometer(baseMillis = 90_000L, countsDown = true), entry.chronometer)
    }

    @Test
    fun `a download shows how far it is`() {
        val entry = card {
            setContentTitle("map.zip")
            setProgress(100, 40, false)
        }

        assertEquals(40 to 100, entry.progress?.let { it.current to it.max })
        assertTrue(entry.progress?.segments.orEmpty().isEmpty())
    }

    @Test
    fun `a live update keeps its segments, points and short status`() {
        val entry = card {
            setContentTitle("Courier")
            setShortCriticalText("5 min")
            setStyle(
                Notification.ProgressStyle()
                    .addProgressSegment(Notification.ProgressStyle.Segment(30))
                    .addProgressSegment(Notification.ProgressStyle.Segment(70))
                    .addProgressPoint(Notification.ProgressStyle.Point(30))
                    .setProgress(45),
            )
        }

        assertEquals("5 min", entry.status)
        assertEquals(listOf(30, 70), entry.progress?.segments)
        assertEquals(listOf(30), entry.progress?.points)
        assertEquals(45 to 100, entry.progress?.let { it.current to it.max })
    }

    @Test
    fun `a photo or a voice message without text is named by its kind`() {
        val entry = card {
            setStyle(
                Notification.MessagingStyle(AppNotificationFixtures.ME)
                    .addMessage(attached("image/webp", at = 1_000L))
                    .addMessage(attached("audio/ogg", at = 2_000L)),
            )
        }

        assertEquals(
            listOf(MessageAttachment.Image, MessageAttachment.Audio),
            entry.conversation?.messages?.map { it.attachment },
        )
        assertEquals(NotificationPictureKind.Image, entry.image?.kind)
        assertEquals(MessageAttachment.Audio, store.snapshot().homePreviews.single().attachment)
    }

    @Test
    fun `a photo in a group keeps its sender on home`() {
        store.post(
            map(
                post {
                    setStyle(
                        Notification.MessagingStyle(AppNotificationFixtures.ME)
                            .setConversationTitle("Friends")
                            .setGroupConversation(true)
                            .addMessage(attached("image/webp", at = 1_000L)),
                    )
                },
            ),
        )
        val preview = store.snapshot().homePreviews.single()

        assertEquals("Friends", preview.title)
        assertEquals("", preview.text)
        assertEquals("Alice", preview.sender)
        assertEquals(MessageAttachment.Image, preview.attachment)
    }

    @Test
    fun `a voice message from nobody named keeps its label without an avatar`() {
        val posted = post {
            setStyle(
                Notification.MessagingStyle(AppNotificationFixtures.ME).addMessage(
                    Notification.MessagingStyle.Message("", 1_000L, Person.Builder().setName("").build())
                        .setData("audio/ogg", "content://example/1".toUri()),
                ),
            )
        }
        store.post(map(posted, NotificationHints(conversationShortcutId = "chat")))
        val entry = entries().single()

        assertNull(entry.conversation)
        assertNull(entry.avatar)
        assertEquals(MessageAttachment.Audio, entry.attachment)
    }

    @Test
    fun `a layout of its own without text falls back to the name of the app`() {
        val entry = card {
            setCustomContentView(RemoteViews(context.packageName, android.R.layout.simple_list_item_1))
            setTicker("Rain in 10 minutes")
        }

        assertEquals("Example", entry.title)
        assertEquals("Rain in 10 minutes", entry.body)
    }

    @Test
    fun `a chat the system hid shows the system's text under the app and nobody's avatar`() {
        val hidden = post {
            setStyle(
                Notification.MessagingStyle(AppNotificationFixtures.ME)
                    .addMessage("Sensitive notification content hidden", 1_000L, Person.Builder().setName("").build()),
            )
        }
        hidden.notification.extras.putCharSequence(Notification.EXTRA_TITLE, "Example")
        store.post(map(hidden))
        val entry = entries().single()

        assertEquals("Example", entry.title)
        assertNull(entry.conversation)
        assertNull(entry.avatar)
        assertEquals("Sensitive notification content hidden", entry.body)
    }

    @Test
    fun `a summary goes only when a child is there`() {
        assertEquals(listOf("2 new"), titles(summary()))
        assertEquals(listOf("Child"), titles(summary(), child()))
    }

    @Test
    fun `a player is left to the media card`() {
        val session = Bundle().apply { putString(Notification.EXTRA_MEDIA_SESSION, "session") }
        store.post(
            map(
                post {
                    setContentTitle("Song")
                    addExtras(session)
                },
            ),
        )

        assertTrue(store.snapshot().sheets.isEmpty())
    }

    @Test
    fun `at most two suggested actions follow those of the app`() {
        val suggested = listOf("Open map", "Archive", "Call", "Copy").map { apps.action(it, semantic = 0) }
        val posted = post {
            setContentTitle("Alice")
            addAction(apps.action("Archive", Notification.Action.SEMANTIC_ACTION_ARCHIVE))
        }
        store.post(map(posted, NotificationHints(actions = suggested)))

        assertEquals(listOf("Archive", "Open map", "Call"), entries().single().actions.map { it.label })
        assertNotNull(store.find(posted.key)?.actions?.last()?.intent)
    }

    @Test
    fun `a channel without a badge adds no count`() {
        store.post(map(post { setContentTitle("Quiet") }, NotificationHints(showsBadge = false)))

        assertTrue(store.snapshot().badges.isEmpty())
        assertEquals("Quiet", entries().single().title)
    }

    @Test
    fun `the icon of the conversation stands in for a missing avatar`() {
        val posted = post {
            setStyle(
                Notification.MessagingStyle(AppNotificationFixtures.ME)
                    .addMessage("Hi", 1L, AppNotificationFixtures.person("Cyril", icon = null)),
            )
        }
        store.post(map(posted, NotificationHints(conversationShortcutId = "cyril")))

        assertEquals(NotificationPictureKind.Conversation, entries().single().avatar?.kind)
    }

    @Test
    fun `replies the app keeps are listed oldest first`() {
        val entry = card {
            setContentTitle("Form")
            setContentText("Question")
            setRemoteInputHistory(arrayOf("Second", "First"))
        }

        assertEquals(listOf("First", "Second"), entry.repliesSent)
    }

    @Test
    fun `without a content intent the full screen one opens the notification`() {
        val fullScreen = apps.pendingIntent()

        val posted = post {
            setContentTitle("Alarm")
            setFullScreenIntent(fullScreen, true)
        }

        assertEquals(fullScreen, map(posted).contentIntent)
    }

    private fun attached(type: String, at: Long) =
        Notification.MessagingStyle.Message("", at, AppNotificationFixtures.ALICE)
            .setData(type, "content://com.example.chat/$at".toUri())

    private fun summary() = post(id = 2) {
        setContentTitle("2 new")
        setGroup("g")
        setGroupSummary(true)
    }

    private fun child() = post(id = 3) {
        setContentTitle("Child")
        setGroup("g")
    }

    private fun titles(vararg posted: StatusBarNotification): List<String> {
        posted.forEach { store.post(map(it)) }
        return entries().map { it.title }
    }

    private fun card(ongoing: Boolean = false, configure: Notification.Builder.() -> Unit): SheetEntry {
        val posted = post {
            configure()
            setOngoing(ongoing)
        }
        store.post(map(posted))
        return entries().single()
    }

    private fun entries() = store.snapshot().sheets.single().primary

    private fun map(posted: StatusBarNotification, hints: NotificationHints = NotificationHints()) =
        mapper.map(posted, NotificationImportance.HIGH, matchesInterruptionFilter = true, hints = hints)

    private fun post(id: Int = 1, configure: Notification.Builder.() -> Unit): StatusBarNotification =
        apps.posted("com.example", id, build = configure)
}
