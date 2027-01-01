package dev.sebesta.dastlauncher.core.datastore

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResettableDataStoreTest {
    @Test
    fun aDataStoreIsEmptiedAndStaysUsable() = runTest {
        val key = stringPreferencesKey("engine")
        val store = InMemoryPreferencesStore()
        store.edit { it[key] = "ecosia" }

        ResettableStores.dataStore("x", store).reset()

        assertTrue(store.data.first().asMap().isEmpty())
        store.edit { it[key] = "brave" }
        assertEquals("brave", store.data.first()[key])
    }
}
