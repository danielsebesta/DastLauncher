package dev.sebesta.dastlauncher.data.search.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind

class AppStandingsTest {
    private fun app(name: String, profile: ProfileKind = ProfileKind.Personal) = AppEntry(
        id = AppEntryId("com.example.$name", "Main", profileSerial = 0),
        label = name,
        profileKind = profile,
        section = "A",
    )

    private fun key(name: String, profile: LibraryProfileKind = LibraryProfileKind.Personal) =
        AppKey("com.example.$name", "Main", profile)

    @Test
    fun `favourites are the apps on home and in its folders, each in its own profile`() = runTest {
        val standings = appStandings(
            history = flowOf(emptyList()),
            favourites = flowOf(listOf(FavouriteItem.App(key("mail")), FavouriteItem.Folder(1))),
            folders = flowOf(listOf(Folder(1, "Travel", listOf(FolderMember.App(key("maps")))))),
        ).first()

        assertTrue(standings.isFavourite(app("mail")))
        assertTrue(standings.isFavourite(app("maps")))
        assertFalse(standings.isFavourite(app("mail", ProfileKind.Work)))
        assertFalse(standings.isFavourite(app("chat")))
    }

    @Test
    fun `the score is the launch history of the app in its own profile`() = runTest {
        val standings = appStandings(
            history = flowOf(
                listOf(
                    LaunchHistoryEntry(key("mail"), score = 4.5, lastLaunchedMillis = 1),
                    LaunchHistoryEntry(key("mail", LibraryProfileKind.Work), score = 2.0, lastLaunchedMillis = 1),
                ),
            ),
            favourites = flowOf(emptyList()),
            folders = flowOf(emptyList()),
        ).first()

        assertEquals(4.5, standings.launchScoreOf(app("mail")), 0.0)
        assertEquals(2.0, standings.launchScoreOf(app("mail", ProfileKind.Work)), 0.0)
        assertEquals(0.0, standings.launchScoreOf(app("mail", ProfileKind.Private)), 0.0)
        assertFalse(standings.isFavourite(app("mail", ProfileKind.Private)))
        assertFalse(standings.toString().contains("mail"))
    }
}
