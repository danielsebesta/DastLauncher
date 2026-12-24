package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationPreview
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FolderNotificationsTest {
    private val signal = PreviewData.entry("Signal", "S")
    private val mail = PreviewData.entry("Mail", "M")
    private val folder = listOf(signal, mail).map(HomeFolderMember::App)

    private fun AppEntry.posted(count: Int, atMillis: Long? = null, exceedsCap: Boolean = false) =
        NotificationAppKey(id.packageName, id.profileSerial).let { key ->
            key to AppNotifications(
                key = key,
                count = count,
                exceedsCap = exceedsCap,
                preview = atMillis?.let { RowNotificationPreview("k$it", "secret text", it, title = "Alice") },
            )
        }

    @Test
    fun `the newest message of the members is shown with its app and the counts add up`() {
        val shown = RowNotifications(mapOf(signal.posted(2, atMillis = 10), mail.posted(3, atMillis = 20)))
            .ofFolder(folder)

        assertEquals("Mail", shown?.appLabel)
        assertEquals("k20", shown?.preview?.key)
        assertEquals(5, shown?.count)
        assertFalse(checkNotNull(shown).exceedsCap)
    }

    @Test
    fun `an app that is in the folder twice counts once`() {
        val shown = RowNotifications(mapOf(signal.posted(2, atMillis = 10))).ofFolder(folder + folder)

        assertEquals(2, shown?.count)
    }

    @Test
    fun `more than ninety nine is capped`() {
        val sum = RowNotifications(mapOf(signal.posted(60), mail.posted(60))).ofFolder(folder)
        val one = RowNotifications(mapOf(signal.posted(99, exceedsCap = true))).ofFolder(folder)

        listOf(sum, one).forEach { shown ->
            assertEquals(99, shown?.count)
            assertTrue(checkNotNull(shown).exceedsCap)
        }
    }

    @Test
    fun `other apps and private apps never reach the folder`() {
        val notifications = RowNotifications(mapOf(signal.posted(1, atMillis = 10)))
        val private = listOf(HomeFolderMember.App(signal.copy(profileKind = ProfileKind.Private)))

        assertNull(notifications.ofFolder(listOf(HomeFolderMember.App(mail))))
        assertNull(notifications.ofFolder(private))
    }

    @Test
    fun `the message never appears in the printed form`() {
        val shown = RowNotifications(mapOf(signal.posted(1, atMillis = 10))).ofFolder(folder)

        assertFalse(shown.toString().contains("secret"))
        assertFalse(shown.toString().contains("Alice"))
    }
}
