package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import dev.sebesta.dastlauncher.data.apps.AppShortcuts
import dev.sebesta.dastlauncher.data.apps.PrivateSpaceActions
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackCatalog
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.library.ActiveFocusMode
import dev.sebesta.dastlauncher.data.library.InMemoryModesStore
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.media.MediaPlaybackRepository
import dev.sebesta.dastlauncher.data.media.MusicAppRepository
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.shortcuts.ShortcutRepository
import dev.sebesta.dastlauncher.data.usage.ScreenTime
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerRepository
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonDevice
import dev.sebesta.dastlauncher.feature.home.data.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.home.data.FakeAppShortcuts
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeFolderSource
import dev.sebesta.dastlauncher.feature.home.data.FakeHomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.FakeLaunchHistory
import dev.sebesta.dastlauncher.feature.home.data.FakeSuggestionDismissalSource
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.HomePreferencesSource
import dev.sebesta.dastlauncher.feature.home.popup.FakeShortcutRepository
import dev.sebesta.dastlauncher.feature.home.popup.NoPopupNotifications
import dev.sebesta.dastlauncher.feature.home.popup.PopupContentSource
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

@Suppress("LongParameterList")
internal fun testHomeViewModel(
    settings: SettingsRepository,
    launcher: RecordingAppLauncher = RecordingAppLauncher(),
    appIndex: FakeAppIndexRepository = FakeAppIndexRepository(),
    privateSpaceActions: PrivateSpaceActions = IdlePrivateSpaceActions,
    homePreferences: HomePreferences = HomePreferences(),
    dastButtonDevice: DastButtonDevice = IdleDastButtonDevice,
    derivationDispatcher: CoroutineDispatcher = Dispatchers.Main,
    library: FakeHomeLibrarySource = FakeHomeLibrarySource(),
    homeFolders: FakeHomeFolderSource = FakeHomeFolderSource(library),
    homeRole: StateFlow<Boolean> = MutableStateFlow(true),
    rowNotifications: RowNotificationsSource = FixedRowNotifications(),
    notificationAccess: NotificationAccess = FixedNotificationAccess(flowOf(true)),
    usageBreaker: UsageBreakerRepository = FakeUsageBreakerRepository(),
    pauseSettings: UsageBreakerPauseSettings = IdlePauseSettings,
    musicApps: MusicAppRepository = IdleMusicApps,
    screenTime: ScreenTime = IdleScreenTime,
    appShortcuts: AppShortcuts = FakeAppShortcuts(),
    shortcuts: ShortcutRepository = FakeShortcutRepository(),
    popupNotifications: PopupNotificationsSource = NoPopupNotifications,
    pins: ShortcutPins = ShortcutPins(library, FakeShortcutRepository()),
    media: MediaPlaybackRepository = FakeMediaPlaybackRepository(),
    suggestedAppsHolder: SuggestedAppsHolder = SuggestedAppsHolder(
        FakeLaunchHistory(),
        FakeSuggestionDismissalSource(),
    ),
    iconChoices: PerAppIconChoiceRepository = IdleIconChoices,
    iconPacks: InstalledIconPackCatalog = IdleIconPacks,
    returnPolicy: LaunchReturnPolicy = LaunchReturnPolicy(
        resumedApps = NoResumedApps,
        elapsedClock = { System.nanoTime() / NANOS_PER_MILLI },
        wallClock = System::currentTimeMillis,
    ),
    modesStore: ModesStore = InMemoryModesStore(),
    modesOverride: ModesOverrideStore = FakeModesOverrideStore(),
    focusMode: ActiveFocusMode = FakeActiveFocusMode(),
): HomeViewModel = HomeViewModel(
    appIndex = appIndex,
    library = library,
    homeFolders = homeFolders,
    preferencesSource = object : HomePreferencesSource {
        override val preferences: Flow<HomePreferences> = flowOf(homePreferences)
    },
    homeRoleRepository = object : HomeRoleRepository {
        override val isHomeApp: StateFlow<Boolean> = homeRole

        override fun refresh() = Unit
    },
    appLauncher = launcher,
    rowNotifications = rowNotifications,
    notificationAccess = notificationAccess,
    usageBreakerRepository = usageBreaker,
    pauseSettings = pauseSettings,
    musicApps = musicApps,
    screenTime = screenTime,
    appShortcuts = appShortcuts,
    rowPopupData = RowPopupData(shortcuts, popupNotifications, pins, PopupContentSource { emptySet() }),
    shortcutPins = pins,
    mediaPlayback = media,
    suggestedAppsHolder = suggestedAppsHolder,
    settings = settings,
    iconChoices = iconChoices,
    iconPacks = iconPacks,
    privateSpaceActions = privateSpaceActions,
    dastButtonDevice = dastButtonDevice,
    shortcutResolver = IdleShortcutResolver,
    labelSections = IdleLabelSections,
    derivationDispatcher = derivationDispatcher,
    undoAccessibility = IdleUndoAccessibility,
    modesStore = modesStore,
    modesOverride = modesOverride,
    doNotDisturb = DoNotDisturbOff,
    focusMode = focusMode,
    returnPolicy = returnPolicy,
)

private const val NANOS_PER_MILLI = 1_000_000L

internal class FixedRowNotifications(
    override val rows: Flow<Map<NotificationAppKey, AppNotifications>> = flowOf(emptyMap()),
) : RowNotificationsSource {
    override val sheets: Flow<Map<NotificationAppKey, AppSheet>> = flowOf(emptyMap())

    override fun snooze(key: String, duration: NoticeSnooze) = Unit

    override fun changeRule(change: NoticeRuleChange) = Unit

    override fun clearCollected(keys: Set<String>) = Unit

    override fun markSummaryRead(key: String) = Unit

    override fun open(key: String): Boolean = false

    override fun dismiss(key: String) = Unit

    override fun dismissAll(keys: List<String>) = Unit

    override fun perform(key: String, actionId: String): Boolean = false

    override fun reply(key: String, actionId: String, text: String): Boolean = false
}

internal class FixedNotificationAccess(override val granted: Flow<Boolean>) : NotificationAccess {
    override fun refresh() = Unit

    override fun rebind() = Unit
}
