package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.data.apps.PrivateSpaceActions
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.usage.ResumedApps
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonDevice
import dev.sebesta.dastlauncher.feature.home.dastbutton.IdleDastButtonDevice
import dev.sebesta.dastlauncher.feature.home.data.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.home.data.FakeAppShortcuts
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeFolderSource
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.FakeLaunchHistory
import dev.sebesta.dastlauncher.feature.home.data.FakeSuggestionDismissalSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.data.IdleRailTeachStore
import dev.sebesta.dastlauncher.feature.home.data.RailTeachStore
import dev.sebesta.dastlauncher.feature.home.data.RecentlyInstalledDismissalSource
import dev.sebesta.dastlauncher.feature.home.popup.FakeShortcutRepository
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupData
import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledHolder
import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledKey
import dev.sebesta.dastlauncher.feature.home.returning.LaunchReturnPolicy
import dev.sebesta.dastlauncher.feature.home.suggestions.SuggestedAppsHolder
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource as PopupNotificationsSource

internal fun testHomeViewModel(
    settings: SettingsRepository,
    launcher: RecordingAppLauncher = RecordingAppLauncher(),
    appIndex: FakeAppIndexRepository = FakeAppIndexRepository(),
    privateSpaceActions: PrivateSpaceActions = PrivateSpaceActions.None,
    homePreferences: HomePreferences = HomePreferences(),
    railTeachStore: RailTeachStore = IdleRailTeachStore,
    dastButtonDevice: DastButtonDevice = IdleDastButtonDevice,
    derivationDispatcher: CoroutineDispatcher = Dispatchers.Main,
    library: FakeHomeLibrarySource = FakeHomeLibrarySource(),
    returnPolicy: LaunchReturnPolicy = LaunchReturnPolicy(
        resumedApps = ResumedApps.None,
        elapsedClock = { System.nanoTime() / NANOS_PER_MILLI },
        wallClock = System::currentTimeMillis,
    ),
): HomeViewModel = HomeViewModel(
    appIndex = appIndex,
    library = library,
    homeFolders = FakeHomeFolderSource(library),
    preferencesSource = object : HomePreferencesSource {
        override val preferences: Flow<HomePreferences> = flowOf(homePreferences)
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
    privateSpaceActions = privateSpaceActions,
    railTeachStore = railTeachStore,
    dastButtonDevice = dastButtonDevice,
    derivationDispatcher = derivationDispatcher,
    returnPolicy = returnPolicy,
)

private const val NANOS_PER_MILLI = 1_000_000L

private object NoOpDismissals : RecentlyInstalledDismissalSource {
    override val dismissed: StateFlow<Set<RecentlyInstalledKey>> = MutableStateFlow(emptySet())

    override suspend fun dismiss(key: RecentlyInstalledKey) = Unit
}

private object NoOpNotificationAccess : NotificationAccess {
    override val granted: Flow<Boolean> = flowOf(true)

    override fun refresh() = Unit

    override fun rebind() = Unit
}
