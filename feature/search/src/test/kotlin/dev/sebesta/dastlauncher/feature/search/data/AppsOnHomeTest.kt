package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Test

class AppsOnHomeTest {
    private val mail = AppKey("com.example.mail", "Main", ProfileKind.Personal)
    private val game = AppKey("com.example.game", "Main", ProfileKind.Personal)

    @Test
    fun `apps in a folder count as favorites too`() {
        val folder = Folder(id = 1, name = "Games", members = listOf(FolderMember.App(game)))

        val keys = appsOnHome(listOf(FavouriteItem.App(mail), FavouriteItem.Folder(1)), listOf(folder))

        assertEquals(setOf(mail, game), keys)
    }
}
