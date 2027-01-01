package dev.sebesta.dastlauncher.data.usagebreaker

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class UnreadableUsageBreakerStoreTest {
    private object UnreadableStore : DataStore<Preferences> {
        override val data: Flow<Preferences> = flow { throw IOException("unreadable") }

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            throw IOException("unreadable")
    }

    @Test
    fun `an unreadable file loads as no flagged apps instead of crashing`() = runTest {
        val repository = DataStoreUsageBreakerRepository(
            UnreadableStore,
            TestScope(UnconfinedTestDispatcher(testScheduler)),
        )

        repository.awaitLoaded()

        assertTrue(repository.flaggedApps.value.isEmpty())
    }
}
