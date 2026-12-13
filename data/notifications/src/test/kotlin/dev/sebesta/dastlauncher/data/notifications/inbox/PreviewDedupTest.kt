package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PreviewDedupTest {
    @Test
    fun messagingPreviewDropsTheDuplicateSender() {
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

        assertEquals("Alice: Two\nAlice: Three", store.snapshot().homePreviews.single().text)
    }

    @Test
    fun groupTitleStaysWhenTheSenderDiffers() {
        val store = notificationStore()
        store.post(
            sampleNotification(
                app = sampleApp(label = "Signal"),
                content = NotificationContent(
                    title = "Family",
                    messages = listOf(ConversationLine(sender = "Alice", text = "On my way")),
                ),
            ),
        )

        assertEquals("Family\nAlice: On my way", store.snapshot().homePreviews.single().text)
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

        assertEquals("Standup at 9", store.snapshot().homePreviews.single().text)
    }

    @Test
    fun bodyMatchingTheTitleRendersOneLine() {
        val store = notificationStore()
        store.post(sampleNotification(content = NotificationContent(title = "Done", body = "Done")))

        assertEquals("Done", store.snapshot().homePreviews.single().text)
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
        assertEquals("Bank", snapshot.homePreviews.single().text)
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
        assertEquals("Signal \u00B7 Alice: On my way", folder?.text)
        assertFalse(store.snapshot().homePreviews.any { it.key == "vault" })
    }
}
