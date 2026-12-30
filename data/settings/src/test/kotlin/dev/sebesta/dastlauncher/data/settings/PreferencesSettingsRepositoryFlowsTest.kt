package dev.sebesta.dastlauncher.data.settings

import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.io.IOException
import dev.sebesta.dastlauncher.core.datastore.HomeSettings as StoredHomeSettings

class PreferencesSettingsRepositoryFlowsTest {
    private class FakeDataStore(
        initial: Preferences = emptyPreferences(),
    ) : DataStore<Preferences> {
        private val state = MutableStateFlow(initial)
        private val mutex = Mutex()

        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            mutex.withLock {
                val updated = transform(state.value)
                state.value = updated
                updated
            }

        fun current(): Preferences = state.value
    }

    private class FakeLauncherSettings : LauncherSettingsStore {
        val theme = MutableStateFlow(ThemeMode.System)
        val shapeKey = MutableStateFlow<String?>(null)
        val systemFont = MutableStateFlow(false)
        val originals = MutableStateFlow(false)
        val blockOffset = MutableStateFlow(LauncherSettingsStore.DEFAULT_HOME_BLOCK_OFFSET_DP)

        override val iconPacks: Flow<List<String>> = MutableStateFlow(emptyList())
        override val respectDoNotDisturb: Flow<Boolean> = MutableStateFlow(true)
        val black = MutableStateFlow(false)

        override val themeMode: Flow<ThemeMode> = theme
        override val pitchBlack: Flow<Boolean> = black

        override suspend fun setPitchBlack(on: Boolean) {
            black.value = on
        }

        override val iconShape: Flow<String?> = shapeKey
        override val useSystemFont: Flow<Boolean> = systemFont
        override val originalIcons: Flow<Boolean> = originals
        override val homeBlockOffsetDp: Flow<Int> = blockOffset

        override suspend fun setIconPacks(ordered: List<String>) = Unit

        override suspend fun setRespectDoNotDisturb(respect: Boolean) = Unit

        override suspend fun setThemeMode(mode: ThemeMode) {
            theme.value = mode
        }

        override suspend fun setIconShape(key: String) {
            shapeKey.value = key
        }

        override suspend fun setUseSystemFont(value: Boolean) {
            systemFont.value = value
        }

        override suspend fun setOriginalIcons(on: Boolean) {
            originals.value = on
        }

        override suspend fun setHomeBlockOffsetDp(offsetDp: Int) {
            blockOffset.value = offsetDp
        }
    }

    private class FakeHomeSettingsStore : HomeSettingsStore {
        val stored = MutableStateFlow(StoredHomeSettings())
        var dimWrites = mutableListOf<Int>()

        override val settings: Flow<StoredHomeSettings> = stored

        override suspend fun setShowAlphabetOnHome(show: Boolean) = Unit

        override suspend fun setHomeDimPercent(percent: Int) {
            dimWrites += percent
            stored.value = stored.value.copy(homeDimPercent = percent)
        }

        override suspend fun setActionButtonActions(
            tap: dev.sebesta.dastlauncher.core.datastore.ActionButtonAction,
            swipeUp: dev.sebesta.dastlauncher.core.datastore.ActionButtonAction,
        ) = Unit
    }

    private class FakeCustomFontStore : CustomFontStore {
        val present = mutableSetOf<String>()
        val deleted = mutableListOf<CustomFont>()

        override suspend fun import(uri: Uri): FontImportResult =
            FontImportResult.Rejected(FontImportResult.Rejection.Unreadable)

        override fun file(font: CustomFont): File? =
            if (font.fileName in present) File(font.fileName) else null

        override fun delete(font: CustomFont) {
            deleted += font
            present -= font.fileName
        }
    }

    private class Harness(
        initial: Preferences = emptyPreferences(),
    ) {
        val dataStore = FakeDataStore(initial)
        val launcher = FakeLauncherSettings()
        val homeStore = FakeHomeSettingsStore()
        val fonts = FakeCustomFontStore()
        val repository = PreferencesSettingsRepository(dataStore, launcher, homeStore, fonts)
    }

    @Test
    fun `an empty store reads every default`() = runTest {
        val harness = Harness()

        assertEquals(AppearanceSettings(), harness.repository.appearance.first())
        assertEquals(HomeSettings(), harness.repository.home.first())
        assertEquals(GestureBindings.Defaults, harness.repository.gestures.first())
        assertEquals(SummarySchedule(), harness.repository.summarySchedule.first())
    }

    @Test
    fun `home writes round-trip through the stored keys`() = runTest {
        val harness = Harness()
        val repository = harness.repository

        repository.setThumbSide(ThumbSide.Left)
        repository.setShowFavouriteLabels(false)
        repository.setShowRail(false)
        repository.setRailLook(RailLook(letterSp = 21, spacingPercent = 35))
        repository.setTickPerLetter(false)
        repository.setUsageBasedHomeOrder(showSuggestions = false, sortWithinSectionByUsage = true)
        repository.setHideStatusBar(true)
        repository.setHomeRotation(HomeRotation.PortraitOnly)
        repository.setHomeBlockOffset(48)

        val home = repository.home.first()
        assertEquals(ThumbSide.Left, home.thumbSide)
        assertFalse(home.showFavouriteLabels)
        assertFalse(home.showRail)
        assertEquals(RailLook(letterSp = 21, spacingPercent = 35), home.railLook)
        assertFalse(home.tickPerLetter)
        assertFalse(home.showSuggestions)
        assertTrue(home.sortWithinSectionByUsage)
        assertTrue(home.hideStatusBar)
        assertEquals(HomeRotation.PortraitOnly, home.rotation)
        assertEquals(48, home.blockOffsetDp)
        assertEquals("left", harness.dataStore.current()[StoredKeys.ThumbSide])
    }

    @Test
    fun `the private space hide switch defaults off and writes only its own key`() = runTest {
        val harness = Harness()

        assertFalse(harness.repository.home.first().privateSpaceHideWhenLocked)
        harness.repository.setPrivateSpaceHideWhenLocked(true)

        assertTrue(harness.repository.home.first().privateSpaceHideWhenLocked)
        assertEquals(
            setOf(StoredKeys.PrivateSpaceHideWhenLocked),
            harness.dataStore.current().asMap().keys,
        )
    }

    @Test
    fun `appearance writes round-trip and delegate theme shape and symbols`() = runTest {
        val harness = Harness()
        val repository = harness.repository

        repository.setTheme(ThemeMode.Dark)
        repository.setIconShape(AppIconShape.Circle)
        repository.setFont(LauncherFont.PlusJakartaSans)
        repository.setFontSize(FontSize.Large)
        repository.setIconTweaks(IconTweaks(contrastPercent = 250, invert = true))
        repository.setOriginalIcons(true)

        val appearance = repository.appearance.first()
        assertEquals(ThemeMode.Dark, appearance.theme)
        assertEquals(AppIconShape.Circle, appearance.iconShape)
        assertEquals(LauncherFont.PlusJakartaSans, appearance.font)
        assertEquals(FontSize.Large, appearance.fontSize)
        assertEquals(IconTweaks(contrastPercent = 100, invert = true), appearance.iconTweaks)
        assertTrue(appearance.originalIcons)
    }

    @Test
    fun `choosing the system font and back keeps the bundled family`() = runTest {
        val harness = Harness()
        val repository = harness.repository

        repository.setFont(LauncherFont.PlusJakartaSans)
        repository.setFont(LauncherFont.System)
        assertEquals(LauncherFont.System, repository.appearance.first().font)

        repository.setFont(LauncherFont.PlusJakartaSans)
        assertEquals(LauncherFont.PlusJakartaSans, repository.appearance.first().font)
        assertFalse(harness.launcher.systemFont.value)
    }

    @Test
    fun `row swipes keep their side when the alphabet moves to the other edge`() = runTest {
        val repository = Harness().repository
        repository.setGestures(
            GestureBindings.Defaults.copy(
                rowSwipeTowardThumb = GestureAction.OpenAppInfo,
                rowSwipeTowardOther = GestureAction.Nothing,
            ),
        )

        repository.setThumbSide(ThumbSide.Left)
        assertEquals(GestureAction.Nothing, repository.gestures.first().rowSwipeTowardThumb)
        assertEquals(GestureAction.OpenAppInfo, repository.gestures.first().rowSwipeTowardOther)

        repository.setThumbSide(ThumbSide.Left)
        assertEquals(GestureAction.OpenAppInfo, repository.gestures.first().rowSwipeTowardOther)

        repository.setThumbSide(ThumbSide.Right)
        assertEquals(GestureAction.OpenAppInfo, repository.gestures.first().rowSwipeTowardThumb)
    }

    @Test
    fun `pitch black leaves the theme alone`() = runTest {
        val repository = Harness().repository

        repository.setPitchBlack(true)
        assertEquals(ThemeMode.System, repository.appearance.first().theme)
        assertTrue(repository.appearance.first().pitchBlack)

        repository.setTheme(ThemeMode.Light)
        assertTrue(repository.appearance.first().pitchBlack)

        repository.setPitchBlack(false)
        assertEquals(ThemeMode.Light, repository.appearance.first().theme)
        assertFalse(repository.appearance.first().pitchBlack)
    }

    @Test
    fun `wallpaper dim is stepped and clamped before it is stored`() = runTest {
        val harness = Harness()

        harness.repository.setWallpaperDim(33)
        harness.repository.setWallpaperDim(500)
        harness.repository.setWallpaperDim(-5)

        assertEquals(listOf(35, 80, 0), harness.homeStore.dimWrites)
        assertEquals(0, harness.repository.appearance.first().homeDimPercent)
    }

    @Test
    fun `gesture bindings write whole and read back`() = runTest {
        val harness = Harness()
        val bindings = GestureBindings(
            swipeUp = GestureAction.OpenApp("example.app", "example.Main", BoundAppProfile.Work),
            swipeDown = GestureAction.Nothing,
            doubleTap = GestureAction.OpenSearch,
            longPress = GestureAction.OpenSettings,
            rowSwipeTowardThumb = GestureAction.OpenAppInfo,
            rowSwipeTowardOther = GestureAction.OpenAppSheet,
            homeWhileHome = GestureAction.LockScreen,
        )

        harness.repository.setGestures(bindings)

        assertEquals(bindings, harness.repository.gestures.first())
        assertEquals(
            "open_app|example.app|example.Main|Work",
            harness.dataStore.current()[StoredKeys.GestureSwipeUp],
        )
    }

    @Test
    fun `a damaged gesture value falls back per gesture not for all`() = runTest {
        val harness = Harness(
            mutablePreferencesOf(
                StoredKeys.GestureSwipeUp to "from_a_newer_version",
                StoredKeys.GestureDoubleTap to "open_search",
            ),
        )

        val gestures = harness.repository.gestures.first()

        assertEquals(GestureBindings.Defaults.swipeUp, gestures.swipeUp)
        assertEquals(GestureAction.OpenSearch, gestures.doubleTap)
        assertEquals(GestureBindings.Defaults.swipeDown, gestures.swipeDown)
    }

    @Test
    fun `dast button writes whole and reads back including a shortcut`() = runTest {
        val harness = Harness()
        val button = DastButtonSettings(
            enabled = false,
            tap = DastButtonAction.Shortcut(
                GestureAction.OpenApp("example.app", "example.Main", BoundAppProfile.Personal),
                "new-tab",
            ),
            swipeUp = DastButtonAction.Nothing,
            useLogo = true,
        )

        harness.repository.setDastButton(button)

        assertEquals(button, harness.repository.home.first().dastButton)
    }

    @Test
    fun `a stored tap of nothing reads as search because the switch turns it off`() = runTest {
        val harness = Harness(mutablePreferencesOf(StoredKeys.DastButtonTap to "nothing"))

        assertEquals(DastButtonAction.Search, harness.repository.home.first().dastButton.tap)
    }

    @Test
    fun `the corner quick actions carry over as quick actions tap`() = runTest {
        val harness = Harness(
            mutablePreferencesOf(StoredKeys.LegacyCornerActionEnabled to true),
        )

        val button = harness.repository.home.first().dastButton

        assertEquals(DastButtonAction.QuickActions, button.tap)
        assertEquals(DastButtonAction.Camera, button.swipeUp)
    }

    @Test
    fun `the legacy search button actions carry over until the button is written`() = runTest {
        val harness = Harness(
            mutablePreferencesOf(
                StoredKeys.LegacyActionButtonTap to "Camera",
                StoredKeys.LegacyActionButtonSwipeUp to "Search",
            ),
        )

        var button = harness.repository.home.first().dastButton
        assertEquals(DastButtonAction.Camera, button.tap)
        assertEquals(DastButtonAction.Search, button.swipeUp)

        harness.repository.setDastButton(DastButtonSettings())
        button = harness.repository.home.first().dastButton
        assertEquals(DastButtonAction.Search, button.tap)
        assertEquals(DastButtonAction.Camera, button.swipeUp)
    }

    @Test
    fun `collecting quiet notifications requires a separate opt in`() = runTest {
        val harness = Harness()
        assertEquals(false, harness.repository.summarySchedule.first().collectQuiet)
        harness.repository.setSummarySchedule(SummarySchedule(collectQuiet = true))
        assertEquals(SummarySchedule(collectQuiet = true), harness.repository.summarySchedule.first())
        harness.repository.setSummarySchedule(SummarySchedule(enabled = true))
        assertEquals(false, harness.repository.summarySchedule.first().collectQuiet)
    }

    @Test
    fun `summary schedule writes canonical form and reads back`() = runTest {
        val harness = Harness()
        val messy = SummarySchedule(
            enabled = true,
            times = listOf(SummaryTime(19, 0), SummaryTime(8, 0), SummaryTime(19, 0)),
        )

        harness.repository.setSummarySchedule(messy)

        assertEquals("08:00,19:00", harness.dataStore.current()[StoredKeys.NotificationSummaryTimes])
        assertEquals(
            SummarySchedule(enabled = true, times = listOf(SummaryTime(8, 0), SummaryTime(19, 0))),
            harness.repository.summarySchedule.first(),
        )
    }

    @Test
    fun `a custom font reads only while its file still exists`() = runTest {
        val harness = Harness(
            mutablePreferencesOf(
                StoredKeys.CustomFontFile to "font-1",
                StoredKeys.CustomFontName to "My Font",
            ),
        )

        assertNull(harness.repository.appearance.first().customFont)

        harness.fonts.present += "font-1"
        assertEquals(
            CustomFont(fileName = "font-1", displayName = "My Font"),
            harness.repository.appearance.first().customFont,
        )
    }

    @Test
    fun `replacing or removing the custom font deletes the previous file`() = runTest {
        val harness = Harness()
        harness.fonts.present += setOf("font-1", "font-2")

        harness.repository.setCustomFont(CustomFont("font-1", "One"))
        harness.repository.setCustomFont(CustomFont("font-2", "Two"))
        assertEquals(listOf(CustomFont("font-1", "One")), harness.fonts.deleted)

        harness.repository.setCustomFont(CustomFont("font-2", "Renamed"))
        assertEquals(1, harness.fonts.deleted.size)
        assertEquals("Renamed", harness.dataStore.current()[StoredKeys.CustomFontName])

        harness.repository.setCustomFont(null)
        assertEquals(CustomFont("font-2", "Renamed"), harness.fonts.deleted.last())
        assertNull(harness.dataStore.current()[StoredKeys.CustomFontFile])
        assertNull(harness.dataStore.current()[StoredKeys.CustomFontName])
    }

    @Test
    fun `a damaged store file reads as defaults`() = runTest {
        val broken = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flow { throw IOException("corrupt") }

            override suspend fun updateData(
                transform: suspend (Preferences) -> Preferences,
            ): Preferences = transform(emptyPreferences())
        }
        val repository = PreferencesSettingsRepository(
            broken,
            FakeLauncherSettings(),
            FakeHomeSettingsStore(),
            FakeCustomFontStore(),
        )

        assertEquals(HomeSettings(), repository.home.first())
        assertEquals(GestureBindings.Defaults, repository.gestures.first())
        assertEquals(SummarySchedule(), repository.summarySchedule.first())
    }

    @Test
    fun `a non-io failure is not swallowed as defaults`() = runTest {
        val broken = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flow { throw IllegalStateException("bug") }

            override suspend fun updateData(
                transform: suspend (Preferences) -> Preferences,
            ): Preferences = transform(emptyPreferences())
        }
        val repository = PreferencesSettingsRepository(
            broken,
            FakeLauncherSettings(),
            FakeHomeSettingsStore(),
            FakeCustomFontStore(),
        )

        try {
            repository.home.first()
            fail("IllegalStateException should propagate")
        } catch (expected: IllegalStateException) {
            assertEquals("bug", expected.message)
        }
    }
}
