package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ModesNavigationTest {
    @Test
    fun `a list search result plates itself`() {
        assertEquals(
            SearchableSetting.ModesAutomatic,
            ModesNavigation.highlightFor(SearchableSetting.ModesAutomatic, hasModes = false, editing = false),
        )
        assertEquals(
            SearchableSetting.ModeAdd,
            ModesNavigation.highlightFor(SearchableSetting.ModeAdd, hasModes = true, editing = false),
        )
    }

    @Test
    fun `an editor search result plates Add mode when no mode exists yet`() {
        assertEquals(
            SearchableSetting.ModeAdd,
            ModesNavigation.highlightFor(SearchableSetting.ModeSchedule, hasModes = false, editing = false),
        )
        assertEquals(
            SearchableSetting.ModeAdd,
            ModesNavigation.highlightFor(SearchableSetting.ModeNfc, hasModes = false, editing = false),
        )
    }

    @Test
    fun `an editor search result plates its row while editing and nothing on the list`() {
        assertEquals(
            SearchableSetting.ModeWallpaper,
            ModesNavigation.highlightFor(SearchableSetting.ModeWallpaper, hasModes = true, editing = true),
        )
        assertNull(
            ModesNavigation.highlightFor(SearchableSetting.ModeWallpaper, hasModes = true, editing = false),
        )
        assertNull(ModesNavigation.highlightFor(null, hasModes = true, editing = false))
    }

    @Test
    fun `the root summary says pinned, then active, then automatic`() {
        val work = LauncherMode(id = "work", name = "Work")
        assertEquals(
            ModesRootSummary.Automatic,
            ModesNavigation.rootSummary(ModesUiState()),
        )
        assertEquals(
            ModesRootSummary.Active("Work"),
            ModesNavigation.rootSummary(
                ModesUiState(modes = listOf(work), active = ActiveMode(work, ModeActivation.Schedule)),
            ),
        )
        assertEquals(
            ModesRootSummary.Pinned("Work"),
            ModesNavigation.rootSummary(
                ModesUiState(
                    modes = listOf(work),
                    manualModeId = "work",
                    active = ActiveMode(work, ModeActivation.Manual),
                ),
            ),
        )
        // A dangling pin reads as automatic, never as a name the phone does not have.
        assertEquals(
            ModesRootSummary.Automatic,
            ModesNavigation.rootSummary(ModesUiState(modes = listOf(work), manualModeId = "gone")),
        )
    }

    @Test
    fun `a picker cannot hand the editor a private entry`() {
        val draft = LauncherMode(
            id = "work",
            name = "Work ",
            favourites = listOf(
                ModeEntry("com.example.mail", ".Main", ProfileKind.Personal),
                ModeEntry("com.example.secret", ".Main", ProfileKind.Private),
                ModeEntry("com.example.mail", ".Main", ProfileKind.Personal),
                ModeEntry("", ".Main", ProfileKind.Work),
            ),
            hidden = listOf(ModeEntry("com.example.secret", ".Main", ProfileKind.Private)),
            wallpaperRef = " ",
            nfcTagId = "",
        )
        val clean = ModesNavigation.sanitiseDraft(draft)
        assertEquals(
            listOf(ModeEntry("com.example.mail", ".Main", ProfileKind.Personal)),
            clean.favourites,
        )
        assertEquals(emptyList<ModeEntry>(), clean.hidden)
        assertNull(clean.wallpaperRef)
        assertNull(clean.nfcTagId)
        // The name is left as typed; trimming is Save's job.
        assertEquals("Work ", clean.name)
    }
}
