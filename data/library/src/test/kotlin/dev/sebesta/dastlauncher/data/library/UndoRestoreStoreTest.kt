package dev.sebesta.dastlauncher.data.library

import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UndoRestoreStoreTest {
    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a favourite returns to its old slot, not the end`() = runStore {
        val alpha = app("Alpha")
        val beta = app("Beta")
        val gamma = app("Gamma")
        assertTrue(addFavourite(alpha))
        assertTrue(addFavourite(beta))
        assertTrue(addFavourite(gamma))
        assertTrue(removeFavourite(beta))

        assertTrue(insertFavouriteAt(beta, index = 1))
        assertEquals(listOf(alpha.asApp(), beta.asApp(), gamma.asApp()), favourites.first())

        assertTrue(insertFavouriteAt(beta, index = 0))
        assertEquals(listOf(alpha.asApp(), beta.asApp(), gamma.asApp()), favourites.first())
        assertTrue(removeFavourite(beta))
        assertTrue(insertFavouriteAt(beta, index = 99))
        assertEquals(listOf(alpha.asApp(), gamma.asApp(), beta.asApp()), favourites.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a deleted folder returns under its old id with members and row in place`() = runStore {
        val alpha = app("Alpha")
        val beta = app("Beta", ProfileKind.Work)
        val pin = shortcut("pin")
        assertTrue(addFavourite(alpha))
        val folderId = checkNotNull(createFolder("Trips", pin))
        assertTrue(addFolderMember(folderId, beta))
        assertTrue(addFavourite(app("Omega")))
        assertTrue(deleteFolder(folderId))

        assertTrue(
            restoreFolder(
                folderId = folderId,
                name = "Trips",
                members = listOf(pin, beta),
                favouriteIndex = 1,
            ),
        )
        assertEquals(
            listOf(alpha.asApp(), FavouriteItem.Folder(folderId), app("Omega").asApp()),
            favourites.first(),
        )
        assertEquals(
            listOf(FolderMember.Shortcut(pin.key), FolderMember.App(beta.key)),
            folders.first().single().members,
        )

        assertFalse(restoreFolder(folderId, "Other", listOf(alpha), favouriteIndex = 0))
        assertEquals("Trips", folders.first().single().name)
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `restoreFolder is all-or-nothing and private members write nothing`() = runStore {
        val alpha = app("Alpha")
        val secret = app("Secret", ProfileKind.Private)
        assertTrue(addFavourite(alpha))

        assertFalse(restoreFolder(7, "Trips", listOf(alpha, secret), favouriteIndex = 0))
        assertFalse(restoreFolder(7, "Trips", listOf(alpha, alpha), favouriteIndex = 0))
        assertFalse(restoreFolder(7, "  ", listOf(alpha), favouriteIndex = 0))
        assertFalse(restoreFolder(7, "Trips", emptyList(), favouriteIndex = 0))
        assertFalse(restoreFolder(0, "Trips", listOf(alpha), favouriteIndex = 0))
        assertFalse(restoreFolder(7, "Trips", listOf(alpha), favouriteIndex = -1))
        assertEquals(emptyList<Folder>(), folders.first())
        assertEquals(listOf(alpha.asApp()), favourites.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a shortcut rejoins its folder at its old position`() = runStore {
        val alpha = app("Alpha")
        val beta = app("Beta")
        val pin = shortcut("pin")
        val folderId = checkNotNull(createFolder("Trips", alpha))
        assertTrue(addFolderMember(folderId, pin))
        assertTrue(addFolderMember(folderId, beta))
        assertTrue(removeFolderMember(folderId, pin))

        assertTrue(insertFolderMemberAt(folderId, pin, index = 1))
        assertEquals(
            listOf(FolderMember.App(alpha.key), FolderMember.Shortcut(pin.key), FolderMember.App(beta.key)),
            folders.first().single().members,
        )
        assertTrue(insertFolderMemberAt(folderId, pin, index = 0))
        assertFalse(insertFolderMemberAt(folderId + 1, pin, index = 0))
        assertFalse(insertFolderMemberAt(folderId, shortcut("secret", ProfileKind.Private), index = 0))
        assertFalse(insertFavouriteAt(app("Secret", ProfileKind.Private), index = 0))
    }
}

private const val TEST_TIMEOUT_MILLIS = 20_000L

private fun LibraryTarget.App.asApp() = FavouriteItem.App(key)
