package dev.sebesta.dastlauncher.feature.home.ui

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.home.data.toHomeSection
import org.junit.Assert.assertEquals
import org.junit.Test

class EntryItemIndexesTest {
    private fun section(label: String, apps: Int) = AppSection(
        label = label,
        entries = List(apps) { index ->
            AppEntry(
                id = AppEntryId("pkg.$label.$index", "Main", 0L),
                label = "$label$index",
                profileKind = ProfileKind.Personal,
                section = label,
            )
        },
    ).toHomeSection()

    @Test
    fun settingsIsAlwaysTheLastRailLandingAfterSectionsAndTrailingRows() {
        val sections = listOf(section("A", 2), section("#", 1))
        // favourites(3) + gap(1) + A header+2 + # header+1 + work(1) + settings header
        val indexes = entryItemIndexes(
            leadingItems = 0,
            favouriteCount = 3,
            sections = sections,
            trailingItemsBeforeSettings = 1,
        )

        assertEquals(listOf(0, 4, 7, 10), indexes)
    }

    @Test
    fun thePrivateHeaderSitsAfterTheWorkRow() {
        val sections = listOf(section("A", 2))
        // favourites(1) + gap + A header+2 + dast(0) + work = header index 6
        assertEquals(
            6,
            privateSpaceHeaderIndex(
                leadingItems = 0,
                favouriteCount = 1,
                sections = sections,
                dastLauncherItems = 0,
                hasWorkRow = true,
            ),
        )
        assertEquals(
            5,
            privateSpaceHeaderIndex(
                leadingItems = 0,
                favouriteCount = 1,
                sections = sections,
            ),
        )
    }

    @Test
    fun withNoSectionsOnlyFavouritesAndSettingsRemain() {
        assertEquals(
            listOf(0, 2),
            entryItemIndexes(leadingItems = 0, favouriteCount = 1, sections = emptyList()),
        )
    }
}
