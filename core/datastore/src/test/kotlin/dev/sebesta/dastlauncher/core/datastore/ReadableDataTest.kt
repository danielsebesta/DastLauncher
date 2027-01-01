package dev.sebesta.dastlauncher.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

class ReadableDataTest {
    private class UnreadableStore(private val failure: Exception) : DataStore<Preferences> {
        override val data: Flow<Preferences> = flow { throw failure }

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            throw failure
    }

    @Test
    fun `an unreadable file reads as empty preferences`() = runTest {
        assertEquals(
            listOf(emptyPreferences()),
            UnreadableStore(IOException("unreadable")).readableData().toList(),
        )
    }

    @Test
    fun `any other failure still propagates`() {
        assertThrows(IllegalStateException::class.java) {
            runTest { UnreadableStore(IllegalStateException("broken")).readableData().toList() }
        }
    }
}
