package dev.sebesta.dastlauncher.feature.home

import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.inMemoryLibraryStore
import dev.sebesta.dastlauncher.feature.home.data.LibraryHomeSource
import dev.sebesta.dastlauncher.feature.home.popup.FakeShortcutRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

@RunWith(RobolectricTestRunner::class)
class ShortcutPinsTest {
    private val store = inMemoryLibraryStore(ApplicationProvider.getApplicationContext())
    private val system = FakeShortcutRepository()
    private val pins = ShortcutPins(LibraryHomeSource(store), system)
    private val browser = AppEntry(AppEntryId("org.browser", "Main", 0), "Browser", ProfileKind.Personal, "B")

    private fun key(id: String) = ShortcutKey("org.browser", id, StoredProfileKind.Personal)

    private suspend fun favourites() =
        store.favourites.first().filterIsInstance<FavouriteItem.Shortcut>().map { it.key.shortcutId }

    @Test
    fun aRepeatedTapChangesNothingAndIsNoFailure() = runTest {
        assertEquals(setOf("tab"), pins.setStarred(browser, "tab", starred = true))
        assertEquals(setOf("tab"), pins.setStarred(browser, "tab", starred = true))
        assertEquals(emptySet<String>(), pins.setStarred(browser, "tab", starred = false))
        assertEquals(emptySet<String>(), pins.setStarred(browser, "tab", starred = false))
        assertEquals(emptyList<String>(), favourites())
    }

    @Test
    fun aListedShortcutCanBeStarredAndUnstarredAndStaysListed() = runTest {
        store.addListedShortcutFavourite(key("pwa"))

        assertEquals(emptySet<String>(), pins.setStarred(browser, "pwa", starred = false))
        assertEquals(emptySet<String>(), pins.starredIds(browser))
        assertEquals(setOf("pwa"), pins.setStarred(browser, "pwa", starred = true))

        assertEquals(listOf("pwa"), favourites())
        assertEquals(listOf(key("pwa")), store.listedShortcuts.first())
    }

    @Test
    fun undoRestoresThePlaceTheFolderAndTheName() = runTest {
        pins.setStarred(browser, "tab", starred = true)
        pins.setStarred(browser, "private", starred = true)
        store.createFolder("Web", LibraryTarget.Shortcut(key("tab")))
        store.rename(LibraryTarget.Shortcut(key("tab")), "Fresh tab")
        val before = Triple(store.favourites.first(), store.folders.first(), store.customLabels.first())

        pins.setStarred(browser, "tab", starred = false)
        pins.undoRemoval()

        val after = Triple(store.favourites.first(), store.folders.first(), store.customLabels.first())
        assertEquals(before, after)
        assertNull("there is only one undo", pins.undoRemoval())
    }

    @Test
    fun theSystemLetsAShortcutGoOnlyWhenTheRemovalIsFinal() = runTest {
        pins.setStarred(browser, "tab", starred = true)
        system.reportedSets.clear()

        pins.setStarred(browser, "tab", starred = false)
        assertEquals(emptyList<Pair<AppEntryId, List<String>>>(), system.reportedSets)

        pins.settle()
        assertEquals(listOf(browser.id to emptyList<String>()), system.reportedSets)
    }
}
