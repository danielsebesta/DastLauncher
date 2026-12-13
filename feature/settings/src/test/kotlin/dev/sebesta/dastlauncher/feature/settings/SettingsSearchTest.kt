package dev.sebesta.dastlauncher.feature.settings

import dev.sebesta.dastlauncher.data.settings.SettingId
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsSearchTest {
    @Test
    fun czechSynonymJazykFindsLanguage() {
        assertEquals(listOf(SettingId.Language), SettingsSearch.search("jazyk"))
        assertEquals(listOf(SettingId.Language), SettingsSearch.search("JAZYK"))
    }

    @Test
    fun unaccentedQueryMatchesNightMode() {
        assertEquals(listOf(SettingId.BlackBackground), SettingsSearch.search("nocni"))
        assertEquals(listOf(SettingId.BlackBackground), SettingsSearch.search("noční režim"))
    }

    @Test
    fun unknownQueryMatchesNothing() {
        assertEquals(emptyList<SettingId>(), SettingsSearch.search("zzzz"))
        assertEquals(emptyList<SettingId>(), SettingsSearch.search("   "))
    }

    @Test
    fun acceptanceQueriesFindTheNamedSettings() {
        assertEquals(listOf(SettingId.ThumbSide), SettingsSearch.search("left-handed"))
        assertEquals(
            listOf(SettingId.Theme, SettingId.BlackBackground, SettingId.WallpaperDim),
            SettingsSearch.search("dark"),
        )
        assertEquals(
            listOf(
                SettingId.TouchStripWidth,
                SettingId.LiftOpensApp,
                SettingId.ShowCurrentLetter,
                SettingId.HapticTick,
                SettingId.HiddenApps,
            ),
            SettingsSearch.search("drawer"),
        )
        assertEquals(
            listOf(SettingId.IncludeUsageHistory, SettingId.Export),
            SettingsSearch.search("export"),
        )
        assertEquals(listOf(SettingId.Language), SettingsSearch.search("jazyk"))
    }

    @Test
    fun namedSynonymsFindTheirSettings() {
        assertEquals(listOf(SettingId.Favourites), SettingsSearch.search("dock"))
        assertEquals(listOf(SettingId.NotificationBadgeStyle), SettingsSearch.search("badges"))
        assertEquals(listOf(SettingId.NotificationBadgeStyle), SettingsSearch.search("dots"))
        assertEquals(listOf(SettingId.BlackBackground), SettingsSearch.search("night mode"))
        assertEquals(
            listOf(SettingId.AccentSource, SettingId.WallpaperDim),
            SettingsSearch.search("wallpaper"),
        )
        assertEquals(listOf(SettingId.LockScreenService), SettingsSearch.search("lock"))
        assertEquals(listOf(SettingId.DoubleTap), SettingsSearch.search("double tap"))
        assertEquals(listOf(SettingId.Import), SettingsSearch.search("restore"))
        assertEquals(listOf(SettingId.Language), SettingsSearch.search("language"))
    }

    @Test
    fun ownerSpecQueriesFindTheNamedSettings() {
        assertEquals(listOf(SettingId.BlackBackground), SettingsSearch.search("amoled"))
        assertEquals(listOf(SettingId.Font), SettingsSearch.search("typeface"))
        assertEquals(listOf(SettingId.ClockStyle), SettingsSearch.search("clock face"))
        assertEquals(listOf(SettingId.ListDensity), SettingsSearch.search("compact"))
        assertEquals(listOf(SettingId.ThumbSide), SettingsSearch.search("left-handed"))
        assertEquals(listOf(SettingId.AccentSource), SettingsSearch.search("custom colour"))
        assertEquals(listOf(SettingId.HomePressedWhileHome), SettingsSearch.search("home button"))
        assertEquals(listOf(SettingId.DoubleTap), SettingsSearch.search("tap twice"))
        assertEquals(listOf(SettingId.RespectDoNotDisturb), SettingsSearch.search("do not disturb"))
        assertEquals(listOf(SettingId.RespectDoNotDisturb), SettingsSearch.search("dnd"))
    }
}
