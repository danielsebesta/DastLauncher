package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef
import dev.sebesta.dastlauncher.data.notifications.model.ProgressReport
import dev.sebesta.dastlauncher.data.notifications.model.SheetAction
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import dev.sebesta.dastlauncher.data.notifications.model.SheetReply
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationAction
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationReply
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SheetNotificationsTest {
    private val store = RecordingStore()
    private val source = SheetNotifications(store)

    @Test
    fun `cards carry their actions and silent ones come last`() = runTest {
        store.sheetState.value = mapOf(APP to sheet())

        val cards = source.notifications(PACKAGE, SERIAL).first()

        assertEquals(listOf("loud", "quiet"), cards.map { it.key })
        assertEquals(listOf(false, true), cards.map { it.silent })
        assertEquals(listOf(RowNotificationAction("0", "Mute")), cards.first().actions)
        assertEquals(RowNotificationReply("1", "Reply", listOf("Yes", "No")), cards.first().reply)
        assertEquals(null, cards.last().reply)
        assertEquals(0.4f, cards.first().progress?.fraction)
    }

    @Test
    fun `an app without notifications has no cards`() = runTest {
        assertTrue(source.notifications("com.example.other", SERIAL).first().isEmpty())
    }

    @Test
    fun `open dismiss clear-all and perform go to the store by key`() {
        source.open("loud")
        source.dismiss("loud")
        source.dismissAll(listOf("loud", "quiet"))
        source.perform("loud", "0")

        assertEquals(
            listOf("open:loud", "dismiss:loud", "dismissAll:[loud, quiet]", "perform:loud:0"),
            store.calls,
        )
    }

    @Test
    fun `reply goes to the store by key and reports whether it fired`() {
        assertEquals(true, source.reply("loud", "1", "On my way"))
        store.replyResult = false
        assertEquals(false, source.reply("loud", "1", "Still typing"))

        assertEquals(listOf("reply:loud:1:9", "reply:loud:1:12"), store.calls)
    }

    private fun sheet() = AppSheet(
        packageName = PACKAGE,
        profile = ProfileRef(id = SERIAL.toString(), kind = ProfileKind.PERSONAL),
        primary = listOf(
            SheetEntry(
                key = "loud",
                title = "Anna",
                body = "On my way",
                postedAtMillis = 2_000L,
                clearable = true,
                progress = ProgressReport(current = 40, max = 100, progressStyle = true),
                actions = listOf(SheetAction(id = "0", label = "Mute")),
                reply = SheetReply(id = "1", label = "Reply", choices = listOf("Yes", "No")),
            ),
        ),
        silent = listOf(
            SheetEntry(
                key = "quiet",
                title = "Bob",
                body = "Lunch?",
                postedAtMillis = 1_000L,
                clearable = true,
                progress = null,
            ),
        ),
    )

    private class RecordingStore : RowNotificationsSource {
        val sheetState = MutableStateFlow<Map<NotificationAppKey, AppSheet>>(emptyMap())
        val calls = mutableListOf<String>()
        var replyResult = true

        override val rows: Flow<Map<NotificationAppKey, AppNotifications>> = MutableStateFlow(emptyMap())

        override val sheets: Flow<Map<NotificationAppKey, AppSheet>> get() = sheetState
        override fun open(key: String): Boolean {
            calls += "open:$key"
            return true
        }

        override fun dismiss(key: String) {
            calls += "dismiss:$key"
        }

        override fun dismissAll(keys: List<String>) {
            calls += "dismissAll:$keys"
        }

        override fun perform(key: String, actionId: String): Boolean {
            calls += "perform:$key:$actionId"
            return true
        }

        override fun reply(key: String, actionId: String, text: String): Boolean {
            calls += "reply:$key:$actionId:${text.length}"
            return replyResult
        }

        override fun snooze(key: String, duration: NoticeSnooze) = Unit

        override fun changeRule(change: NoticeRuleChange) = Unit

        override fun clearCollected(keys: Set<String>) = Unit

        override fun markSummaryRead(key: String) = Unit
    }

    private companion object {
        const val PACKAGE = "com.example.chat"
        const val SERIAL = 0L
        val APP = NotificationAppKey(PACKAGE, SERIAL)
    }
}
