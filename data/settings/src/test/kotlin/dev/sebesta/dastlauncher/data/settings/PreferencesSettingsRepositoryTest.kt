package dev.sebesta.dastlauncher.data.settings

import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.sebesta.dastlauncher.core.datastore.ActionButtonAction
import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.CustomFontState
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFontState
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import dev.sebesta.dastlauncher.core.datastore.HomeSettings as StoredHomeSettings

/**
 * The stored settings, read and written through a DataStore file of their own in a temporary directory. The theme
 * choice and the dim are delegated to fakes, whose own storage `:core:datastore` tests.
 *
 * Each test writes at most once to the file. DataStore replaces its file by renaming a temporary file over it, which
 * the JVM on Windows refuses while the target exists; a second write in one file therefore fails there and nowhere
 * else. Writes through the fake are not file writes and are not covered by that limit.
 */
class PreferencesSettingsRepositoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val scopes = mutableListOf<CoroutineScope>()

    @After
    fun stopStores() {
        scopes.forEach { it.cancel() }
        CustomFontState.file = null
        LauncherFontState.font = LauncherFont.Allo
    }

    private fun repository(
        store: DataStore<Preferences> = store(),
        launcherSettings: LauncherSettingsStore = FakeLauncherSettingsStore(),
        homeSettings: HomeSettingsStore = FakeHomeSettingsStore(),
        fonts: CustomFontStore = FakeCustomFontStore(File(temporaryFolder.root, "fonts")),
    ) = PreferencesSettingsRepository(store, launcherSettings, homeSettings, fonts)

    @Test
    fun emptyFileReadsEveryDefault() = runTest {
        val repository = repository()

        assertEquals(AppearanceSettings(), repository.appearance.first())
        assertEquals(HomeSettings(), repository.home.first())
        assertEquals(GestureBindings.Defaults, repository.gestures.first())
    }

    @Test
    fun aGestureBindingIsStoredAndReadBack() = runTest {
        val repository = repository()
        val action = GestureAction.OpenApp("com.example.maps", "com.example.maps.Main", BoundAppProfile.Personal)

        repository.setGestures(GestureBindings.Defaults.with(ConfigurableGesture.DoubleTap, action))

        assertEquals(action, repository.gestures.first().doubleTap)
        assertEquals(GestureBindings.Defaults.swipeUp, repository.gestures.first().swipeUp)
    }

    @Test
    fun anUntouchedInstallOpensTheRowPopupOnBothRowSwipes() = runTest {
        val repository = repository()

        val gestures = repository.gestures.first()

        assertEquals(GestureAction.OpenAppSheet, gestures.rowSwipeTowardThumb)
        assertEquals(GestureAction.OpenAppSheet, gestures.rowSwipeTowardOther)
    }

    @Test
    fun aStoredNothingOnTheOtherRowSwipeIsKeptOverTheNewDefault() = runTest {
        val store = store()
        store.edit { it[stringPreferencesKey("gesture_row_swipe_toward_other")] = "nothing" }
        val repository = repository(store)

        assertEquals(GestureAction.Nothing, repository.gestures.first().rowSwipeTowardOther)
        assertEquals(GestureAction.OpenAppSheet, repository.gestures.first().rowSwipeTowardThumb)
    }

    @Test
    fun theHomeBlockOffsetIsKeptByTheLauncherSettingsStore() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = repository(launcherSettings = launcherSettings)

        repository.setHomeBlockOffset(96)

        assertEquals(96, repository.home.first().blockOffsetDp)
        assertEquals(96, launcherSettings.homeBlockOffsetDp.first())
    }

    @Test
    fun theDastButtonIsStoredWholeAndReadBack() = runTest {
        val repository = repository()
        val app = GestureAction.OpenApp("com.example.notes", "com.example.notes.Main", BoundAppProfile.Work)
        val button = DastButtonSettings(
            enabled = false,
            tap = DastButtonAction.OpenApp(app),
            swipeUp = DastButtonAction.Nothing,
        )

        repository.setDastButton(button)

        assertEquals(button, repository.home.first().dastButton)
    }

    @Test
    fun thePrivateSpaceHideSwitchIsOffByDefaultAndKeptUnderItsOwnName() = runTest {
        val store = store()
        val repository = repository(store)

        assertEquals(false, repository.home.first().privateSpaceHideWhenLocked)

        repository.setPrivateSpaceHideWhenLocked(true)

        assertEquals(true, repository.home.first().privateSpaceHideWhenLocked)
        assertEquals(true, store.data.first()[booleanPreferencesKey("private_space_hide_when_locked")])
    }

    @Test
    fun legacyOpenAnAppReadsAsNothing() = runTest {
        val store = store()
        store.edit { it[stringPreferencesKey("gesture_swipe_up")] = "OpenAnApp" }
        val repository = repository(store)

        assertEquals(GestureAction.Nothing, repository.gestures.first().swipeUp)
    }

    @Test
    fun theThemeIsKeptByTheLauncherSettingsStore() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = repository(launcherSettings = launcherSettings)

        repository.setTheme(ThemeMode.Dark)

        assertEquals(ThemeMode.Dark, repository.appearance.first().theme)
        assertEquals(ThemeMode.Dark, launcherSettings.themeMode.first())
    }

    @Test
    fun theIconShapeIsKeptByTheLauncherSettingsStore() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = repository(launcherSettings = launcherSettings)

        repository.setIconShape(AppIconShape.Circle)

        assertEquals(AppIconShape.Circle, repository.appearance.first().iconShape)
        assertEquals(AppIconShape.Circle.key, launcherSettings.iconShape.first())
    }

    @Test
    fun anIconShapeKeyThisVersionDoesNotKnowReadsAsSystem() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        launcherSettings.setIconShape("shape_from_a_later_version")
        val repository = repository(launcherSettings = launcherSettings)

        assertEquals(AppIconShape.System, repository.appearance.first().iconShape)
    }

    @Test
    fun theUnknownAppIconDefaultsToTheAppsOwnIcon() = runTest {
        val repository = repository()

        assertEquals(UnknownAppIconFallback.AppIcon, repository.appearance.first().unknownAppIconFallback)
    }

    @Test
    fun everyUnknownAppIconChoiceIsKeptByTheLauncherSettingsStore() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = repository(launcherSettings = launcherSettings)

        UnknownAppIconFallback.entries.forEach { fallback ->
            repository.setUnknownAppIconFallback(fallback)

            assertEquals(fallback, repository.appearance.first().unknownAppIconFallback)
            assertEquals(fallback.storageKey, launcherSettings.unknownAppIconFallbackKey.first())
        }
    }

    @Test
    fun anUnknownAppIconKeyThisVersionDoesNotKnowReadsAsTheAppsOwnIcon() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        launcherSettings.setUnknownAppIconFallbackKey("choice_from_a_later_version")
        val repository = repository(launcherSettings = launcherSettings)

        assertEquals(UnknownAppIconFallback.AppIcon, repository.appearance.first().unknownAppIconFallback)
    }

    @Test
    fun theAlternativeBundledFamilyIsStoredUnderItsBackupName() = runTest {
        val store = store()
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = repository(store, launcherSettings)

        repository.setFont(LauncherFont.PlusJakartaSans)

        assertEquals(LauncherFont.PlusJakartaSans, repository.appearance.first().font)
        assertEquals("plus_jakarta_sans", store.data.first()[stringPreferencesKey("font_family")])
        assertEquals(false, launcherSettings.useSystemFont.first())
    }

    @Test
    fun theSystemFontChoiceIsKeptByTheLauncherSettingsStore() = runTest {
        val store = store()
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = repository(store, launcherSettings)

        repository.setFont(LauncherFont.System)

        assertEquals(LauncherFont.System, repository.appearance.first().font)
        assertEquals(true, launcherSettings.useSystemFont.first())
    }

    @Test
    fun aStoredFamilyThisVersionDoesNotKnowReadsAsAllo() = runTest {
        val store = store()
        store.edit { it[stringPreferencesKey("font_family")] = "family_from_a_later_version" }
        val repository = repository(store)

        assertEquals(LauncherFont.Allo, repository.appearance.first().font)
    }

    @Test
    fun theFontSizeIsStoredUnderItsBackupName() = runTest {
        val store = store()
        val repository = repository(store)

        repository.setFontSize(FontSize.Large)

        assertEquals(FontSize.Large, repository.appearance.first().fontSize)
        assertEquals("large", store.data.first()[stringPreferencesKey("font_size")])
    }

    @Test
    fun anUnknownFontSizeReadsAsTheDefault() = runTest {
        val store = store()
        store.edit { it[stringPreferencesKey("font_size")] = "huge" }
        val repository = repository(store)

        assertEquals(FontSize.Default, repository.appearance.first().fontSize)
    }

    @Test
    fun theBlackBackgroundSwitchSelectsPureBlack() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = repository(launcherSettings = launcherSettings)

        repository.setPitchBlack(on = true)

        assertEquals(ThemeMode.PureBlack, repository.appearance.first().theme)
        assertEquals(true, repository.appearance.first().pitchBlack)

        repository.setPitchBlack(on = false)

        assertEquals(ThemeMode.Dark, repository.appearance.first().theme)
    }

    @Test
    fun aPresetAccentIsStoredByName() = runTest {
        val store = store()
        val repository = repository(store)

        repository.setAccent(AccentSource.Preset("Teal"))

        assertEquals(AccentSource.Preset("Teal"), repository.appearance.first().accent)
        assertEquals("preset", store.data.first()[stringPreferencesKey("accent_source")])
        assertEquals("Teal", store.data.first()[stringPreferencesKey("preset_accent")])
    }

    @Test
    fun aCustomAccentIsStoredAsOneColour() = runTest {
        val store = store()
        val repository = repository(store)

        repository.setAccent(AccentSource.Custom(0xFF1E88E5.toInt()))

        assertEquals(AccentSource.Custom(0xFF1E88E5.toInt()), repository.appearance.first().accent)
        assertEquals(0xFF1E88E5.toInt(), store.data.first()[intPreferencesKey("custom_accent")])
    }

    @Test
    fun anAccentWhoseColourIsMissingReadsAsTheWallpaper() = runTest {
        val store = store()
        val repository = repository(store)
        store.edit { it[stringPreferencesKey("accent_source")] = "custom" }

        assertEquals(AccentSource.Wallpaper, repository.appearance.first().accent)
    }

    @Test
    fun theWallpaperDimIsKeptInsideItsRangeAndSteps() = runTest {
        val store = store()
        val homeSettings = FakeHomeSettingsStore()
        val repository = repository(store, homeSettings = homeSettings)

        repository.setWallpaperDim(percent = 97)

        assertEquals(80, repository.appearance.first().homeDimPercent)
        assertEquals(80, homeSettings.settings.first().homeDimPercent)
        assertNull(store.data.first()[intPreferencesKey("wallpaper_dim_percent")])
    }

    @Test
    fun aDimOffTheStepIsStoredAtTheNearestStep() = runTest {
        val homeSettings = FakeHomeSettingsStore()
        val repository = repository(homeSettings = homeSettings)

        repository.setWallpaperDim(percent = 33)

        assertEquals(35, homeSettings.settings.first().homeDimPercent)
        assertEquals(35, repository.appearance.first().homeDimPercent)
    }

    @Test
    fun theDimComesFromTheHomeSettingsStore() = runTest {
        val homeSettings = FakeHomeSettingsStore(StoredHomeSettings(homeDimPercent = 40))
        val repository = repository(homeSettings = homeSettings)

        assertEquals(40, repository.appearance.first().homeDimPercent)
    }

    @Test
    fun theThumbSideIsStoredUnderItsBackupName() = runTest {
        val store = store()
        val repository = repository(store)

        repository.setThumbSide(ThumbSide.Left)

        assertEquals(ThumbSide.Left, repository.home.first().thumbSide)
        assertEquals("left", store.data.first()[stringPreferencesKey("thumb_side")])
    }

    @Test
    fun theHomeSwitchesAreStoredUnderTheirNames() = runTest {
        val store = store()
        val repository = repository(store)
        store.edit {
            it[booleanPreferencesKey("show_labels")] = false
            it[booleanPreferencesKey("rail_on_home")] = false
            it[booleanPreferencesKey("rail_haptic_tick")] = false
            it[booleanPreferencesKey("show_suggested_apps")] = false
            it[booleanPreferencesKey("sort_within_section_by_usage")] = true
        }

        assertEquals(
            HomeSettings(
                showFavouriteLabels = false,
                showRail = false,
                tickPerLetter = false,
                showSuggestions = false,
                sortWithinSectionByUsage = true,
            ),
            repository.home.first(),
        )
    }

    @Test
    fun theHiddenStatusBarSwitchIsStoredUnderItsBackupName() = runTest {
        val store = store()
        val repository = repository(store)

        repository.setHideStatusBar(on = true)

        assertEquals(true, repository.home.first().hideStatusBar)
        assertEquals(true, store.data.first()[booleanPreferencesKey("hide_status_bar")])
    }

    @Test
    fun theHomeRotationIsStoredUnderItsBackupName() = runTest {
        val store = store()
        val repository = repository(store)

        repository.setHomeRotation(HomeRotation.PortraitOnly)

        assertEquals(HomeRotation.PortraitOnly, repository.home.first().rotation)
        assertEquals("portrait_only", store.data.first()[stringPreferencesKey("home_rotation")])
    }

    @Test
    fun anUnknownRotationReadsAsFollowSystem() = runTest {
        val store = store()
        store.edit { it[stringPreferencesKey("home_rotation")] = "sideways" }
        val repository = repository(store)

        assertEquals(HomeRotation.FollowSystem, repository.home.first().rotation)
    }

    @Test
    fun aValueFromAnotherVersionFallsBackToItsDefault() = runTest {
        val store = store()
        val repository = repository(store)
        store.edit {
            it[stringPreferencesKey("thumb_side")] = "Middle"
            it[stringPreferencesKey("accent_source")] = "gradient"
        }

        assertEquals(AppearanceSettings(), repository.appearance.first())
        assertEquals(ThumbSide.Right, repository.home.first().thumbSide)
    }

    @Test
    fun aWrittenThemeSurvivesReopeningThroughTheLauncherSettingsStore() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        repository(launcherSettings = launcherSettings).setTheme(ThemeMode.Light)
        stopStores()

        val repository = repository(launcherSettings = launcherSettings)
        assertEquals(ThemeMode.Light, repository.appearance.first().theme)
    }

    @Test
    fun aDamagedFileReadsAsDefaults() = runTest {
        val file = File(temporaryFolder.root, FILE_NAME)
        file.writeText("not a preferences file")
        val repository = repository()

        assertEquals(AppearanceSettings(), repository.appearance.first())
    }

    @Test
    fun aStoredCustomFontReadsOnlyWhileItsFileExists() = runTest {
        val fontsDir = File(temporaryFolder.root, "fonts").apply { mkdirs() }
        val fonts = FakeCustomFontStore(fontsDir)
        val fontFile = File(fontsDir, "font-1").apply { writeBytes(byteArrayOf(1)) }
        val store = store()
        store.edit {
            it[stringPreferencesKey("custom_font_file")] = "font-1"
            it[stringPreferencesKey("custom_font_name")] = "Inter"
        }
        val repository = repository(store, fonts = fonts)

        assertEquals(CustomFont("font-1", "Inter"), repository.appearance.first().customFont)
        assertEquals(fontFile, CustomFontState.file)

        fontFile.delete()

        assertNull(repository.appearance.first().customFont)
        assertNull(CustomFontState.file)
    }

    @Test
    fun aStoredCustomFontWithoutItsFileReadsAsTheDefault() = runTest {
        val store = store()
        store.edit { it[stringPreferencesKey("custom_font_file")] = "font-missing" }
        val repository = repository(store)

        assertNull(repository.appearance.first().customFont)
    }

    @Test
    fun aPickedFontIsStoredUnderItsKeys() = runTest {
        val fontsDir = File(temporaryFolder.root, "fonts").apply { mkdirs() }
        val fonts = FakeCustomFontStore(fontsDir)
        File(fontsDir, "font-1").apply { writeBytes(byteArrayOf(1)) }
        val store = store()
        val repository = repository(store, fonts = fonts)

        repository.setCustomFont(CustomFont("font-1", "Inter"))

        assertEquals(CustomFont("font-1", "Inter"), repository.appearance.first().customFont)
        assertEquals("font-1", store.data.first()[stringPreferencesKey("custom_font_file")])
        assertEquals("Inter", store.data.first()[stringPreferencesKey("custom_font_name")])
        assertTrue(File(fontsDir, "font-1").isFile)
    }

    @Test
    fun anEmptyFileReadsTheSummaryScheduleAsOffWithTheDefaultTimes() = runTest {
        assertEquals(SummarySchedule(), repository().summarySchedule.first())
        assertEquals(false, SummarySchedule().enabled)
        assertEquals(listOf("08:00", "13:00", "19:00"), SummarySchedule().times.map(SummaryTime::format))
    }

    @Test
    fun theSummaryScheduleIsStoredUnderItsBackupNamesAndReadBack() = runTest {
        val store = store()
        val repository = repository(store)
        val schedule = SummarySchedule(enabled = true, times = listOf(SummaryTime(19, 30), SummaryTime(7, 5)))

        repository.setSummarySchedule(schedule)

        assertEquals(schedule.normalized(), repository.summarySchedule.first())
        assertEquals(true, store.data.first()[booleanPreferencesKey("notification_summary_enabled")])
        assertEquals("07:05,19:30", store.data.first()[stringPreferencesKey("notification_summary_times")])
    }

    @Test
    fun aDamagedSummaryTimeListReadsAsTheDefaultTimesAndKeepsTheSwitch() = runTest {
        val store = store()
        store.edit {
            it[booleanPreferencesKey("notification_summary_enabled")] = true
            it[stringPreferencesKey("notification_summary_times")] = "25:00,noon,8:7"
        }

        assertEquals(SummarySchedule(enabled = true), repository(store).summarySchedule.first())
    }

    private fun store(): DataStore<Preferences> {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        scopes += scope
        return PreferenceDataStoreFactory.create(scope = scope) { File(temporaryFolder.root, FILE_NAME) }
    }

    private class FakeHomeSettingsStore(
        initial: StoredHomeSettings = StoredHomeSettings(),
    ) : HomeSettingsStore {
        private val stored = MutableStateFlow(initial)

        override val settings: Flow<StoredHomeSettings> = stored

        override suspend fun setShowAlphabetOnHome(show: Boolean) {
            stored.value = stored.value.copy(showAlphabetOnHome = show)
        }

        override suspend fun setHomeDimPercent(percent: Int) {
            stored.value = stored.value.copy(homeDimPercent = percent)
        }

        override suspend fun setActionButtonActions(tap: ActionButtonAction, swipeUp: ActionButtonAction) {
            stored.value = stored.value.copy(actionButtonTap = tap, actionButtonSwipeUp = swipeUp)
        }
    }

    private class FakeLauncherSettingsStore : LauncherSettingsStore {
        private val theme = MutableStateFlow(ThemeMode.System)
        private val packs = MutableStateFlow<List<String>>(emptyList())
        private val respectDnd = MutableStateFlow(true)
        private val shape = MutableStateFlow<String?>(null)
        private val systemFont = MutableStateFlow(false)
        private val unknownFallback = MutableStateFlow("app_icon")
        private val blockOffset = MutableStateFlow(0)

        override val homeBlockOffsetDp: Flow<Int> = blockOffset
        override val unknownAppIconFallbackKey: Flow<String> = unknownFallback
        override val iconPacks: Flow<List<String>> = packs
        override val respectDoNotDisturb: Flow<Boolean> = respectDnd
        override val themeMode: StateFlow<ThemeMode> = theme
        override val iconShape: Flow<String?> = shape
        override val useSystemFont: Flow<Boolean> = systemFont

        override suspend fun setIconPacks(ordered: List<String>) {
            packs.value = ordered
        }

        override suspend fun setRespectDoNotDisturb(respect: Boolean) {
            respectDnd.value = respect
        }

        override suspend fun setThemeMode(mode: ThemeMode) {
            theme.value = mode
        }

        override suspend fun setIconShape(key: String) {
            shape.value = key
        }

        override suspend fun setUseSystemFont(value: Boolean) {
            systemFont.value = value
        }

        override suspend fun setUnknownAppIconFallbackKey(key: String) {
            unknownFallback.value = key
        }

        override suspend fun setHomeBlockOffsetDp(offsetDp: Int) {
            blockOffset.value = offsetDp
        }
    }

    private class FakeCustomFontStore(
        private val directory: File,
    ) : CustomFontStore {
        override suspend fun import(uri: Uri): FontImportResult =
            FontImportResult.Rejected(FontImportResult.Rejection.Unreadable)

        override fun file(font: CustomFont): File? = File(directory, font.fileName).takeIf { it.isFile }

        override fun delete(font: CustomFont) {
            File(directory, font.fileName).delete()
        }
    }

    private companion object {
        const val FILE_NAME = "settings.preferences_pb"
    }
}
