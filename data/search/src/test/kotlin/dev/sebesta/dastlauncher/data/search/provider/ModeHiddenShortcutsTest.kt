package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.shortcuts.ShortcutRecord
import dev.sebesta.dastlauncher.data.search.shortcuts.ShortcutSource
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.usage.InMemoryUsageStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** A mode-hidden app's shortcuts name the app in their row, so they leave search with the app. */
@OptIn(ExperimentalCoroutinesApi::class)
class ModeHiddenShortcutsTest {
    private val game = app("Game", "com.example.game")
    private val mail = app("Mail", "com.example.mail")
    private val index = MutableStateFlow(
        AppIndex(
            status = AppIndexStatus.Ready,
            sections = listOf(AppSection("A", listOf(game, mail))),
            profiles = emptyList(),
            canPauseProfiles = true,
            privateSpace = null,
        ),
    )
    private val activeMode = MutableStateFlow<LauncherMode?>(null)
    private val shortcuts = object : ShortcutSource {
        override fun isHost(): Boolean = true

        override fun read(packageName: String, profileSerial: Long): List<ShortcutRecord> = when (packageName) {
            "com.example.game" -> listOf(ShortcutRecord("play", "Play level", null))
            "com.example.mail" -> listOf(ShortcutRecord("compose", "Compose", null))
            else -> emptyList()
        }
    }

    private fun TestScope.provider() = ShortcutsProvider(
        index,
        shortcuts,
        EntryProviderFactory(InMemoryUsageStore(), withTransliteration, Dispatchers.Unconfined),
        backgroundScope,
        activeMode,
    )

    @Test
    fun `without a mode every shortcut is found`() = runTest {
        assertEquals(listOf("Play level"), provider().titles("play"))
    }

    @Test
    fun `a mode hidden app's shortcuts are not found, other apps stay`() = runTest {
        activeMode.value = LauncherMode(
            id = "work",
            name = "Work",
            hidden = listOf(ModeEntry("com.example.game", "Main", ProfileKind.Personal)),
        )
        assertTrue(provider().titles("play").isEmpty())
        assertEquals(listOf("Compose"), provider().titles("comp"))
    }

    @Test
    fun `turning the mode off brings the shortcuts back`() = runTest {
        val provider = provider()
        activeMode.value = LauncherMode(
            id = "work",
            name = "Work",
            hidden = listOf(ModeEntry("com.example.game", "Main", ProfileKind.Personal)),
        )
        assertTrue(provider.titles("play").isEmpty())
        activeMode.value = null
        // Search collects continuously, so it sees the re-emitted entries;
        // the shared flow first replays the previous list to a new collector.
        val back = provider.search(SearchQuery("play", withTransliteration))
            .first { it.isNotEmpty() }
            .map { (it as EntryResult).entry.title }
        assertEquals(listOf("Play level"), back)
    }

    private fun app(label: String, packageName: String) = AppEntry(
        id = AppEntryId(packageName, "Main", 0),
        label = label,
        profileKind = ProfileKind.Personal,
        section = label.take(1),
    )

    private suspend fun ShortcutsProvider.titles(text: String): List<String> =
        search(SearchQuery(text, withTransliteration)).first()
            .map { (it as EntryResult).entry.title }
}
