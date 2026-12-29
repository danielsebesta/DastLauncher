package dev.sebesta.dastlauncher.core.ui.modes

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.toModeEntryOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ModePreviewSourceTest {
    private val chat = app("chat")
    private val mail = app("mail")
    private val work = LauncherMode("work", "Work")

    @Test
    fun usesSavedOrderWhenTheModeHasNoFavouritesAndMatchesRenamedActivities() {
        val source = source(listOf(chat, mail))
        assertEquals(listOf(mail, chat), source.rows(work).favourites)
        val mode = work.copy(favourites = listOf(ModeEntry("chat", ".Old", ProfileKind.Personal)))
        assertEquals(listOf(chat), source.rows(mode).favourites)
        assertEquals(listOf(mail, chat), source.rows(work).favourites)
    }

    @Test
    fun hiddenPausedPrivateAndArchivedAppsAreNeverShown() {
        val entries = listOf(
            mail,
            chat,
            app("hidden").copy(hiddenLevel = HiddenLevel.Never),
            app("search").copy(hiddenLevel = HiddenLevel.SearchOnly),
            app("private").copy(profileKind = ProfileKind.Private),
            app("paused").copy(profileKind = ProfileKind.Work, isProfilePaused = true),
            app("archive").copy(isArchived = true),
        )
        val mode = work.copy(
            favourites = entries.map { ModeEntry(it.id.packageName, ".Main", it.profileKind) },
            hidden = listOfNotNull(chat.toModeEntryOrNull()),
        )
        val source = source(entries)
        val rows = source.rows(mode)
        assertEquals(listOf(mail), rows.favourites)
        assertEquals(listOf(mail), rows.apps)
        assertFalse("mail" in source.toString())
    }

    private fun source(entries: List<AppEntry>) = ModePreviewSource(
        entries,
        listOfNotNull(mail.toModeEntryOrNull(), chat.toModeEntryOrNull()),
        showLabels = true,
        dimPercent = 25,
    )

    private fun app(pkg: String) = AppEntry(AppEntryId(pkg, ".Main", 0), pkg, ProfileKind.Personal, "A")
}
