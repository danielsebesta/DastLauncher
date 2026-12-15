package dev.sebesta.dastlauncher.data.settings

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
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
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
    }

    @Test
    fun emptyFileReadsEveryDefault() = runTest {
        val repository = PreferencesSettingsRepository(store(), FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        assertEquals(AppearanceSettings(), repository.appearance.first())
        assertEquals(HomeSettings(), repository.home.first())
        assertEquals(GestureBindings.Defaults, repository.gestures.first())
    }

    @Test
    fun aGestureBindingIsStoredAndReadBack() = runTest {
        val repository = PreferencesSettingsRepository(store(), FakeLauncherSettingsStore(), FakeHomeSettingsStore())
        val action = GestureAction.OpenApp("com.example.maps", "com.example.maps.Main", BoundAppProfile.Personal)

        repository.setGestures(GestureBindings.Defaults.with(ConfigurableGesture.DoubleTap, action))

        assertEquals(action, repository.gestures.first().doubleTap)
        assertEquals(GestureBindings.Defaults.swipeUp, repository.gestures.first().swipeUp)
    }

    @Test
    fun anUntouchedInstallOpensTheRowPopupOnBothRowSwipes() = runTest {
        val repository = PreferencesSettingsRepository(store(), FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        val gestures = repository.gestures.first()

        assertEquals(GestureAction.OpenAppSheet, gestures.rowSwipeTowardThumb)
        assertEquals(GestureAction.OpenAppSheet, gestures.rowSwipeTowardOther)
    }

    @Test
    fun aStoredNothingOnTheOtherRowSwipeIsKeptOverTheNewDefault() = runTest {
        val store = store()
        store.edit { it[stringPreferencesKey("gesture_row_swipe_toward_other")] = "nothing" }
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        assertEquals(GestureAction.Nothing, repository.gestures.first().rowSwipeTowardOther)
        assertEquals(GestureAction.OpenAppSheet, repository.gestures.first().rowSwipeTowardThumb)
    }

    @Test
    fun theHomeBlockOffsetIsKeptByTheLauncherSettingsStore() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = PreferencesSettingsRepository(store(), launcherSettings, FakeHomeSettingsStore())

        repository.setHomeBlockOffset(96)

        assertEquals(96, repository.home.first().blockOffsetDp)
        assertEquals(96, launcherSettings.homeBlockOffsetDp.first())
    }

    @Test
    fun theCornerQuickActionsSwitchIsOffByDefaultAndKept() = runTest {
        val repository = PreferencesSettingsRepository(store(), FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        assertEquals(false, repository.home.first().cornerActionEnabled)

        repository.setCornerActionEnabled(true)

        assertEquals(true, repository.home.first().cornerActionEnabled)
    }

    @Test
    fun legacyOpenAnAppReadsAsNothing() = runTest {
        val store = store()
        store.edit { it[stringPreferencesKey("gesture_swipe_up")] = "OpenAnApp" }
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        assertEquals(GestureAction.Nothing, repository.gestures.first().swipeUp)
    }

    @Test
    fun theThemeIsKeptByTheLauncherSettingsStore() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = PreferencesSettingsRepository(store(), launcherSettings, FakeHomeSettingsStore())

        repository.setTheme(ThemeMode.Dark)

        assertEquals(ThemeMode.Dark, repository.appearance.first().theme)
        assertEquals(ThemeMode.Dark, launcherSettings.themeMode.first())
    }

    @Test
    fun theIconShapeIsKeptByTheLauncherSettingsStore() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = PreferencesSettingsRepository(store(), launcherSettings, FakeHomeSettingsStore())

        repository.setIconShape(AppIconShape.Circle)

        assertEquals(AppIconShape.Circle, repository.appearance.first().iconShape)
        assertEquals(AppIconShape.Circle.key, launcherSettings.iconShape.first())
    }

    @Test
    fun anIconShapeKeyThisVersionDoesNotKnowReadsAsSystem() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        launcherSettings.setIconShape("shape_from_a_later_version")
        val repository = PreferencesSettingsRepository(store(), launcherSettings, FakeHomeSettingsStore())

        assertEquals(AppIconShape.System, repository.appearance.first().iconShape)
    }

    @Test
    fun theUnknownAppIconDefaultsToTheAppsOwnIcon() = runTest {
        val repository = PreferencesSettingsRepository(store(), FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        assertEquals(UnknownAppIconFallback.AppIcon, repository.appearance.first().unknownAppIconFallback)
    }

    @Test
    fun everyUnknownAppIconChoiceIsKeptByTheLauncherSettingsStore() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = PreferencesSettingsRepository(store(), launcherSettings, FakeHomeSettingsStore())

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
        val repository = PreferencesSettingsRepository(store(), launcherSettings, FakeHomeSettingsStore())

        assertEquals(UnknownAppIconFallback.AppIcon, repository.appearance.first().unknownAppIconFallback)
    }

    @Test
    fun theSystemFontChoiceIsKeptByTheLauncherSettingsStore() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = PreferencesSettingsRepository(store(), launcherSettings, FakeHomeSettingsStore())

        repository.setUseSystemFont(on = true)

        assertEquals(true, repository.appearance.first().useSystemFont)
        assertEquals(true, launcherSettings.useSystemFont.first())
    }

    @Test
    fun theFontSizeIsStoredUnderItsBackupName() = runTest {
        val store = store()
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        repository.setFontSize(FontSize.Large)

        assertEquals(FontSize.Large, repository.appearance.first().fontSize)
        assertEquals("large", store.data.first()[stringPreferencesKey("font_size")])
    }

    @Test
    fun anUnknownFontSizeReadsAsTheDefault() = runTest {
        val store = store()
        store.edit { it[stringPreferencesKey("font_size")] = "huge" }
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        assertEquals(FontSize.Default, repository.appearance.first().fontSize)
    }

    @Test
    fun theBlackBackgroundSwitchSelectsPureBlack() = runTest {
        val launcherSettings = FakeLauncherSettingsStore()
        val repository = PreferencesSettingsRepository(store(), launcherSettings, FakeHomeSettingsStore())

        repository.setPitchBlack(on = true)

        assertEquals(ThemeMode.PureBlack, repository.appearance.first().theme)
        assertEquals(true, repository.appearance.first().pitchBlack)

        repository.setPitchBlack(on = false)

        assertEquals(ThemeMode.Dark, repository.appearance.first().theme)
    }

    @Test
    fun aPresetAccentIsStoredByName() = runTest {
        val store = store()
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        repository.setAccent(AccentSource.Preset("Teal"))

        assertEquals(AccentSource.Preset("Teal"), repository.appearance.first().accent)
        assertEquals("preset", store.data.first()[stringPreferencesKey("accent_source")])
        assertEquals("Teal", store.data.first()[stringPreferencesKey("preset_accent")])
    }

    @Test
    fun aCustomAccentIsStoredAsOneColour() = runTest {
        val store = store()
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        repository.setAccent(AccentSource.Custom(0xFF1E88E5.toInt()))

        assertEquals(AccentSource.Custom(0xFF1E88E5.toInt()), repository.appearance.first().accent)
        assertEquals(0xFF1E88E5.toInt(), store.data.first()[intPreferencesKey("custom_accent")])
    }

    @Test
    fun anAccentWhoseColourIsMissingReadsAsTheWallpaper() = runTest {
        val store = store()
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())
        store.edit { it[stringPreferencesKey("accent_source")] = "custom" }

        assertEquals(AccentSource.Wallpaper, repository.appearance.first().accent)
    }

    @Test
    fun theWallpaperDimIsKeptInsideItsRangeAndSteps() = runTest {
        val store = store()
        val homeSettings = FakeHomeSettingsStore()
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), homeSettings)

        repository.setWallpaperDim(percent = 97)

        assertEquals(80, repository.appearance.first().homeDimPercent)
        assertEquals(80, homeSettings.settings.first().homeDimPercent)
        assertNull(store.data.first()[intPreferencesKey("wallpaper_dim_percent")])
    }

    @Test
    fun aDimOffTheStepIsStoredAtTheNearestStep() = runTest {
        val homeSettings = FakeHomeSettingsStore()
        val repository = PreferencesSettingsRepository(store(), FakeLauncherSettingsStore(), homeSettings)

        repository.setWallpaperDim(percent = 33)

        assertEquals(35, homeSettings.settings.first().homeDimPercent)
        assertEquals(35, repository.appearance.first().homeDimPercent)
    }

    @Test
    fun theDimComesFromTheHomeSettingsStore() = runTest {
        val homeSettings = FakeHomeSettingsStore(StoredHomeSettings(homeDimPercent = 40))
        val repository = PreferencesSettingsRepository(store(), FakeLauncherSettingsStore(), homeSettings)

        assertEquals(40, repository.appearance.first().homeDimPercent)
    }

    @Test
    fun theThumbSideIsStoredUnderItsBackupName() = runTest {
        val store = store()
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        repository.setThumbSide(ThumbSide.Left)

        assertEquals(ThumbSide.Left, repository.home.first().thumbSide)
        assertEquals("left", store.data.first()[stringPreferencesKey("thumb_side")])
    }

    @Test
    fun theHomeSwitchesAreStoredUnderTheirNames() = runTest {
        val store = store()
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())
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
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        repository.setHideStatusBar(on = true)

        assertEquals(true, repository.home.first().hideStatusBar)
        assertEquals(true, store.data.first()[booleanPreferencesKey("hide_status_bar")])
    }

    @Test
    fun theHomeRotationIsStoredUnderItsBackupName() = runTest {
        val store = store()
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        repository.setHomeRotation(HomeRotation.PortraitOnly)

        assertEquals(HomeRotation.PortraitOnly, repository.home.first().rotation)
        assertEquals("portrait_only", store.data.first()[stringPreferencesKey("home_rotation")])
    }

    @Test
    fun anUnknownRotationReadsAsFollowSystem() = runTest {
        val store = store()
        store.edit { it[stringPreferencesKey("home_rotation")] = "sideways" }
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        assertEquals(HomeRotation.FollowSystem, repository.home.first().rotation)
    }

    @Test
    fun aValueFromAnotherVersionFallsBackToItsDefault() = runTest {
        val store = store()
        val repository = PreferencesSettingsRepository(store, FakeLauncherSettingsStore(), FakeHomeSettingsStore())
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
        PreferencesSettingsRepository(store(), launcherSettings, FakeHomeSettingsStore()).setTheme(ThemeMode.Light)
        stopStores()

        val repository = PreferencesSettingsRepository(store(), launcherSettings, FakeHomeSettingsStore())
        assertEquals(ThemeMode.Light, repository.appearance.first().theme)
    }

    @Test
    fun aDamagedFileReadsAsDefaults() = runTest {
        val file = File(temporaryFolder.root, FILE_NAME)
        file.writeText("not a preferences file")
        val repository = PreferencesSettingsRepository(store(), FakeLauncherSettingsStore(), FakeHomeSettingsStore())

        assertEquals(AppearanceSettings(), repository.appearance.first())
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

    private companion object {
        const val FILE_NAME = "settings.preferences_pb"
    }
}
