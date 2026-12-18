package dev.sebesta.dastlauncher.data.settings

import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import dev.sebesta.dastlauncher.core.datastore.HomeSettings as StoredHomeSettings

/**
 * Applying a theme preset must not delete the picked custom font: every preset carries no custom font, and
 * removing the choice deletes the stored file, so a null in a whole-appearance write preserves it. Removing
 * the font stays the explicit [SettingsRepository.setCustomFont] choice.
 */
class ThemePresetCustomFontPreservationTest {
    private class FakeDataStore : DataStore<Preferences> {
        private val state = MutableStateFlow(emptyPreferences())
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
        val symbolsDefault = MutableStateFlow(false)
        val fallbackKey = MutableStateFlow("app_icon")
        val blockOffset = MutableStateFlow(0)

        override val iconPacks: Flow<List<String>> = MutableStateFlow(emptyList())
        override val respectDoNotDisturb: Flow<Boolean> = MutableStateFlow(true)
        override val themeMode: Flow<ThemeMode> = theme
        override val iconShape: Flow<String?> = shapeKey
        override val useSystemFont: Flow<Boolean> = systemFont
        override val materialSymbolsDefault: Flow<Boolean> = symbolsDefault
        override val unknownAppIconFallbackKey: Flow<String> = fallbackKey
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

        override suspend fun setMaterialSymbolsDefault(enabled: Boolean) {
            symbolsDefault.value = enabled
        }

        override suspend fun setUnknownAppIconFallbackKey(key: String) {
            fallbackKey.value = key
        }

        override suspend fun setHomeBlockOffsetDp(offsetDp: Int) {
            blockOffset.value = offsetDp
        }
    }

    private class FakeHomeSettingsStore : HomeSettingsStore {
        val stored = MutableStateFlow(StoredHomeSettings())

        override val settings: Flow<StoredHomeSettings> = stored

        override suspend fun setShowAlphabetOnHome(show: Boolean) = Unit

        override suspend fun setHomeDimPercent(percent: Int) {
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

    private class Harness {
        val dataStore = FakeDataStore()
        val launcher = FakeLauncherSettings()
        val homeStore = FakeHomeSettingsStore()
        val fonts = FakeCustomFontStore()
        val repository = PreferencesSettingsRepository(dataStore, launcher, homeStore, fonts)
    }

    /** Records the single writers a whole-appearance write fans out to, for the interface default itself. */
    private class RecordingRepository : SettingsRepository {
        val customFontWrites = mutableListOf<CustomFont?>()
        var iconTweaks: IconTweaks? = null

        override val appearance: Flow<AppearanceSettings> = MutableStateFlow(AppearanceSettings())
        override val home: Flow<HomeSettings> = MutableStateFlow(HomeSettings())
        override val gestures: Flow<GestureBindings> = MutableStateFlow(GestureBindings.Defaults)

        override suspend fun setTheme(theme: ThemeMode) = Unit

        override suspend fun setAccent(accent: AccentSource) = Unit

        override suspend fun setPitchBlack(on: Boolean) = Unit

        override suspend fun setWallpaperDim(percent: Int) = Unit

        override suspend fun setIconShape(shape: AppIconShape) = Unit

        override suspend fun setFont(font: LauncherFont) = Unit

        override suspend fun setFontSize(size: FontSize) = Unit

        override suspend fun setCustomFont(font: CustomFont?) {
            customFontWrites += font
        }

        override suspend fun setThemedIcons(on: Boolean) = Unit

        override suspend fun setIconTweaks(tweaks: IconTweaks) {
            iconTweaks = tweaks
        }

        override suspend fun setMaterialSymbolsDefault(on: Boolean) = Unit

        override suspend fun setUnknownAppIconFallback(fallback: UnknownAppIconFallback) = Unit

        override suspend fun setThumbSide(side: ThumbSide) = Unit

        override suspend fun setShowFavouriteLabels(on: Boolean) = Unit

        override suspend fun setShowRail(on: Boolean) = Unit

        override suspend fun setTickPerLetter(on: Boolean) = Unit

        override suspend fun setUsageBasedHomeOrder(
            showSuggestions: Boolean,
            sortWithinSectionByUsage: Boolean,
        ) = Unit

        override suspend fun setGestures(bindings: GestureBindings) = Unit
    }

    @Test
    fun `no preset carries a custom font and applying one never writes the custom font`() = runTest {
        for (preset in ThemePreset.entries) {
            assertNull(preset.name, preset.appearance.customFont)
            val recording = RecordingRepository()

            recording.setAppearance(preset.appearance)

            assertTrue(preset.name, recording.customFontWrites.isEmpty())
            // The tweaks are part of the preset's look and still apply.
            assertEquals(preset.name, preset.appearance.iconTweaks, recording.iconTweaks)
        }
    }

    @Test
    fun `applying every preset keeps the picked font reference and file`() = runTest {
        val harness = Harness()
        val picked = CustomFont("font-picked", "My Font")
        harness.fonts.present += picked.fileName
        harness.repository.setCustomFont(picked)
        harness.repository.setIconTweaks(IconTweaks(deriveGlyph = true, contrastPercent = 40, invert = true))

        for (preset in ThemePreset.entries) {
            harness.repository.setAppearance(preset.appearance)

            val appearance = harness.repository.appearance.first()
            assertEquals(preset.name, picked, appearance.customFont)
            assertEquals(preset.name, preset.appearance.theme, appearance.theme)
            assertEquals(preset.name, preset.appearance.accent, appearance.accent)
            assertEquals(preset.name, preset.appearance.homeDimPercent, appearance.homeDimPercent)
            // The preset's neutral tweaks apply; only the font file is preserved.
            assertEquals(preset.name, preset.appearance.iconTweaks, appearance.iconTweaks)
        }
        assertTrue(harness.fonts.deleted.isEmpty())
        assertEquals(setOf(picked.fileName), harness.fonts.present)
        assertEquals(picked.fileName, harness.dataStore.current()[StoredKeys.CustomFontFile])
        assertEquals(picked.displayName, harness.dataStore.current()[StoredKeys.CustomFontName])
    }

    @Test
    fun `applying a preset with no custom font picked stays without one`() = runTest {
        val harness = Harness()

        harness.repository.setAppearance(ThemePreset.Midnight.appearance)

        assertNull(harness.repository.appearance.first().customFont)
        assertNull(harness.dataStore.current()[StoredKeys.CustomFontFile])
        assertTrue(harness.fonts.deleted.isEmpty())
    }

    @Test
    fun `a whole appearance carrying a custom font still replaces the previous file`() = runTest {
        val harness = Harness()
        harness.fonts.present += setOf("font-old", "font-new")
        harness.repository.setCustomFont(CustomFont("font-old", "Old"))

        harness.repository.setAppearance(
            ThemePreset.Calm.appearance.copy(customFont = CustomFont("font-new", "New")),
        )

        assertEquals(CustomFont("font-new", "New"), harness.repository.appearance.first().customFont)
        assertEquals(listOf(CustomFont("font-old", "Old")), harness.fonts.deleted)
    }

    @Test
    fun `explicitly removing the custom font still deletes its file`() = runTest {
        val harness = Harness()
        val picked = CustomFont("font-picked", "My Font")
        harness.fonts.present += picked.fileName
        harness.repository.setCustomFont(picked)
        harness.repository.setAppearance(ThemePreset.Sunset.appearance)

        harness.repository.setCustomFont(null)

        assertNull(harness.repository.appearance.first().customFont)
        assertEquals(listOf(picked), harness.fonts.deleted)
        assertNull(harness.dataStore.current()[StoredKeys.CustomFontFile])
    }

    @Test
    fun `writing a traversal reference persists nothing and keeps the current font`() = runTest {
        val harness = Harness()
        val picked = CustomFont("font-picked", "My Font")
        harness.fonts.present += picked.fileName
        harness.repository.setCustomFont(picked)

        harness.repository.setCustomFont(CustomFont("../../databases/secret", "Planted"))

        assertEquals(picked, harness.repository.appearance.first().customFont)
        assertEquals(picked.fileName, harness.dataStore.current()[StoredKeys.CustomFontFile])
        assertTrue(harness.fonts.deleted.isEmpty())
    }
}
