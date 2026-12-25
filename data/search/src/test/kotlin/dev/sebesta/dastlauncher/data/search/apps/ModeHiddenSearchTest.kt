package dev.sebesta.dastlauncher.data.search.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime
import dev.sebesta.dastlauncher.core.model.HiddenLevel as ModelHiddenLevel
import dev.sebesta.dastlauncher.data.search.HiddenLevel as SearchHiddenLevel

class ModeHiddenSearchTest {
    private fun app(
        label: String,
        profile: ProfileKind = ProfileKind.Personal,
        hidden: ModelHiddenLevel = ModelHiddenLevel.Shown,
    ) = AppEntry(
        id = AppEntryId("com.example.${label.lowercase()}", "Main", if (profile == ProfileKind.Personal) 0 else 10),
        label = label,
        profileKind = profile,
        section = label.take(1),
        hiddenLevel = hidden,
    )

    private fun index(vararg apps: AppEntry, privateSpace: PrivateSpace? = null) = AppIndex(
        status = AppIndexStatus.Ready,
        sections = listOf(AppSection("A", apps.toList())),
        profiles = emptyList(),
        canPauseProfiles = true,
        privateSpace = privateSpace,
    )

    private fun entry(label: String, profile: ProfileKind = ProfileKind.Personal) =
        ModeEntry("com.example.${label.lowercase()}", "Main", profile)

    private fun mode(hidden: List<ModeEntry>) = LauncherMode(id = "work", name = "Work", hidden = hidden)

    @Test
    fun `a mode hidden app becomes never, others keep their level`() {
        val entries = index(
            app("Game"),
            app("Maps"),
            app("Mail", hidden = ModelHiddenLevel.SearchOnly),
        ).toSearchEntries(mode(listOf(entry("Game"))))
        assertEquals(
            listOf(SearchHiddenLevel.Never, SearchHiddenLevel.Everywhere, SearchHiddenLevel.SearchOnly),
            entries.map { it.hidden },
        )
    }

    @Test
    fun `a search only app the mode hides becomes never, not search only`() {
        val entries = index(app("Game", hidden = ModelHiddenLevel.SearchOnly))
            .toSearchEntries(mode(listOf(entry("Game"))))
        assertEquals(listOf(SearchHiddenLevel.Never), entries.map { it.hidden })
    }

    @Test
    fun `no mode changes nothing and a user hidden app is never unhidden`() {
        val built = index(app("Game"), app("Gone", hidden = ModelHiddenLevel.Never))
        assertEquals(
            listOf(SearchHiddenLevel.Everywhere, SearchHiddenLevel.Never),
            built.toSearchEntries(null).map { it.hidden },
        )
        assertEquals(
            listOf(SearchHiddenLevel.Everywhere, SearchHiddenLevel.Never),
            built.toSearchEntries(mode(emptyList())).map { it.hidden },
        )
    }

    @Test
    fun `only the named profile is hidden`() {
        val entries = index(
            app("Mail"),
            app("Mail", ProfileKind.Work),
            app("Mail", ProfileKind.Clone),
        ).toSearchEntries(mode(listOf(entry("Mail", ProfileKind.Work))))
        assertEquals(
            listOf(SearchHiddenLevel.Everywhere, SearchHiddenLevel.Never, SearchHiddenLevel.Never),
            entries.map { it.hidden },
        )
    }

    @Test
    fun `a poisoned mode cannot hide or name a private app`() {
        val secret = app("Vault", ProfileKind.Private)
        val built = index(
            app("Maps"),
            privateSpace = PrivateSpace(20, false, null, listOf(secret)),
        )
        val poisoned = mode(
            listOf(entry("Vault", ProfileKind.Private), entry("Vault", ProfileKind.Personal)),
        )
        val entries = built.toSearchEntries(poisoned)
        assertEquals(listOf("Maps", "Vault"), entries.map { it.title })
        assertEquals(
            listOf(SearchHiddenLevel.Everywhere, SearchHiddenLevel.Everywhere),
            entries.map { it.hidden },
        )
        assertNull(entries.last().usageKey)
    }

    @Test
    fun `the manual pin beats the schedule and automatic follows it`() = runBlocking {
        val scheduled = LauncherMode(
            id = "day",
            name = "Day",
            schedule = ModeSchedule(days = setOf(1), startMinute = 9 * 60, endMinute = 17 * 60),
        )
        val pinned = LauncherMode(id = "pin", name = "Pin")
        val mondayTen = { LocalDateTime.of(2026, 12, 14, 10, 0) }
        val dndOff = flowOf(false)
        assertEquals(
            "pin",
            activeModeForSearch(flowOf(listOf(scheduled, pinned)), flowOf("pin"), dndOff, mondayTen).first()?.id,
        )
        assertEquals(
            "day",
            activeModeForSearch(flowOf(listOf(scheduled, pinned)), flowOf(null), dndOff, mondayTen).first()?.id,
        )
        assertEquals(
            "day",
            activeModeForSearch(flowOf(listOf(scheduled)), flowOf("gone"), dndOff, mondayTen).first()?.id,
        )
        val mondayEvening = { LocalDateTime.of(2026, 12, 14, 20, 0) }
        assertNull(activeModeForSearch(flowOf(listOf(scheduled)), flowOf(null), dndOff, mondayEvening).first())
    }

    @Test
    fun `search follows the mode that do not disturb turned on`() = runBlocking {
        val quiet = LauncherMode(id = "quiet", name = "Quiet", followsDoNotDisturb = true)

        assertEquals("quiet", activeModeForSearch(flowOf(listOf(quiet)), flowOf(null), flowOf(true)).first()?.id)
        assertNull(activeModeForSearch(flowOf(listOf(quiet)), flowOf(null), flowOf(false)).first())
    }
}
