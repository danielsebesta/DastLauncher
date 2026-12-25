package dev.sebesta.dastlauncher.data.usagebreaker

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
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
class DataStoreUsageBreakerRepositoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val entryId = AppEntryId("com.example.news", "com.example.news.Main", PERSONAL_SERIAL)

    private fun entry(id: AppEntryId = entryId, profile: ProfileKind = ProfileKind.Personal) = AppEntry(
        id = id,
        label = "News",
        profileKind = profile,
        section = "N",
    )

    private fun scope(): CoroutineScope = CoroutineScope(Job() + Dispatchers.IO)

    private fun repository(scope: CoroutineScope, file: File): DataStoreUsageBreakerRepository {
        val store = PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
        return DataStoreUsageBreakerRepository(store, scope)
    }

    @Test
    fun flaggedEntryIsPersistedAndReadBack() = runBlocking {
        val file = File(temporaryFolder.root, "usage_breaker.preferences_pb")
        val scope = scope()
        try {
            val store = PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
            val repository = DataStoreUsageBreakerRepository(store, scope)
            repository.setFlagged(entry(), flagged = true)

            assertEquals(
                setOf(entryId),
                withTimeout(STORE_TIMEOUT) {
                    repository.flaggedApps.first { it.isNotEmpty() }
                },
            )
            val stored = withTimeout(STORE_TIMEOUT) { store.data.first() }.asMap().values
            assertTrue(stored.contains(setOf(FlaggedAppsEncoding.encode(entryId))))
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun waitingForTheStoreMakesTheStoredEntriesVisible() = runBlocking {
        val file = File(temporaryFolder.root, "usage_breaker.preferences_pb")
        val first = scope()
        repository(first, file).setFlagged(entry(), flagged = true)
        first.coroutineContext.job.cancelAndJoin()
        val scope = scope()
        try {
            val repository = repository(scope, file)

            withTimeout(STORE_TIMEOUT) { repository.awaitLoaded() }

            assertEquals(setOf(entryId), repository.flaggedApps.value)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun unflaggingRemovesTheEntry() = runBlocking {
        val file = File(temporaryFolder.root, "usage_breaker.preferences_pb")
        val scope = scope()
        try {
            val repository = repository(scope, file)
            repository.setFlagged(entry(), flagged = true)
            assertEquals(
                setOf(entryId),
                withTimeout(STORE_TIMEOUT) {
                    repository.flaggedApps.first { it.isNotEmpty() }
                },
            )

            repository.setFlagged(entry(), flagged = false)
            assertTrue(withTimeout(STORE_TIMEOUT) { repository.flaggedApps.first { it.isEmpty() } }.isEmpty())
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun privateEntryIsNeverStored() = runBlocking {
        val file = File(temporaryFolder.root, "usage_breaker.preferences_pb")
        val scope = scope()
        try {
            val repository = repository(scope, file)
            val private = entry(id = entryId.copy(profileSerial = PRIVATE_SERIAL), profile = ProfileKind.Private)
            repository.setFlagged(private, flagged = true)
            assertTrue(withTimeout(STORE_TIMEOUT) { repository.flaggedApps.first { it.isEmpty() } }.isEmpty())
        } finally {
            scope.cancel()
        }
    }

    private companion object {
        const val PERSONAL_SERIAL = 0L
        const val PRIVATE_SERIAL = 11L
        val STORE_TIMEOUT: Duration = 10.seconds
    }
}
