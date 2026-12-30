package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.datastore.InstallState
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupDocument
import dev.sebesta.dastlauncher.data.backup.BackupLayout
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.ImportPlan
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.backup.WebSearchChoice
import dev.sebesta.dastlauncher.data.backup.WebSearchId
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.HiddenApp
import dev.sebesta.dastlauncher.data.library.HiddenLevel
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.data.settings.SummaryTime
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherUnit
import dev.sebesta.dastlauncher.feature.settings.AppVersionSource
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FailingSettingsRepository
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeInstallIdGuard
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeShortcutResolver
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeAppIndexRepository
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
import kotlin.time.Duration.Companion.seconds
import dev.sebesta.dastlauncher.data.backup.HiddenLevel as BackupHiddenLevel
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind
import dev.sebesta.dastlauncher.data.backup.WidgetSurface as BackupWidgetSurface

@RunWith(RobolectricTestRunner::class)
class BackupBridgeTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun theExportCarriesTheLiveSettingsLayoutAndWidgets() = runTest {
        val fixture = BridgeFixture(context)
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
        assertEquals(true, settings.flags[SettingKey.DAST_BUTTON_ENABLED])
        assertEquals(SettingKey.DAST_ACTION_FLASHLIGHT, settings.choices[SettingKey.DAST_BUTTON_TAP])
        assertEquals(SettingKey.DAST_ACTION_CALCULATOR, settings.choices[SettingKey.DAST_BUTTON_SWIPE_UP])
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
        val fixture = BridgeFixture(context)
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
        val fixture = BridgeFixture(context)
        val source = StoreImportRequestSource(
            reader = fixture.reader(),
            appIndex = FakeAppIndexRepository(AppIndex.Loading),
            launcherSettings = fixture.launcher,
            context = context,
            shortcutResolver = FakeShortcutResolver(),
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
        val fixture = BridgeFixture(context)
        fixture.arrangeLiveState()
        val applier = fixture.applier()

        applier.apply(plannedRestore())

        val appearance = fixture.settingsRepo.appearance.first()
        assertEquals(ThemeMode.Light, appearance.theme)
        assertEquals(10, appearance.homeDimPercent)
        assertEquals(AppIconShape.Circle, appearance.iconShape)
        assertEquals(LauncherFont.System, appearance.font)
        val home = fixture.settingsRepo.home.first()
        assertEquals(ThumbSide.Right, home.thumbSide)
        assertTrue(home.showFavouriteLabels)
        assertTrue(home.tickPerLetter)
        assertEquals(24, home.blockOffsetDp)
        assertFalse(home.hideStatusBar)
        assertEquals(
            DastButtonSettings(tap = DastButtonAction.QuickActions, swipeUp = DastButtonAction.Nothing),
            home.dastButton,
        )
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
        val fixture = BridgeFixture(context)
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
        assertTrue(saved.all { it.stackId == null && it.stackOrder == 0 })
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
        val fixture = BridgeFixture(context)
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
        val fixture = BridgeFixture(context)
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
    fun everyClockStyleSurvivesABackupFile() = runTest {
        GlanceClockStyle.entries.forEach { style ->
            val fixture = BridgeFixture(context)
            fixture.arrangeLiveState()
            fixture.glancePreferences.setClockStyle(style)

            val written = BackupCodec.serialise(BackupCodec.export(fixture.exportSource().exportRequest(writtenOn)))
            val read = BackupCodec.parse(written.encodeToByteArray()) as BackupReady
            val restored = read.document.settings.choices.getValue(SettingKey.GLANCE_CLOCK_STYLE)

            assertEquals(style.id, restored)

            val other = GlanceClockStyle.entries.first { it != style }
            fixture.glancePreferences.setClockStyle(other)
            val base = plannedRestore()
            val settings = base.applied.settings!!
            fixture.applier().apply(
                base.copy(
                    applied = base.applied.copy(
                        settings = settings.copy(
                            choices = settings.choices + (SettingKey.GLANCE_CLOCK_STYLE to restored),
                        ),
                    ),
                ),
            )

            assertEquals(style, fixture.glancePreferences.clockStyle)
        }
    }

    @Test
    fun aRetiredClockStyleRestoresAsTheDefaultAndKeepsTheOtherGlanceSettings() = runTest {
        listOf(
            "outline_two_line",
            "digit_grid",
            "vertical_column",
            "pill",
            "side_minutes",
            "spelled_out",
        ).forEach { retired ->
            val fixture = BridgeFixture(context)
            fixture.arrangeLiveState()
            fixture.glancePreferences.setClockStyle(GlanceClockStyle.BoldTwoLine)
            fixture.glancePreferences.setWeather(false)

            val base = plannedRestore()
            fixture.applier().apply(
                base.copy(
                    applied = base.applied.copy(
                        settings = base.applied.settings!!.copy(
                            flags = base.applied.settings!!.flags + (SettingKey.GLANCE_WEATHER to true),
                            choices = base.applied.settings!!.choices +
                                (SettingKey.GLANCE_CLOCK_STYLE to retired),
                        ),
                    ),
                ),
            )

            assertEquals(retired, GlanceClockStyle.Default, fixture.glancePreferences.clockStyle)
            assertTrue(retired, fixture.glancePreferences.weather)
        }
    }

    @Test
    fun theGlanceSwitchesSurviveExportAndImport() = runTest {
        val fixture = BridgeFixture(context)
        fixture.arrangeLiveState()
        fixture.glancePreferences.setNextEvent(true)
        fixture.glancePreferences.setNextAlarm(false)
        fixture.glancePreferences.setBatteryMode(BatteryMode.Off)
        fixture.glancePreferences.setShowRunningTimer(false)
        fixture.glancePreferences.setWeather(true)
        fixture.weatherPreferences.setProviderPackage("org.example.weather")
        fixture.weatherPreferences.setToken("secret")
        fixture.weatherPreferences.setUnit(WeatherUnit.Fahrenheit)

        val request = fixture.exportSource().exportRequest(writtenOn)

        assertEquals(true, request.settings.flags[SettingKey.GLANCE_NEXT_EVENT])
        assertEquals(false, request.settings.flags[SettingKey.GLANCE_NEXT_ALARM])
        assertEquals(SettingKey.BATTERY_OFF, request.settings.choices[SettingKey.GLANCE_BATTERY])
        assertEquals(false, request.settings.flags[SettingKey.GLANCE_SHOW_TIMER])
        assertEquals(true, request.settings.flags[SettingKey.GLANCE_WEATHER])
        assertEquals("org.example.weather", request.settings.texts[SettingKey.GLANCE_WEATHER_PACKAGE])
        assertEquals(SettingKey.WEATHER_UNIT_FAHRENHEIT, request.settings.choices[SettingKey.GLANCE_WEATHER_UNIT])
        assertFalse("secret" in request.toString() || "secret" in request.settings.texts.values)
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
                        texts = base.applied.settings!!.texts +
                            (SettingKey.GLANCE_WEATHER_PACKAGE to "org.restored.weather"),
                        choices = base.applied.settings!!.choices + mapOf(
                            SettingKey.GLANCE_BATTERY to SettingKey.BATTERY_ALWAYS,
                            SettingKey.GLANCE_WEATHER_UNIT to SettingKey.WEATHER_UNIT_CELSIUS,
                        ),
                    ),
                ),
            ),
        )

        assertFalse(fixture.glancePreferences.nextEvent)
        assertTrue(fixture.glancePreferences.nextAlarm)
        assertEquals(BatteryMode.Always, fixture.glancePreferences.batteryMode)
        assertTrue(fixture.glancePreferences.showRunningTimer)
        assertFalse(fixture.glancePreferences.weather)
        assertEquals("org.restored.weather", fixture.weatherPreferences.state.providerPackage)
        assertEquals(WeatherUnit.Celsius, fixture.weatherPreferences.state.unit)
        assertEquals("secret", fixture.weatherPreferences.token)
    }

    @Test
    fun aFileWrittenBeforeWeatherLeavesTheWeatherChoicesAsTheyAre() = runTest {
        val fixture = BridgeFixture(context)
        fixture.arrangeLiveState()
        fixture.glancePreferences.setWeather(true)
        fixture.weatherPreferences.setProviderPackage("org.example.weather")
        fixture.weatherPreferences.setUnit(WeatherUnit.Fahrenheit)

        val base = plannedRestore()
        val older = base.applied.settings!!
        fixture.applier().apply(
            base.copy(
                applied = base.applied.copy(
                    settings = older.copy(
                        flags = older.flags + (SettingKey.GLANCE_WEATHER to false),
                        texts = older.texts + (SettingKey.GLANCE_WEATHER_PACKAGE to ""),
                        choices = older.choices - SettingKey.GLANCE_WEATHER_UNIT,
                    ),
                ),
            ),
        )

        assertTrue(fixture.glancePreferences.weather)
        assertEquals("org.example.weather", fixture.weatherPreferences.state.providerPackage)
        assertEquals(WeatherUnit.Fahrenheit, fixture.weatherPreferences.state.unit)
    }

    @Test
    fun theMusicAppsAndPauseSecondsSurviveExportAndImport() = runTest {
        val fixture = BridgeFixture(context)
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
        val fixture = BridgeFixture(context)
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
        val fixture = BridgeFixture(context)
        fixture.arrangeLiveState()
        val base = plannedRestore()
        val withSymbols = base.applied.settings!!.copy(
            flags = base.applied.settings!!.flags + (SettingKey.ORIGINAL_ICONS to true),
        )

        fixture.applier().apply(base.copy(applied = base.applied.copy(settings = withSymbols)))
        assertTrue(fixture.settingsRepo.appearance.first().originalIcons)

        fixture.applier().apply(base)
        assertFalse(fixture.settingsRepo.appearance.first().originalIcons)
    }

    @Test
    fun theSummaryScheduleSurvivesExportAndImport() = runTest {
        val fixture = BridgeFixture(context)
        fixture.arrangeLiveState()
        val schedule = SummarySchedule(enabled = true, times = listOf(SummaryTime(7, 30), SummaryTime(21, 0)))
        fixture.settingsRepo.setSummarySchedule(schedule)

        val exported = BackupCodec.export(fixture.exportSource().exportRequest(writtenOn)).settings

        assertEquals(true, exported.flags[SettingKey.NOTIFICATION_SUMMARY_ENABLED])
        assertEquals(listOf("07:30", "21:00"), exported.lists[SettingKey.NOTIFICATION_SUMMARY_TIMES])
        fixture.settingsRepo.setSummarySchedule(SummarySchedule())
        val base = plannedRestore()
        fixture.applier().apply(base.copy(applied = base.applied.copy(settings = exported)))
        assertEquals(schedule, fixture.settingsRepo.summarySchedule.first())
    }

    @Test
    fun anUnreadableSummaryTimeListImportsAsTheDefaultTimesAndKeepsTheSwitch() = runTest {
        val fixture = BridgeFixture(context)
        fixture.arrangeLiveState()
        val base = plannedRestore()
        val damaged = base.applied.settings!!.copy(
            flags = base.applied.settings!!.flags + (SettingKey.NOTIFICATION_SUMMARY_ENABLED to true),
            lists = base.applied.settings!!.lists + (SettingKey.NOTIFICATION_SUMMARY_TIMES to listOf("25:99", "soon")),
        )

        fixture.applier().apply(base.copy(applied = base.applied.copy(settings = damaged)))

        assertEquals(SummarySchedule(enabled = true), fixture.settingsRepo.summarySchedule.first())
    }

    @Test
    fun aSettingsOnlyPlanLeavesTheLibraryAndWidgetsAlone() = runTest {
        val fixture = BridgeFixture(context)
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
                    popupContent = null,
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
        val fixture = BridgeFixture(context)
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
        val fixture = BridgeFixture(context)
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
}
