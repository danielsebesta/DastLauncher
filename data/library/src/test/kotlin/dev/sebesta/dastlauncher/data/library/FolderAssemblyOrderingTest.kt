package dev.sebesta.dastlauncher.data.library

import org.junit.Assert.assertEquals
import org.junit.Test

class FolderAssemblyOrderingTest {
    @Test
    fun `members run in stored position order whatever the row order`() {
        val folders = assembleFolders(
            folders = listOf(FolderEntity(id = 1L, name = "Trio")),
            members = listOf(
                memberEntity(folderId = 1L, position = 2, activityClass = "Three"),
                memberEntity(folderId = 1L, position = 0, activityClass = "One"),
                memberEntity(folderId = 1L, position = 1, activityClass = "Two"),
            ),
            slots = listOf(folderSlot(folderId = 1L, position = 0)),
        )

        assertEquals(
            listOf("One", "Two", "Three"),
            folders.single().members.map { (it as FolderMember.App).key.activityClass },
        )
    }

    @Test
    fun `folders run in favourite slot order not id order`() {
        val folders = assembleFolders(
            folders = listOf(
                FolderEntity(id = 1L, name = "First created"),
                FolderEntity(id = 2L, name = "Second created"),
            ),
            members = listOf(
                memberEntity(folderId = 1L, position = 0, activityClass = "One"),
                memberEntity(folderId = 2L, position = 0, activityClass = "Two"),
            ),
            slots = listOf(
                folderSlot(folderId = 2L, position = 0),
                appSlot(position = 1),
                folderSlot(folderId = 1L, position = 2),
            ),
        )

        assertEquals(listOf(2L, 1L), folders.map { it.id })
        assertEquals(listOf("Second created", "First created"), folders.map { it.name })
    }

    @Test
    fun `a folder without a favourite slot is appended after placed folders by id`() {
        val folders = assembleFolders(
            folders = listOf(
                FolderEntity(id = 9L, name = "Orphan later"),
                FolderEntity(id = 3L, name = "Placed"),
                FolderEntity(id = 5L, name = "Orphan earlier"),
            ),
            members = listOf(
                memberEntity(folderId = 9L, position = 0, activityClass = "Nine"),
                memberEntity(folderId = 3L, position = 0, activityClass = "Three"),
                memberEntity(folderId = 5L, position = 0, activityClass = "Five"),
            ),
            slots = listOf(folderSlot(folderId = 3L, position = 0)),
        )

        assertEquals(listOf(3L, 5L, 9L), folders.map { it.id })
    }

    @Test
    fun `members and slots for unknown folders are ignored`() {
        val folders = assembleFolders(
            folders = listOf(FolderEntity(id = 1L, name = "Known")),
            members = listOf(
                memberEntity(folderId = 1L, position = 0, activityClass = "One"),
                memberEntity(folderId = 99L, position = 0, activityClass = "Ghost"),
            ),
            slots = listOf(
                folderSlot(folderId = 99L, position = 0),
                folderSlot(folderId = 1L, position = 1),
            ),
        )

        assertEquals(listOf(1L), folders.map { it.id })
        assertEquals(1, folders.single().members.size)
    }

    @Test
    fun `shortcut members keep their profile and order beside apps`() {
        val folders = assembleFolders(
            folders = listOf(FolderEntity(id = 1L, name = "Mixed")),
            members = listOf(
                FolderMemberEntity(
                    folderId = 1L,
                    position = 1,
                    identity = "shortcut-identity",
                    kind = KIND_SHORTCUT,
                    packageName = "dev.example",
                    activityClass = null,
                    shortcutId = "dial",
                    profile = PROFILE_WORK,
                ),
                memberEntity(folderId = 1L, position = 0, activityClass = "One"),
            ),
            slots = listOf(folderSlot(folderId = 1L, position = 0)),
        )

        assertEquals(
            listOf(
                FolderMember.App(AppKey("dev.example", "One", ProfileKind.Personal)),
                FolderMember.Shortcut(ShortcutKey("dev.example", "dial", ProfileKind.Work)),
            ),
            folders.single().members,
        )
    }

    @Test
    fun `equal member positions keep the incoming row order`() {
        val folders = assembleFolders(
            folders = listOf(FolderEntity(id = 1L, name = "Tied")),
            members = listOf(
                memberEntity(folderId = 1L, position = 0, activityClass = "First"),
                memberEntity(folderId = 1L, position = 0, activityClass = "Second"),
                memberEntity(folderId = 1L, position = -1, activityClass = "Before"),
            ),
            slots = listOf(folderSlot(folderId = 1L, position = 0)),
        )

        assertEquals(
            listOf("Before", "First", "Second"),
            folders.single().members.map { (it as FolderMember.App).key.activityClass },
        )
    }

    @Test
    fun `no folders assembles to no folders`() {
        assertEquals(emptyList<Folder>(), assembleFolders(emptyList(), emptyList(), emptyList()))
        assertEquals(
            emptyList<Folder>(),
            assembleFolders(emptyList(), listOf(memberEntity(1L, 0, "One")), listOf(folderSlot(1L, 0))),
        )
    }

    private fun memberEntity(folderId: Long, position: Int, activityClass: String) = FolderMemberEntity(
        folderId = folderId,
        position = position,
        identity = "identity-$folderId-$activityClass",
        kind = KIND_APP,
        packageName = "dev.example",
        activityClass = activityClass,
        shortcutId = null,
        profile = PROFILE_PERSONAL,
    )

    private fun appSlot(position: Int) = FavouriteSlotEntity(
        identity = "app-identity",
        position = position,
        kind = KIND_APP,
        packageName = "dev.example",
        activityClass = "One",
        shortcutId = null,
        profile = PROFILE_PERSONAL,
        folderId = null,
    )
}
