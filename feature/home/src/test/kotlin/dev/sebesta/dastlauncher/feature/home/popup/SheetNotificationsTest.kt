package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef
import dev.sebesta.dastlauncher.data.notifications.model.ProgressReport
import dev.sebesta.dastlauncher.data.notifications.model.SheetAction
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What the Row popup shows and sends, through [SheetNotifications]: the store's cards become popup cards with
 * their standard actions, silent ones last, and every button goes back to the store by key.
 */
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
        assertEquals(0.4f, cards.first().progress)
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
    }

    private companion object {
        const val PACKAGE = "com.example.chat"
        const val SERIAL = 0L
        val APP = NotificationAppKey(PACKAGE, SERIAL)
    }
}
