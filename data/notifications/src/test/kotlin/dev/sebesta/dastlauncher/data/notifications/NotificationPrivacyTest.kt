package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.core.model.NotificationPictureKind
import dev.sebesta.dastlauncher.data.notifications.model.SheetAction
import dev.sebesta.dastlauncher.data.notifications.model.SheetConversation
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import dev.sebesta.dastlauncher.data.notifications.model.SheetLine
import dev.sebesta.dastlauncher.data.notifications.model.SheetMessage
import dev.sebesta.dastlauncher.data.notifications.model.SheetReply
import dev.sebesta.dastlauncher.data.notifications.model.SheetSummary
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class NotificationPrivacyTest {
    @Test
    fun `a row indicator never prints what it stands for`() {
        val indicator = AppNotifications(
            key = NotificationAppKey("com.example.chat", 0),
            count = 2,
            exceedsCap = false,
            preview = RowNotificationPreview(SENTINEL_KEY, "$SENTINEL_TITLE\n$SENTINEL_BODY", 1_000L),
        )

        assertNothingLeaks(indicator.toString())
    }

    @Test
    fun `a sheet card never prints its title, body or action labels`() {
        val card = SheetEntry(
            key = SENTINEL_KEY,
            title = SENTINEL_TITLE,
            body = SENTINEL_BODY,
            postedAtMillis = 1_000L,
            clearable = true,
            progress = null,
            actions = listOf(SheetAction(id = "0", label = SENTINEL_BODY)),
            summary = SheetSummary(title = SENTINEL_TITLE, text = SENTINEL_BODY, sender = SENTINEL_TITLE),
            subject = SENTINEL_BODY,
            account = SENTINEL_TITLE,
            conversation = SheetConversation(
                group = true,
                messages = listOf(SheetMessage(SENTINEL_TITLE, SENTINEL_BODY, 1L, avatar = picture())),
            ),
            lines = listOf(SheetLine(SENTINEL_TITLE, SENTINEL_BODY)),
            avatar = picture(),
        )

        assertNothingLeaks(card.toString())
        assertNothingLeaks(card.actions.single().toString())
        assertNothingLeaks(card.conversation?.messages.toString())
        assertNothingLeaks(card.lines.toString())
        assertNothingLeaks(card.avatar.toString())
    }

    @Test
    fun `a reply affordance never prints its label or quick-reply choices`() {
        val reply = SheetReply(
            id = "0",
            label = SENTINEL_BODY,
            choices = listOf(SENTINEL_TITLE, SENTINEL_BODY),
        )

        assertNothingLeaks(reply.toString())
    }

    @Test
    fun `a preview never prints what it stands for`() {
        val preview = RowNotificationPreview(SENTINEL_KEY, "$SENTINEL_TITLE $SENTINEL_BODY", 1_000L)

        assertNothingLeaks(preview.toString())
    }

    @Test
    fun `this module cannot write a notification anywhere`() {
        val sources = moduleSources()
        assertTrue("No Kotlin source found to scan", sources.isNotEmpty())

        val forbidden = listOf(
            "java.io.File",
            "java.io.FileOutputStream",
            "SharedPreferences",
            "DataStore",
            "openFileOutput",
            "java.net",
            "android.util.Log",
            "printStackTrace",
        )
        forbidden.forEach { token ->
            val offender = sources.firstOrNull { it.readText().contains(token) }
            assertFalse("$token must not appear in data:notifications, found in ${offender?.name}", offender != null)
        }
    }

    @Test
    fun `the module asks for no network permission`() {
        val manifest = File(MODULE_ROOT, "src/main/AndroidManifest.xml")
        assertTrue("The manifest is missing", manifest.isFile)
        assertFalse(manifest.readText().contains("android.permission.INTERNET"))
    }

    private fun picture() = NotificationPicture(SENTINEL_KEY, NotificationPictureKind.Sender, identity = 7)

    private fun assertNothingLeaks(printed: String) {
        listOf(SENTINEL_TITLE, SENTINEL_BODY, SENTINEL_KEY).forEach { sentinel ->
            assertFalse("$sentinel leaked through $printed", printed.contains(sentinel))
        }
    }

    private fun moduleSources(): List<File> {
        val root = File(MODULE_ROOT, "src/main/kotlin")
        assertTrue("No main sources at $root", root.isDirectory)
        return root.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
    }

    private companion object {
        const val MODULE_ROOT = "."
        const val SENTINEL_TITLE = "sentinel-title-8a3f"
        const val SENTINEL_BODY = "sentinel-body-5c1d"
        const val SENTINEL_KEY = "sentinel-key-9e7b"
    }
}
