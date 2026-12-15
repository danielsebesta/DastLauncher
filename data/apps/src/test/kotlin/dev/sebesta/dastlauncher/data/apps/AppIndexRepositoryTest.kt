package dev.sebesta.dastlauncher.data.apps

import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.activity
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.personal
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.private
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.work
import dev.sebesta.dastlauncher.data.icons.AppIconLoader
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.HiddenApp
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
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
import java.util.concurrent.TimeUnit
import dev.sebesta.dastlauncher.data.library.HiddenLevel as LibraryHiddenLevel
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppIndexRepositoryTest {
    private val platform = FakeAppPlatform().apply { supportsPrivateSpace = true }
    private val homeApp = MutableStateFlow(false)

    private fun TestScope.clock() = WallClock { FIRST_RUN + testScheduler.currentTime }

    private val scopes = mutableListOf<CoroutineScope>()

    // The repository's own scope is cancelled when the test body ends; otherwise a pending retry keeps runTest going.
    // It is not backgroundScope, because advanceUntilIdle() does not wait for the work of a background scope.
    private fun test(body: suspend TestScope.() -> Unit) = runTest {
        try {
            body()
        } finally {
            scopes.forEach { it.cancel() }
        }
    }

    private val customisation = MutableStateFlow(AppCustomisation())

    private fun TestScope.repository(
        icons: AppIconLoader = RecordingAppIconLoader(),
        marks: LaunchMarkStore = InMemoryLaunchMarkStore(
            clock(),
        ),
        history: FakeLaunchHistory = FakeLaunchHistory(),
        hideWhenLocked: Flow<Boolean> = MutableStateFlow(false),
    ): PlatformAppIndexRepository {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        scopes += scope
        return PlatformAppIndexRepository(
            platform,
            homeApp,
            marks,
            clock(),
            icons,
            customisation,
            scope,
            dispatcher,
            history,
            hideWhenLocked,
        )
    }

    private val AppIndex.labels get() = entries.map { it.label }

    @Test
    fun `a renamed entry files under its new letter and keeps its system label`() = test {
        platform.set(0, activity("maps", "Maps"), activity("mail", "Mail"))
        val repository = repository()
        advanceUntilIdle()

        customisation.value = customisationOf(
            labels = listOf(
                CustomLabel(LibraryTarget.App(AppKey("maps", "maps.Main", LibraryProfileKind.Personal)), "Zmapy"),
            ),
            hidden = emptyList(),
        )
        advanceUntilIdle()

        val renamed = repository.index.value.entries.single { it.id.packageName == "maps" }
        assertEquals("Zmapy", renamed.label)
        assertEquals("Maps", renamed.systemLabel)
        assertEquals("Z", renamed.section)
    }

    @Test
    fun `a hidden entry keeps its place in the index with its level`() = test {
        platform.set(0, activity("maps", "Maps"), activity("mail", "Mail"))
        val repository = repository()
        advanceUntilIdle()

        customisation.value = customisationOf(
            labels = emptyList(),
            hidden = listOf(
                HiddenApp(AppKey("mail", "mail.Main", LibraryProfileKind.Personal), LibraryHiddenLevel.Never),
            ),
        )
        advanceUntilIdle()

        assertEquals(
            HiddenLevel.Never,
            repository.index.value.entries.single { it.id.packageName == "mail" }.hiddenLevel,
        )
        assertEquals(
            HiddenLevel.Shown,
            repository.index.value.entries.single { it.id.packageName == "maps" }.hiddenLevel,
        )
    }

    @Test
    fun `a cold start lists the system's apps including DastLauncher's own entry`() = test {
        platform.set(
            0,
            activity("b", "Beta"),
            activity("a", "Alpha"),
            activity(platform.ownPackageName, "DastLauncher"),
        )
        val repository = repository()

        assertEquals(AppIndexStatus.Loading, repository.index.value.status)
        advanceUntilIdle()

        assertEquals(AppIndexStatus.Ready, repository.index.value.status)
        assertEquals(listOf("Alpha", "Beta", "DastLauncher"), repository.index.value.labels)
        assertEquals(
            listOf(false, false, true),
            repository.index.value.entries.map { it.isSelf },
        )
    }

    @Test
    fun `an app uninstalled while the process was dead never appears after the restart`() = test {
        platform.set(0, activity("kept", "Kept"), activity("gone", "Gone"))
        val before = repository()
        advanceUntilIdle()
        assertEquals(listOf("Gone", "Kept"), before.index.value.labels)

        platform.uninstall(0, "gone")
        platform.install(0, activity("fresh", "Fresh"))
        val after = repository()
        advanceUntilIdle()

        assertEquals(listOf("Fresh", "Kept"), after.index.value.labels)
    }

    @Test
    fun `a package event during a snapshot is applied after it`() = test {
        platform.set(0, activity("a", "Alpha"), activity("c", "Gamma"))
        var armed = true
        lateinit var repository: PlatformAppIndexRepository
        platform.whileReading = {
            if (armed) {
                armed = false
                // The snapshot is being read; it will answer with the old state.
                platform.install(0, activity("b", "Beta"))
                platform.uninstall(0, "c")
                repository.recheckPackage("b", 0)
                repository.recheckPackage("c", 0)
            }
        }
        repository = repository()

        advanceUntilIdle()

        assertEquals(listOf("Alpha", "Beta"), repository.index.value.labels)
    }

    @Test
    fun `an app installed and removed again at once leaves no entry`() = test {
        platform.set(0, activity("a", "Alpha"))
        val repository = repository()
        advanceUntilIdle()

        platform.install(0, activity("flash", "Flash"))
        platform.send(PlatformEvent.PackagesChanged(0, listOf("flash")))
        platform.uninstall(0, "flash")
        platform.send(PlatformEvent.PackagesChanged(0, listOf("flash")))
        advanceUntilIdle()

        assertEquals(listOf("Alpha"), repository.index.value.labels)
    }

    @Test
    fun `every package the index read again is reported once the new state is in the index`() = test {
        platform.set(0, activity("a", "Alpha"))
        val repository = repository()
        advanceUntilIdle()

        repository.packageChanges.test {
            platform.install(0, activity("b", "Beta"))
            platform.send(PlatformEvent.PackagesChanged(0, listOf("b", "a")))
            advanceUntilIdle()

            assertEquals(PackageChange(0, "b"), awaitItem())
            assertEquals(PackageChange(0, "a"), awaitItem())
            assertEquals(listOf("Alpha", "Beta"), repository.index.value.labels)
            expectNoEvents()
        }
    }

    @Test
    fun `a change in the work profile names the work profile`() = test {
        platform.profiles = listOf(personal, work)
        platform.set(0, activity("a", "Alpha"))
        platform.set(10, activity("a", "Alpha"))
        val repository = repository()
        advanceUntilIdle()

        repository.packageChanges.test {
            platform.send(PlatformEvent.PackagesChanged(10, listOf("a")))
            advanceUntilIdle()

            assertEquals(PackageChange(10, "a"), awaitItem())
        }
    }

    @Test
    fun `a full snapshot reports no package change`() = test {
        platform.set(0, activity("a", "Alpha"))
        val repository = repository()
        advanceUntilIdle()

        repository.packageChanges.test {
            repository.refresh()
            advanceUntilIdle()

            expectNoEvents()
        }
    }

    @Test
    fun `an empty snapshot of the personal profile keeps the index and is retried`() = test {
        platform.set(0, activity("a", "Alpha"))
        val repository = repository()
        advanceUntilIdle()

        platform.set(0)
        repository.refresh()
        advanceTimeBy(100)

        assertEquals(AppIndexStatus.Ready, repository.index.value.status)
        assertEquals(listOf("Alpha"), repository.index.value.labels)

        platform.set(0, activity("a", "Alpha"), activity("b", "Beta"))
        advanceTimeBy(RETRY_FIRST_MS + 1)
        assertEquals(listOf("Alpha", "Beta"), repository.index.value.labels)
    }

    @Test
    fun `a failing snapshot keeps the index`() = test {
        platform.set(0, activity("a", "Alpha"))
        val repository = repository()
        advanceUntilIdle()

        platform.failing = true
        repository.refresh()
        advanceTimeBy(60_000)

        assertEquals(AppIndexStatus.Ready, repository.index.value.status)
        assertEquals(listOf("Alpha"), repository.index.value.labels)
    }

    @Test
    fun `failed snapshots are retried after 0_5, 1, 2, 4 and 8 seconds, then every 30`() = test {
        platform.failing = true
        val repository = repository()
        runCurrent()
        val baseline = platform.snapshotsRead

        // The retries fall at 0.5 s, 1.5 s, 3.5 s, 7.5 s and 15.5 s, then every 30 s.
        listOf(500L, 1_500L, 3_500L, 7_500L, 15_500L, 45_500L, 75_500L).forEachIndexed { retries, at ->
            advanceTimeBy(at - 1 - testScheduler.currentTime)
            assertEquals("just before ${at}ms", baseline + retries, platform.snapshotsRead)
            advanceTimeBy(2)
            assertEquals("just after ${at}ms", baseline + retries + 1, platform.snapshotsRead)
        }
        assertEquals(AppIndexStatus.Unavailable, repository.index.value.status)
    }

    @Test
    fun `a cold start that keeps failing shows loading, then unavailable after 10 seconds, then recovers`() = test {
        platform.failing = true
        platform.set(0, activity("a", "Alpha"))
        val repository = repository()

        advanceTimeBy(9_000)
        assertEquals(AppIndexStatus.Loading, repository.index.value.status)
        advanceTimeBy(1_500)
        assertEquals(AppIndexStatus.Unavailable, repository.index.value.status)

        platform.failing = false
        advanceTimeBy(30_000)
        assertEquals(AppIndexStatus.Ready, repository.index.value.status)
        assertEquals(listOf("Alpha"), repository.index.value.labels)
    }

    @Test
    fun `a snapshot without changes emits nothing`() = test {
        platform.set(0, activity("a", "Alpha"))
        val repository = repository()
        advanceUntilIdle()

        repository.index.test {
            awaitItem()
            repository.refresh()
            advanceUntilIdle()
            expectNoEvents()
        }
    }

    @Test
    fun `a removal callback that never arrived is corrected by the next snapshot`() = test {
        platform.set(0, activity("a", "Alpha"), activity("b", "Beta"))
        val repository = repository()
        advanceUntilIdle()

        platform.uninstall(0, "b")
        advanceUntilIdle()
        assertEquals(listOf("Alpha", "Beta"), repository.index.value.labels)

        repository.refresh()
        advanceUntilIdle()
        assertEquals(listOf("Alpha"), repository.index.value.labels)
    }

    @Test
    fun `suspending a package shows within the event and unsuspending restores it`() = test {
        platform.set(0, activity("a", "Alpha"))
        val repository = repository()
        advanceUntilIdle()

        platform.set(0, activity("a", "Alpha").copy(isSuspended = true))
        platform.send(PlatformEvent.PackagesChanged(0, listOf("a")))
        advanceUntilIdle()
        assertTrue(repository.index.value.entries.single().isSuspended)

        platform.set(0, activity("a", "Alpha"))
        platform.send(PlatformEvent.PackagesChanged(0, listOf("a")))
        advanceUntilIdle()
        assertFalse(repository.index.value.entries.single().isSuspended)
    }

    @Test
    fun `loading progress of an incremental install reaches the entry`() = test {
        platform.set(0, activity("a", "Alpha").copy(loadingProgress = 0.25f))
        val repository = repository()
        advanceUntilIdle()
        assertEquals(25, repository.index.value.entries.single().loadingPercent)

        platform.send(PlatformEvent.LoadingProgressChanged(0, "a", 0.5f))
        advanceUntilIdle()
        assertEquals(50, repository.index.value.entries.single().loadingPercent)

        platform.send(PlatformEvent.LoadingProgressChanged(0, "a", 1f))
        advanceUntilIdle()
        assertNull(repository.index.value.entries.single().loadingPercent)
    }

    @Test
    fun `work apps are mixed in and stay in place, dimmed, while the profile is paused`() = test {
        platform.profiles = listOf(personal, work)
        platform.set(0, activity("p", "Alpha"), activity("p2", "Gamma"))
        platform.set(10, activity("w", "Beta"))
        val repository = repository()
        advanceUntilIdle()

        val before = repository.index.value
        assertEquals(listOf("Alpha", "Beta", "Gamma"), before.labels)
        assertEquals(
            listOf(ProfileKind.Personal, ProfileKind.Work, ProfileKind.Personal),
            before.entries.map {
                it.profileKind
            },
        )
        assertTrue(before.entries.none { it.isProfilePaused })

        // A paused profile may list nothing.
        platform.profiles = listOf(personal, work.copy(isQuietModeEnabled = true))
        platform.set(10)
        platform.send(PlatformEvent.ProfilesChanged)
        advanceUntilIdle()

        val paused = repository.index.value
        assertEquals(listOf("Alpha", "Beta", "Gamma"), paused.labels)
        assertEquals(listOf(false, true, false), paused.entries.map { it.isProfilePaused })
        assertEquals(listOf(false, true), paused.profiles.map { it.isPaused })

        platform.profiles = listOf(personal, work)
        platform.set(10, activity("w", "Beta"))
        platform.send(PlatformEvent.ProfilesChanged)
        advanceUntilIdle()
        assertTrue(repository.index.value.entries.none { it.isProfilePaused })
    }

    @Test
    fun `a removed work profile takes its entries with it`() = test {
        platform.profiles = listOf(personal, work)
        platform.set(0, activity("p", "Alpha"))
        platform.set(10, activity("w", "Beta"))
        val repository = repository()
        advanceUntilIdle()

        platform.profiles = listOf(personal)
        platform.send(PlatformEvent.ProfilesChanged)
        advanceUntilIdle()

        assertEquals(listOf("Alpha"), repository.index.value.labels)
        assertEquals(listOf(ProfileKind.Personal), repository.index.value.profiles.map { it.kind })
    }

    @Test
    fun `a language change files and orders the same apps by the new language`() = test {
        platform.locales = listOf(Locale.ENGLISH)
        platform.set(0, activity("a", "Chat"), activity("b", "Čtečka"), activity("c", "Calendar"))
        val repository = repository()
        advanceUntilIdle()
        assertEquals(listOf("C"), repository.index.value.sections.map { it.label })

        platform.locales = listOf(Locale.forLanguageTag("cs"))
        platform.send(PlatformEvent.LocaleChanged)
        advanceUntilIdle()
        assertEquals(listOf("C", "Č", "Ch"), repository.index.value.sections.map { it.label })
        assertEquals(listOf("Calendar", "Čtečka", "Chat"), repository.index.value.labels)

        platform.locales = listOf(Locale.ENGLISH)
        platform.send(PlatformEvent.LocaleChanged)
        advanceUntilIdle()
        assertEquals(listOf("C"), repository.index.value.sections.map { it.label })
    }

    @Test
    fun `a failed snapshot after a language change keeps the old order`() = test {
        platform.locales = listOf(Locale.ENGLISH)
        platform.set(0, activity("a", "Chat"), activity("b", "Čtečka"))
        val repository = repository()
        advanceUntilIdle()

        platform.locales = listOf(Locale.forLanguageTag("cs"))
        platform.failing = true
        platform.send(PlatformEvent.LocaleChanged)
        advanceTimeBy(1_000)

        assertEquals(listOf("C"), repository.index.value.sections.map { it.label })
    }

    @Test
    fun `before android 15 a private profile is shown nowhere`() = test {
        platform.supportsPrivateSpace = false
        platform.profiles = listOf(personal, private)
        platform.set(0, activity("p", "Alpha"))
        platform.set(11, activity("secret", "Secret"))
        homeApp.value = true
        val repository = repository()
        advanceUntilIdle()

        assertNull(repository.index.value.privateSpace)
        assertFalse(repository.index.value.isPrivateSpaceEntryAvailable)
        assertEquals(listOf("Alpha"), repository.index.value.labels)
        assertFalse(repository.index.value.toString().contains("Secret"))
    }

    @Test
    fun `the private space shows nothing without the home role`() = test {
        platform.profiles = listOf(personal, private)
        platform.set(0, activity("p", "Alpha"))
        platform.set(11, activity("secret", "Secret"))
        val repository = repository()
        advanceUntilIdle()

        assertNull(repository.index.value.privateSpace)
        assertEquals(listOf("Alpha"), repository.index.value.labels)
        assertFalse(repository.index.value.canPauseProfiles)
    }

    @Test
    fun `the private space lists its apps only while unlocked and forgets them when locked`() = test {
        platform.profiles = listOf(personal, private)
        platform.set(0, activity("p", "Alpha"))
        platform.set(11, activity("secret", "Secret"))
        homeApp.value = true
        val repository = repository()
        advanceUntilIdle()

        val unlocked = repository.index.value
        assertEquals(listOf("Alpha"), unlocked.labels)
        assertEquals(listOf("Secret"), unlocked.privateSpace?.entries?.map { it.label })
        assertTrue(unlocked.canPauseProfiles)

        platform.profiles = listOf(personal, private.copy(isQuietModeEnabled = true))
        platform.send(PlatformEvent.ProfilesChanged)
        advanceUntilIdle()

        val locked = repository.index.value
        assertTrue(locked.privateSpace?.isLocked == true)
        assertTrue(locked.privateSpace?.entries?.isEmpty() == true)
        assertFalse(locked.toString().contains("Secret"))

        // A package event for the locked profile is not even read.
        platform.send(PlatformEvent.PackagesChanged(11, listOf("secret")))
        advanceUntilIdle()
        assertFalse(repository.index.value.toString().contains("Secret"))
    }

    @Test
    fun `losing the home role drops the private space at once, even if the next snapshot fails`() = test {
        platform.profiles = listOf(personal, private)
        platform.set(0, activity("p", "Alpha"))
        platform.set(11, activity("secret", "Secret"))
        homeApp.value = true
        val repository = repository()
        advanceUntilIdle()
        assertEquals(listOf("Secret"), repository.index.value.privateSpace?.entries?.map { it.label })

        platform.failing = true
        homeApp.value = false
        advanceTimeBy(100)

        assertNull(repository.index.value.privateSpace)
        assertFalse(repository.index.value.toString().contains("Secret"))
    }

    @Test
    fun `the private space is emptied within the second the profile goes unavailable`() = test {
        platform.profiles = listOf(personal, private)
        platform.set(0, activity("p", "Alpha"))
        platform.set(11, activity("secret", SENTINEL))
        homeApp.value = true
        val icons = RecordingAppIconLoader()
        val repository = repository(icons = icons)
        advanceUntilIdle()
        assertEquals(listOf(SENTINEL), repository.index.value.privateSpace?.entries?.map { it.label })

        // The snapshot cannot confirm anything: the broadcast alone has to empty the space and forget its icons.
        platform.failing = true
        platform.send(PlatformEvent.ProfileUnavailable(private.serial))
        advanceTimeBy(TimeUnit.SECONDS.toMillis(1))

        val index = repository.index.value
        assertTrue(index.privateSpace?.isLocked == true)
        assertTrue(index.privateSpace?.entries?.isEmpty() == true)
        assertFalse(index.toString().contains(SENTINEL))
        assertEquals(listOf(private.serial), icons.forgottenProfiles)
    }

    @Test
    fun `a work profile going unavailable leaves the private space and its icons alone`() = test {
        platform.profiles = listOf(personal, work, private)
        platform.set(0, activity("p", "Alpha"))
        platform.set(10, activity("w", "Work Mail"))
        platform.set(11, activity("secret", SENTINEL))
        homeApp.value = true
        val icons = RecordingAppIconLoader()
        val repository = repository(icons = icons)
        advanceUntilIdle()

        platform.send(PlatformEvent.ProfileUnavailable(work.serial))
        advanceUntilIdle()

        assertEquals(listOf(SENTINEL), repository.index.value.privateSpace?.entries?.map { it.label })
        assertTrue(icons.forgottenProfiles.isEmpty())
    }

    @Test
    fun `the icon loader is told which profile is the private space`() = test {
        platform.profiles = listOf(personal, private)
        platform.set(0, activity("p", "Alpha"))
        platform.set(11, activity("secret", SENTINEL))
        homeApp.value = true
        val icons = RecordingAppIconLoader()
        repository(icons = icons)
        advanceUntilIdle()

        assertEquals(private.serial, icons.privateProfileSerial.value)

        homeApp.value = false
        advanceUntilIdle()

        assertNull(icons.privateProfileSerial.value)
    }

    @Test
    fun `a private app is never recorded as launched`() = test {
        platform.profiles = listOf(personal, private)
        platform.set(0, activity("p", "Alpha", firstInstallTime = FIRST_RUN + 1))
        platform.set(11, activity("secret", "Secret", firstInstallTime = FIRST_RUN + 1))
        homeApp.value = true
        val marks = InMemoryLaunchMarkStore(clock())
        val repository = repository(marks = marks)
        advanceUntilIdle()

        repository.markLaunched(AppEntryId("secret", "secret.Main", private.serial))
        repository.markLaunched(AppEntryId("p", "p.Main", personal.serial))
        advanceUntilIdle()

        assertEquals(setOf(AppEntryId("p", "p.Main", personal.serial)), marks.marks.value.launchedInstallTimes.keys)
        assertFalse(repository.index.value.privateSpace!!.entries.single().isNew)
    }

    @Test
    fun `a successful launch is recorded once and private and own launches are not`() = test {
        platform.profiles = listOf(personal, work, private)
        platform.set(0, activity("p", "Alpha"), activity(platform.ownPackageName, "DastLauncher"))
        platform.set(10, activity("p", "Alpha"))
        platform.set(11, activity("secret", "Secret"))
        homeApp.value = true
        val history = FakeLaunchHistory()
        val repository = repository(history = history)
        advanceUntilIdle()

        repository.markLaunched(AppEntryId("p", "p.Main", personal.serial))
        repository.markLaunched(AppEntryId("p", "p.Main", work.serial))
        repository.markLaunched(AppEntryId("secret", "secret.Main", private.serial))
        repository.markLaunched(AppEntryId(platform.ownPackageName, "${platform.ownPackageName}.Main", personal.serial))
        advanceUntilIdle()

        assertEquals(
            listOf(
                AppKey(
                    "p",
                    "p.Main",
                    LibraryProfileKind.Personal,
                ),
                AppKey(
                    "p",
                    "p.Main",
                    LibraryProfileKind.Work,
                ),
            ),
            history.recorded,
        )
    }

    @Test
    fun `an uninstalled package loses its launch history`() = test {
        platform.set(0, activity("gone", "Gone"), activity("kept", "Kept"))
        val history = FakeLaunchHistory()
        val repository = repository(history = history)
        advanceUntilIdle()

        platform.uninstall(0, "gone")
        platform.send(PlatformEvent.PackagesChanged(0, listOf("gone")))
        advanceUntilIdle()

        assertEquals(
            listOf("gone" to LibraryProfileKind.Personal),
            history.forgottenPackages,
        )
    }

    @Test
    fun `an app installed after the first run is new until it is launched or three days pass`() = test {
        platform.set(0, activity("old", "Old", firstInstallTime = FIRST_RUN - 1))
        val repository = repository()
        advanceUntilIdle()
        assertTrue(repository.index.value.entries.none { it.isNew })

        platform.install(0, activity("fresh", "Fresh", firstInstallTime = FIRST_RUN + 1))
        platform.send(PlatformEvent.PackagesChanged(0, listOf("fresh")))
        advanceTimeBy(100)
        assertEquals(listOf("Fresh"), repository.index.value.entries.filter { it.isNew }.map { it.label })

        repository.markLaunched(AppEntryId("fresh", "fresh.Main", 0))
        advanceTimeBy(100)
        assertTrue(repository.index.value.entries.none { it.isNew })
    }

    @Test
    fun `the new tag disappears after three days without a refresh`() = test {
        platform.set(0, activity("fresh", "Fresh", firstInstallTime = FIRST_RUN + 1))
        val repository = repository()
        advanceTimeBy(100)
        assertTrue(repository.index.value.entries.single().isNew)

        advanceTimeBy(TimeUnit.DAYS.toMillis(3) + 2)

        assertFalse(repository.index.value.entries.single().isNew)
    }

    @Test
    fun `pausing a profile needs the home role`() = test {
        platform.set(0, activity("a", "Alpha"))
        val repository = repository()
        advanceUntilIdle()

        assertEquals(ProfilePauseResult.Requested, repository.setProfilePaused(10, true))
        assertEquals(listOf(10L to true), platform.quietModeRequests)

        platform.quietModeError = SecurityException("not the home app")
        assertEquals(ProfilePauseResult.NotHomeApp, repository.setProfilePaused(10, false))

        platform.quietModeError = IllegalStateException("profile is gone")
        assertEquals(ProfilePauseResult.Failed, repository.setProfilePaused(10, false))
    }

    private companion object {
        const val FIRST_RUN = 1_800_000_000_000L
        const val RETRY_FIRST_MS = 500L
        const val SENTINEL = "SENTINEL-LEAK"
    }
}
