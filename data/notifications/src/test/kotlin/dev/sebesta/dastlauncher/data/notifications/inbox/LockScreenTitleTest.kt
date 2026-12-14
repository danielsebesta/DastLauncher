package dev.sebesta.dastlauncher.data.notifications.inbox

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The title a summary may show is the one a lock screen would show (notifications spec §2.9 rule 41). */
class LockScreenTitleTest {
    @Test
    fun `a public notification shows its own title`() {
        val entry = sheetEntryOf(sampleNotification(content = NotificationContent(title = " Alice ", body = "Hi")))

        assertEquals("Alice", entry.lockScreenTitle)
    }

    @Test
    fun `a private notification shows only its public version's title`() {
        val entry = sheetEntryOf(
            sampleNotification(
                content = NotificationContent(title = "Alice", body = "Hi", publicTitle = "New message"),
                flags = NotificationFlags(privateVisibility = true),
            ),
        )

        assertEquals("New message", entry.lockScreenTitle)
    }

    @Test
    fun `a private notification without a public version shows no title`() {
        val entry = sheetEntryOf(
            sampleNotification(
                content = NotificationContent(title = "Alice", body = "Hi"),
                flags = NotificationFlags(privateVisibility = true),
            ),
        )

        assertNull(entry.lockScreenTitle)
    }

    @Test
    fun `a secret notification shows no title even with a public version`() {
        val entry = sheetEntryOf(
            sampleNotification(
                content = NotificationContent(title = "Alice", body = "Hi", publicTitle = "New message"),
                flags = NotificationFlags(secret = true),
            ),
        )

        assertNull(entry.lockScreenTitle)
    }

    @Test
    fun `a blank title is no title`() {
        val entry = sheetEntryOf(sampleNotification(content = NotificationContent(title = "  ", body = "Hi")))

        assertNull(entry.lockScreenTitle)
    }

    private fun sheetEntryOf(notification: IncomingNotification) = notificationStore()
        .apply { post(notification) }
        .snapshot()
        .sheets
        .single()
        .primary
        .single()
}
