package dev.sebesta.dastlauncher.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** In memory on purpose: DataStore replaces its file by renaming over it, which fails on Windows. */
class ResettableDataStoreTest {
    private class InMemoryStore : DataStore<Preferences> {
        private val state = MutableStateFlow(emptyPreferences())
        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            transform(state.value).also { state.value = it }
    }

    @Test
    fun aDataStoreIsEmptiedAndStaysUsable() = runTest {
        val key = stringPreferencesKey("engine")
        val store = InMemoryStore()
        store.edit { it[key] = "ecosia" }

        ResettableStores.dataStore("x", store).reset()

        assertTrue(store.data.first().asMap().isEmpty())
        store.edit { it[key] = "brave" }
        assertEquals("brave", store.data.first()[key])
    }
}
