package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.data.apps.PrivateSpaceActions
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.library.InMemoryModesStore
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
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
import dev.sebesta.dastlauncher.feature.home.popup.FakeShortcutRepository
import dev.sebesta.dastlauncher.feature.home.popup.RowPopupData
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
    dastButtonDevice: DastButtonDevice = IdleDastButtonDevice,
    derivationDispatcher: CoroutineDispatcher = Dispatchers.Main,
    library: FakeHomeLibrarySource = FakeHomeLibrarySource(),
    returnPolicy: LaunchReturnPolicy = LaunchReturnPolicy(
        resumedApps = ResumedApps.None,
        elapsedClock = { System.nanoTime() / NANOS_PER_MILLI },
        wallClock = System::currentTimeMillis,
    ),
    modesStore: ModesStore = InMemoryModesStore(),
    modesOverride: ModesOverrideStore = FakeModesOverrideStore(),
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
    mediaPlayback = FakeMediaPlaybackRepository(),
    suggestedAppsHolder = SuggestedAppsHolder(FakeLaunchHistory(), FakeSuggestionDismissalSource()),
    settings = settings,
    privateSpaceActions = privateSpaceActions,
    dastButtonDevice = dastButtonDevice,
    derivationDispatcher = derivationDispatcher,
    returnPolicy = returnPolicy,
    modesStore = modesStore,
    modesOverride = modesOverride,
)

private const val NANOS_PER_MILLI = 1_000_000L

private object NoOpNotificationAccess : NotificationAccess {
    override val granted: Flow<Boolean> = flowOf(true)

    override fun refresh() = Unit

    override fun rebind() = Unit
}
