package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.activity
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.personal
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.private
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.HiddenApp
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale
import dev.sebesta.dastlauncher.data.library.HiddenLevel as LibraryHiddenLevel
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind

/**
 * The locked Private Space at the repository level, in the pattern of ARK's PrivateSpaceNoTraceTest and
 * PrivateIconsForgottenTest: while locked, no label, package or icon of a private app is in the shared listing,
 * in a search corpus built the way `data/search` builds it, in launch history or in any text form. The personal
 * app going through the same pipes leaves its traces, so the private absence is not an empty pipe.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PrivateSpacePrivacyTest {
    private val platform = FakeAppPlatform().apply { supportsPrivateSpace = true }
    private val homeApp = MutableStateFlow(false)
    private val customisation = MutableStateFlow(AppCustomisation())
    private val scopes = mutableListOf<CoroutineScope>()

    private fun TestScope.clock() = WallClock { FIRST_RUN + testScheduler.currentTime }

    private fun test(body: suspend TestScope.() -> Unit) = runTest {
        try {
            body()
        } finally {
            scopes.forEach { it.cancel() }
        }
    }

    private fun TestScope.repository(
        icons: RecordingAppIconLoader = RecordingAppIconLoader(),
        history: FakeLaunchHistory = FakeLaunchHistory(),
    ): PlatformAppIndexRepository {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        scopes += scope
        return PlatformAppIndexRepository(
            platform, homeApp,
            InMemoryLaunchMarkStore(
                clock(),
            ),
            clock(), icons, customisation, scope, dispatcher, history,
        )
    }

    /** The corpus `data/search` searches: the shared entries plus the private ones while unlocked. */
    private val AppIndex.searchCorpus: List<AppEntry>
        get() = entries + privateSpace?.takeUnless { it.isLocked }?.entries.orEmpty()

    private fun TestScope.unlockedRepository(
        icons: RecordingAppIconLoader = RecordingAppIconLoader(),
        history: FakeLaunchHistory = FakeLaunchHistory(),
    ): PlatformAppIndexRepository {
        platform.profiles = listOf(personal, private)
        platform.set(0, activity("p", "Alpha"))
        platform.set(11, activity("secret", SENTINEL))
        homeApp.value = true
        return repository(icons = icons, history = history)
    }

    @Test
    fun `a locked private space contributes nothing to the listing or the search corpus`() = test {
        platform.profiles = listOf(personal, private.copy(isQuietModeEnabled = true))
        platform.set(0, activity("p", "Alpha"))
        platform.set(11, activity("secret", SENTINEL))
        homeApp.value = true
        val icons = RecordingAppIconLoader()
        val repository = repository(icons = icons)
        advanceUntilIdle()

        val index = repository.index.value
        assertTrue(index.privateSpace?.isLocked == true)
        assertTrue(index.privateSpace?.entries?.isEmpty() == true)
        assertEquals(listOf("Alpha"), index.entries.map { it.label })
        assertEquals(listOf("Alpha"), index.searchCorpus.map { it.label })
        assertTrue(index.searchCorpus.none { it.id.profileSerial == private.serial })
        assertTrue(index.profiles.none { it.serial == private.serial })
        assertFalse(index.toString().contains(SENTINEL))
        assertFalse(index.toString().contains("secret"))
        // Nothing was ever drawn unlocked, so nothing needs forgetting; the loader still knows the serial, which
        // is what keeps its memory-cache policy off for the private profile.
        assertTrue(icons.forgottenProfiles.isEmpty())
        assertEquals(private.serial, icons.privateProfileSerial.value)
    }

    @Test
    fun `unlock then lock forgets private icons once and records no launch for the private app`() = test {
        val icons = RecordingAppIconLoader()
        val history = FakeLaunchHistory()
        val repository = unlockedRepository(icons = icons, history = history)
        advanceUntilIdle()

        val unlocked = repository.index.value
        assertEquals(listOf(SENTINEL), unlocked.privateSpace?.entries?.map { it.label })
        assertEquals(listOf("Alpha"), unlocked.entries.map { it.label })
        assertEquals(listOf("Alpha", SENTINEL), unlocked.searchCorpus.map { it.label })
        assertTrue(unlocked.entries.none { it.id.profileSerial == private.serial })
        assertTrue(unlocked.profiles.none { it.serial == private.serial })

        // The personal app leaves its trace; the private one does not.
        repository.markLaunched(AppEntryId("p", "p.Main", personal.serial))
        repository.markLaunched(AppEntryId("secret", "secret.Main", private.serial))
        advanceUntilIdle()
        assertEquals(
            listOf(AppKey("p", "p.Main", LibraryProfileKind.Personal)),
            history.recorded,
        )

        // The lock arrives as a fresh snapshot (ProfilesChanged), not as a profile-unavailable broadcast.
        platform.profiles = listOf(personal, private.copy(isQuietModeEnabled = true))
        platform.send(PlatformEvent.ProfilesChanged)
        advanceUntilIdle()

        val locked = repository.index.value
        assertTrue(locked.privateSpace?.isLocked == true)
        assertTrue(locked.privateSpace?.entries?.isEmpty() == true)
        assertEquals(listOf("Alpha"), locked.searchCorpus.map { it.label })
        assertFalse(locked.toString().contains(SENTINEL))
        assertFalse(locked.toString().contains("secret"))
        assertEquals(listOf(private.serial), icons.forgottenProfiles)

        // A package event for the locked profile resurrects nothing and forgets nothing twice.
        platform.send(PlatformEvent.PackagesChanged(11, listOf("secret")))
        advanceUntilIdle()
        assertTrue(repository.index.value.privateSpace?.entries?.isEmpty() == true)
        assertEquals(listOf(private.serial), icons.forgottenProfiles)
    }

    @Test
    fun `locking through setProfilePaused empties the space and forgets its icons at once`() = test {
        val icons = RecordingAppIconLoader()
        val repository = unlockedRepository(icons = icons)
        advanceUntilIdle()
        assertEquals(listOf(SENTINEL), repository.index.value.privateSpace?.entries?.map { it.label })

        assertEquals(ProfilePauseResult.Requested, repository.setProfilePaused(private.serial, true))
        advanceUntilIdle()

        val index = repository.index.value
        assertTrue(index.privateSpace?.isLocked == true)
        assertTrue(index.privateSpace?.entries?.isEmpty() == true)
        assertFalse(index.toString().contains(SENTINEL))
        assertEquals(listOf(private.serial), icons.forgottenProfiles)
    }

    @Test
    fun `losing the home role forgets the private icons as well as the entries`() = test {
        val icons = RecordingAppIconLoader()
        val repository = unlockedRepository(icons = icons)
        advanceUntilIdle()
        assertEquals(listOf(SENTINEL), repository.index.value.privateSpace?.entries?.map { it.label })

        homeApp.value = false
        advanceUntilIdle()

        val index = repository.index.value
        assertNull(index.privateSpace)
        assertEquals(listOf("Alpha"), index.entries.map { it.label })
        assertFalse(index.toString().contains(SENTINEL))
        assertEquals(listOf(private.serial), icons.forgottenProfiles)
        assertNull(icons.privateProfileSerial.value)
    }

    @Test
    fun `a stored rename or hide for a private app is never applied to it`() {
        val stored = AppCustomisation(
            labels = mapOf(EntryKey("secret", "secret.Main", LibraryProfileKind.Private) to "AliasName"),
            hidden = mapOf(EntryKey("secret", "secret.Main", LibraryProfileKind.Private) to HiddenLevel.Never),
        )
        val index = AppIndexBuilder(
            LabelCollation(listOf(Locale.ENGLISH)),
            LaunchMarks(firstRunAt = 0),
            now = 0,
            ownPackageName = OWN_PACKAGE,
            supportsPrivateSpace = true,
        ).build(
            profiles = listOf(personal, private),
            activities = mapOf(
                0L to listOf(activity("p", "Alpha")),
                11L to listOf(activity("secret", SENTINEL)),
            ),
            isHomeApp = true,
            customisation = stored,
        )

        val entry = index.privateSpace!!.entries.single()
        assertEquals(SENTINEL, entry.label)
        assertEquals(SENTINEL, entry.systemLabel)
        assertEquals(HiddenLevel.Shown, entry.hiddenLevel)

        // The read path drops private keys outright and keeps the personal ones.
        val read = customisationOf(
            labels = listOf(
                CustomLabel(
                    LibraryTarget.App(AppKey("secret", "secret.Main", LibraryProfileKind.Private)),
                    "AliasName",
                ),
                CustomLabel(
                    LibraryTarget.App(AppKey("p", "p.Main", LibraryProfileKind.Personal)),
                    "RenamedAlpha",
                ),
            ),
            hidden = listOf(
                HiddenApp(AppKey("secret", "secret.Main", LibraryProfileKind.Private), LibraryHiddenLevel.Never),
            ),
        )
        assertNull(read.labelOf("secret", "secret.Main", ProfileKind.Private))
        assertEquals(HiddenLevel.Shown, read.hiddenLevelOf("secret", "secret.Main", ProfileKind.Private))
        assertEquals("RenamedAlpha", read.labelOf("p", "p.Main", ProfileKind.Personal))
    }

    @Test
    fun `reading packages of a locked private profile gives back nothing`() {
        platform.set(11, activity("secret", SENTINEL))

        val read = SnapshotReader(platform).readPackages(
            profile = private.copy(isQuietModeEnabled = true),
            packageNames = listOf("secret"),
            current = listOf(activity("secret", SENTINEL)),
        )

        assertTrue(read.isEmpty())
    }

    @Test
    fun `internal models carrying private content never print its labels or packages`() {
        val secretActivity = activity("secretpkg", SENTINEL)
        assertFalse(secretActivity.toString().contains(SENTINEL))
        assertFalse(secretActivity.toString().contains("secretpkg"))

        val state = IndexState(
            profiles = listOf(personal, private),
            activities = mapOf(
                0L to listOf(activity("p", "Alpha")),
                11L to listOf(secretActivity),
            ),
        )
        assertFalse(state.toString().contains(SENTINEL))
        assertFalse(state.toString().contains("secretpkg"))

        val custom = customisationOf(
            labels = listOf(
                CustomLabel(
                    LibraryTarget.App(AppKey("secretpkg", "secretpkg.Main", LibraryProfileKind.Personal)),
                    SENTINEL,
                ),
            ),
            hidden = emptyList(),
        )
        assertFalse(custom.toString().contains(SENTINEL))
        assertFalse(
            EntryKey("secretpkg", "secretpkg.Main", LibraryProfileKind.Personal).toString().contains("secretpkg"),
        )
        assertFalse(PackageChange(11, "secretpkg").toString().contains("secretpkg"))

        val shortcut = AppShortcut(
            id = "secretpkg.pay",
            shortLabel = SENTINEL,
            longLabel = "secretpkg",
            rank = 0,
            isManifest = true,
            isEnabled = true,
        )
        val shortcutText = shortcut.toString()
        assertEquals("AppShortcut(count=1)", shortcutText)
        assertFalse(shortcutText.contains(SENTINEL))
        assertFalse(shortcutText.contains("secretpkg"))
    }

    private companion object {
        const val FIRST_RUN = 1_800_000_000_000L
        const val OWN_PACKAGE = "dev.sebesta.dastlauncher"
        const val SENTINEL = "SENTINEL-LEAK"
    }
}
