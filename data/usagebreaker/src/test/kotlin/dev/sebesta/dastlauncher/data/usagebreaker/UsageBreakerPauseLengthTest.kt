package dev.sebesta.dastlauncher.data.usagebreaker

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
class UsageBreakerPauseLengthTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val entryId = AppEntryId("com.example.news", "com.example.news.Main", PERSONAL_SERIAL)

    private fun entry(profile: ProfileKind = ProfileKind.Personal) = AppEntry(
        id = entryId,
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
    fun pauseLengthDefaultsToFiveSeconds() = runBlocking {
        val file = File(temporaryFolder.root, "usage_breaker.preferences_pb")
        val scope = scope()
        try {
            val repository = repository(scope, file)
            assertEquals(
                UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH,
                withTimeout(STORE_TIMEOUT) {
                    repository.pauseLength.first {
                        it ==
                            UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH
                    }
                },
            )
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun setPauseLengthPersistsAndClampsToTheRange() = runBlocking {
        val file = File(temporaryFolder.root, "usage_breaker.preferences_pb")
        val scope = scope()
        try {
            val repository = repository(scope, file)

            repository.setPauseLength(12.seconds)
            assertEquals(12.seconds, withTimeout(STORE_TIMEOUT) { repository.pauseLength.first { it == 12.seconds } })

            repository.setPauseLength(999.seconds)
            assertEquals(
                UsageBreakerPauseSettings.PAUSE_LENGTH_RANGE_SECONDS.last.seconds,
                withTimeout(STORE_TIMEOUT) {
                    repository.pauseLength.first {
                        it.inWholeSeconds ==
                            UsageBreakerPauseSettings.PAUSE_LENGTH_RANGE_SECONDS.last
                    }
                },
            )

            repository.setPauseLength((-3).seconds)
            assertEquals(
                UsageBreakerPauseSettings.PAUSE_LENGTH_RANGE_SECONDS.first.seconds,
                withTimeout(STORE_TIMEOUT) {
                    repository.pauseLength.first {
                        it.inWholeSeconds ==
                            UsageBreakerPauseSettings.PAUSE_LENGTH_RANGE_SECONDS.first
                    }
                },
            )
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun toggleFlaggedFlipsAndIsFlaggedReadsSynchronously() = runBlocking {
        val file = File(temporaryFolder.root, "usage_breaker.preferences_pb")
        val scope = scope()
        try {
            val repository = repository(scope, file)
            assertFalse(repository.isFlagged(entryId))

            assertTrue(repository.toggleFlagged(entry()))
            assertEquals(
                setOf(entryId),
                withTimeout(STORE_TIMEOUT) {
                    repository.flaggedApps.first { it.isNotEmpty() }
                },
            )
            assertTrue(repository.isFlagged(entryId))

            assertFalse(repository.toggleFlagged(entry()))
            assertTrue(withTimeout(STORE_TIMEOUT) { repository.flaggedApps.first { it.isEmpty() } }.isEmpty())
            assertFalse(repository.isFlagged(entryId))
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun toggleOnAPrivateEntryChangesNothing() = runBlocking {
        val file = File(temporaryFolder.root, "usage_breaker.preferences_pb")
        val scope = scope()
        try {
            val repository = repository(scope, file)
            val private = entry(profile = ProfileKind.Private)
            // The private profile guard keeps the flag off even though the id itself is storable.
            repository.toggleFlagged(private)
            assertFalse(repository.isFlagged(entryId))
            assertTrue(withTimeout(STORE_TIMEOUT) { repository.flaggedApps.first { it.isEmpty() } }.isEmpty())
        } finally {
            scope.cancel()
        }
    }

    private companion object {
        const val PERSONAL_SERIAL = 0L
        val STORE_TIMEOUT: Duration = 10.seconds
    }
}
