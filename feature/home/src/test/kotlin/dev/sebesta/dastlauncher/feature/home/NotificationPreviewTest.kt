package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.feature.home.data.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationPreviewTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val index = FakeAppIndexRepository()
    private val library = FakeHomeLibrarySource()
    private val launcher = RecordingAppLauncher()
    private val notifications = RecordingRowNotifications()
    private val maps = PreviewData.apps.first { it.label == "Maps" }

    private fun viewModel() = testHomeViewModel(
        settings = FakeSettingsRepository(),
        launcher = launcher,
        appIndex = index,
        derivationDispatcher = mainDispatcherRule.testDispatcher,
        library = library,
        rowNotifications = notifications,
    )

    @Test
    fun tappingAPreviewOpensItsNotificationInsteadOfTheAppWhenItsIntentFires() = runTest {
        notifications.openResult = true

        viewModel().onEvent(HomeEvent.NotificationPreviewTapped(maps, "chat-1", bounds = null))

        assertEquals(listOf("chat-1"), notifications.opened)
        assertTrue(launcher.launched.isEmpty())
        assertTrue(index.launched.isEmpty())
    }

    @Test
    fun tappingAPreviewWithoutAnIntentFallsBackToLaunchingTheApp() = runTest {
        notifications.openResult = false

        viewModel().onEvent(HomeEvent.NotificationPreviewTapped(maps, "chat-1", bounds = null))

        assertEquals(listOf("chat-1"), notifications.opened)
        assertEquals(listOf(maps.id to null), launcher.launched)
    }

    @Test
    fun dismissingAPreviewCancelsThatNotification() = runTest {
        viewModel().onEvent(HomeEvent.NotificationPreviewDismissed("chat-1"))

        assertEquals(listOf("chat-1"), notifications.dismissed)
        assertTrue(launcher.launched.isEmpty())
    }

    private class RecordingRowNotifications : RowNotificationsSource {
        override val rows: Flow<Map<NotificationAppKey, AppNotifications>> = flowOf(emptyMap())

        override val sheets: Flow<Map<NotificationAppKey, AppSheet>> = flowOf(emptyMap())

        var openResult = false
        val opened = mutableListOf<String>()
        val dismissed = mutableListOf<String>()

        override fun open(key: String): Boolean {
            opened += key
            return openResult
        }

        override fun dismiss(key: String) {
            dismissed += key
        }

        override fun snooze(key: String, duration: NoticeSnooze) = Unit

        override fun changeRule(change: NoticeRuleChange) = Unit

        override fun clearCollected(keys: Set<String>) = Unit

        override fun markSummaryRead(key: String) = Unit

        override fun dismissAll(keys: List<String>) = Unit

        override fun perform(key: String, actionId: String): Boolean = false

        override fun reply(key: String, actionId: String, text: String): Boolean = false
    }
}
