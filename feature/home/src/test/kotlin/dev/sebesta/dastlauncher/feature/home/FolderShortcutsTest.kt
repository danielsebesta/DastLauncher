package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

class FolderShortcutsTest {
    @Test
    fun `the shortcuts of every folder are found by their row key`() {
        val shortcut = PreviewData.previewShortcut
        val app = PreviewData.favourites.first()
        val favourites = listOf(
            HomeFavourite.App(app),
            HomeFavourite.Shortcut(shortcut.copy(key = shortcut.key.copy(shortcutId = "outside"))),
            HomeFavourite.Folder(1, "Shopping", listOf(HomeFolderMember.App(app), HomeFolderMember.Shortcut(shortcut))),
        )

        assertEquals(mapOf(shortcut.stableKey to shortcut), favourites.folderShortcuts())
    }
}
