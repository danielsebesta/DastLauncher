package dev.sebesta.dastlauncher.data.media

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.PackageChange
import dev.sebesta.dastlauncher.data.apps.ProfilePauseResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@RunWith(RobolectricTestRunner::class)
class MusicAppSuggestionRepositoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val source = FakeHeadphoneConnectionSource()
    private val index = FakeAppIndexRepository()

    private val musicId = AppEntryId("com.example.music", "com.example.music.Main", PERSONAL_SERIAL)
    private val newsId = AppEntryId("com.example.news", "com.example.news.Main", PERSONAL_SERIAL)

    private fun entry(id: AppEntryId = musicId, profile: ProfileKind = ProfileKind.Personal) = AppEntry(
        id = id,
        label = "Music",
        profileKind = profile,
        section = "M",
    )

    private fun scope(): CoroutineScope = CoroutineScope(Job() + kotlinx.coroutines.Dispatchers.IO)

    private fun repository(scope: CoroutineScope, file: File): DataStoreMusicAppRepository {
        val store = PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
        return DataStoreMusicAppRepository(store, index, source, scope)
    }

    private fun readyIndex(): AppIndex =
        AppIndex(
            status = AppIndexStatus.Ready,
            sections = listOf(AppSection("M", listOf(entry()))),
            profiles = listOf(AppProfile(PERSONAL_SERIAL, ProfileKind.Personal, isPaused = false)),
            canPauseProfiles = true,
            privateSpace = null,
        )

    @Test
    fun markingAPackagePersistsAndReadsBack() = runBlocking {
        val file = File(temporaryFolder.root, "music_apps.preferences_pb")
        val scope = scope()
        try {
            index.indexFlow.update { readyIndex() }
            val repository = repository(scope, file)
            repository.setMarked(entry(), marked = true)

            assertEquals(
                setOf("com.example.music"),
                withTimeout(STORE_TIMEOUT) { repository.markedPackages.first { it.isNotEmpty() } },
            )
            assertTrue(repository.isMarked(musicId))
            assertFalse(repository.isMarked(newsId))

            repository.setMarked(entry(), marked = false)
            assertTrue(withTimeout(STORE_TIMEOUT) { repository.markedPackages.first { it.isEmpty() } }.isEmpty())
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun toggleMarkedFlipsAndReturnsTheNewState() = runBlocking {
        val file = File(temporaryFolder.root, "music_apps.preferences_pb")
        val scope = scope()
        try {
            val repository = repository(scope, file)
            assertTrue(repository.toggleMarked(entry()))
            assertEquals(
                setOf("com.example.music"),
                withTimeout(STORE_TIMEOUT) { repository.markedPackages.first { it.isNotEmpty() } },
            )
            assertFalse(repository.toggleMarked(entry()))
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun privateEntryIsNeverStored() = runBlocking {
        val file = File(temporaryFolder.root, "music_apps.preferences_pb")
        val scope = scope()
        try {
            val repository = repository(scope, file)
            val private = entry(id = musicId.copy(profileSerial = PRIVATE_SERIAL), profile = ProfileKind.Private)
            repository.setMarked(private, marked = true)
            assertTrue(withTimeout(STORE_TIMEOUT) { repository.markedPackages.first { it.isEmpty() } }.isEmpty())
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun replaceMarkedPackagesKeepsOnlyInstalledApps() = runBlocking {
        val file = File(temporaryFolder.root, "music_apps.preferences_pb")
        val scope = scope()
        try {
            index.indexFlow.update {
                readyIndex().copy(
                    sections = listOf(AppSection("M", listOf(entry(), entry(id = newsId)))),
                )
            }
            val repository = repository(scope, file)
            repository.replaceMarkedPackages(
                setOf("com.example.music", "com.example.news", "com.example.gone"),
            )

            assertEquals(
                setOf("com.example.music", "com.example.news"),
                withTimeout(STORE_TIMEOUT) { repository.markedPackages.first { it.size == 2 } },
            )
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun connectingHeadphonesSuggestsTheMarkedAppOncePerConnection() = runBlocking {
        val file = File(temporaryFolder.root, "music_apps.preferences_pb")
        val scope = scope()
        try {
            index.indexFlow.update { readyIndex() }
            val repository = repository(scope, file)
            repository.setMarked(entry(), marked = true)
            withTimeout(STORE_TIMEOUT) { repository.markedPackages.first { it.isNotEmpty() } }

            assertNull(repository.suggestion.value)

            source.connect(HeadphoneKind.Wired)
            val suggestion = withTimeout(STORE_TIMEOUT) { repository.suggestion.first { it != null } }
            assertEquals("com.example.music", suggestion!!.packageName)
            assertEquals("Music", suggestion.appLabel)
            assertEquals(HeadphoneKind.Wired, suggestion.connection.kind)

            // The same connection never suggests twice.
            repository.dismissSuggestion()
            assertNull(withTimeout(STORE_TIMEOUT) { repository.suggestion.first { it == null } })

            // A new connection suggests again.
            source.connect(HeadphoneKind.Bluetooth)
            val again = withTimeout(STORE_TIMEOUT) { repository.suggestion.first { it != null } }
            assertEquals(HeadphoneKind.Bluetooth, again!!.connection.kind)
            assertTrue(again.connection.id != suggestion.connection.id)

            // Disconnecting clears the suggestion until the next connection.
            source.disconnect()
            assertNull(withTimeout(STORE_TIMEOUT) { repository.suggestion.first { it == null } })
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun noMarkedAppMeansNoSuggestion() = runBlocking {
        val file = File(temporaryFolder.root, "music_apps.preferences_pb")
        val scope = scope()
        try {
            val repository = repository(scope, file)
            source.connect(HeadphoneKind.Bluetooth)
            // Give the combine a chance to run; nothing is marked, so the suggestion stays null.
            withTimeout(STORE_TIMEOUT) { repository.connection.first { it != null } }
            kotlinx.coroutines.delay(200)
            assertNull(repository.suggestion.value)
            assertEquals(HeadphoneKind.Bluetooth, repository.connection.value?.kind)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun suggestionToStringCarriesNoAppIdentity() {
        val suggestion = MusicAppSuggestion(
            packageName = "com.example.music",
            appLabel = "Player",
            connection = HeadphoneConnection(id = 7, kind = HeadphoneKind.Wired),
        )
        val printed = suggestion.toString()
        assertFalse(printed.contains("com.example.music"))
        assertFalse(printed.contains("Player"))
        assertTrue(printed.contains("Wired"))
    }

    private class FakeHeadphoneConnectionSource : HeadphoneConnectionSource {
        private var listener: ((HeadphoneConnection?) -> Unit)? = null
        private var nextId = 0L

        override fun start(onConnection: (HeadphoneConnection?) -> Unit) {
            listener = onConnection
        }

        override fun stop() {
            listener = null
        }

        fun connect(kind: HeadphoneKind) {
            listener?.invoke(HeadphoneConnection(id = ++nextId, kind = kind))
        }

        fun disconnect() {
            listener?.invoke(null)
        }
    }

    private class FakeAppIndexRepository : AppIndexRepository {
        val indexFlow = MutableStateFlow<AppIndex>(AppIndex.Loading)
        override val index: StateFlow<AppIndex> = indexFlow
        override val packageChanges: Flow<PackageChange> = emptyFlow()

        override fun refresh() = Unit

        override fun recheckPackage(packageName: String, profileSerial: Long) = Unit

        override fun markLaunched(id: AppEntryId) = Unit

        override suspend fun setProfilePaused(profileSerial: Long, paused: Boolean) = ProfilePauseResult.Failed
    }

    private companion object {
        const val PERSONAL_SERIAL = 0L
        const val PRIVATE_SERIAL = 11L
        val STORE_TIMEOUT: Duration = 10.seconds
    }
}
