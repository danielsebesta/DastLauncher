package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.AppRename
import dev.sebesta.dastlauncher.data.backup.AppliedBackup
import dev.sebesta.dastlauncher.data.backup.AppliedExtras
import dev.sebesta.dastlauncher.data.backup.BackupFolder
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.Favourite
import dev.sebesta.dastlauncher.data.backup.IconChoice
import dev.sebesta.dastlauncher.data.backup.ImportCounts
import dev.sebesta.dastlauncher.data.backup.ImportPlan
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.backup.UsageKind
import dev.sebesta.dastlauncher.data.backup.UsageRecord
import dev.sebesta.dastlauncher.data.backup.WebSearchChoice
import dev.sebesta.dastlauncher.data.backup.WebSearchEngine
import dev.sebesta.dastlauncher.data.backup.WidgetLayout
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.HiddenApp
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.settings.FakeAppVersionSource
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeBluetoothGlance
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeIconChoices
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeLaunchHistory
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeLauncherSettingsStore
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeMusicAppStore
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeSearchOptions
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeSearchPreferences
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeShortcutRepository
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeShortcutResolver
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeStoredDataCheck
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeUndoCopyStore
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeUsageBreaker
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeUsageBreakerPauseSettings
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.InMemoryBackupLibraryStore
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.InMemoryWidgetPlacementStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeGlancePreferences
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeIconPackCatalog
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeModesOverrideStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeWebEngineRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.PERSONAL_SERIAL
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.entry
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.readyIndex
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDate
import dev.sebesta.dastlauncher.core.model.ProfileKind as ModelProfileKind
import dev.sebesta.dastlauncher.data.backup.HiddenApp as BackupHiddenApp
import dev.sebesta.dastlauncher.data.backup.HiddenLevel as BackupHiddenLevel
import dev.sebesta.dastlauncher.data.backup.PopupContentBlock as BackupPopupContentBlock
import dev.sebesta.dastlauncher.data.backup.PopupContentOverride as BackupPopupContentOverride
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement as BackupWidgetPlacement
import dev.sebesta.dastlauncher.data.backup.WidgetSurface as BackupWidgetSurface
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind

internal val writtenOn: LocalDate = LocalDate.of(2026, 12, 13)
internal const val STORED_FOLDER_NAME: String = "Everyday"
internal const val ORIGINAL_FOLDER_ID: Long = 7L
internal const val WORK_SERIAL: Long = 5L

internal val mailReference = AppReference("com.example.mail", ".Inbox", BackupProfileKind.PERSONAL)
internal val cameraReference = AppReference("com.example.camera", ".Main", BackupProfileKind.PERSONAL)
internal val workReference = AppReference("com.example.work", ".Main", BackupProfileKind.WORK)
internal val mapsReference = AppReference("com.example.maps", ".Main", BackupProfileKind.PERSONAL)

internal val mailKey = AppKey(mailReference.packageName, mailReference.activityName, LibraryProfileKind.Personal)
internal val cameraKey =
    AppKey(cameraReference.packageName, cameraReference.activityName, LibraryProfileKind.Personal)
internal val workKey = AppKey(workReference.packageName, workReference.activityName, LibraryProfileKind.Work)
internal val mapsKey = AppKey(mapsReference.packageName, mapsReference.activityName, LibraryProfileKind.Personal)

internal fun plannedSettings(): BackupSettings = BackupSettings(
    flags = mapOf(
        SettingKey.BLACK_BACKGROUND to false,
        SettingKey.SHOW_LABELS to true,
        SettingKey.RAIL_HAPTIC_TICK to true,
        SettingKey.NOTIFICATION_RESPECT_DND to true,
        SettingKey.SEARCH_LAUNCH_SINGLE_MATCH to false,
        SettingKey.HIDE_STATUS_BAR to false,
        SettingKey.DAST_BUTTON_ENABLED to true,
    ),
    numbers = mapOf(
        SettingKey.HOME_DIM_PERCENT to 10,
        SettingKey.HOME_BLOCK_OFFSET_DP to 24,
    ),
    texts = mapOf(
        SettingKey.ICON_SHAPE to "circle",
        SettingKey.FONT to "system",
        SettingKey.CLOCK_TAP_PACKAGE to "com.example.cal",
        SettingKey.CLOCK_TAP_ACTIVITY to ".Main",
    ),
    choices = mapOf(
        SettingKey.THEME to SettingKey.THEME_LIGHT,
        SettingKey.THUMB_SIDE to SettingKey.THUMB_RIGHT,
        SettingKey.HOME_ROTATION to SettingKey.ROTATION_FOLLOW_SYSTEM,
        SettingKey.GESTURE_SWIPE_UP to SettingKey.OPEN_SEARCH,
        SettingKey.GESTURE_SWIPE_DOWN to SettingKey.NOTIFICATION_SHADE,
        SettingKey.GESTURE_DOUBLE_TAP to SettingKey.NOTHING,
        SettingKey.GESTURE_LONG_PRESS to SettingKey.HOME_MENU,
        SettingKey.GESTURE_ROW_SWIPE_TOWARD_THUMB to SettingKey.OPEN_APP_SHEET,
        SettingKey.GESTURE_ROW_SWIPE_TOWARD_OTHER to SettingKey.NOTHING,
        SettingKey.GESTURE_HOME_WHILE_HOME to SettingKey.OPEN_SEARCH,
        SettingKey.CLOCK_TAP_ACTION to SettingKey.OPEN_APP,
        SettingKey.DATE_TAP_ACTION to SettingKey.TAP_SEARCH,
        SettingKey.DAST_BUTTON_TAP to SettingKey.DAST_ACTION_QUICK_ACTIONS,
        SettingKey.DAST_BUTTON_SWIPE_UP to SettingKey.DAST_ACTION_NOTHING,
    ),
    lists = mapOf(SettingKey.ICON_PACK_PACKAGES to listOf("com.example.newicons")),
)

internal fun plannedRestore(): ImportPlan = ImportPlan(
    warnings = emptyList(),
    counts = ImportCounts(0, 0, 0),
    skipped = emptyList(),
    invalidSections = emptySet(),
    applied = AppliedBackup(
        settings = plannedSettings(),
        webSearch = WebSearchChoice(
            defaultEngineId = "google",
            engines = listOf(WebSearchEngine("google", enabled = true, name = null, address = null)),
        ),
        favourites = listOf(Favourite(cameraReference, order = 0)),
        folders = listOf(BackupFolder("Trips", order = 1, items = listOf(mailReference))),
        renames = listOf(AppRename(mailReference, "Inbox zero")),
        hiddenApps = listOf(BackupHiddenApp(cameraReference, BackupHiddenLevel.NEVER)),
        popupContent = listOf(
            BackupPopupContentOverride(cameraReference, setOf(BackupPopupContentBlock.SHORTCUTS)),
        ),
        iconChoices = listOf(IconChoice(mailReference, "com.example.icons", "inbox")),
    ),
    extras = AppliedExtras(
        widgets = listOf(
            BackupWidgetPlacement(
                providerPackage = "com.example.clock",
                providerClass = ".ClockWidget",
                profileKind = BackupProfileKind.WORK,
                layout = WidgetLayout(BackupWidgetSurface.WIDGET_PAGE, heightDp = 48, savedLabel = "Clock"),
            ),
        ),
        usageHistory = listOf(
            UsageRecord(UsageKind.APP, "com.example.mail/.Inbox", BackupProfileKind.PERSONAL, 9, 999),
        ),
        repairs = emptyList(),
        changedCounts = emptyMap(),
    ),
)

internal fun backupWidget(
    label: String,
    surface: BackupWidgetSurface,
    sortOrder: Int,
    fullWidth: Boolean = false,
    fillsScreen: Boolean = false,
    replacesClock: Boolean = false,
    stackId: String? = null,
    stackOrder: Int = 0,
    hostAppKey: String? = null,
) = BackupWidgetPlacement(
    providerPackage = "com.example.$label",
    providerClass = ".Widget",
    profileKind = BackupProfileKind.PERSONAL,
    layout = WidgetLayout(
        surface,
        hostAppKey = hostAppKey,
        stackId = stackId,
        stackOrder = stackOrder,
        heightDp = 64,
        savedLabel = label,
        fullWidth = fullWidth,
        sortOrder = sortOrder,
        fillsScreen = fillsScreen,
        replacesClock = replacesClock,
    ),
)

internal class BridgeFixture(
    private val context: Context,
    val widgets: InMemoryWidgetPlacementStore = InMemoryWidgetPlacementStore(
        placements = listOf(
            WidgetPlacement(
                uuid = "w1",
                appWidgetId = 42,
                provider = WidgetProviderIdentity("com.example.weather", ".WeatherWidget"),
                profileKind = WidgetProfileKind.Personal,
                profileSerial = 99L,
                surface = WidgetSurface.HomeInline,
                heightDp = 96,
                savedLabel = "Weather",
                isPendingConfig = false,
            ),
        ),
    ),
) {
    val settingsRepo = FakeSettingsRepository()
    val launcher = FakeLauncherSettingsStore(iconPacks = listOf("com.example.icons"), respectDoNotDisturb = false)
    val searchPrefs = FakeSearchPreferences(autoLaunch = true)
    val webEngines = FakeWebEngineRepository()
    val library = InMemoryBackupLibraryStore(
        favourites = listOf(
            FavouriteItem.App(mailKey),
            FavouriteItem.Folder(ORIGINAL_FOLDER_ID),
            FavouriteItem.App(cameraKey),
        ),
        folders = listOf(Folder(ORIGINAL_FOLDER_ID, STORED_FOLDER_NAME, listOf(FolderMember.App(workKey)))),
        labels = listOf(CustomLabel(LibraryTarget.App(mailKey), "Mail renamed")),
        hidden = listOf(HiddenApp(mapsKey, HiddenLevel.SearchOnly)),
    )
    val history = FakeLaunchHistory(
        entries = listOf(LaunchHistoryEntry(mailKey, score = 3.4, lastLaunchedMillis = 1234L)),
    )
    val appIndex = FakeAppIndexRepository(
        initial = readyIndex(
            entry("com.example.mail", "Mail"),
            entry("com.example.work", "Work", serial = WORK_SERIAL, kind = ModelProfileKind.Work),
            entry("com.example.camera", "Camera"),
            profiles = listOf(
                AppProfile(serial = PERSONAL_SERIAL, kind = ModelProfileKind.Personal, isPaused = false),
                AppProfile(serial = WORK_SERIAL, kind = ModelProfileKind.Work, isPaused = false),
            ),
        ),
    )
    val undo = FakeUndoCopyStore()
    val glancePreferences = FakeGlancePreferences()
    val musicApps = FakeMusicAppStore()
    val usageBreakerPause = FakeUsageBreakerPauseSettings()
    val modesStore = FakeModesStore()
    val modesOverride = FakeModesOverrideStore()
    val searchOptions = FakeSearchOptions()
    val bluetooth = FakeBluetoothGlance()
    val weatherPreferences = FakeBackupWeatherPreferences()
    val usageBreaker = FakeUsageBreaker()
    val iconChoices = FakeIconChoices()
    val storedData = FakeStoredDataCheck()

    fun extras(using: SettingsRepository = settingsRepo): SettingsExtrasBridge = SettingsExtrasBridge(
        settings = using,
        searchOptions = searchOptions,
        glance = glancePreferences,
        bluetooth = bluetooth,
        weather = weatherPreferences,
        usageBreaker = usageBreaker,
        appIndex = appIndex,
    )

    fun icons(): IconChoiceBackupBridge = IconChoiceBackupBridge(iconChoices, appIndex)

    suspend fun arrangeLiveState() {
        settingsRepo.setTheme(ThemeMode.Dark)
        settingsRepo.setWallpaperDim(40)
        settingsRepo.setThumbSide(ThumbSide.Left)
        settingsRepo.setHomeBlockOffset(48)
        settingsRepo.setHideStatusBar(true)
        settingsRepo.setDastButton(
            DastButtonSettings(tap = DastButtonAction.Flashlight, swipeUp = DastButtonAction.Calculator),
        )
        settingsRepo.setHomeRotation(HomeRotation.PortraitOnly)
        settingsRepo.setShowFavouriteLabels(false)
        settingsRepo.setTickPerLetter(false)
        settingsRepo.setGestures(
            GestureBindings.Defaults.copy(
                doubleTap = GestureAction.OpenApp("com.example.maps", ".Main", BoundAppProfile.Personal),
            ),
        )
        webEngines.select("google")
        glancePreferences.setClockTapAction(GlanceTapAction.OpenApp("com.example.maps", ".Main"))
        glancePreferences.setDateTapAction(GlanceTapAction.OpenSearch)
    }

    fun reader(using: SettingsRepository = settingsRepo): StoreBackupReader = StoreBackupReader(
        settings = using,
        launcherSettings = launcher,
        searchPreferences = searchPrefs,
        webEngines = webEngines,
        library = library,
        launchHistory = history,
        widgetPlacements = widgets,
        glancePreferences = glancePreferences,
        musicApps = musicApps,
        usageBreakerPause = usageBreakerPause,
        modesStore = modesStore,
        extras = extras(using),
        icons = icons(),
        storedData = storedData,
    )

    fun exportSource(): StoreExportRequestSource =
        StoreExportRequestSource(reader(), FakeAppVersionSource("0.9.0"))

    fun importSource(iconPacks: List<String> = emptyList()): StoreImportRequestSource = StoreImportRequestSource(
        reader = reader(),
        appIndex = appIndex,
        launcherSettings = launcher,
        iconPacks = FakeIconPackCatalog(iconPacks),
        shortcutResolver = FakeShortcutResolver(),
    )

    fun applier(
        using: SettingsRepository = settingsRepo,
        icons: IconChoiceBackupBridge = icons(),
    ): StoreBackupApplier = StoreBackupApplier(
        settings = using,
        launcherSettings = launcher,
        searchPreferences = searchPrefs,
        webEngines = webEngines,
        library = library,
        widgetPlacements = widgets,
        appIndex = appIndex,
        reader = reader(using),
        undoCopy = undo,
        appVersion = FakeAppVersionSource("0.9.0"),
        glancePreferences = glancePreferences,
        musicAppPackages = musicApps,
        usageBreakerPause = usageBreakerPause,
        shortcutRepository = FakeShortcutRepository(),
        modesStore = modesStore,
        modesOverride = modesOverride,
        extras = extras(using),
        icons = icons,
    )
}

class FakeModesStore : ModesStore {
    private val state = MutableStateFlow<List<LauncherMode>>(emptyList())

    override val modes: Flow<List<LauncherMode>> = state

    override suspend fun replaceAll(next: List<LauncherMode>): List<LauncherMode> {
        state.value = next
        return next
    }
}
