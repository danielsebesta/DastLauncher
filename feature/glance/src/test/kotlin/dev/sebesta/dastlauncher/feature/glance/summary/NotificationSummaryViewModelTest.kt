package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.lifecycle.ViewModelStore
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NoticeRule
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.data.settings.SummaryTime
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryOpenRequests
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.ZoneOffset
import java.time.ZonedDateTime

@OptIn(ExperimentalCoroutinesApi::class)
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
    private val settings = FakeSettingsRepository()
    private val alarms = FakeSummaryAlarms()
    private val digestClock = FakeDigestClock(ZonedDateTime.of(2026, 12, 12, 7, 0, 0, 0, ZoneOffset.UTC))
    private val scheduler = SummaryScheduler(alarms, digestClock)
    private val openRequests = SummaryOpenRequests()
    private val stateCollectorScope = CoroutineScope(dispatcher.testDispatcher)

    private fun viewModel() = NotificationSummaryViewModel(
        access = access,
        notifications = notifications,
        appIndex = appIndex,
        appLauncher = launcher,
        installSource = installSource,
        clock = clock,
        settings = settings,
        scheduler = scheduler,
        openRequests = openRequests,
        derivationDispatcher = dispatcher.testDispatcher,
    ).also { viewModel -> stateCollectorScope.launch { viewModel.uiState.collect {} } }

    @After
    fun cancelStateCollectors() {
        stateCollectorScope.cancel()
    }

    @Test
    fun `the sheet stays closed until the menu asks for it`() {
        val viewModel = viewModel()
        assertFalse(viewModel.uiState.value.open)

        viewModel.onEvent(NotificationSummaryEvent.Opened)

        assertTrue(viewModel.uiState.value.open)
        assertEquals(1, access.refreshes)
    }

    @Test
    fun `the summary notification opens the sheet through the pending request`() = runTest {
        val viewModel = viewModel()

        openRequests.request()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.open)
        assertNull(openRequests.requested.value)
    }

    @Test
    fun eachSystemCardOpensOnlyWhatItCountedAndTheMenuShowsBoth() = runTest {
        val viewModel = viewModel()
        val notices = listOf(entry("ordinary", 1), entry("quiet", 2).copy(collected = true))
        notifications.show(sheet(chat.id.packageName, notices))
        openRequests.request(quiet = true)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.quietOnly)
        assertEquals("quiet", viewModel.uiState.value.groups.single().notifications.single().key)
        openRequests.request()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.quietOnly)
        assertEquals("ordinary", viewModel.uiState.value.groups.single().notifications.single().key)
        viewModel.onEvent(NotificationSummaryEvent.Opened)
        assertEquals(2, viewModel.uiState.value.total)
    }

    @Test
    fun `the groups follow the notifications in memory`() {
        val viewModel = viewModel()
        notifications.show(sheet(chat.id.packageName, listOf(entry("a", 1), entry("b", 2))))

        assertEquals(listOf("b", "a"), viewModel.uiState.value.groups.single().notifications.map { it.key })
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
    fun `tapping a notification opens it and closes the sheet`() {
        notifications.show(sheet(chat.id.packageName, listOf(entry("old", 1), entry("new", 2))))
        notifications.openable += "new"
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.Opened)

        viewModel.onEvent(NotificationSummaryEvent.NotificationTapped("new"))

        assertEquals(listOf("new"), notifications.opened)
        assertTrue(launcher.launched.isEmpty())
        assertFalse(viewModel.uiState.value.open)
    }

    @Test
    fun `a notification with nothing to open falls back to its app`() {
        notifications.show(sheet(chat.id.packageName, listOf(entry("a", 1))))
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.Opened)

        viewModel.onEvent(NotificationSummaryEvent.NotificationTapped("a"))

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

        viewModel.onEvent(NotificationSummaryEvent.NotificationTapped("a"))

        assertTrue(viewModel.uiState.value.open)
        assertTrue(viewModel.uiState.value.openFailed)
        assertTrue(appIndex.marked.isEmpty())
    }

    @Test
    fun `the app header opens the app and closes the sheet`() {
        notifications.show(sheet(chat.id.packageName, listOf(entry("a", 1))))
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.Opened)

        viewModel.onEvent(NotificationSummaryEvent.AppTapped(chat.id))

        assertEquals(listOf(chat.id), launcher.launched)
        assertEquals(listOf(chat.id), appIndex.marked)
        assertFalse(viewModel.uiState.value.open)
    }

    @Test
    fun `dismissing one notification cancels just that one`() {
        notifications.show(sheet(chat.id.packageName, listOf(entry("a", 1), entry("b", 2))))
        val viewModel = viewModel()

        viewModel.onEvent(NotificationSummaryEvent.NotificationDismissed("b"))

        assertEquals(listOf("b"), notifications.dismissed)
    }

    @Test
    fun `a notification the system keeps is not cancelled`() {
        notifications.show(sheet(chat.id.packageName, listOf(entry("ongoing", 2, clearable = false))))
        val viewModel = viewModel()

        viewModel.onEvent(NotificationSummaryEvent.NotificationDismissed("ongoing"))

        assertTrue(notifications.dismissed.isEmpty())
    }

    @Test
    fun `an app shows its full list only while it is expanded`() {
        notifications.show(sheet(chat.id.packageName, listOf(entry("a", 1))))
        val viewModel = viewModel()

        viewModel.onEvent(NotificationSummaryEvent.GroupExpansionToggled(chat.id))
        assertEquals(setOf(chat.id), viewModel.uiState.value.expanded)

        viewModel.onEvent(NotificationSummaryEvent.GroupExpansionToggled(chat.id))
        assertTrue(viewModel.uiState.value.expanded.isEmpty())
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

    @Test
    fun `there is no next summary while the schedule is off`() {
        val viewModel = viewModel()

        assertNull(viewModel.uiState.value.nextSummaryMillis)
        assertFalse(viewModel.uiState.value.schedule.enabled)
    }

    @Test
    fun `with a schedule the sheet says when the next summary comes`() {
        settings.store(SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0), SummaryTime(13, 0))))

        val viewModel = viewModel()

        assertEquals(
            digestClock.at.withHour(8).withMinute(0).toInstant().toEpochMilli(),
            viewModel.uiState.value.nextSummaryMillis,
        )
    }

    @Test
    fun `close and schedule next offers the picker while no schedule is set up`() {
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.Opened)

        viewModel.onEvent(NotificationSummaryEvent.CloseAndScheduleNext)

        assertTrue(viewModel.uiState.value.pickerOpen)
        assertNull("nothing is armed before the user chooses", alarms.armedAtMillis)
        assertTrue("the sheet stays while the picker asks", viewModel.uiState.value.open)
    }

    @Test
    fun `close and schedule next arms the stored schedule and closes the sheet`() {
        settings.store(SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0))))
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.Opened)

        viewModel.onEvent(NotificationSummaryEvent.CloseAndScheduleNext)

        assertEquals(digestClock.at.withHour(8).withMinute(0).toInstant().toEpochMilli(), alarms.armedAtMillis)
        assertFalse(viewModel.uiState.value.open)
        assertFalse(viewModel.uiState.value.pickerOpen)
    }

    @Test
    fun `a picked schedule is stored, armed and closes the sheet`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.Opened)
        viewModel.onEvent(NotificationSummaryEvent.CloseAndScheduleNext)

        viewModel.onEvent(NotificationSummaryEvent.SchedulePicked(SummarySchedule(times = listOf(SummaryTime(9, 30)))))
        advanceUntilIdle()

        assertTrue(settings.summarySchedule.value.enabled)
        assertEquals(listOf(SummaryTime(9, 30)), settings.summarySchedule.value.times)
        assertEquals(digestClock.at.withHour(9).withMinute(30).toInstant().toEpochMilli(), alarms.armedAtMillis)
        assertFalse(viewModel.uiState.value.open)
    }

    @Test
    fun `a refused notification permission keeps the picker open and says why`() {
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.CloseAndScheduleNext)

        viewModel.onEvent(NotificationSummaryEvent.SchedulePermissionDenied)

        assertTrue(viewModel.uiState.value.pickerOpen)
        assertTrue(viewModel.uiState.value.permissionDenied)
        assertNull(alarms.armedAtMillis)
    }

    @Test
    fun `dismissing the picker keeps the sheet and forgets the refusal`() {
        val viewModel = viewModel()
        viewModel.onEvent(NotificationSummaryEvent.Opened)
        viewModel.onEvent(NotificationSummaryEvent.CloseAndScheduleNext)
        viewModel.onEvent(NotificationSummaryEvent.SchedulePermissionDenied)

        viewModel.onEvent(NotificationSummaryEvent.SchedulePickerDismissed)

        assertFalse(viewModel.uiState.value.pickerOpen)
        assertFalse(viewModel.uiState.value.permissionDenied)
        assertTrue(viewModel.uiState.value.open)
    }

    private fun quiet(key: String, postedAtMillis: Long) = entry(key, postedAtMillis).copy(collected = true)

    private fun shownKeys(viewModel: NotificationSummaryViewModel) =
        viewModel.uiState.value.groups.flatMap { group -> group.notifications.map { it.key } }

    private fun openWithQuietAndNormal(): NotificationSummaryViewModel {
        notifications.show(sheet(chat.id.packageName, listOf(entry("normal", 1), quiet("q1", 2), quiet("q2", 3))))
        return viewModel().also { it.onEvent(NotificationSummaryEvent.Opened) }
    }

    private fun pendingId(viewModel: NotificationSummaryViewModel): Long =
        checkNotNull(viewModel.uiState.value.pendingQuietClearId)

    @Test
    fun `clearing quiet notifications hides them but removes nothing yet`() {
        val viewModel = openWithQuietAndNormal()

        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Requested)

        assertEquals(listOf("normal"), shownKeys(viewModel))
        assertFalse(viewModel.uiState.value.hasQuietNotifications)
        assertTrue(notifications.clearedCollected.isEmpty())
        assertTrue(notifications.dismissed.isEmpty())
    }

    @Test
    fun `undo brings the quiet notifications back and a late expiry removes nothing`() {
        val viewModel = openWithQuietAndNormal()
        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Requested)
        val id = pendingId(viewModel)

        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Undone(id))
        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Expired(id))
        viewModel.onEvent(NotificationSummaryEvent.Dismissed)

        assertEquals(listOf("q2", "q1", "normal"), shownKeys(viewModel))
        assertNull(viewModel.uiState.value.pendingQuietClearId)
        assertTrue(notifications.clearedCollected.isEmpty())
    }

    @Test
    fun `expiry removes only the captured quiet notifications and keeps fresh arrivals`() {
        val viewModel = openWithQuietAndNormal()
        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Requested)
        notifications.show(
            sheet(
                chat.id.packageName,
                listOf(entry("normal", 1), quiet("q1", 2), quiet("q2", 3), quiet("fresh", 4), entry("new", 5)),
            ),
        )
        assertEquals(listOf("new", "fresh", "normal"), shownKeys(viewModel))

        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Expired(pendingId(viewModel)))

        assertEquals(listOf(setOf("q1", "q2")), notifications.clearedCollected)
        assertEquals(listOf("new", "fresh", "normal"), shownKeys(viewModel))
        assertNull(viewModel.uiState.value.pendingQuietClearId)
        assertTrue(notifications.dismissed.isEmpty())
    }

    @Test
    fun `clearing again commits the first batch and ignores its stale expiry`() {
        val viewModel = openWithQuietAndNormal()
        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Requested)
        val first = pendingId(viewModel)
        notifications.show(
            sheet(chat.id.packageName, listOf(quiet("q1", 2), quiet("q2", 3), quiet("fresh", 4))),
        )

        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Requested)
        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Expired(first))

        assertEquals(listOf(setOf("q1", "q2")), notifications.clearedCollected)
        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Undone(pendingId(viewModel)))
        assertEquals(listOf("fresh"), shownKeys(viewModel))
    }

    @Test
    fun `closing the sheet commits a pending clear once`() {
        val viewModel = openWithQuietAndNormal()
        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Requested)

        viewModel.onEvent(NotificationSummaryEvent.Dismissed)
        viewModel.onEvent(NotificationSummaryEvent.Dismissed)

        assertEquals(listOf(setOf("q1", "q2")), notifications.clearedCollected)
    }

    @Test
    fun `destroying the view model commits a pending clear`() {
        val viewModel = openWithQuietAndNormal()
        val store = ViewModelStore().apply { put("summary", viewModel) }
        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Requested)

        store.clear()

        assertEquals(listOf(setOf("q1", "q2")), notifications.clearedCollected)
    }

    @Test
    fun `without quiet notifications there is nothing to clear`() {
        notifications.show(sheet(chat.id.packageName, listOf(entry("normal", 1))))
        val viewModel = viewModel()

        viewModel.onEvent(NotificationSummaryEvent.QuietClear.Requested)

        assertNull(viewModel.uiState.value.pendingQuietClearId)
        assertEquals(listOf("normal"), shownKeys(viewModel))
    }

    @Test
    fun `a rule change goes straight to the notifications`() {
        val change = NoticeRuleChange(
            target = NoticeOptions(packageName = chat.id.packageName, appName = "Chat"),
            rule = NoticeRule.Summary,
            wholeApp = true,
        )

        viewModel().onEvent(NotificationSummaryEvent.RuleChanged(change))

        assertEquals(listOf(change), notifications.ruleChanges)
    }
}
