package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.preferences.core.mutablePreferencesOf
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Duration

/** Stored-value decoding: unknown or damaged values fall back, never break the others. */
class StoredValuesDefaultsTest {
    @Test
    fun `accent reads wallpaper preset and custom from the stored keys`() {
        assertEquals(AccentSource.Wallpaper, mutablePreferencesOf().accent())
        assertEquals(
            AccentSource.Wallpaper,
            mutablePreferencesOf(StoredKeys.AccentSource to WALLPAPER).accent(),
        )
        assertEquals(
            AccentSource.Preset("Teal"),
            mutablePreferencesOf(
                StoredKeys.AccentSource to PRESET,
                StoredKeys.PresetAccent to "Teal",
            ).accent(),
        )
        assertEquals(
            AccentSource.Custom(0xFF336699.toInt()),
            mutablePreferencesOf(
                StoredKeys.AccentSource to CUSTOM,
                StoredKeys.CustomAccent to 0xFF336699.toInt(),
            ).accent(),
        )
    }

    @Test
    fun `accent falls back to wallpaper when its payload is missing or unknown`() {
        assertEquals(
            AccentSource.Wallpaper,
            mutablePreferencesOf(StoredKeys.AccentSource to PRESET).accent(),
        )
        assertEquals(
            AccentSource.Wallpaper,
            mutablePreferencesOf(StoredKeys.AccentSource to CUSTOM).accent(),
        )
        assertEquals(
            AccentSource.Wallpaper,
            mutablePreferencesOf(
                StoredKeys.AccentSource to "from_a_newer_version",
                StoredKeys.PresetAccent to "Teal",
            ).accent(),
        )
    }

    @Test
    fun `thumb side reads case-insensitively and defaults right`() {
        assertEquals(ThumbSide.Left, "left".toThumbSide())
        assertEquals(ThumbSide.Left, "Left".toThumbSide())
        assertEquals(ThumbSide.Right, "right".toThumbSide())
        assertEquals(ThumbSide.Right, null.toThumbSide())
        assertEquals(ThumbSide.Right, "middle".toThumbSide())
    }

    @Test
    fun `home rotation round-trips and unknown reads as follow system`() {
        assertEquals("follow_system", HomeRotation.FollowSystem.toStoredValue())
        assertEquals("portrait_only", HomeRotation.PortraitOnly.toStoredValue())
        assertEquals(HomeRotation.PortraitOnly, "portrait_only".toHomeRotation())
        assertEquals(HomeRotation.FollowSystem, "follow_system".toHomeRotation())
        assertEquals(HomeRotation.FollowSystem, null.toHomeRotation())
        assertEquals(HomeRotation.FollowSystem, "landscape_only".toHomeRotation())
    }

    @Test
    fun `font size reads its key case-insensitively and defaults`() {
        assertEquals(FontSize.Small, "small".toFontSize())
        assertEquals(FontSize.Large, "LARGE".toFontSize())
        assertEquals(FontSize.Default, null.toFontSize())
        assertEquals(FontSize.Default, "huge".toFontSize())
    }

    @Test
    fun `the system font choice wins over the stored bundled family`() {
        val preferences = mutablePreferencesOf(StoredKeys.FontFamily to LauncherFont.PlusJakartaSans.key)

        assertEquals(LauncherFont.System, preferences.launcherFont(systemFont = true))
        assertEquals(LauncherFont.PlusJakartaSans, preferences.launcherFont(systemFont = false))
        assertEquals(LauncherFont.Allo, mutablePreferencesOf().launcherFont(systemFont = false))
        assertEquals(
            LauncherFont.Allo,
            mutablePreferencesOf(StoredKeys.FontFamily to "unknown_family").launcherFont(systemFont = false),
        )
    }

    @Test
    fun `custom font reference needs a non-blank file name`() {
        assertNull(mutablePreferencesOf().customFont())
        assertNull(mutablePreferencesOf(StoredKeys.CustomFontName to "My Font").customFont())
        assertNull(mutablePreferencesOf(StoredKeys.CustomFontFile to "  ").customFont())
        assertEquals(
            CustomFont(fileName = "font-1", displayName = null),
            mutablePreferencesOf(StoredKeys.CustomFontFile to "font-1").customFont(),
        )
        assertEquals(
            CustomFont(fileName = "font-1", displayName = null),
            mutablePreferencesOf(
                StoredKeys.CustomFontFile to "font-1",
                StoredKeys.CustomFontName to " ",
            ).customFont(),
        )
        assertEquals(
            CustomFont(fileName = "font-1", displayName = "My Font"),
            mutablePreferencesOf(
                StoredKeys.CustomFontFile to "font-1",
                StoredKeys.CustomFontName to "My Font",
            ).customFont(),
        )
    }

    @Test
    fun `dim percent clamps to the range and lands on the nearest step`() {
        assertEquals(0, (-10).toDimPercent())
        assertEquals(0, 0.toDimPercent())
        assertEquals(0, 2.toDimPercent())
        assertEquals(5, 3.toDimPercent())
        assertEquals(25, 25.toDimPercent())
        assertEquals(75, 77.toDimPercent())
        assertEquals(80, 78.toDimPercent())
        assertEquals(AppearanceSettings.MAX_HOME_DIM_PERCENT, 500.toDimPercent())
    }

    @Test
    fun `icon tweaks default neutral and contrast clamps to its range`() {
        assertEquals(IconTweaks(), mutablePreferencesOf().iconTweaks())
        assertEquals(
            IconTweaks(deriveGlyph = true, contrastPercent = 100, invert = true),
            mutablePreferencesOf(
                StoredKeys.IconDeriveGlyph to true,
                StoredKeys.IconContrast to 250,
                StoredKeys.IconInvert to true,
            ).iconTweaks(),
        )
        assertEquals(
            0,
            mutablePreferencesOf(StoredKeys.IconContrast to -5).iconTweaks().contrastPercent,
        )
    }

    @Test
    fun `unknown app icon fallback reads its storage key and defaults`() {
        assertEquals(UnknownAppIconFallback.AppIcon, UnknownAppIconFallback.fromStorageKey("app_icon"))
        assertEquals(UnknownAppIconFallback.Monogram, UnknownAppIconFallback.fromStorageKey("monogram"))
        assertEquals(UnknownAppIconFallback.Ring, UnknownAppIconFallback.fromStorageKey("ring"))
        assertEquals(UnknownAppIconFallback.Default, UnknownAppIconFallback.fromStorageKey(null))
        assertEquals(UnknownAppIconFallback.Default, UnknownAppIconFallback.fromStorageKey("sparkles"))
        for (fallback in UnknownAppIconFallback.entries) {
            assertEquals(fallback, UnknownAppIconFallback.fromStorageKey(fallback.storageKey))
        }
    }

    @Test
    fun `return position window defaults to thirty seconds`() {
        assertEquals(ReturnPositionWindow.ThirtySeconds, ReturnPositionWindow.default)
        assertEquals(Duration.ofSeconds(30), ReturnPositionWindow.default.duration)
        assertEquals(Duration.ZERO, ReturnPositionWindow.Off.duration)
        assertEquals(ReturnPositionWindow.OneMinute, ReturnPositionWindow.fromStored("OneMinute"))
        assertEquals(ReturnPositionWindow.default, ReturnPositionWindow.fromStored(null))
        assertEquals(ReturnPositionWindow.default, ReturnPositionWindow.fromStored("FiveMinutes"))
        for (window in ReturnPositionWindow.entries) {
            assertEquals(window, ReturnPositionWindow.fromStored(window.name))
        }
    }

    @Test
    fun `stored key names are unique so no two settings share a slot`() {
        val names = listOf(
            StoredKeys.AccentSource,
            StoredKeys.PresetAccent,
            StoredKeys.CustomAccent,
            StoredKeys.ThumbSide,
            StoredKeys.ShowLabels,
            StoredKeys.ShowRail,
            StoredKeys.TickPerLetter,
            StoredKeys.ShowSuggestions,
            StoredKeys.SortWithinSectionByUsage,
            StoredKeys.HideStatusBar,
            StoredKeys.HomeRotation,
            StoredKeys.DastButtonEnabled,
            StoredKeys.DastButtonTap,
            StoredKeys.DastButtonSwipeUp,
            StoredKeys.DastButtonUseLogo,
            StoredKeys.LegacyCornerActionEnabled,
            StoredKeys.LegacyActionButtonTap,
            StoredKeys.LegacyActionButtonSwipeUp,
            StoredKeys.ThemedIcons,
            StoredKeys.IconDeriveGlyph,
            StoredKeys.IconContrast,
            StoredKeys.IconInvert,
            StoredKeys.FontSize,
            StoredKeys.FontFamily,
            StoredKeys.CustomFontFile,
            StoredKeys.CustomFontName,
            StoredKeys.NotificationSummaryEnabled,
            StoredKeys.NotificationSummaryTimes,
            StoredKeys.PrivateSpaceHideWhenLocked,
            StoredKeys.GestureSwipeUp,
            StoredKeys.GestureSwipeDown,
            StoredKeys.GestureDoubleTap,
            StoredKeys.GestureLongPress,
            StoredKeys.GestureRowSwipeTowardThumb,
            StoredKeys.GestureRowSwipeTowardOther,
            StoredKeys.GestureHomeWhileHome,
        ).map { it.name }

        assertEquals(names.size, names.distinct().size)
        // The Private Space switch keeps its own key, outside the backup names.
        assertEquals("private_space_hide_when_locked", StoredKeys.PrivateSpaceHideWhenLocked.name)
    }
}
