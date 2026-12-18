package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.model.AppEntryId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The summary's values: what counts as hidden, and that no key, title, text or label reaches a log line. */
internal class SummaryModelRedactionTest {
    private fun notification(
        key: String = "secret-key",
        title: String? = "Secret title",
        text: String? = "Secret text",
        postedAtMillis: Long = 1_000L,
        clearable: Boolean = true,
    ) = SummaryNotification(key, title, text, postedAtMillis, clearable)

    @Test
    fun `contents are hidden only when title and text are both absent`() {
        assertTrue(notification(title = null, text = null).contentsHidden)
        assertFalse(notification(title = "T", text = null).contentsHidden)
        assertFalse(notification(title = null, text = "x").contentsHidden)
        assertFalse(notification().contentsHidden)
    }

    @Test
    fun `a notification never prints its key title or text`() {
        val printed = notification().toString()

        assertFalse(printed.contains("secret-key"))
        assertFalse(printed.contains("Secret title"))
        assertFalse(printed.contains("Secret text"))
        assertTrue(printed.contains("hasTitle=true"))
        assertTrue(printed.contains("hasText=true"))
        assertTrue(printed.contains("clearable=true"))
        assertTrue(printed.contains("postedAtMillis=1000"))
    }

    @Test
    fun `a hidden notification prints only that it has neither`() {
        val printed = notification(title = null, text = null, clearable = false).toString()

        assertTrue(printed.contains("hasTitle=false"))
        assertTrue(printed.contains("hasText=false"))
        assertTrue(printed.contains("clearable=false"))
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
