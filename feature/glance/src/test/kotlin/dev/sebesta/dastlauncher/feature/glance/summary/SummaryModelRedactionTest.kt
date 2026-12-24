package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.notifications.model.SheetSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class SummaryModelRedactionTest {
    private fun notification(
        key: String = "secret-key",
        postedAtMillis: Long = 1_000L,
        clearable: Boolean = true,
    ) = SummaryNotification(
        key = key,
        contents = SheetSummary("Secret title", "Secret text", sender = "Secret sender"),
        postedAtMillis = postedAtMillis,
        clearable = clearable,
    )

    @Test
    fun `a notification never prints its key title or text`() {
        val printed = notification().toString()

        assertFalse(printed.contains("secret-key"))
        assertFalse(printed.contains("Secret title"))
        assertFalse(printed.contains("Secret text"))
        assertFalse(printed.contains("Secret sender"))
        assertTrue(printed.contains("clearable=true"))
        assertTrue(printed.contains("postedAtMillis=1000"))
    }

    private fun group(notifications: List<SummaryNotification>) = NotificationSummaryGroup(
        appId = AppEntryId("com.example.secret", "com.example.secret.Main", 0L),
        label = "Secret App",
        workProfile = true,
        notifications = notifications,
    )

    @Test
    fun `a group counts its notifications and is as new as its newest`() {
        val group = group(
            listOf(
                notification(postedAtMillis = 300L),
                notification(postedAtMillis = 900L),
                notification(postedAtMillis = 100L),
            ),
        )

        assertEquals(3, group.count)
        assertEquals(900L, group.postedAtMillis)
    }

    @Test
    fun `a group never prints its label or package`() {
        val printed = group(listOf(notification())).toString()

        assertFalse(printed.contains("Secret App"))
        assertFalse(printed.contains("com.example.secret"))
        assertFalse(printed.contains("secret-key"))
        assertTrue(printed.contains("count=1"))
        assertTrue(printed.contains("workProfile=true"))
    }

    @Test
    fun `five notifications show before the group expands`() {
        assertEquals(5, NotificationSummaryGroup.COLLAPSED_COUNT)
    }

    @Test
    fun `the sheet starts closed without access and totals across groups`() {
        val empty = NotificationSummaryUiState()
        assertFalse(empty.open)
        assertFalse(empty.accessGranted)
        assertEquals(0, empty.total)
        assertEquals(null, empty.nextSummaryMillis)

        val state = NotificationSummaryUiState(
            groups = listOf(
                group(listOf(notification(), notification())),
                group(listOf(notification())),
            ),
        )
        assertEquals(3, state.total)
    }
}
