package dev.sebesta.dastlauncher.data.notifications

import android.content.Context
import android.service.notification.StatusBarNotification
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.NotificationActionKind
import dev.sebesta.dastlauncher.core.model.NotificationPictureKind
import dev.sebesta.dastlauncher.data.notifications.inbox.HomePreview
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationStore
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import dev.sebesta.dastlauncher.data.notifications.model.SheetLine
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
@Config(sdk = [29, 36])
class MainstreamAppsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val apps = AppNotificationFixtures(context)
    private val mapper = testMapper(context)
    private val store = NotificationStore("dev.sebesta.dastlauncher")

    @Test
    fun `an email keeps its sender, subject and snippet apart`() {
        val entry = cards(apps.gmailMessage()).single()

        assertEquals("Jana Nováková", entry.title)
        assertEquals("Podklady na pondělí", entry.subject)
        assertEquals("Ahoj, posílám tabulku a dvě fotky.", entry.body)
        assertEquals(NotificationPictureKind.LargeIcon, entry.avatar?.kind)
        assertNull(entry.conversation)
    }

    @Test
    fun `an email offers archive before delete and its reply apart`() {
        val entry = cards(apps.gmailMessage()).single()

        assertEquals(
            listOf(NotificationActionKind.Archive, NotificationActionKind.Delete),
            entry.actions.map { it.kind },
        )
        assertEquals(true, entry.reply?.freeForm)
    }

    @Test
    fun `several emails are listed one by one without the summary`() {
        val entries = cards(
            apps.gmailSummary(),
            apps.gmailMessage(id = 1),
            apps.gmailMessage(id = 2, sender = "GitHub", subject = "Release 0.1.6 is out"),
        )

        assertEquals(listOf("GitHub", "Jana Nováková"), entries.map { it.title })
    }

    @Test
    fun `a lone email summary lists its senders and subjects`() {
        val entry = cards(apps.gmailSummary()).single()

        assertEquals(
            listOf(
                SheetLine("Jana Nováková", "Podklady na pondělí"),
                SheetLine("GitHub", "Release 0.1.6 is out"),
            ),
            entry.lines,
        )
        assertEquals(
            "Jana Nováková" to "Podklady na pondělí",
            preview().let {
                it.title to it.text
            },
        )
    }

    @Test
    fun `a direct chat shows the last messages, whose they are and the sender's avatar`() {
        val entry = cards(apps.messengerChat()).single()
        val conversation = checkNotNull(entry.conversation)

        assertEquals("Alice", entry.title)
        assertFalse(conversation.group)
        assertEquals(listOf(false, true, false), conversation.messages.map { it.own })
        assertEquals(listOf(1_000L, 2_000L, 3_000L), conversation.messages.map { it.sentAtMillis })
        assertEquals(NotificationPictureKind.Sender, entry.avatar?.kind)
        assertEquals("Alice" to "Tak v sedm u kina", preview().let { it.title to it.text })
    }

    @Test
    fun `a chat keeps the name of the other person after the user replied`() {
        val entry = cards(apps.messengerChatAfterReply()).single()

        assertEquals("Alice", entry.title)
        assertEquals(listOf(false, true), entry.conversation?.messages?.map { it.own })
        assertEquals(Triple("Alice", "Budu tam", true), preview().let { Triple(it.title, it.text, it.own) })
    }

    @Test
    fun `a chat puts the reaction first and mute last, with the quick replies of the app`() {
        val entry = cards(apps.messengerChat()).single()

        assertEquals(
            listOf(NotificationActionKind.ThumbsUp, NotificationActionKind.Mute),
            entry.actions.map { it.kind },
        )
        assertEquals(listOf("👍", "❤️", "Jsem na cestě"), entry.reply?.choices)
    }

    @Test
    fun `a group chat replaces its summary and names each sender`() {
        val entry = cards(apps.whatsAppSummary(), apps.whatsAppGroup()).single()
        val conversation = checkNotNull(entry.conversation)

        assertEquals("Rodina", entry.title)
        assertTrue(conversation.group)
        assertEquals(listOf("Bob", "Alice", "Bob"), conversation.messages.map { it.sender })
        assertEquals(entry.avatar, conversation.messages.last().avatar)
        assertEquals("Rodina" to "Bob: A mléko", preview().let { it.title to it.text })
        assertEquals(1, store.snapshot().badges.single().count)
    }

    @Test
    fun `an action keeps its identity only while it is the same action`() {
        val before = cards(apps.messengerChat()).single().actions
        val after = cards(apps.whatsAppGroup()).single().actions

        assertTrue(before.map { it.id }.intersect(after.map { it.id }.toSet()).isEmpty())
    }

    @Test
    fun `mark as read is known by its meaning in any language`() {
        assertEquals(
            listOf(NotificationActionKind.MarkAsRead),
            cards(apps.whatsAppGroup()).single().actions.map { it.kind },
        )
    }

    @Test
    fun `a direct message and an activity alert of one app stay two cards`() {
        val (direct, activity) = cards(apps.instagramActivity(), apps.instagramDirect())

        assertNotNull(direct.conversation)
        assertNotNull(direct.reply)
        assertNull(direct.image)
        assertNull(activity.conversation)
        assertNull(activity.reply)
        assertEquals(NotificationPictureKind.Image, activity.image?.kind)
        assertEquals(NotificationPictureKind.LargeIcon, activity.avatar?.kind)
        assertEquals("Alice", preview().title)
    }

    @Test
    fun `a card tells when the newest message was written, not when it was posted again`() {
        val entry = cards(apps.messengerChat(posted = 90_000L)).single()

        assertEquals(90_000L, entry.postedAtMillis)
        assertEquals(3_000L, entry.writtenAtMillis)
    }

    @Test
    fun `each card names the account it belongs to`() {
        assertEquals(
            listOf("dast.official", "dast.foto"),
            cards(apps.instagramActivity(), apps.instagramDirect()).map { it.account },
        )
    }

    @Test
    fun `an account that only repeats the name is left out`() {
        val entry = cards(
            apps.posted(AppNotificationFixtures.INSTAGRAM, id = 33) {
                setContentTitle("dast.official")
                setContentText("Nový sledující")
                setSubText("dast.official")
            },
        ).single()

        assertEquals("", entry.account)
    }

    @Test
    fun `a channel shows its name and the author of each message`() {
        val entry = cards(apps.discordChannel()).single()

        assertEquals("#obecné (Dast)", entry.title)
        assertEquals(listOf("Bob", "Alice"), entry.conversation?.messages?.map { it.sender })
    }

    @Test
    fun `suggested replies of the system fill in only where the app has none`() {
        val suggested = listOf("Super", "Díky")

        val withOwn = mapper.map(
            apps.messengerChat(),
            NotificationImportance.HIGH,
            true,
            hints = NotificationHints(replies = suggested),
        )
        val without = mapper.map(
            apps.discordChannel(),
            NotificationImportance.HIGH,
            true,
            hints = NotificationHints(replies = suggested),
        )

        assertEquals("👍", withOwn.replyAction?.choices?.first())
        assertEquals(suggested, without.replyAction?.choices)
    }

    @Test
    fun `a sender without a picture leaves the avatar to the fallback`() {
        val entry = cards(
            apps.posted(AppNotificationFixtures.MESSENGER, id = 12) {
                setStyle(
                    android.app.Notification.MessagingStyle(AppNotificationFixtures.ME)
                        .addMessage("Ahoj", 1L, AppNotificationFixtures.person("Cyril", icon = null)),
                )
            },
        ).single()

        assertEquals("Cyril", entry.title)
        assertNull(entry.avatar)
    }

    private fun cards(vararg posted: StatusBarNotification): List<SheetEntry> {
        posted.forEach { store.post(mapper.map(it, NotificationImportance.HIGH, matchesInterruptionFilter = true)) }
        val packageName = posted.first().packageName
        return store.snapshot().sheets.single { it.packageName == packageName }.primary
    }

    private fun preview(): HomePreview = store.snapshot().homePreviews.single()
}
