package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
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
import dev.sebesta.dastlauncher.feature.home.data.FakeSuggestionDismissalSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.RecentlyInstalledDismissalSource
import dev.sebesta.dastlauncher.feature.home.popup.FakeShortcutRepository
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupData
import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledHolder
import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledKey
import dev.sebesta.dastlauncher.feature.home.suggestions.SuggestedAppsHolder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource as PopupNotificationsSource

@OptIn(ExperimentalCoroutinesApi::class)
class HomeGestureBindingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val index = FakeAppIndexRepository()
    private val library = FakeHomeLibrarySource()
    private val launcher = RecordingAppLauncher()
    private val settings = FakeSettingsRepository()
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
        rowNotifications = object : RowNotificationsSource {
            override val rows: Flow<Map<NotificationAppKey, AppNotifications>> = MutableStateFlow(emptyMap())
            override val sheets: Flow<Map<NotificationAppKey, AppSheet>> = flowOf(emptyMap())
        },
        notificationAccess = NoOpNotificationAccess,
        usageBreakerRepository = FakeUsageBreakerRepository(),
        appShortcuts = FakeAppShortcuts(),
        rowPopupData = RowPopupData(FakeShortcutRepository(), PopupNotificationsSource.None),
        recentlyInstalledHolder = RecentlyInstalledHolder(NoOpDismissals) { 0L },
        mediaPlayback = FakeMediaPlaybackRepository(),
        suggestedAppsHolder = SuggestedAppsHolder(FakeLaunchHistory(), FakeSuggestionDismissalSource()),
        settings = settings,
    )

    private suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready =
        awaitItem() as HomeUiState.Ready

    @Test
    fun gestureBindingsReachReadyStateAndDispatchLockQuickSettingsAndApp() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertEquals(GestureBindings.Defaults, awaitReady().gestures)

            val updated = GestureBindings.Defaults
                .with(ConfigurableGesture.SwipeUp, GestureAction.Nothing)
                .with(ConfigurableGesture.DoubleTap, GestureAction.LockScreen)
            settings.setGestures(updated)
            assertEquals(updated, awaitReady().gestures)

            viewModel.onEvent(HomeEvent.LockScreenRequested)
            assertEquals(1, awaitReady().lockRequests)

            viewModel.onEvent(HomeEvent.ScreenLockUnavailable)
            assertEquals(HomeMessage.ScreenLockUnavailable, awaitReady().message)

            viewModel.onEvent(HomeEvent.QuickSettingsUnavailable)
            assertEquals(HomeMessage.QuickSettingsUnavailable, awaitReady().message)

            viewModel.onEvent(
                HomeEvent.BoundAppRequested(
                    GestureAction.OpenApp(maps.id.packageName, maps.id.activityName, BoundAppProfile.Personal),
                ),
            )
            assertEquals(listOf(maps.id), launcher.launched.map { it.first })
        }
    }

    private object NoOpDismissals : RecentlyInstalledDismissalSource {
        override val dismissed: StateFlow<Set<RecentlyInstalledKey>> = MutableStateFlow(emptySet())

        override suspend fun dismiss(key: RecentlyInstalledKey) = Unit
    }

    private object NoOpNotificationAccess : NotificationAccess {
        override val granted: Flow<Boolean> = flowOf(true)

        override fun refresh() = Unit

        override fun rebind() = Unit
    }
}
