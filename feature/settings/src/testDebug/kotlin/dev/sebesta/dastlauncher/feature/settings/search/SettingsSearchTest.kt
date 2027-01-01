package dev.sebesta.dastlauncher.feature.settings.search

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import dev.sebesta.dastlauncher.feature.settings.SettingsPage
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
internal class SettingsSearchTest {
    private val strings = ResourceSettingsStrings(ApplicationProvider.getApplicationContext<Context>())

    private fun search(query: String) = SettingsSearch.search(query, strings)

    @Test
    fun anEmptyQueryFindsNothing() {
        listOf("", "   ", "–").forEach { query -> assertEquals(query, emptyList<SearchableSetting>(), search(query)) }
    }

    @Test
    fun aQueryNothingMatchesFindsNothing() {
        assertEquals(emptyList<SearchableSetting>(), search("printer"))
        assertEquals(emptyList<SearchableSetting>(), search("position printer"))
    }

    @Test
    fun bluetoothFindsTheConnectedDeviceSetting() {
        assertEquals(listOf(SearchableSetting.BluetoothDevice), search("bluetooth"))
    }

    @Test
    fun caseAndWordOrderDoNotMatter() {
        assertEquals(search("left handed"), search("HANDED Left"))
        assertEquals(SearchableSetting.ThumbSide, search("POSITION").first())
    }

    @Test
    fun wordsFromOtherLaunchersFindTheirRows() {
        assertEquals(SearchableSetting.ThumbSide, search("left-handed").first())
        assertTrue(SearchableSetting.ShowRail in search("drawer"))
        assertTrue(SearchableSetting.FavouriteNames in search("dock"))
        assertTrue(SearchableSetting.PitchBlack in search("night mode"))
        assertTrue(SearchableSetting.LockService in search("lock"))
        assertTrue(SearchableSetting.Import in search("restore"))
        assertEquals(SearchableSetting.DoubleTap, search("double tap").first())
    }

    @Test
    @Config(qualifiers = "cs")
    fun distractingAppsFindTheModesInCzech() {
        assertEquals(listOf(SearchableSetting.Modes), search("rušivé aplikace"))
    }

    @Test
    @Config(qualifiers = "ar")
    fun distractingAppsFindTheModesInArabic() {
        assertEquals(listOf(SearchableSetting.Modes), search("تطبيقات مشتتة"))
    }

    @Test
    fun aTitleMatchComesBeforeAMatchElsewhere() {
        assertEquals(SearchableSetting.IconContrast, search("contrast").first())
        assertTrue(SearchableSetting.PitchBlack in search("dark"))
        assertTrue(SearchableSetting.Theme in search("dark"))
    }

    @Test
    fun anIconPackLeadsToThePacksAndWithoutOneToTheIconStyle() {
        assertEquals(SearchableSetting.IconPacks, search("icon pack").first())
        val none = SettingsUiState()
        val some = none.copy(
            installedIconPacks = listOf(InstalledIconPackOption("dev.example.pack", "Pack", themed = false)),
        )

        assertEquals(SearchableSetting.IconPacks, SearchableSetting.IconPacks.rowShownIn(some))
        assertEquals(SearchableSetting.IconsMaterialYou, SearchableSetting.IconPacks.rowShownIn(none))
    }

    @Test
    fun thePagePathFindsItsRows() {
        assertEquals(listOf(SearchableSetting.Version), search("about version"))
        assertTrue(
            search("icons").containsAll(
                SearchableSetting.entries.filter {
                    it.page == SettingsPage.Icons
                },
            ),
        )
    }

    @Test
    fun everySettingIsFoundByItsOwnTitle() {
        SearchableSetting.entries.forEach { entry ->
            strings.texts(entry.title).forEach { title -> assertTrue("$entry by $title", entry in search(title)) }
        }
    }

    @Test
    fun privateSpaceIsFoundByItsEnglishTerms() {
        assertTrue(SearchableSetting.PrivateSpace in search("private space"))
        assertTrue(SearchableSetting.PrivateSpace in search("secret apps"))
        assertTrue(SearchableSetting.PrivateSpaceHideWhenLocked in search("hide when locked"))
    }

    @Test
    @Config(qualifiers = "cs")
    fun czechIsFoundWithAndWithoutAccents() {
        assertTrue(SearchableSetting.PitchBlack in search("nocni rezim"))
        assertEquals(search("nocni rezim"), search("NOČNÍ REŽIM"))
        assertEquals(SearchableSetting.ThumbSide, search("levak").first())
        assertTrue(SearchableSetting.Font in search("pismo"))
        assertTrue(SearchableSetting.Import in search("obnovit"))
        assertTrue(SearchableSetting.ShowRail in search("šuplík"))
    }

    @Test
    @Config(qualifiers = "cs")
    fun englishStillWorksInCzech() {
        assertTrue(SearchableSetting.PitchBlack in search("dark"))
        assertEquals(SearchableSetting.ThumbSide, search("position").first())
    }

    @Test
    @Config(qualifiers = "cs")
    fun everySettingIsFoundByItsCzechAndEnglishTitle() {
        SearchableSetting.entries.forEach { entry ->
            strings.texts(entry.title).forEach { title -> assertTrue("$entry by $title", entry in search(title)) }
        }
    }
}
