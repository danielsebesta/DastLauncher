package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.model.AppIndex
import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationLabelsTest {
    private val labels = NotificationLabels()
    private var lookUps = 0

    @Test
    fun `an app is looked up once while the index stays the same`() {
        val index = AppIndex.Loading.copy()

        repeat(3) { assertEquals("Mail", label("mail.app", "0", index, "Mail")) }

        assertEquals(1, lookUps)
    }

    @Test
    fun `a new index looks the app up again`() {
        label("mail.app", "0", AppIndex.Loading.copy(), "Mail")

        assertEquals("Post", label("mail.app", "0", AppIndex.Loading.copy(), "Post"))
    }

    @Test
    fun `the same app in another profile has its own label`() {
        val index = AppIndex.Loading.copy()
        label("mail.app", "0", index, "Mail")

        assertEquals("Work mail", label("mail.app", "10", index, "Work mail"))
    }

    private fun label(packageName: String, profileId: String, index: AppIndex, found: String): String =
        labels.of(packageName, profileId, index) {
            lookUps++
            found
        }
}
