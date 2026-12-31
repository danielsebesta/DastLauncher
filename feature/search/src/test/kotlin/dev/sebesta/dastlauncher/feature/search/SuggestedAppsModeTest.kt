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
import dev.sebesta.dastlauncher.data.search.apps.usageKey
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SuggestedAppsModeTest {
    private fun app(label: String, hidden: HiddenLevel = HiddenLevel.Shown) = AppEntry(
        id = AppEntryId("com.example.${label.lowercase()}", "Main", 0),
        label = label,
        profileKind = ProfileKind.Personal,
        section = label.take(1),
        hiddenLevel = hidden,
    )

    private fun indexOf(vararg apps: AppEntry) = AppIndex(
        status = AppIndexStatus.Ready,
        sections = listOf(AppSection("A", apps.toList())),
        profiles = emptyList(),
        canPauseProfiles = true,
        privateSpace = null,
    )

    @Test
    fun `apps hidden by the user or by a mode are not suggested`() = runBlocking {
        val game = app("Game")
        val mail = app("Mail")
        val secret = app("Secret", HiddenLevel.SearchOnly)
        val usage = InMemoryUsageStore(clock = { 0L })
        usage.recordOpen(game.usageKey()!!)
        usage.recordOpen(mail.usageKey()!!)
        usage.recordOpen(secret.usageKey()!!)
        val mode = LauncherMode(
            id = "work",
            name = "Work",
            hidden = listOf(ModeEntry("com.example.game", "Main", ProfileKind.Personal)),
        )
        val suggested = SuggestedApps(usage).from(indexOf(game, mail, secret).offeredApps(mode))
        assertEquals(listOf("Mail"), suggested.map { it.label })
    }

    @Test
    fun `without a mode suggestions are unchanged`() = runBlocking {
        val game = app("Game")
        val usage = InMemoryUsageStore(clock = { 0L })
        usage.recordOpen(game.usageKey()!!)
        val suggested = SuggestedApps(usage).from(indexOf(game).offeredApps(mode = null))
        assertEquals(listOf("Game"), suggested.map { it.label })
    }
}
