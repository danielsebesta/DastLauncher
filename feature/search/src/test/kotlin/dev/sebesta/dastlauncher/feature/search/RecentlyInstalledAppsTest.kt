package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.launchHistoryKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentlyInstalledAppsTest {
    private val recent = RecentlyInstalledApps { NOW }

    private fun app(
        label: String,
        installedHoursAgo: Long,
        profile: ProfileKind = ProfileKind.Personal,
        hidden: HiddenLevel = HiddenLevel.Shown,
    ) = AppEntry(
        id = AppEntryId("com.example.${label.lowercase()}", "Main", if (profile == ProfileKind.Personal) 0 else 10),
        label = label,
        profileKind = profile,
        section = label.take(1),
        hiddenLevel = hidden,
        firstInstallTimeMillis = NOW - installedHoursAgo * HOUR,
    )

    private fun indexOf(vararg apps: AppEntry) = AppIndex(
        status = AppIndexStatus.Ready,
        sections = listOf(AppSection("A", apps.toList())),
        profiles = emptyList(),
        canPauseProfiles = true,
        privateSpace = null,
    )

    private fun labels(vararg apps: AppEntry, mode: LauncherMode? = null, activity: AppActivity = AppActivity()) =
        recent.from(indexOf(*apps).offeredApps(mode), activity).map { it.label }

    @Test
    fun `the newest install comes first`() {
        val maps = app("Maps", installedHoursAgo = 30)
        val chat = app("Chat", installedHoursAgo = 2)
        val notes = app("Notes", installedHoursAgo = 100)

        assertEquals(listOf("Chat", "Maps", "Notes"), labels(maps, chat, notes))
    }

    @Test
    fun `only the first install time counts, so an old app that was just updated stays out`() {
        val updatedToday = app("Bank", installedHoursAgo = 24 * 300)

        assertTrue(labels(updatedToday).isEmpty())
    }

    @Test
    fun `an install older than the window is left out`() {
        val windowHours = RECENTLY_INSTALLED_WINDOW_MILLIS / HOUR
        val inside = app("Inside", installedHoursAgo = windowHours - 1)
        val outside = app("Outside", installedHoursAgo = windowHours + 1)

        assertEquals(listOf("Inside"), labels(inside, outside))
    }

    @Test
    fun `at most the limit is shown`() {
        val apps = (1..RECENTLY_INSTALLED_MAX + 3).map { app("App$it", installedHoursAgo = it.toLong()) }

        assertEquals(RECENTLY_INSTALLED_MAX, labels(*apps.toTypedArray()).size)
        assertEquals("App1", labels(*apps.toTypedArray()).first())
    }

    @Test
    fun `DastLauncher itself, system apps and hidden apps are left out`() {
        val self = app("Dast", 1).copy(isSelf = true)
        val system = app("Gallery", 1).copy(isSystemApp = true)
        val updatedSystem = app("Chrome", 1).copy(isSystemApp = true, isUpdatedSystemApp = true)
        val searchOnly = app("Secret", 1, hidden = HiddenLevel.SearchOnly)
        val never = app("Vault", 1, hidden = HiddenLevel.Never)
        val shown = app("Chat", 1)

        assertEquals(listOf("Chat"), labels(self, system, updatedSystem, searchOnly, never, shown))
    }

    @Test
    fun `private space, suspended and paused apps are left out, work apps stay`() {
        val private = app("Vault", 1, profile = ProfileKind.Private)
        val suspended = app("Game", 1).copy(isSuspended = true)
        val paused = app("Mail", 1, profile = ProfileKind.Work).copy(isProfilePaused = true)
        val work = app("Docs", 2, profile = ProfileKind.Work)

        assertEquals(listOf("Docs"), labels(private, suspended, paused, work))
    }

    @Test
    fun `an app without a known install time is left out`() {
        val unknown = app("Vault", installedHoursAgo = 1).copy(firstInstallTimeMillis = 0)

        assertTrue(labels(unknown).isEmpty())
    }

    @Test
    fun `an app the active mode hides is left out`() {
        val game = app("Game", 1)
        val chat = app("Chat", 2)
        val mode = LauncherMode(
            id = "work",
            name = "Work",
            hidden = listOf(ModeEntry("com.example.game", "Main", ProfileKind.Personal)),
        )

        assertEquals(listOf("Chat"), labels(game, chat, mode = mode))
    }

    @Test
    fun `an app leaves the section once it was opened`() {
        val chat = app("Chat", 1)
        val maps = app("Maps", 2)
        val opened = AppActivity(openedMillis = mapOf(launchHistoryKey(chat.id, chat.profileKind)!! to NOW))

        assertEquals(listOf("Maps"), labels(chat, maps, activity = opened))
    }

    @Test
    fun `an install time in the future is ignored`() {
        val skewed = app("Clock", installedHoursAgo = -5)

        assertTrue(labels(skewed).isEmpty())
    }

    @Test
    fun `an app added to the index appears and a removed one disappears`() {
        val chat = app("Chat", 1)
        val maps = app("Maps", 3)

        assertEquals(listOf("Chat", "Maps"), labels(chat, maps))
        assertEquals(listOf("Maps"), labels(maps))
    }

    private companion object {
        const val NOW = 1_800_000_000_000L
        const val HOUR = 3_600_000L
    }
}
