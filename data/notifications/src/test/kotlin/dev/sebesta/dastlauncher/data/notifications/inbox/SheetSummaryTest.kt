package dev.sebesta.dastlauncher.data.notifications.inbox

import dev.sebesta.dastlauncher.core.model.MessageAttachment
import dev.sebesta.dastlauncher.data.notifications.model.SheetSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class SheetSummaryTest {
    @Test
    fun `a notification is summed up by its title and text`() {
        assertEquals(
            SheetSummary("Alice", "Lunch?"),
            summaryOf(NotificationContent(title = " Alice ", body = " Lunch? ")),
        )
    }

    @Test
    fun `a secret notification is summed up like any other`() {
        assertEquals(
            SheetSummary("Alice", "Secret plans"),
            summaryOf(NotificationContent(title = "Alice", body = "Secret plans"), NotificationFlags(secret = true)),
        )
    }

    @Test
    fun `a group chat shows who wrote the newest message`() {
        val content = NotificationContent(
            conversationTitle = "Hike",
            groupConversation = true,
            messages = listOf(ConversationLine("Alice", "First"), ConversationLine("Bob", "Second")),
        )

        assertEquals(SheetSummary("Hike", "Bob: Second"), summaryOf(content))
    }

    @Test
    fun `an own reply and a photo without text say so`() {
        val replied = NotificationContent(
            messages = listOf(ConversationLine("Alice", "Lunch?"), ConversationLine("", "Yes", own = true)),
        )
        val photo = NotificationContent(
            messages = listOf(ConversationLine("Alice", "", attachment = MessageAttachment.Image)),
        )

        assertEquals(SheetSummary("Alice", "Yes", own = true), summaryOf(replied))
        assertEquals(SheetSummary("Alice", attachment = MessageAttachment.Image), summaryOf(photo))
    }

    @Test
    fun `text the system hid stays the system's text`() {
        val content = NotificationContent(title = "Bank", body = "Sensitive content hidden", systemRedacted = true)

        assertEquals(SheetSummary("Bank", "Sensitive content hidden"), summaryOf(content))
    }

    @Test
    fun `line breaks collapse and a long text is cut`() {
        val broken = summaryOf(NotificationContent(title = "Mail", bigText = "Line one\n\n  line   two"))
        val long = summaryOf(NotificationContent(title = "Alice", body = "x".repeat(1_000)))

        assertEquals("Line one line two", broken.text)
        assertEquals(240, long.text.length)
    }

    private fun summaryOf(content: NotificationContent, flags: NotificationFlags = NotificationFlags()): SheetSummary =
        notificationStore()
            .apply { post(sampleNotification(content = content, flags = flags)) }
            .snapshot()
            .sheets
            .single()
            .primary
            .single()
            .summary
}
