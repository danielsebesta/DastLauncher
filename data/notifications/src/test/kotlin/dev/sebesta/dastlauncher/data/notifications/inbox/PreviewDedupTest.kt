package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PreviewDedupTest {
    @Test
    fun messagingPreviewShowsTheNewestMessageUnderItsSender() {
        val store = notificationStore()
        store.post(
            sampleNotification(
                content = NotificationContent(
                    title = "Alice",
                    messages = listOf(
                        ConversationLine(sender = "Alice", text = "One"),
                        ConversationLine(sender = "Alice", text = "Two"),
                        ConversationLine(sender = "Alice", text = "Three"),
                    ),
                ),
            ),
        )

        val preview = store.snapshot().homePreviews.single()
        assertEquals("Alice" to "Three", preview.title to preview.text)
    }

    @Test
    fun theSheetDoesNotRepeatTheSenderShownAsTheTitle() {
        val store = notificationStore()
        store.post(
            sampleNotification(
                content = NotificationContent(
                    title = "Alex",
                    messages = listOf(
                        ConversationLine(sender = "Alex", text = "Sent you the photos"),
                        ConversationLine(sender = "Alex", text = "From Saturday"),
                    ),
                ),
            ),
        )

        val entry = store.snapshot().sheets.single().primary.single()
        assertEquals("Alex", entry.title)
        assertEquals(listOf("Sent you the photos", "From Saturday"), entry.conversation?.messages?.map { it.text })
        assertEquals(false, entry.conversation?.group)
    }

    @Test
    fun theSheetKeepsSendersInAConversationWithSeveralPeople() {
        val store = notificationStore()
        store.post(
            sampleNotification(
                content = NotificationContent(
                    title = "Family",
                    groupConversation = true,
                    messages = listOf(
                        ConversationLine(sender = "Alice", text = "On my way"),
                        ConversationLine(sender = "Bob", text = "Me too"),
                    ),
                ),
            ),
        )

        val conversation = store.snapshot().sheets.single().primary.single().conversation
        assertEquals(true, conversation?.group)
        assertEquals(listOf("Alice", "Bob"), conversation?.messages?.map { it.sender })
    }

    @Test
    fun groupTitleStaysWhenTheSenderDiffers() {
        val store = notificationStore()
        store.post(
            sampleNotification(
                app = sampleApp(label = "Signal"),
                content = NotificationContent(
                    title = "Family",
                    groupConversation = true,
                    messages = listOf(ConversationLine(sender = "Alice", text = "On my way")),
                ),
            ),
        )

        val preview = store.snapshot().homePreviews.single()
        assertEquals("Family" to "Alice: On my way", preview.title to preview.text)
    }

    @Test
    fun titleMatchingTheAppLabelShowsTheBody() {
        val store = notificationStore()
        store.post(
            sampleNotification(
                app = sampleApp(label = "Calendar"),
                content = NotificationContent(title = "Calendar", body = "short", bigText = "Standup at 9"),
            ),
        )

        val preview = store.snapshot().homePreviews.single()
        assertEquals("" to "Standup at 9", preview.title to preview.text)
    }

    @Test
    fun bodyMatchingTheTitleRendersOneLine() {
        val store = notificationStore()
        store.post(sampleNotification(content = NotificationContent(title = "Done", body = "Done")))

        val preview = store.snapshot().homePreviews.single()
        assertEquals("Done" to "", preview.title to preview.text)
    }

    @Test
    fun redactedBodyIsOmittedFromHomeAndKeptOnTheSheet() {
        val store = notificationStore()
        store.post(
            sampleNotification(
                content = NotificationContent(
                    title = "Bank",
                    body = "Sensitive notification",
                    bigText = "otp-sentinel",
                    systemRedacted = true,
                ),
            ),
        )

        val snapshot = store.snapshot()
        assertEquals("Bank" to "", snapshot.homePreviews.single().let { it.title to it.text })
        assertEquals("Sensitive notification", snapshot.sheets.single().primary.single().body)
        assertFalse(snapshot.homePreviews.single().text.contains("otp-sentinel"))
        assertFalse(snapshot.sheets.single().primary.single().body.contains("otp-sentinel"))
    }

    @Test
    fun folderPreviewPrefixesTheNewestMember() {
        val store = notificationStore()
        val signal = sampleApp(packageName = "dev.example.signal", label = "Signal")
        val maps = sampleApp(packageName = "dev.example.maps", label = "Maps")
        val vault = sampleApp(
            packageName = "dev.example.vault",
            label = "Vault",
            profile = sampleProfile(id = "private", kind = ProfileKind.PRIVATE),
        )
        store.post(
            sampleNotification(
                key = "maps",
                app = maps,
                postedAtMillis = 1,
                content = NotificationContent(title = "Maps", body = "Traffic"),
            ),
        )
        store.post(
            sampleNotification(
                key = "signal",
                app = signal,
                postedAtMillis = 2,
                content = NotificationContent(
                    title = "Alice",
                    messages = listOf(ConversationLine(sender = "Alice", text = "On my way")),
                ),
            ),
        )
        store.post(
            sampleNotification(
                key = "vault",
                app = vault,
                postedAtMillis = 2,
                content = NotificationContent(title = "Vault", body = "Secret"),
            ),
        )

        val folder = FolderPreviews.from(store.snapshot().homePreviews, listOf(signal, maps, vault))

        assertEquals("signal", folder?.key)
        assertEquals("Signal \u00B7 Alice" to "On my way", folder?.title to folder?.text)
        assertFalse(store.snapshot().homePreviews.any { it.key == "vault" })
    }
}
