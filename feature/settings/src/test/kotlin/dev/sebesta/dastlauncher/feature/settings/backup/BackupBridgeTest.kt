package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.datastore.InstallState
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.AppRename
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupDocument
import dev.sebesta.dastlauncher.data.backup.BackupFolder
import dev.sebesta.dastlauncher.data.backup.BackupLayout
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.Favourite
import dev.sebesta.dastlauncher.data.backup.IconChoice
import dev.sebesta.dastlauncher.data.backup.ImportPlan
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.backup.UsageKind
import dev.sebesta.dastlauncher.data.backup.UsageRecord
import dev.sebesta.dastlauncher.data.backup.WebSearchChoice
import dev.sebesta.dastlauncher.data.backup.WebSearchEngine
import dev.sebesta.dastlauncher.data.backup.WebSearchId
import dev.sebesta.dastlauncher.data.backup.WidgetLayout
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.HiddenApp
import dev.sebesta.dastlauncher.data.library.HiddenLevel
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import dev.sebesta.dastlauncher.feature.settings.AppVersionSource
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FailingSettingsRepository
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeInstallIdGuard
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeLaunchHistory
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeLauncherSettingsStore
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeMusicAppStore
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeSearchPreferences
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeUndoCopyStore
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeUsageBreakerPauseSettings
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.InMemoryBackupLibraryStore
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.InMemoryWidgetPlacementStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeGlancePreferences
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeWebEngineRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.PERSONAL_SERIAL
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.entry
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.readyIndex
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException
import java.time.LocalDate
import kotlin.time.Duration.Companion.seconds
import dev.sebesta.dastlauncher.core.model.ProfileKind as ModelProfileKind
import dev.sebesta.dastlauncher.data.backup.HiddenApp as BackupHiddenApp
import dev.sebesta.dastlauncher.data.backup.HiddenLevel as BackupHiddenLevel
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement as BackupWidgetPlacement
import dev.sebesta.dastlauncher.data.backup.WidgetSurface as BackupWidgetSurface
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind

/**
 * The production bridges over in-memory stores: what an export carries, what an import meets, what a confirmed
 * plan writes (and only that), and what a failed write leaves behind.
 */
@RunWith(RobolectricTestRunner::class)
class BackupBridgeTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun theExportCarriesTheLiveSettingsLayoutAndWidgets() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()

        val request = fixture.exportSource().exportRequest(writtenOn)

        assertEquals("0.9.0", request.appVersion)
        assertEquals(writtenOn, request.writtenOn)
        assertFalse(request.includeUsageHistory)
        val settings = request.settings
        assertEquals(SettingKey.THEME_DARK, settings.choices[SettingKey.THEME])
        assertEquals(false, settings.flags[SettingKey.BLACK_BACKGROUND])
        assertEquals(SettingKey.THUMB_LEFT, settings.choices[SettingKey.THUMB_SIDE])
        assertEquals(40, settings.numbers[SettingKey.HOME_DIM_PERCENT])
        assertEquals(48, settings.numbers[SettingKey.HOME_BLOCK_OFFSET_DP])
        assertEquals(true, settings.flags[SettingKey.HIDE_STATUS_BAR])
        assertEquals(true, settings.flags[SettingKey.CORNER_ACTION_ENABLED])
        assertEquals(SettingKey.ROTATION_PORTRAIT_ONLY, settings.choices[SettingKey.HOME_ROTATION])
        assertEquals(false, settings.flags[SettingKey.SHOW_LABELS])
        assertEquals(false, settings.flags[SettingKey.RAIL_HAPTIC_TICK])
        assertEquals(false, settings.flags[SettingKey.NOTIFICATION_RESPECT_DND])
        assertEquals(true, settings.flags[SettingKey.SEARCH_LAUNCH_SINGLE_MATCH])
        assertEquals(listOf("com.example.icons"), settings.lists[SettingKey.ICON_PACK_PACKAGES])
        assertEquals(SettingKey.OPEN_APP, settings.choices[SettingKey.GESTURE_DOUBLE_TAP])
        assertEquals("com.example.maps", settings.texts["gesture_double_tap_app_package"])
        assertEquals("personal", settings.texts["gesture_double_tap_app_profile"])
        assertEquals(SettingKey.OPEN_APP, settings.choices[SettingKey.CLOCK_TAP_ACTION])
        assertEquals("com.example.maps", settings.texts[SettingKey.CLOCK_TAP_PACKAGE])
        assertEquals(".Main", settings.texts[SettingKey.CLOCK_TAP_ACTIVITY])
        assertEquals(SettingKey.TAP_SEARCH, settings.choices[SettingKey.DATE_TAP_ACTION])
        assertEquals("google", request.webSearch.defaultEngineId)
        assertTrue(request.webSearch.engines.single { it.id == "google" }.enabled)
        assertFalse(request.webSearch.engines.single { it.id == WebSearchId.DUCKDUCKGO }.enabled)

        val mail = request.stored.entries.single { it.identity.packageName == "com.example.mail" }
        assertEquals(0, mail.favouriteOrder)
        assertEquals("Mail renamed", mail.customLabel)
        val work = request.stored.entries.single { it.identity.packageName == "com.example.work" }
        assertEquals(STORED_FOLDER_NAME, work.folder?.name)
        assertEquals(1, work.folder?.order)
        val maps = request.stored.entries.single { it.identity.packageName == "com.example.maps" }
        assertEquals(BackupHiddenLevel.SEARCH_ONLY, maps.hiddenLevel)
        val widget = request.stored.widgets.single()
        assertEquals("com.example.weather", widget.providerPackage)
        assertEquals(96, widget.layout.heightDp)
        assertEquals(BackupWidgetSurface.HOME_INLINE, widget.layout.surface)
        assertEquals(false, widget.layout.fullWidth)
        assertEquals(0, widget.layout.sortOrder)
        val usage = request.stored.usage.single()
        assertEquals("com.example.mail/.Inbox", usage.key)
        assertEquals(3L, usage.score)

        val document = BackupCodec.export(request)
        assertNull(document.usageHistory)
        assertEquals(
            listOf("com.example.mail", "com.example.camera"),
            document.layout.favourites.map { it.app.packageName },
        )
        assertEquals(listOf(0, 2), document.layout.favourites.map { it.order })
        assertEquals(STORED_FOLDER_NAME, document.layout.folders.single().name)
        assertEquals(listOf("com.example.work"), document.layout.folders.single().items.map { it.packageName })
    }

    @Test
    fun theImportRequestMeetsTheLiveDeviceAndStores() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()
        val ready = BackupReady(
            document = BackupDocument(
                formatVersion = 1,
                appVersion = "1.0.0",
                writtenOn = writtenOn,
                settings = BackupSettings(),
                webSearch = WebSearchChoice(WebSearchId.DUCKDUCKGO, emptyList()),
                layout = BackupLayout(),
                usageHistory = null,
            ),
            invalidSections = emptySet(),
        )

        val request = fixture.importSource().importRequest(ready, setOf(BackupSection.SETTINGS))

        assertEquals(ready, request.ready)
        assertEquals(setOf(BackupSection.SETTINGS), request.selectedSections)
        assertTrue(request.device.appIndexLoaded)
        assertTrue(request.device.workProfilePresent)
        assertTrue(
            request.device.installedApps.any {
                it.packageName == "com.example.mail" && it.profileKind == BackupProfileKind.PERSONAL
            },
        )
        assertTrue(
            request.device.installedApps.any {
                it.packageName == "com.example.work" && it.profileKind == BackupProfileKind.WORK
            },
        )
        assertTrue("com.example.icons" in request.device.installedIconPacks)
        assertEquals(40, request.currentSettings.numbers[SettingKey.HOME_DIM_PERCENT])
        assertEquals(2, request.currentLayout.favourites.size)
        assertEquals(1, request.currentLayout.folders.size)
        assertEquals(1, request.currentLayout.widgets.size)
        assertEquals(1, request.currentUsage.size)
        assertEquals("com.example.mail/.Inbox", request.currentUsage.single().key)
    }

    @Test
    fun anUnloadedAppIndexReadsAsNotLoaded() = runTest {
        val fixture = BridgeFixture()
        val source = StoreImportRequestSource(
            reader = fixture.reader(),
            appIndex = FakeAppIndexRepository(AppIndex.Loading),
            launcherSettings = fixture.launcher,
            context = context,
        )

        val request = source.importRequest(
            ready = BackupReady(
                document = BackupDocument(
                    1,
                    "1",
                    writtenOn,
                    BackupSettings(),
                    WebSearchChoice("system", emptyList()),
                    BackupLayout(),
                    null,
                ),
                invalidSections = emptySet(),
            ),
            selected = BackupSection.entries.toSet(),
        )

        assertFalse(request.device.appIndexLoaded)
        assertTrue(request.device.installedApps.isEmpty())
    }

    @Test
    fun theApplierWritesOnlyThePlannedSections() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()
        val applier = fixture.applier()

        applier.apply(plannedRestore())

        val appearance = fixture.settingsRepo.appearance.first()
        assertEquals(ThemeMode.Light, appearance.theme)
        assertEquals(10, appearance.homeDimPercent)
        assertEquals(AppIconShape.Circle, appearance.iconShape)
        assertTrue(appearance.useSystemFont)
        val home = fixture.settingsRepo.home.first()
        assertEquals(ThumbSide.Right, home.thumbSide)
        assertTrue(home.showFavouriteLabels)
        assertTrue(home.tickPerLetter)
        assertEquals(24, home.blockOffsetDp)
        assertFalse(home.hideStatusBar)
        assertTrue(home.cornerActionEnabled)
        assertEquals(HomeRotation.FollowSystem, home.rotation)
        assertEquals(listOf("com.example.newicons"), fixture.launcher.iconPacksState.value)
        assertTrue(fixture.launcher.respectState.value)
        assertFalse(fixture.searchPrefs.autoLaunchState.value)
        assertEquals("google", fixture.webEngines.engine.first().id)
        assertEquals(
            GlanceTapAction.OpenApp("com.example.cal", ".Main"),
            fixture.glancePreferences.clockTapAction,
        )
        assertEquals(GlanceTapAction.OpenSearch, fixture.glancePreferences.dateTapAction)

        val favourites = fixture.library.favouritesState.value
        assertEquals(FavouriteItem.App(cameraKey), favourites.first())
        val folderRow = favourites.filterIsInstance<FavouriteItem.Folder>().single()
        val folder = fixture.library.foldersState.value.single()
        assertEquals(folderRow.id, folder.id)
        assertEquals("Trips", folder.name)
        assertEquals(listOf(FolderMember.App(mailKey)), folder.members)
        assertEquals(listOf(CustomLabel(LibraryTarget.App(mailKey), "Inbox zero")), fixture.library.labelsState.value)
        assertEquals(listOf(HiddenApp(cameraKey, HiddenLevel.Never)), fixture.library.hiddenState.value)

        val placement = fixture.widgets.placementsState.value.single()
        assertEquals("com.example.clock", placement.provider.packageName)
        assertFalse(placement.isPendingConfig)
        assertNull(placement.appWidgetId)
        assertEquals(WORK_SERIAL, placement.profileSerial)
        assertEquals(WidgetSurface.WidgetPage, placement.surface)

        val undo = BackupCodec.parse(requireNotNull(fixture.undo.savedBytes))
        assertTrue(undo is BackupReady)
        assertEquals(SettingKey.THEME_DARK, (undo as BackupReady).document.settings.choices[SettingKey.THEME])
    }

    @Test
    fun severalRestoredWidgetsKeepTheirOrderPerSurfaceAndTheirFullWidthFlag() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()
        val widgets = listOf(
            backupWidget("c", BackupWidgetSurface.HOME_INLINE, sortOrder = 7, fullWidth = true),
            backupWidget("a", BackupWidgetSurface.HOME_INLINE, sortOrder = 2),
            backupWidget("page", BackupWidgetSurface.WIDGET_PAGE, sortOrder = 5, fullWidth = true),
            backupWidget("b", BackupWidgetSurface.HOME_INLINE, sortOrder = 2),
        )
        val base = plannedRestore()

        fixture.applier().apply(base.copy(extras = base.extras.copy(widgets = widgets)))

        val saved = fixture.widgets.placementsState.value
        assertEquals(4, saved.size)
        assertTrue(saved.none { it.isPendingConfig || it.appWidgetId != null })
        val home = saved.filter { it.surface == WidgetSurface.HomeInline }.sortedBy { it.sortOrder }
        assertEquals(listOf("a", "b", "c"), home.map { it.savedLabel })
        assertEquals(listOf(0, 1, 2), home.map { it.sortOrder })
        assertEquals(listOf(false, false, true), home.map { it.fullWidth })
        val page = saved.single { it.surface == WidgetSurface.WidgetPage }
        assertEquals(0, page.sortOrder)
        assertTrue(page.fullWidth)
    }

    @Test
    fun theFillScreenFlagSurvivesExportAndImport() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()
        fixture.widgets.save(
            WidgetPlacement(
                uuid = "full",
                appWidgetId = null,
                provider = WidgetProviderIdentity("com.example.full", ".Full"),
                profileKind = WidgetProfileKind.Personal,
                profileSerial = null,
                surface = WidgetSurface.HomeInline,
                heightDp = 64,
                savedLabel = "Full",
                isPendingConfig = false,
                fillsScreen = true,
            ),
        )

        val request = fixture.exportSource().exportRequest(writtenOn)

        val stored = request.stored.widgets.associateBy { it.providerPackage }
        assertTrue(stored.getValue("com.example.full").layout.fillsScreen)
        assertFalse(stored.getValue("com.example.weather").layout.fillsScreen)
        val document = BackupCodec.export(request)
        val written = document.layout.widgets.associateBy { it.providerPackage }
        assertTrue(written.getValue("com.example.full").layout.fillsScreen)
        assertFalse(written.getValue("com.example.weather").layout.fillsScreen)

        val base = plannedRestore()
        fixture.applier().apply(
            base.copy(
                extras = base.extras.copy(
                    widgets = listOf(
                        backupWidget("plain", BackupWidgetSurface.HOME_INLINE, sortOrder = 0),
                        backupWidget("wide", BackupWidgetSurface.HOME_INLINE, sortOrder = 1, fillsScreen = true),
                    ),
                ),
            ),
        )

        val saved = fixture.widgets.placementsState.value.associateBy { it.savedLabel }
        assertFalse(saved.getValue("plain").fillsScreen)
        assertTrue(saved.getValue("wide").fillsScreen)
    }

    @Test
    fun theReplaceClockFlagSurvivesExportAndImport() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()
        fixture.widgets.save(
            WidgetPlacement(
                uuid = "clock",
                appWidgetId = null,
                provider = WidgetProviderIdentity("com.example.deskclock", ".Clock"),
                profileKind = WidgetProfileKind.Personal,
                profileSerial = null,
                surface = WidgetSurface.HomeInline,
                heightDp = 64,
                savedLabel = "Desk clock",
                isPendingConfig = false,
                replacesClock = true,
            ),
        )

        val request = fixture.exportSource().exportRequest(writtenOn)

        val stored = request.stored.widgets.associateBy { it.providerPackage }
        assertTrue(stored.getValue("com.example.deskclock").layout.replacesClock)
        assertFalse(stored.getValue("com.example.weather").layout.replacesClock)
        val document = BackupCodec.export(request)
        val written = document.layout.widgets.associateBy { it.providerPackage }
        assertTrue(written.getValue("com.example.deskclock").layout.replacesClock)
        assertFalse(written.getValue("com.example.weather").layout.replacesClock)

        val base = plannedRestore()
        fixture.applier().apply(
            base.copy(
                extras = base.extras.copy(
                    widgets = listOf(
                        backupWidget("plain", BackupWidgetSurface.HOME_INLINE, sortOrder = 0),
                        backupWidget("ticker", BackupWidgetSurface.HOME_INLINE, sortOrder = 1, replacesClock = true),
                    ),
                ),
            ),
        )

        val saved = fixture.widgets.placementsState.value.associateBy { it.savedLabel }
        assertFalse(saved.getValue("plain").replacesClock)
        assertTrue(saved.getValue("ticker").replacesClock)
    }

    @Test
    fun theClockStyleSurvivesExportAndImport() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()
        fixture.glancePreferences.setClockStyle(GlanceClockStyle.BoldTwoLine)

        val request = fixture.exportSource().exportRequest(writtenOn)

        assertEquals(
            SettingKey.CLOCK_STYLE_BOLD_TWO_LINE,
            request.settings.choices[SettingKey.GLANCE_CLOCK_STYLE],
        )
        val document = BackupCodec.export(request)
        assertEquals(
            SettingKey.CLOCK_STYLE_BOLD_TWO_LINE,
            document.settings.choices[SettingKey.GLANCE_CLOCK_STYLE],
        )

        val base = plannedRestore()
        fixture.applier().apply(
            base.copy(
                applied = base.applied.copy(
                    settings = base.applied.settings!!.copy(
                        choices = base.applied.settings!!.choices +
                            (SettingKey.GLANCE_CLOCK_STYLE to SettingKey.CLOCK_STYLE_BOLD_TWO_LINE),
                    ),
                ),
            ),
        )

        assertEquals(GlanceClockStyle.BoldTwoLine, fixture.glancePreferences.clockStyle)
    }

    @Test
    fun theGlanceSwitchesSurviveExportAndImport() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()
        fixture.glancePreferences.setNextEvent(true)
        fixture.glancePreferences.setNextAlarm(false)
        fixture.glancePreferences.setBatteryMode(BatteryMode.Off)
        fixture.glancePreferences.setShowRunningTimer(false)
        fixture.glancePreferences.setWeather(true)

        val request = fixture.exportSource().exportRequest(writtenOn)

        assertEquals(true, request.settings.flags[SettingKey.GLANCE_NEXT_EVENT])
        assertEquals(false, request.settings.flags[SettingKey.GLANCE_NEXT_ALARM])
        assertEquals(SettingKey.BATTERY_OFF, request.settings.choices[SettingKey.GLANCE_BATTERY])
        assertEquals(false, request.settings.flags[SettingKey.GLANCE_SHOW_TIMER])
        assertEquals(true, request.settings.flags[SettingKey.GLANCE_WEATHER])
        val document = BackupCodec.export(request)
        assertEquals(SettingKey.BATTERY_OFF, document.settings.choices[SettingKey.GLANCE_BATTERY])

        val base = plannedRestore()
        fixture.applier().apply(
            base.copy(
                applied = base.applied.copy(
                    settings = base.applied.settings!!.copy(
                        flags = base.applied.settings!!.flags + mapOf(
                            SettingKey.GLANCE_NEXT_EVENT to false,
                            SettingKey.GLANCE_NEXT_ALARM to true,
                            SettingKey.GLANCE_SHOW_TIMER to true,
                            SettingKey.GLANCE_WEATHER to false,
                        ),
                        choices = base.applied.settings!!.choices +
                            (SettingKey.GLANCE_BATTERY to SettingKey.BATTERY_ALWAYS),
                    ),
                ),
            ),
        )

        assertFalse(fixture.glancePreferences.nextEvent)
        assertTrue(fixture.glancePreferences.nextAlarm)
        assertEquals(BatteryMode.Always, fixture.glancePreferences.batteryMode)
        assertTrue(fixture.glancePreferences.showRunningTimer)
        assertFalse(fixture.glancePreferences.weather)
    }

    @Test
    fun theMusicAppsAndPauseSecondsSurviveExportAndImport() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()
        fixture.musicApps.marked.value = setOf("com.example.player", "com.example.music")
        fixture.usageBreakerPause.setPauseLength(12.seconds)

        val request = fixture.exportSource().exportRequest(writtenOn)

        assertEquals(
            listOf("com.example.music", "com.example.player"),
            request.settings.lists[SettingKey.MUSIC_APP_PACKAGES],
        )
        assertEquals(12, request.settings.numbers[SettingKey.USAGE_BREAKER_PAUSE_SECONDS])
        val document = BackupCodec.export(request)
        assertEquals(
            listOf("com.example.music", "com.example.player"),
            document.settings.lists.getValue(SettingKey.MUSIC_APP_PACKAGES),
        )
        assertEquals(12, document.settings.numbers.getValue(SettingKey.USAGE_BREAKER_PAUSE_SECONDS))

        val base = plannedRestore()
        fixture.applier().apply(
            base.copy(
                applied = base.applied.copy(
                    settings = base.applied.settings!!.copy(
                        lists = base.applied.settings!!.lists +
                            (SettingKey.MUSIC_APP_PACKAGES to listOf("com.example.music", "com.example.gone")),
                        numbers = base.applied.settings!!.numbers +
                            (SettingKey.USAGE_BREAKER_PAUSE_SECONDS to 20),
                    ),
                ),
            ),
        )

        assertEquals(setOf("com.example.music", "com.example.gone"), fixture.musicApps.marked.value)
        assertEquals(20.seconds, fixture.usageBreakerPause.pauseLength.first())
    }

    @Test
    fun aPendingPlacementIsNotExported() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()
        fixture.widgets.save(
            WidgetPlacement(
                uuid = "pending",
                appWidgetId = 7,
                provider = WidgetProviderIdentity("com.example.half", ".Added"),
                profileKind = WidgetProfileKind.Personal,
                profileSerial = null,
                surface = WidgetSurface.HomeInline,
                heightDp = 80,
                savedLabel = "Half added",
                isPendingConfig = true,
            ),
        )

        val request = fixture.exportSource().exportRequest(writtenOn)

        assertEquals(listOf("com.example.weather"), request.stored.widgets.map { it.providerPackage })
    }

    @Test
    fun theSymbolsSwitchIsRestoredAndOtherwiseDefaultsOff() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()
        val base = plannedRestore()
        val withSymbols = base.applied.settings!!.copy(
            flags = base.applied.settings!!.flags + (SettingKey.MATERIAL_SYMBOLS_DEFAULT to true),
        )

        fixture.applier().apply(base.copy(applied = base.applied.copy(settings = withSymbols)))
        assertTrue(fixture.settingsRepo.appearance.first().materialSymbolsDefault)

        fixture.applier().apply(base)
        assertFalse(fixture.settingsRepo.appearance.first().materialSymbolsDefault)
    }

    @Test
    fun aSettingsOnlyPlanLeavesTheLibraryAndWidgetsAlone() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()

        fixture.applier().apply(
            ImportPlan(
                warnings = emptyList(),
                counts = dev.sebesta.dastlauncher.data.backup.ImportCounts(0, 0, 0),
                skipped = emptyList(),
                invalidSections = emptySet(),
                applied = dev.sebesta.dastlauncher.data.backup.AppliedBackup(
                    settings = plannedSettings(),
                    webSearch = WebSearchChoice("seznam", emptyList()),
                    favourites = null,
                    folders = null,
                    renames = null,
                    hiddenApps = null,
                    iconChoices = null,
                ),
                extras = dev.sebesta.dastlauncher.data.backup.AppliedExtras(
                    widgets = null,
                    usageHistory = null,
                    repairs = emptyList(),
                    changedCounts = emptyMap(),
                ),
            ),
        )

        assertEquals(3, fixture.library.favouritesState.value.size)
        assertEquals(1, fixture.library.foldersState.value.size)
        assertEquals(1, fixture.widgets.placementsState.value.size)
        assertEquals("seznam", fixture.webEngines.engine.first().id)
    }

    @Test
    fun aFailedSettingsWriteRollsBackAndThrows() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()
        val failing = FailingSettingsRepository(fixture.settingsRepo)

        val failure = assertThrows(IOException::class.java) {
            runBlocking { fixture.applier(using = failing).apply(plannedRestore()) }
        }

        assertEquals(ThemeMode.Dark, fixture.settingsRepo.appearance.first().theme)
        assertEquals(40, fixture.settingsRepo.appearance.first().homeDimPercent)
        assertTrue(failure.suppressed.isNotEmpty())
        assertNotNull(fixture.undo.savedBytes)
        assertEquals(3, fixture.library.favouritesState.value.size)
    }

    @Test
    fun aFailedLibraryWriteRollsBackTheSettingsAndTheLayout() = runTest {
        val fixture = BridgeFixture()
        fixture.arrangeLiveState()
        fixture.library.failNextAddFavourite = true

        assertThrows(IllegalStateException::class.java) {
            runBlocking { fixture.applier().apply(plannedRestore()) }
        }

        assertEquals(ThemeMode.Dark, fixture.settingsRepo.appearance.first().theme)
        val restoredFolder = fixture.library.foldersState.value.single()
        assertEquals(STORED_FOLDER_NAME, restoredFolder.name)
        assertEquals(listOf(FolderMember.App(workKey)), restoredFolder.members)
        assertEquals(
            listOf(FavouriteItem.App(mailKey), FavouriteItem.Folder(restoredFolder.id), FavouriteItem.App(cameraKey)),
            fixture.library.favouritesState.value,
        )
    }

    @Test
    fun theInstallOriginMirrorsTheGuard() {
        val guard = FakeInstallIdGuard()
        val source = GuardInstallOriginSource(guard)

        guard.state = InstallState.FreshInstall
        assertEquals(dev.sebesta.dastlauncher.data.backup.InstallOrigin.FRESH, runBlocking { source.origin() })
        guard.state = InstallState.Unchanged
        assertEquals(dev.sebesta.dastlauncher.data.backup.InstallOrigin.LOCAL, runBlocking { source.origin() })
        guard.state = InstallState.SettingsCopyRestored
        assertEquals(dev.sebesta.dastlauncher.data.backup.InstallOrigin.LOCAL, runBlocking { source.origin() })
        guard.state = InstallState.TransferredDataDiscarded
        val transferred = runBlocking { source.origin() }
        assertEquals(dev.sebesta.dastlauncher.data.backup.InstallOrigin.TRANSFERRED, transferred)
        assertTrue(transferred.discardsStoredData)
        assertEquals(4, guard.checks)
    }

    private fun plannedSettings(): BackupSettings = BackupSettings(
        flags = mapOf(
            SettingKey.BLACK_BACKGROUND to false,
            SettingKey.SHOW_LABELS to true,
            SettingKey.RAIL_HAPTIC_TICK to true,
            SettingKey.NOTIFICATION_RESPECT_DND to true,
            SettingKey.SEARCH_LAUNCH_SINGLE_MATCH to false,
            SettingKey.HIDE_STATUS_BAR to false,
            SettingKey.CORNER_ACTION_ENABLED to true,
        ),
        numbers = mapOf(
            SettingKey.HOME_DIM_PERCENT to 10,
            SettingKey.HOME_BLOCK_OFFSET_DP to 24,
        ),
        texts = mapOf(
            SettingKey.PRESET_ACCENT to "Teal",
            SettingKey.ICON_SHAPE to "circle",
            SettingKey.FONT to "system",
            SettingKey.CLOCK_TAP_PACKAGE to "com.example.cal",
            SettingKey.CLOCK_TAP_ACTIVITY to ".Main",
        ),
        choices = mapOf(
            SettingKey.THEME to SettingKey.THEME_LIGHT,
            SettingKey.ACCENT_SOURCE to SettingKey.ACCENT_PRESET,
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
        ),
        lists = mapOf(SettingKey.ICON_PACK_PACKAGES to listOf("com.example.newicons")),
    )

    private fun plannedRestore(): ImportPlan = ImportPlan(
        warnings = emptyList(),
        counts = dev.sebesta.dastlauncher.data.backup.ImportCounts(0, 0, 0),
        skipped = emptyList(),
        invalidSections = emptySet(),
        applied = dev.sebesta.dastlauncher.data.backup.AppliedBackup(
            settings = plannedSettings(),
            webSearch = WebSearchChoice(
                defaultEngineId = "google",
                engines = listOf(WebSearchEngine("google", enabled = true, name = null, address = null)),
            ),
            favourites = listOf(Favourite(cameraReference, order = 0)),
            folders = listOf(BackupFolder("Trips", order = 1, items = listOf(mailReference))),
            renames = listOf(AppRename(mailReference, "Inbox zero")),
            hiddenApps = listOf(BackupHiddenApp(cameraReference, BackupHiddenLevel.NEVER)),
            iconChoices = listOf(IconChoice(mailReference, "com.example.icons", "inbox")),
        ),
        extras = dev.sebesta.dastlauncher.data.backup.AppliedExtras(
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

    private fun backupWidget(
        label: String,
        surface: BackupWidgetSurface,
        sortOrder: Int,
        fullWidth: Boolean = false,
        fillsScreen: Boolean = false,
        replacesClock: Boolean = false,
    ) = BackupWidgetPlacement(
        providerPackage = "com.example.$label",
        providerClass = ".Widget",
        profileKind = BackupProfileKind.PERSONAL,
        layout = WidgetLayout(
            surface,
            heightDp = 64,
            savedLabel = label,
            fullWidth = fullWidth,
            sortOrder = sortOrder,
            fillsScreen = fillsScreen,
            replacesClock = replacesClock,
        ),
    )

    private inner class BridgeFixture {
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
        val widgets = InMemoryWidgetPlacementStore(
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

        suspend fun arrangeLiveState() {
            settingsRepo.setTheme(ThemeMode.Dark)
            settingsRepo.setWallpaperDim(40)
            settingsRepo.setThumbSide(ThumbSide.Left)
            settingsRepo.setHomeBlockOffset(48)
            settingsRepo.setHideStatusBar(true)
            settingsRepo.setCornerActionEnabled(true)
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
        )

        fun exportSource(): StoreExportRequestSource =
            StoreExportRequestSource(reader(), AppVersionSource { "0.9.0" })

        fun importSource(): StoreImportRequestSource = StoreImportRequestSource(
            reader = reader(),
            appIndex = appIndex,
            launcherSettings = launcher,
            context = context,
        )

        fun applier(using: SettingsRepository = settingsRepo): StoreBackupApplier = StoreBackupApplier(
            settings = using,
            launcherSettings = launcher,
            searchPreferences = searchPrefs,
            webEngines = webEngines,
            library = library,
            widgetPlacements = widgets,
            appIndex = appIndex,
            reader = reader(using),
            undoCopy = undo,
            appVersion = AppVersionSource { "0.9.0" },
            glancePreferences = glancePreferences,
            musicAppPackages = musicApps,
            usageBreakerPause = usageBreakerPause,
        )
    }

    private companion object {
        val writtenOn: LocalDate = LocalDate.of(2026, 12, 13)
        const val STORED_FOLDER_NAME: String = "Everyday"
        const val ORIGINAL_FOLDER_ID: Long = 7L
        const val WORK_SERIAL: Long = 5L

        val mailReference = AppReference("com.example.mail", ".Inbox", BackupProfileKind.PERSONAL)
        val cameraReference = AppReference("com.example.camera", ".Main", BackupProfileKind.PERSONAL)
        val workReference = AppReference("com.example.work", ".Main", BackupProfileKind.WORK)
        val mapsReference = AppReference("com.example.maps", ".Main", BackupProfileKind.PERSONAL)

        val mailKey = AppKey(mailReference.packageName, mailReference.activityName, LibraryProfileKind.Personal)
        val cameraKey = AppKey(cameraReference.packageName, cameraReference.activityName, LibraryProfileKind.Personal)
        val workKey = AppKey(workReference.packageName, workReference.activityName, LibraryProfileKind.Work)
        val mapsKey = AppKey(mapsReference.packageName, mapsReference.activityName, LibraryProfileKind.Personal)
    }
}
