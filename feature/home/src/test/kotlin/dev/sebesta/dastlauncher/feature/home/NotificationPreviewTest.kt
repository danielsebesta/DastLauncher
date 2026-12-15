package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.feature.home.data.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.home.data.FakeAppShortcuts
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeFolderSource
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.FakeLaunchHistory
import dev.sebesta.dastlauncher.feature.home.data.FakeRecentlyInstalledDismissalSource
import dev.sebesta.dastlauncher.feature.home.data.FakeSuggestionDismissalSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.popup.FakeShortcutRepository
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupData
import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledHolder
import dev.sebesta.dastlauncher.feature.home.suggestions.SuggestedAppsHolder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource as PopupNotificationsSource

/**
 * A tap on the preview under a favourite row (notifications spec rule 17): the notification's own intent is
 * asked to fire first, and the app opens only when there is nothing to fire or firing failed.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NotificationPreviewTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val index = FakeAppIndexRepository()
    private val library = FakeHomeLibrarySource()
    private val launcher = RecordingAppLauncher()
    private val notifications = RecordingRowNotifications()
    private val maps = PreviewData.apps.first { it.label == "Maps" }

    private fun viewModel() = HomeViewModel(
        appIndex = index,
        library = library,
        homeFolders = FakeHomeFolderSource(library),
        preferencesSource = object : HomePreferencesSource {
            override val preferences: Flow<HomePreferences> = flowOf(HomePreferences())
        },
        homeRoleRepository = object : HomeRoleRepository {
            override val isHomeApp: StateFlow<Boolean> = MutableStateFlow(true)

            override fun refresh() = Unit
        },
        appLauncher = launcher,
        rowNotifications = notifications,
        notificationAccess = object : NotificationAccess {
            override val granted: Flow<Boolean> = flowOf(true)

            override fun refresh() = Unit

            override fun rebind() = Unit
        },
        usageBreakerRepository = FakeUsageBreakerRepository(),
        appShortcuts = FakeAppShortcuts(),
        rowPopupData = RowPopupData(FakeShortcutRepository(), PopupNotificationsSource.None),
        recentlyInstalledHolder = RecentlyInstalledHolder(FakeRecentlyInstalledDismissalSource()),
        mediaPlayback = FakeMediaPlaybackRepository(),
        suggestedAppsHolder = SuggestedAppsHolder(FakeLaunchHistory(), FakeSuggestionDismissalSource()),
        settings = FakeSettingsRepository(),
        derivationDispatcher = mainDispatcherRule.testDispatcher,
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
    }
}
