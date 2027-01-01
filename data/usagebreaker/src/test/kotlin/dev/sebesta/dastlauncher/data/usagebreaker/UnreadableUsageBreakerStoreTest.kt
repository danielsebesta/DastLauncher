package dev.sebesta.dastlauncher.data.usagebreaker

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class UnreadableUsageBreakerStoreTest {
    private class FailingStore(private val failures: Int) : DataStore<Preferences> {
        private var reads = 0

        override val data: Flow<Preferences> = flow {
            if (++reads <= failures) throw IOException("unreadable")
            emit(preferencesOf(intPreferencesKey("pause_seconds") to SAVED_PAUSE_SECONDS))
        }

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            throw IOException("unreadable")
    }

    @Test
    fun `an unreadable file shows no flagged apps but never counts as loaded`() = runTest {
        val repository = DataStoreUsageBreakerRepository(FailingStore(failures = Int.MAX_VALUE), backgroundScope)
        runCurrent()

        assertTrue(repository.flaggedApps.value.isEmpty())
        assertNull(withTimeoutOrNull(10.minutes) { repository.awaitLoaded() })
    }

    @Test
    fun `the saved values are loaded after a temporary failure`() = runTest {
        val repository = DataStoreUsageBreakerRepository(FailingStore(failures = 2), backgroundScope)
        runCurrent()
        assertEquals(UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH, repository.pauseLength.value)

        repository.awaitLoaded()

        assertEquals(SAVED_PAUSE_SECONDS.seconds, repository.pauseLength.value)
    }

    private companion object {
        const val SAVED_PAUSE_SECONDS = 20
    }
}
