package dev.sebesta.dastlauncher.feature.home.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.HiddenApp
import dev.sebesta.dastlauncher.data.library.inMemoryLibraryStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import dev.sebesta.dastlauncher.data.library.HiddenLevel as StoredHiddenLevel

@RunWith(RobolectricTestRunner::class)
class LibraryHomeSourceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `the favourite order is the one the store keeps, so a restart shows it again`() = runTest {
        val store = inMemoryLibraryStore(context)
        val source = LibraryHomeSource(store)
        assertTrue(source.addFavourite(maps))
        assertTrue(source.addFavourite(mail))
        assertTrue(source.addFavourite(music))

        // A second source over the same database is what a restarted process reads.
        val restarted = LibraryHomeSource(store)
        assertEquals(listOf("maps", "mail", "music"), restarted.favourites.first().map { it.activityName() })

        val stored = restarted.favourites.first()
        assertTrue(restarted.moveFavourite(stored[2], stored[0]))
        assertEquals(listOf("music", "maps", "mail"), restarted.favourites.first().map { it.activityName() })
        assertFalse(restarted.addFavourite(maps))
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a private app is refused and nothing about it is written`() = runTest {
        val store = inMemoryLibraryStore(context)
        val source = LibraryHomeSource(store)
        val vault = app("vault", ProfileKind.Private)

        assertFalse(source.addFavourite(vault))
        assertFalse(source.setHiddenLevel(vault, HiddenLevel.Never))
        assertFalse(source.rename(vault, "Hidden"))

        assertEquals(emptyList<FavouriteItem>(), store.favourites.first())
        assertEquals(emptyList<HiddenApp>(), store.hiddenApps.first())
        assertEquals(emptyList<String>(), store.customLabels.first().map { it.label })
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a rename and a hidden level reach the store and come back`() = runTest {
        val store = inMemoryLibraryStore(context)
        val source = LibraryHomeSource(store)

        assertTrue(source.rename(maps, "  Zmapy  "))
        assertEquals(listOf("Zmapy"), store.customLabels.first().map { it.label })
        assertTrue(source.rename(maps, "   "))
        assertEquals(emptyList<String>(), store.customLabels.first().map { it.label })

        assertTrue(source.setHiddenLevel(mail, HiddenLevel.SearchOnly))
        assertEquals(listOf(StoredHiddenLevel.SearchOnly), store.hiddenApps.first().map { it.level })
        assertTrue(source.setHiddenLevel(mail, HiddenLevel.Shown))
        assertEquals(emptyList<HiddenApp>(), store.hiddenApps.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a pinned shortcut is a favourite row and the pinned set is per package`() = runTest {
        val store = inMemoryLibraryStore(context)
        val source = LibraryHomeSource(store)

        assertTrue(source.addShortcutFavourite(maps, "navigate"))
        assertTrue(source.addShortcutFavourite(maps, "share"))
        assertTrue(source.addShortcutFavourite(mail, "compose"))
        assertFalse(source.addShortcutFavourite(app("vault", ProfileKind.Private), "pay"))

        assertEquals(
            setOf("navigate", "share"),
            source.pinnedShortcutIds(maps),
        )
        assertEquals(setOf("compose"), source.pinnedShortcutIds(mail))
        assertEquals(
            emptySet<String>(),
            source.pinnedShortcutIds(app("vault", ProfileKind.Private)),
        )

        assertTrue(source.removeShortcutFavourite(maps, "navigate"))
        assertEquals(setOf("share"), source.pinnedShortcutIds(maps))
        assertEquals(
            setOf("share", "compose"),
            store.favourites.first().filterIsInstance<FavouriteItem.Shortcut>().map { it.key.shortcutId }.toSet(),
        )
    }

    private companion object {
        const val TEST_TIMEOUT_MILLIS = 20_000L

        fun app(activityClass: String, profile: ProfileKind = ProfileKind.Personal) = AppEntry(
            id = AppEntryId("com.example.$activityClass", activityClass, profileSerial = 0),
            label = activityClass.replaceFirstChar { it.titlecase() },
            profileKind = profile,
            section = activityClass.take(1).uppercase(),
        )

        val maps = app("maps")
        val mail = app("mail")
        val music = app("music")
    }
}

/** The activity a row points at. Rows hold identities, so a test reads the identity back. */
private fun FavouriteItem.activityName(): String = when (this) {
    is FavouriteItem.App -> key.activityClass
    is FavouriteItem.Shortcut -> key.shortcutId
    is FavouriteItem.Folder -> error("A folder is not an app row")
}
