package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class DastLauncherSectionTest {
    private fun app(label: String, isSelf: Boolean = false): AppEntry =
        PreviewData.entry(label, label.first().toString()).copy(isSelf = isSelf)

    @Test
    fun theSectionKeepsTheNewestFirstOrderAndCapsTheRowsAtFive() {
        val apps = (1..7).map { app("App$it") }

        val section = dastLauncherSection(apps)

        assertEquals(DASTLAUNCHER_SECTION_RECENT_MAX, section.recentApps.size)
        assertEquals(apps.take(DASTLAUNCHER_SECTION_RECENT_MAX), section.recentApps)
    }

    @Test
    fun theOwnEntryNeverAppearsSoSettingsIsNotInTheRecentlyInstalledRows() {
        val own = app("DastLauncher", isSelf = true)
        val other = app("Other")

        assertEquals(listOf(other), dastLauncherSection(listOf(own, other)).recentApps)
        assertEquals(emptyList<AppEntry>(), dastLauncherSection(listOf(own)).recentApps)
    }

    @Test
    fun itemCountIsTheHeaderPlusTheOptionalCaptionAndRowsPlusTheSettingsRow() {
        assertEquals(2, DastLauncherSection(emptyList()).itemCount)
        assertEquals(1 + 1 + 3 + 1, dastLauncherSection(List(3) { app("A$it") }).itemCount)
        // More eligible apps than the cap still take the capped number of items.
        assertEquals(
            1 + 1 + DASTLAUNCHER_SECTION_RECENT_MAX + 1,
            dastLauncherSection(
                List(9) {
                    app("B$it")
                },
            ).itemCount,
        )
    }
}
