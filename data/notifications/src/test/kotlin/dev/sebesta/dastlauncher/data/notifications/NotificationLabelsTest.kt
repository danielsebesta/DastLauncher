package dev.sebesta.dastlauncher.data.notifications

import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationLabelsTest {
    private val labels = NotificationLabels()
    private var lookUps = 0

    @Test
    fun `an app with several notifications is looked up once`() {
        repeat(3) { assertEquals("Mail", label("0", "Mail")) }

        assertEquals(1, lookUps)
    }

    @Test
    fun `the same app in another profile has its own label`() {
        label("0", "Mail")

        assertEquals("Work mail", label("10", "Work mail"))
    }

    private fun label(profileId: String, found: String): String = labels.of("mail.app", profileId) {
        lookUps++
        found
    }
}
