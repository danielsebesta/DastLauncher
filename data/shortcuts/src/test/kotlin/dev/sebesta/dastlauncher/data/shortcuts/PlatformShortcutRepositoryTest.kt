package dev.sebesta.dastlauncher.data.shortcuts

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlatformShortcutRepositoryTest {
    private val platform = FakePlatform()

    @Test
    fun aReadIsKeptSoTheNextOpenNeedsNoWait() = runTest {
        val repository = repository()
        platform.shortcuts = listOf(shortcut("a"))

        assertNull(repository.cached(app()))
        assertEquals(listOf(shortcut("a")), repository.load(app()))

        assertEquals(listOf(shortcut("a")), repository.cached(app()))
        assertEquals(1, platform.queries)
    }

    @Test
    fun theSystemReportingAChangeDropsThatPackagesShortcuts() = runTest {
        val repository = repository()
        platform.shortcuts = listOf(shortcut("a"))
        repository.load(app())
        repository.load(app(packageName = "other"))

        platform.changed("com.example")

        assertNull(repository.cached(app()))
        assertNotNull(repository.cached(app(packageName = "other")))
    }

    @Test
    fun privateSpaceShortcutsAreNeverKept() = runTest {
        val repository = repository()
        platform.shortcuts = listOf(shortcut("a"))
        val private = app(profile = ProfileKind.Private)

        assertEquals(listOf(shortcut("a")), repository.load(private))

        assertNull(repository.cached(private))
    }

    @Test
    fun withoutTheHomeRoleNoPlatformCallIsMade() = runTest {
        val repository = repository()
        platform.host = false

        assertFalse(repository.isHost())
        assertEquals(emptyList<AppShortcut>(), repository.load(app()))
        assertEquals(emptyList<AppShortcut>(), repository.cached(app()))
        assertEquals(0, platform.queries)
    }

    @Test
    fun startingGoesToThePlatformWithTheEntrysProfile() = runTest {
        val repository = repository()
        assertTrue(repository.start(app().id, "a"))

        assertEquals(listOf(app().id to "a"), platform.started)
    }

    private fun TestScope.repository() = PlatformShortcutRepository(platform, StandardTestDispatcher(testScheduler))

    private fun app(packageName: String = "com.example", profile: ProfileKind = ProfileKind.Personal) = AppEntry(
        id = AppEntryId(packageName, "$packageName.Main", profileSerial = 0),
        label = "Example",
        profileKind = profile,
        section = "E",
    )

    private fun shortcut(id: String) = AppShortcut(
        id = id,
        shortLabel = id,
        longLabel = "",
        rank = 0,
        isManifest = true,
        isDynamic = false,
        isEnabled = true,
        isPinned = false,
    )

    private class FakePlatform : ShortcutPlatform {
        var host = true
        var shortcuts: List<AppShortcut> = emptyList()
        var queries = 0
        val started = mutableListOf<Pair<AppEntryId, String>>()
        private var listener: (String) -> Unit = {}

        override fun isHost() = host

        override fun query(app: AppEntryId): List<AppShortcut> {
            queries++
            return shortcuts
        }

        override fun start(app: AppEntryId, shortcutId: String): Boolean {
            started += app to shortcutId
            return true
        }

        override fun onShortcutsChanged(listener: (packageName: String) -> Unit) {
            this.listener = listener
        }

        fun changed(packageName: String) = listener(packageName)
    }
}
