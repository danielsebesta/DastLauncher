package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.compose.runtime.saveable.SaverScope
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Test

class LauncherModeSaverTest {
    private fun roundTrip(mode: LauncherMode?): LauncherMode? {
        val saved = with(LauncherModeSaver) { SaverScope { true }.save(mode) }
        return saved?.let(LauncherModeSaver::restore)
    }

    @Test
    fun everyPartOfADraftComesBack() {
        val mode = LauncherMode(
            id = "1",
            name = "",
            favourites = listOf(
                ModeEntry("com.maps", "com.maps.Main", ProfileKind.Personal),
                ModeEntry("com.maps", "com.maps.Main", ProfileKind.Work),
            ),
            hidden = listOf(ModeEntry("com.mail", "com.mail.Main", ProfileKind.Personal)),
            wallpaperRef = "content://media/1",
            schedule = ModeSchedule(setOf(1, 7), startMinute = 0, endMinute = 540),
            nfcTagId = "04:A1",
            followsDoNotDisturb = true,
            monochrome = true,
        )

        assertEquals(mode, roundTrip(mode))
    }

    @Test
    fun anEmptyDraftAndNoDraftStayApart() {
        val empty = LauncherMode(id = "2", name = "")

        assertEquals(empty, roundTrip(empty))
        assertEquals(null, roundTrip(null))
    }
}
