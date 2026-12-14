package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** The summary sheet's state and taps (notifications spec §2.9). */
class NotificationSummaryViewModelTest {
    @get:Rule
    val dispatcher = MainDispatcherRule()

    private val chat = appEntry("dev.example.chat", "Chat")
    private val access = FakeNotificationAccess()
    private val notifications = FakeRowNotificationsSource()
    private val appIndex = FakeAppIndexRepository(indexOf(chat))
    private val launcher = FakeAppLauncher()
    private val installSource = FakeInstallSource()
    private val clock = FakeSummaryClock(moment = 1_000L)

    private fun viewModel() =
        NotificationSummaryViewModel(access, notifications, appIndex, launcher, installSource, clock)

    @Test
    fun `the sheet stays closed until the menu asks for it`() {
        val viewModel = viewModel()
        assertFalse(viewModel.uiState.value.open)

        viewModel.onEvent(NotificationSummaryEvent.Opened)

        assertTrue(viewModel.uiState.value.open)
        assertEquals(1, access.refreshes)
    }

    @Test
    fun `the groups follow the notifications in memory`() {
        val viewModel = viewModel()
        notifications.show(sheet(chat.id.packageName, listOf(entry("a", 1), entry("b", 2))))

        assertEquals(2, viewModel.uiState.value.groups.single().count)

        notifications.show()

        assertTrue(viewModel.uiState.value.groups.isEmpty())
    }

    @Test
    fun `without access nothing is listed and the prompt shows`() {
        access.state.value = false
        notifications.show(sheet(chat.id.packageName, listOf(entry("a", 1))))
        val viewModel = viewModel()

        val state = viewModel.uiState.value
        assertFalse(state.accessGranted)
        assertTrue(state.groups.isEmpty())
    }

    @Test
    fun `allow shows the explanation until access is granted`() {
        access.state.value = false
        installSource.outside = true
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.Opened)

        viewModel.onEvent(NotificationSummaryEvent.AllowAccess)

        assertTrue(viewModel.uiState.value.explanationShown)
        assertTrue(viewModel.uiState.value.outsideStore)

        access.state.value = true

        assertFalse(viewModel.uiState.value.explanationShown)
    }

    @Test
    fun `tapping a group opens its newest notification and closes the sheet`() {
        notifications.show(sheet(chat.id.packageName, listOf(entry("old", 1), entry("new", 2))))
        notifications.openable += "new"
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.Opened)

        viewModel.onEvent(NotificationSummaryEvent.GroupTapped(chat.id))

        assertEquals(listOf("new"), notifications.opened)
        assertTrue(launcher.launched.isEmpty())
        assertFalse(viewModel.uiState.value.open)
    }

    @Test
    fun `a notification with nothing to open falls back to its app`() {
        notifications.show(sheet(chat.id.packageName, listOf(entry("a", 1))))
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.Opened)

        viewModel.onEvent(NotificationSummaryEvent.GroupTapped(chat.id))

        assertEquals(listOf(chat.id), launcher.launched)
        assertEquals(listOf(chat.id), appIndex.marked)
        assertFalse(viewModel.uiState.value.open)
    }

    @Test
    fun `when neither opens the sheet stays and says so`() {
        notifications.show(sheet(chat.id.packageName, listOf(entry("a", 1))))
        launcher.succeeds = false
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.Opened)

        viewModel.onEvent(NotificationSummaryEvent.GroupTapped(chat.id))

        assertTrue(viewModel.uiState.value.open)
        assertTrue(viewModel.uiState.value.openFailed)
        assertTrue(appIndex.marked.isEmpty())
    }

    @Test
    fun `dismissing a group cancels only its clearable notifications`() {
        notifications.show(
            sheet(chat.id.packageName, listOf(entry("a", 1), entry("ongoing", 2, clearable = false), entry("b", 3))),
        )
        val viewModel = viewModel()

        viewModel.onEvent(NotificationSummaryEvent.GroupDismissed(chat.id))

        assertEquals(setOf("a", "b"), notifications.dismissed.single().toSet())
    }

    @Test
    fun `a group with nothing clearable dismisses nothing`() {
        notifications.show(sheet(chat.id.packageName, listOf(entry("ongoing", 2, clearable = false))))
        val viewModel = viewModel()

        viewModel.onEvent(NotificationSummaryEvent.GroupDismissed(chat.id))

        assertTrue(notifications.dismissed.isEmpty())
    }

    @Test
    fun `relative times are measured from the clock and move with its tick`() {
        val viewModel = viewModel()
        assertEquals(1_000L, viewModel.uiState.value.nowMillis)

        clock.moment = 61_000L
        clock.tick()

        assertEquals(61_000L, viewModel.uiState.value.nowMillis)
    }

    @Test
    fun `dismissing the sheet closes it and resuming re-reads the access`() {
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.Opened)

        viewModel.onEvent(NotificationSummaryEvent.Dismissed)
        viewModel.onEvent(NotificationSummaryEvent.Resumed)

        assertFalse(viewModel.uiState.value.open)
        assertEquals(2, access.refreshes)
    }
}
