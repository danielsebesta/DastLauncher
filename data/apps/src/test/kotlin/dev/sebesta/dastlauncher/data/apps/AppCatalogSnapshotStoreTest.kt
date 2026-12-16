package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.activity
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.personal
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.private
import dev.sebesta.dastlauncher.data.apps.FakeAppPlatform.Companion.work
import kotlinx.coroutines.CompletableDeferred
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppCatalogSnapshotStoreTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private val scopes = mutableListOf<CoroutineScope>()

    private fun test(body: suspend TestScope.() -> Unit) = runTest {
        try {
            body()
        } finally {
            scopes.forEach { it.cancel() }
        }
    }

    @Test
    fun `snapshot round trip preserves resolved entries and omits private space`() {
        val file = File(tempFolder.root, FileAppCatalogSnapshotStore.FILE_NAME)
        val store = FileAppCatalogSnapshotStore(file)
        val collation = LabelCollation(listOf(Locale.ENGLISH))
        val index = AppIndexBuilder(
            collation = collation,
            marks = LaunchMarks(firstRunAt = 0L),
            now = 0L,
            ownPackageName = "dev.sebesta.dastlauncher",
            supportsPrivateSpace = true,
        ).build(
            profiles = listOf(personal, work, private),
            activities = mapOf(
                personal.serial to listOf(activity("com.alpha", "Alpha"), activity("com.beta", "Beta")),
                work.serial to listOf(activity("com.work.mail", "Work Mail")),
                private.serial to listOf(activity("com.secret.app", "SECRET-SENTINEL")),
            ),
            isHomeApp = true,
        )

        val snapshot = AppCatalogSnapshot.fromIndex(index, collation, "dev.sebesta.dastlauncher")
        store.write(snapshot)

        val rawText = file.readText(Charsets.UTF_8)
        assertFalse(rawText.contains("SECRET-SENTINEL"))
        assertFalse(rawText.contains("com.secret.app"))
        assertFalse(rawText.contains("Private"))

        val read = store.read()
        assertNotNull(read)
        val restored = read!!.toAppIndex(isHomeApp = true, supportsPrivateSpace = true)
        assertEquals(AppIndexStatus.Ready, restored.status)
        assertNull(restored.privateSpace)
        assertEquals(listOf("Alpha", "Beta", "Work Mail"), restored.entries.map { it.label })
        assertEquals(listOf("A", "B", "W"), restored.sections.map { it.label })
        assertEquals(listOf(ProfileKind.Personal, ProfileKind.Work), restored.profiles.map { it.kind })
        assertEquals(
            listOf("com.alpha", "com.beta", "com.work.mail"),
            SnapshotAppIconCatalog(store).readWarmupIds(limit = 10).map { it.packageName },
        )
    }

    @Test
    fun `stale format version or corrupt file is ignored and deleted`() {
        val file = File(tempFolder.root, FileAppCatalogSnapshotStore.FILE_NAME)
        val store = FileAppCatalogSnapshotStore(file)
        val collation = LabelCollation(listOf(Locale.ENGLISH))
        val index = AppIndexBuilder(
            collation = collation,
            marks = LaunchMarks(firstRunAt = 0L),
            now = 0L,
            ownPackageName = "dev.sebesta.dastlauncher",
        ).build(
            profiles = listOf(personal),
            activities = mapOf(personal.serial to listOf(activity("com.alpha", "Alpha"))),
            isHomeApp = true,
        )

        val stale = AppCatalogSnapshot.fromIndex(index, collation, "dev.sebesta.dastlauncher")
            .copy(formatVersion = AppCatalogSnapshot.CURRENT_FORMAT_VERSION + 1)
        store.write(stale)
        assertTrue(file.exists())

        assertNull(store.read())
        assertFalse(file.exists())

        file.writeText("{not valid json", Charsets.UTF_8)
        assertNull(store.read())
        assertFalse(file.exists())
    }

    @Test
    fun `cold start emits cached snapshot before PackageManager completes and sync replaces it`() = test {
        val file = File(tempFolder.root, FileAppCatalogSnapshotStore.FILE_NAME)
        val store = FileAppCatalogSnapshotStore(file)
        val collation = LabelCollation(listOf(Locale.ENGLISH))
        val warmIndex = AppIndexBuilder(
            collation = collation,
            marks = LaunchMarks(firstRunAt = 0L),
            now = 0L,
            ownPackageName = "dev.sebesta.dastlauncher",
        ).build(
            profiles = listOf(personal),
            activities = mapOf(personal.serial to listOf(activity("com.cached", "CachedApp"))),
            isHomeApp = true,
        )
        store.write(AppCatalogSnapshot.fromIndex(warmIndex, collation, "dev.sebesta.dastlauncher"))

        val gate = CompletableDeferred<Unit>()
        val backing = FakeAppPlatform().apply {
            set(personal.serial, activity("com.live", "LiveApp"))
        }
        val gatedPlatform = object : AppPlatform by backing {
            override fun profiles(): List<PlatformProfile> {
                check(gate.isCompleted) { "PackageManager blocked during cold start test" }
                return listOf(personal)
            }

            override fun activities(profileSerial: Long, packageName: String?): List<PlatformActivity> =
                listOf(activity("com.live", "LiveApp"))
        }

        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        scopes += scope
        val clock = WallClock { 1_000_000L }
        val repository = PlatformAppIndexRepository(
            platform = gatedPlatform,
            homeApp = MutableStateFlow(true),
            launchMarks = InMemoryLaunchMarkStore(clock),
            clock = clock,
            iconLoader = RecordingAppIconLoader(),
            customisations = MutableStateFlow(AppCustomisation()),
            scope = scope,
            io = dispatcher,
            launchHistory = FakeLaunchHistory(),
            snapshotStore = store,
        )

        // Run queued LoadCachedSnapshot and first blocked Snapshot attempt.
        testScheduler.runCurrent()
        assertEquals(AppIndexStatus.Ready, repository.index.value.status)
        assertEquals(listOf("CachedApp"), repository.index.value.entries.map { it.label })

        // Unblock PackageManager and refresh: live index replaces cached snapshot and persists new snapshot.
        gate.complete(Unit)
        repository.refresh()
        advanceUntilIdle()

        assertEquals(listOf("LiveApp"), repository.index.value.entries.map { it.label })
        assertEquals(listOf("LiveApp"), store.read()?.entries?.map { it.label })
    }

    @Test
    fun `package change updates persisted snapshot and drops uninstalled package`() = test {
        val file = File(tempFolder.root, FileAppCatalogSnapshotStore.FILE_NAME)
        val store = FileAppCatalogSnapshotStore(file)
        val platform = FakeAppPlatform().apply {
            set(personal.serial, activity("com.one", "One"), activity("com.two", "Two"))
        }
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        scopes += scope
        val clock = WallClock { 1_000_000L }
        val repository = PlatformAppIndexRepository(
            platform = platform,
            homeApp = MutableStateFlow(true),
            launchMarks = InMemoryLaunchMarkStore(clock),
            clock = clock,
            iconLoader = RecordingAppIconLoader(),
            customisations = MutableStateFlow(AppCustomisation()),
            scope = scope,
            io = dispatcher,
            launchHistory = FakeLaunchHistory(),
            snapshotStore = store,
        )
        advanceUntilIdle()
        assertEquals(listOf("One", "Two"), store.read()?.entries?.map { it.label })

        platform.uninstall(personal.serial, "com.two")
        platform.send(PlatformEvent.PackagesChanged(personal.serial, listOf("com.two")))
        advanceUntilIdle()

        assertEquals(listOf("One"), store.read()?.entries?.map { it.label })
    }
}
