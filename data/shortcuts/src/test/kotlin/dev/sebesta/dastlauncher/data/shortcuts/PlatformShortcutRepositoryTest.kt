package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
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

    @Test
    fun anIconReadOnceIsKeptForTheSameShortcutProfileAndSize() = runTest {
        val repository = repository()

        repository.icon(app(), "a", sizePx = 96)
        repository.icon(app(), "a", sizePx = 96)
        repository.icon(app(), "b", sizePx = 96)
        repository.icon(app(), "a", sizePx = 120)

        assertEquals(listOf("a" to 96, "b" to 96, "a" to 120), platform.iconReads)
    }

    @Test
    fun aChangeReportDropsThatPackagesIcons() = runTest {
        val repository = repository()
        repository.icon(app(), "a", sizePx = 96)

        platform.changed("com.example")
        repository.icon(app(), "a", sizePx = 96)

        assertEquals(2, platform.iconReads.size)
    }

    @Test
    fun privateSpaceIconsAreNeverKept() = runTest {
        val repository = repository()
        val private = app(profile = ProfileKind.Private)

        repository.icon(private, "a", sizePx = 96)
        repository.icon(private, "a", sizePx = 96)

        assertEquals(2, platform.iconReads.size)
    }

    @Test
    fun withoutTheHomeRoleNoIconIsAskedFor() = runTest {
        val repository = repository()
        platform.host = false

        assertNull(repository.icon(app(), "a", sizePx = 96))
        assertEquals(0, platform.iconReads.size)
    }

    @Test
    fun aSymbolIsReadOnlyForTheHomeAppAndARunningProfile() = runTest {
        val repository = repository()
        repository.symbol(app(), "a")
        repository.symbol(app().copy(isProfilePaused = true), "b")
        platform.host = false
        repository.symbol(app(), "c")

        assertEquals(listOf("a"), platform.symbolReads)
    }

    @Test
    fun aPausedProfileReadsAsEmptyAndItsCachedRowsLeave() = runTest {
        val repository = repository()
        platform.shortcuts = listOf(shortcut("a"))
        repository.load(app())
        repository.icon(app(), "a", sizePx = 96)

        val paused = app().copy(isProfilePaused = true)
        assertEquals(emptyList<AppShortcut>(), repository.cached(paused))
        assertEquals(emptyList<AppShortcut>(), repository.load(paused))
        assertNull(repository.icon(paused, "a", sizePx = 96))

        platform.shortcuts = listOf(shortcut("b"))
        assertEquals(listOf(shortcut("b")), repository.load(app()))
        assertEquals(2, platform.queries)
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

    @Test
    fun checkingPinAvailabilityWithoutTheHomeRoleMakesNoPlatformCall() = runTest {
        val repository = repository()
        platform.host = false

        assertFalse(repository.canPin(app().id, "a"))
        assertEquals(0, platform.pinChecks.size)
    }

    @Test
    fun checkingAnAvailableShortcutForPinningKeepsTheCachedList() = runTest {
        val repository = repository()
        platform.shortcuts = listOf(shortcut("a"))
        repository.load(app())

        assertTrue(repository.canPin(app().id, "a"))
        assertEquals(listOf(app().id to "a"), platform.pinChecks)
        assertEquals(listOf(shortcut("a")), repository.cached(app()))
    }

    @Test
    fun anUnavailableShortcutCannotBePinned() = runTest {
        val repository = repository()
        platform.shortcuts = listOf(shortcut("a"))
        repository.load(app())
        platform.shortcutAvailable = false

        assertFalse(repository.canPin(app().id, "a"))

        assertEquals(listOf(shortcut("a")), repository.cached(app()))
    }

    @Test
    fun thePinnedSetIsReportedWholeAndDropsTheCache() = runTest {
        val repository = repository()
        platform.shortcuts = listOf(shortcut("a"))
        repository.load(app())

        repository.reportPinnedSet(app().id, listOf("a", "b"))

        assertEquals(listOf(app().id to listOf("a", "b")), platform.pinnedSets)
        assertNull(repository.cached(app()))
    }

    @Test
    fun withoutTheHomeRoleNoPinnedSetIsReported() = runTest {
        val repository = repository()
        platform.host = false

        repository.reportPinnedSet(app().id, listOf("a"))

        assertEquals(0, platform.pinnedSets.size)
    }

    private class FakePlatform : ShortcutPlatform {
        var host = true
        var shortcuts: List<AppShortcut> = emptyList()
        var queries = 0
        var shortcutAvailable = true
        val started = mutableListOf<Pair<AppEntryId, String>>()
        val symbolReads = mutableListOf<String>()
        val iconReads = mutableListOf<Pair<String, Int>>()
        val pinChecks = mutableListOf<Pair<AppEntryId, String>>()
        val pinnedSets = mutableListOf<Pair<AppEntryId, List<String>>>()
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

        override fun canPin(app: AppEntryId, shortcutId: String): Boolean {
            pinChecks += app to shortcutId
            return shortcutAvailable
        }

        override fun reportPinnedSet(app: AppEntryId, shortcutIds: List<String>) {
            pinnedSets += app to shortcutIds
        }

        override fun icon(app: AppEntryId, shortcutId: String, sizePx: Int): Bitmap? {
            iconReads += shortcutId to sizePx
            return null
        }

        override fun symbol(app: AppEntryId, shortcutId: String): Drawable? {
            symbolReads += shortcutId
            return null
        }

        override fun onShortcutsChanged(listener: (packageName: String) -> Unit) {
            this.listener = listener
        }

        fun changed(packageName: String) = listener(packageName)
    }
}
