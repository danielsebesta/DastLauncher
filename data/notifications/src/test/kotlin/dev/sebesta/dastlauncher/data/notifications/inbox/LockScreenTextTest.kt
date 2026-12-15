package dev.sebesta.dastlauncher.data.notifications.inbox

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The snippet a summary may show is the text a lock screen would show (notifications spec §2.9 rule 41). */
class LockScreenTextTest {
    @Test
    fun `a public notification shows its text`() {
        val entry = sheetEntryOf(sampleNotification(content = NotificationContent(title = "Alice", body = " Lunch? ")))

        assertEquals("Lunch?", entry.lockScreenText)
    }

    @Test
    fun `a public notification shows the newest message of a conversation`() {
        val entry = sheetEntryOf(
            sampleNotification(
                content = NotificationContent(
                    title = "Alice",
                    body = "2 messages",
                    messages = listOf(ConversationLine("Alice", "First"), ConversationLine("Alice", "Second")),
                ),
            ),
        )

        assertEquals("Second", entry.lockScreenText)
    }

    @Test
    fun `a long text falls back to the big text and collapses its line breaks`() {
        val entry = sheetEntryOf(
            sampleNotification(content = NotificationContent(title = "Mail", bigText = "Line one\n\n  line   two")),
        )

        assertEquals("Line one line two", entry.lockScreenText)
    }

    @Test
    fun `a private notification shows only its public version's text`() {
        val entry = sheetEntryOf(
            sampleNotification(
                content = NotificationContent(
                    title = "Alice",
                    body = "Secret plans",
                    publicTitle = "New message",
                    publicBody = "1 new message",
                ),
                flags = NotificationFlags(privateVisibility = true),
            ),
        )

        assertEquals("1 new message", entry.lockScreenText)
    }

    @Test
    fun `a private notification without a public version shows no text`() {
        val entry = sheetEntryOf(
            sampleNotification(
                content = NotificationContent(title = "Alice", body = "Secret plans"),
                flags = NotificationFlags(privateVisibility = true),
            ),
        )

        assertNull(entry.lockScreenText)
    }

    @Test
    fun `a secret notification shows no text even with a public version`() {
        val entry = sheetEntryOf(
            sampleNotification(
                content = NotificationContent(title = "Alice", body = "Secret plans", publicBody = "Hidden"),
                flags = NotificationFlags(secret = true),
            ),
        )

        assertNull(entry.lockScreenText)
    }

    @Test
    fun `a system redacted notification shows no text`() {
        val entry = sheetEntryOf(
            sampleNotification(
                content = NotificationContent(title = "Bank", body = "Sensitive", systemRedacted = true),
            ),
        )

        assertNull(entry.lockScreenText)
    }

    @Test
    fun `a notification without text has no snippet`() {
        val entry = sheetEntryOf(sampleNotification(content = NotificationContent(title = "Alice", body = "  ")))

        assertNull(entry.lockScreenText)
    }

    @Test
    fun `the snippet is bounded`() {
        val entry = sheetEntryOf(
            sampleNotification(content = NotificationContent(title = "Alice", body = "x".repeat(1_000))),
        )

        assertEquals(240, entry.lockScreenText?.length)
    }

    private fun sheetEntryOf(notification: IncomingNotification) = notificationStore()
        .apply { post(notification) }
        .snapshot()
        .sheets
        .single()
        .primary
        .single()
}
